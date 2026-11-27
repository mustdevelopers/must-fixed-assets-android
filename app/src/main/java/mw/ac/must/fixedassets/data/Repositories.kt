package mw.ac.must.fixedassets.data

import androidx.compose.runtime.mutableStateListOf
import java.time.LocalDate

/**
 * Where assets come from. All calls suspend because the real version talks to the server.
 * [InMemoryAssetRepository] drives the prototype; [mw.ac.must.fixedassets.data.api.ApiAssetRepository]
 * reads and writes the shared database through the web app's API.
 */
interface AssetRepository {
    /** The asset with this tag, or null if there isn't one. */
    suspend fun find(tag: String): Asset?

    /** Saves a new asset. Throws [AppError.Conflict] if the tag is already used. */
    suspend fun register(asset: Asset): Asset

    /** Records that [by] saw the asset today and returns the updated asset. */
    suspend fun recordAudit(tag: String, by: StaffUser, date: LocalDate): Asset

    /** Dropdown lists for the Register form. */
    suspend fun lookups(): Lookups
}

/** Why a sign-in failed, so the Sign In screen can say something useful. */
sealed interface SignInResult {
    data class Success(val user: StaffUser) : SignInResult
    data object WrongCredentials : SignInResult
    data object Disabled : SignInResult
    data class Failed(val message: String) : SignInResult
}

/**
 * Logins and, for admins, managing other people's accounts.
 * The server must check the admin role itself: the app's checks are only for showing the right screens.
 */
interface AuthService {
    suspend fun signIn(staffId: String, password: String): SignInResult

    /** The user from a saved session (API mode), or null. */
    suspend fun restoreSession(): StaffUser?

    suspend fun signOut()

    suspend fun listAccounts(): List<StaffAccount>
    suspend fun createAccount(request: AccountRequest, by: StaffUser): StaffAccount
    suspend fun updateAccount(request: AccountRequest, by: StaffUser): StaffAccount
}

/** Problems the screens know how to explain. [message] is shown to the user as-is. */
sealed class AppError(message: String) : Exception(message) {
    /** Not signed in, or the session ended on the server. */
    class Unauthorized(message: String = "Your session has ended. Sign in again.") : AppError(message)
    class Forbidden(message: String = "You don’t have permission to do that.") : AppError(message)
    class NotFound(message: String = "That record no longer exists.") : AppError(message)
    /** Duplicate tag or staff ID. */
    class Conflict(message: String) : AppError(message)
    /** The server rejected the data (validation). */
    class Rejected(message: String) : AppError(message)
    class Offline(message: String = "Can’t reach the server. Check your internet connection and try again.") : AppError(message)
    class Server(message: String = "The server had a problem. Try again in a moment.") : AppError(message)
}

fun normalizeStaffId(staffId: String): String = staffId.trim().uppercase()

class InMemoryAssetRepository(seed: List<Asset> = SampleData.assets) : AssetRepository {
    private val items = mutableStateListOf<Asset>().apply { addAll(seed) }

    /** For tests and previews only. */
    val assets: List<Asset> get() = items

    override suspend fun find(tag: String): Asset? = findNow(tag)

    fun findNow(tag: String): Asset? {
        val key = AssetCodes.normalize(tag) ?: return null
        return items.firstOrNull { AssetCodes.normalize(it.tag) == key }
    }

    override suspend fun register(asset: Asset): Asset {
        if (findNow(asset.tag) != null) throw AppError.Conflict("Tag ${asset.tag} is already linked to another asset.")
        items.add(asset)
        return asset
    }

    override suspend fun recordAudit(tag: String, by: StaffUser, date: LocalDate): Asset {
        val index = items.indexOfFirst { AssetCodes.normalize(it.tag) == AssetCodes.normalize(tag) }
        if (index < 0) throw AppError.NotFound("Asset $tag is no longer on the register.")
        val updated = items[index].copy(lastAuditedOn = date, lastAuditedBy = by.name)
        items[index] = updated
        return updated
    }

    override suspend fun lookups(): Lookups = SampleData.lookups
}

/**
 * Prototype accounts held in memory. Passwords are kept apart from [StaffAccount] so they never
 * reach the screens; the real server stores them hashed.
 */
class InMemoryAuthService(
    seed: List<StaffAccount> = SampleData.staffAccounts,
    passwords: Map<String, String> = SampleData.staffPasswords,
) : AuthService {
    private val items = mutableStateListOf<StaffAccount>().apply { addAll(seed) }
    private val passwords = passwords.mapKeys { normalizeStaffId(it.key) }.toMutableMap()

    override suspend fun signIn(staffId: String, password: String): SignInResult {
        val account = find(staffId)
        if (account == null || passwords[account.staffId] != password) return SignInResult.WrongCredentials
        if (!account.active) return SignInResult.Disabled
        return SignInResult.Success(account.user)
    }

    override suspend fun restoreSession(): StaffUser? = null

    override suspend fun signOut() = Unit

    override suspend fun listAccounts(): List<StaffAccount> = items.toList()

    override suspend fun createAccount(request: AccountRequest, by: StaffUser): StaffAccount {
        requireAdmin(by)
        val id = normalizeStaffId(request.staffId)
        if (find(id) != null) throw AppError.Conflict("Staff ID $id already has an account.")
        val password = request.password ?: throw AppError.Rejected("Set a password for this person.")
        val account = StaffAccount(
            user = StaffUser(staffId = id, name = request.name, role = request.role),
            active = request.active,
            createdOn = LocalDate.now(),
            createdBy = by.name,
        )
        items.add(account)
        passwords[id] = password
        return account
    }

    override suspend fun updateAccount(request: AccountRequest, by: StaffUser): StaffAccount {
        requireAdmin(by)
        val id = normalizeStaffId(request.staffId)
        val index = items.indexOfFirst { it.staffId == id }
        if (index < 0) throw AppError.NotFound("Staff ID $id no longer has an account.")
        val isSelf = id == normalizeStaffId(by.staffId)
        val existing = items[index]
        val updated = existing.copy(
            user = existing.user.copy(name = request.name, role = if (isSelf) existing.user.role else request.role),
            active = if (isSelf) true else request.active,
        )
        items[index] = updated
        request.password?.let { passwords[id] = it }
        return updated
    }

    private fun find(staffId: String): StaffAccount? {
        val key = normalizeStaffId(staffId)
        if (key.isEmpty()) return null
        return items.firstOrNull { it.staffId == key }
    }

    private fun requireAdmin(user: StaffUser) {
        if (!user.isAdmin) throw AppError.Forbidden()
    }
}
