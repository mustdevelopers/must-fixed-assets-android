package mw.ac.must.fixedassets.data

import androidx.compose.runtime.mutableStateListOf
import java.time.LocalDate

/**
 * Where assets come from. The in-memory version below drives the prototype;
 * swap in an implementation that calls the Laravel API without touching the screens.
 */
interface AssetRepository {
    val assets: List<Asset>
    fun find(code: String): Asset?
    fun add(asset: Asset)
    fun markAudited(tag: String, date: LocalDate, by: String)
}

/** Why a sign-in failed, so the Sign In screen can say something useful. */
sealed interface SignInResult {
    data class Success(val user: StaffUser) : SignInResult
    data object WrongCredentials : SignInResult
    data object Disabled : SignInResult
}

/**
 * Logins and, for admins, managing other people's accounts.
 * The in-memory version below drives the prototype; the Laravel API replaces it later.
 */
interface AuthService {
    val accounts: List<StaffAccount>
    fun signIn(staffId: String, password: String): SignInResult
    fun find(staffId: String): StaffAccount?
    fun create(account: StaffAccount)
    fun update(account: StaffAccount)
}

class InMemoryAssetRepository(seed: List<Asset> = SampleData.assets) : AssetRepository {
    private val items = mutableStateListOf<Asset>().apply { addAll(seed) }

    override val assets: List<Asset> get() = items

    override fun find(code: String): Asset? {
        val key = normalize(code)
        if (key.isEmpty()) return null
        return items.firstOrNull { normalize(it.tag) == key }
    }

    override fun add(asset: Asset) {
        items.add(asset)
    }

    override fun markAudited(tag: String, date: LocalDate, by: String) {
        val index = items.indexOfFirst { normalize(it.tag) == normalize(tag) }
        if (index >= 0) items[index] = items[index].copy(lastAuditedOn = date, lastAuditedBy = by)
    }

    companion object {
        fun normalize(code: String): String = code.trim().uppercase()
    }
}

class InMemoryAuthService(seed: List<StaffAccount> = SampleData.staff) : AuthService {
    private val items = mutableStateListOf<StaffAccount>().apply { addAll(seed) }

    override val accounts: List<StaffAccount> get() = items

    override fun signIn(staffId: String, password: String): SignInResult {
        val account = find(staffId)
        if (account == null || account.password != password) return SignInResult.WrongCredentials
        if (!account.active) return SignInResult.Disabled
        return SignInResult.Success(account.user)
    }

    override fun find(staffId: String): StaffAccount? {
        val key = normalizeStaffId(staffId)
        if (key.isEmpty()) return null
        return items.firstOrNull { normalizeStaffId(it.staffId) == key }
    }

    override fun create(account: StaffAccount) {
        require(find(account.staffId) == null) { "Staff ID ${account.staffId} already has an account" }
        items.add(account)
    }

    override fun update(account: StaffAccount) {
        val index = items.indexOfFirst { normalizeStaffId(it.staffId) == normalizeStaffId(account.staffId) }
        if (index >= 0) items[index] = account
    }
}

fun normalizeStaffId(staffId: String): String = staffId.trim().uppercase()
