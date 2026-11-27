package mw.ac.must.fixedassets.data.api

import android.os.Build
import mw.ac.must.fixedassets.data.AccountRequest
import mw.ac.must.fixedassets.data.AppError
import mw.ac.must.fixedassets.data.Asset
import mw.ac.must.fixedassets.data.AssetRepository
import mw.ac.must.fixedassets.data.AuthService
import mw.ac.must.fixedassets.data.Lookups
import mw.ac.must.fixedassets.data.Role
import mw.ac.must.fixedassets.data.SignInResult
import mw.ac.must.fixedassets.data.StaffAccount
import mw.ac.must.fixedassets.data.StaffUser
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/*
 * The mobile API the web app needs to provide. Full contract in README.md
 * ("Connecting to the Laravel backend"). All routes are under /api/mobile and,
 * apart from login, need "Authorization: Bearer <token>" (Laravel Sanctum).
 */

class ApiAssetRepository(private val api: ApiClient) : AssetRepository {

    override suspend fun find(tag: String): Asset? = try {
        api.get("/api/mobile/assets/${ApiClient.segment(tag)}").unwrap("asset")?.toAsset()
    } catch (e: AppError.NotFound) {
        null
    }

    override suspend fun register(asset: Asset): Asset {
        val body = JSONObject()
            .put("tag", asset.tag)
            .put("category", asset.category)
            .put("subcategory", asset.subcategory)
            .put("serial_number", asset.serialNumber)
            .put("condition", asset.condition)
            .put("site", asset.site)
            .put("building", asset.building)
            .put("room", asset.room)
            .put("department", asset.department)
            .put("custodian", asset.custodian)
        return api.post("/api/mobile/assets", body).unwrap("asset")?.toAsset()
            ?: throw AppError.Server("The server didn’t return the saved asset.")
    }

    override suspend fun recordAudit(tag: String, by: StaffUser, date: LocalDate): Asset =
        // The server stamps the date and the signed-in user itself; the app doesn't get to choose them.
        api.post("/api/mobile/assets/${ApiClient.segment(tag)}/audits").unwrap("asset")?.toAsset()
            ?: throw AppError.Server("The server didn’t return the audited asset.")

    override suspend fun lookups(): Lookups {
        val json = api.get("/api/mobile/lookups").let { it.optJSONObject("data") ?: it }
        return Lookups(
            categories = json.optJSONObject("categories").toStringListMap(),
            sites = json.optJSONObject("sites").toStringListMap(),
            departments = json.optJSONArray("departments").toStringList(),
            conditions = json.optJSONArray("conditions").toStringList(),
        )
    }
}

class ApiAuthService(private val api: ApiClient) : AuthService {

    override suspend fun signIn(staffId: String, password: String): SignInResult {
        val body = JSONObject()
            .put("staff_id", staffId.trim())
            .put("password", password)
            .put("device_name", "${Build.MANUFACTURER} ${Build.MODEL}".take(100))
        return try {
            val json = api.post("/api/mobile/login", body, auth = false)
            val token = (json.optJSONObject("data") ?: json).optString("token")
            val user = json.unwrap("user")?.toUser()
            if (token.isBlank() || user == null) return SignInResult.Failed("The server sent an unexpected reply.")
            api.saveToken(token)
            SignInResult.Success(user)
        } catch (e: AppError.Unauthorized) {
            SignInResult.WrongCredentials
        } catch (e: AppError.Rejected) {
            // Laravel answers wrong credentials with 422 too; "Too many attempts" also lands here.
            if (e.message.orEmpty().startsWith("Too many")) SignInResult.Failed(e.message.orEmpty())
            else SignInResult.WrongCredentials
        } catch (e: AppError.Forbidden) {
            SignInResult.Disabled
        } catch (e: AppError) {
            SignInResult.Failed(e.message.orEmpty())
        }
    }

    override suspend fun restoreSession(): StaffUser? {
        if (!api.hasToken) return null
        return try {
            api.get("/api/mobile/me").unwrap("user")?.toUser()
        } catch (e: AppError.Unauthorized) {
            null
        }
    }

    override suspend fun signOut() {
        try {
            if (api.hasToken) api.post("/api/mobile/logout")
        } catch (e: AppError) {
            // Offline: the token is still removed from the phone below.
        } finally {
            api.clearToken()
        }
    }

    override suspend fun listAccounts(): List<StaffAccount> {
        val json = api.get("/api/mobile/users")
        val array = json.optJSONArray("data") ?: json.optJSONArray("users") ?: JSONArray()
        return (0 until array.length()).mapNotNull { array.optJSONObject(it)?.toAccount() }
    }

    override suspend fun createAccount(request: AccountRequest, by: StaffUser): StaffAccount =
        api.post("/api/mobile/users", request.toJson()).unwrap("user")?.toAccount()
            ?: throw AppError.Server("The server didn’t return the new account.")

    override suspend fun updateAccount(request: AccountRequest, by: StaffUser): StaffAccount =
        api.patch("/api/mobile/users/${ApiClient.segment(request.staffId)}", request.toJson()).unwrap("user")?.toAccount()
            ?: throw AppError.Server("The server didn’t return the updated account.")

    private fun AccountRequest.toJson(): JSONObject = JSONObject()
        .put("staff_id", staffId)
        .put("name", name)
        .put("role", role.name.lowercase())
        .put("active", active)
        .apply { password?.let { put("password", it) } }
}

// -------------------------------------------------------------------------------------------
// JSON → models
// -------------------------------------------------------------------------------------------

internal fun JSONObject.str(key: String): String = if (isNull(key)) "" else optString(key)

internal fun JSONObject.date(key: String): LocalDate? =
    str(key).takeIf { it.length >= 10 }?.let { runCatching { LocalDate.parse(it.substring(0, 10)) }.getOrNull() }

internal fun JSONObject.toUser(): StaffUser = StaffUser(
    staffId = str("staff_id"),
    name = str("name"),
    role = if (str("role").equals("admin", ignoreCase = true)) Role.Admin else Role.Staff,
)

internal fun JSONObject.toAccount(): StaffAccount = StaffAccount(
    user = toUser(),
    active = optBoolean("active", true),
    createdOn = date("created_on"),
    createdBy = str("created_by").ifBlank { null },
)

internal fun JSONObject.toAsset(): Asset = Asset(
    tag = str("tag"),
    name = str("name").ifBlank { str("subcategory").ifBlank { str("category") } },
    category = str("category"),
    subcategory = str("subcategory"),
    room = str("room"),
    building = str("building"),
    site = str("site"),
    department = str("department"),
    custodian = str("custodian"),
    serialNumber = str("serial_number"),
    condition = str("condition"),
    purchaseDate = date("purchase_date"),
    cost = if (isNull("cost") || !has("cost")) null else optLong("cost"),
    registeredOn = date("registered_on") ?: LocalDate.now(),
    registeredBy = str("registered_by"),
    lastAuditedOn = date("last_audited_on"),
    lastAuditedBy = str("last_audited_by").ifBlank { null },
)

private fun JSONArray?.toStringList(): List<String> =
    if (this == null) emptyList() else (0 until length()).mapNotNull { optString(it).takeIf(String::isNotBlank) }

private fun JSONObject?.toStringListMap(): Map<String, List<String>> {
    if (this == null) return emptyMap()
    val result = linkedMapOf<String, List<String>>()
    val keys = keys()
    while (keys.hasNext()) {
        val key = keys.next()
        result[key] = optJSONArray(key).toStringList()
    }
    return result
}
