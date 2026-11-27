package mw.ac.must.fixedassets

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import mw.ac.must.fixedassets.data.AppError
import mw.ac.must.fixedassets.data.AppServices
import mw.ac.must.fixedassets.data.Asset
import mw.ac.must.fixedassets.data.AssetCodes
import mw.ac.must.fixedassets.data.AssetRepository
import mw.ac.must.fixedassets.data.AuthService
import mw.ac.must.fixedassets.data.InMemoryAssetRepository
import mw.ac.must.fixedassets.data.InMemoryAuthService
import mw.ac.must.fixedassets.data.Lookup
import mw.ac.must.fixedassets.data.Lookups
import mw.ac.must.fixedassets.data.RegisterDraft
import mw.ac.must.fixedassets.data.SampleData
import mw.ac.must.fixedassets.data.SignInResult
import mw.ac.must.fixedassets.data.StaffAccount
import mw.ac.must.fixedassets.data.StaffUser
import mw.ac.must.fixedassets.data.UserDraft
import java.time.LocalDate

sealed interface Screen {
    data object Welcome : Screen
    data object SignIn : Screen
    data object Home : Screen
    data object AuditScan : Screen
    /** Holds the asset itself, so the screen never has to look it up again. */
    data class AssetFound(val asset: Asset) : Screen
    data object RegisterDetails : Screen
    data object RegisterScan : Screen
    data object ManageUsers : Screen
    data object UserForm : Screen
}

class AppViewModel(
    private val repository: AssetRepository = InMemoryAssetRepository(),
    private val auth: AuthService = InMemoryAuthService(),
    /** Milliseconds clock; swapped in tests. */
    private val clock: () -> Long = System::currentTimeMillis,
) : ViewModel() {

    private var backStack by mutableStateOf(listOf<Screen>(Screen.Welcome))

    val currentScreen: Screen get() = backStack.last()
    val canGoBack: Boolean get() = backStack.size > 1

    var user by mutableStateOf<StaffUser?>(null)
        private set

    /** One-off confirmation or error shown as a snackbar, then cleared. */
    var message by mutableStateOf<String?>(null)

    /** True while a save or sign-in is in progress: buttons show a spinner and ignore taps. */
    var busy by mutableStateOf(false)
        private set

    /** True while checking a saved session at launch. */
    var restoring by mutableStateOf(false)
        private set

    var signInError by mutableStateOf<String?>(null)
        private set

    val draft = RegisterDraft()

    /** Dropdown lists for the Register form; refreshed from the server after sign-in. */
    var lookups by mutableStateOf<Lookups>(SampleData.lookups)
        private set

    // --- Admin: user accounts -----------------------------------------------------------------

    /** Admin "Add user" / "Edit user" form. */
    val userDraft = UserDraft()

    private var accountList by mutableStateOf<List<StaffAccount>>(emptyList())

    /** Everyone with a login, admins first, then by name. */
    val accounts: List<StaffAccount>
        get() = accountList.sortedWith(compareBy<StaffAccount>({ !it.user.isAdmin }, { it.user.name.lowercase() }))

    var accountsLoading by mutableStateOf(false)
        private set
    var accountsError by mutableStateOf<String?>(null)
        private set

    val isAdmin: Boolean get() = user?.isAdmin == true

    // --- Sign-in protection -------------------------------------------------------------------

    private var failedSignIns = 0
    private var lockedUntil = 0L
    private var backgroundedAt = 0L

    init {
        restoreSession()
    }

    // --- Navigation ---------------------------------------------------------------------------

    fun navigate(screen: Screen) {
        backStack = backStack + screen
    }

    fun back() {
        if (backStack.size > 1) backStack = backStack.dropLast(1)
    }

    fun resetTo(screen: Screen) {
        backStack = listOf(screen)
    }

    private fun replaceCurrent(screen: Screen) {
        backStack = backStack.dropLast(1) + screen
    }

    // --- Session ------------------------------------------------------------------------------

    private fun restoreSession() {
        viewModelScope.launch {
            restoring = true
            try {
                val restored = auth.restoreSession()
                if (restored != null && user == null) startSession(restored)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Offline at launch: stay on Welcome; signing in will explain the problem.
            } finally {
                restoring = false
            }
        }
    }

    fun signIn(staffId: String, password: String) {
        if (busy) return
        val now = clock()
        if (now < lockedUntil) {
            val seconds = ((lockedUntil - now + 999) / 1000).coerceAtLeast(1)
            signInError = "Too many wrong attempts. Try again in $seconds seconds."
            return
        }
        signInError = null
        runTask {
            when (val result = auth.signIn(staffId, password)) {
                is SignInResult.Success -> {
                    failedSignIns = 0
                    startSession(result.user)
                }
                SignInResult.WrongCredentials -> {
                    failedSignIns++
                    signInError = if (failedSignIns >= MAX_FAILED_SIGN_INS) {
                        lockedUntil = clock() + LOCKOUT_MS
                        failedSignIns = 0
                        "Too many wrong attempts. Try again in ${LOCKOUT_MS / 1000} seconds."
                    } else {
                        "That staff ID and password don’t match. Check them and try again."
                    }
                }
                SignInResult.Disabled -> signInError = "This account has been turned off. Contact the asset office."
                is SignInResult.Failed -> signInError = result.message
            }
        }
    }

    fun clearSignInError() {
        signInError = null
    }

    private fun startSession(signedIn: StaffUser) {
        user = signedIn
        resetTo(Screen.Home)
        viewModelScope.launch {
            try {
                lookups = repository.lookups().takeIf { it.categories.isNotEmpty() && it.sites.isNotEmpty() } ?: lookups
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Keep the built-in lists if the server doesn't send them.
            }
        }
    }

    fun signOut() = endSession(null)

    private fun endSession(reason: String?) {
        user = null
        busy = false
        draft.reset()
        userDraft.startNew()
        accountList = emptyList()
        resetTo(Screen.Welcome)
        message = reason
        viewModelScope.launch {
            try {
                auth.signOut()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // The local token is cleared even when offline.
            }
        }
    }

    /** Called when the app goes to the background. */
    fun onAppBackgrounded() {
        backgroundedAt = clock()
    }

    /** Signs out a phone left unattended: anyone picking it up later has to sign in again. */
    fun onAppForegrounded() {
        val away = clock() - backgroundedAt
        if (user != null && backgroundedAt > 0 && away >= IDLE_TIMEOUT_MS) {
            endSession("You were signed out after ${IDLE_TIMEOUT_MS / 60_000} minutes away.")
        }
        backgroundedAt = 0
    }

    // --- Audit --------------------------------------------------------------------------------

    /** Used by both scanners. Never throws: problems come back as [Lookup.Failed]. */
    suspend fun lookUp(raw: String): Lookup {
        val code = AssetCodes.normalize(raw)
            ?: return Lookup.Failed(
                raw.trim().take(AssetCodes.MAX_LENGTH),
                "That isn’t an asset tag. Tags use letters, numbers and dashes, up to ${AssetCodes.MAX_LENGTH} characters.",
            )
        return try {
            repository.find(code)?.let { Lookup.Found(it) } ?: Lookup.NotFound(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: AppError.Unauthorized) {
            endSession(e.message)
            Lookup.Failed(code, e.message.orEmpty())
        } catch (e: AppError) {
            Lookup.Failed(code, e.message.orEmpty())
        } catch (e: Exception) {
            Lookup.Failed(code, "Something went wrong looking up $code. Try again.")
        }
    }

    fun showAsset(asset: Asset) = navigate(Screen.AssetFound(asset))

    fun confirmPresent(asset: Asset) {
        val signedIn = user ?: return
        if (busy) return
        runTask {
            val updated = repository.recordAudit(asset.tag, signedIn, LocalDate.now())
            if ((currentScreen as? Screen.AssetFound)?.asset?.tag == asset.tag) replaceCurrent(Screen.AssetFound(updated))
            message = "Audit recorded: ${updated.name} is present."
        }
    }

    // --- Register -----------------------------------------------------------------------------

    fun registerDraft(tag: String, onTagTaken: (String) -> Unit = {}) {
        val signedIn = user ?: return
        if (busy) return
        val code = AssetCodes.normalize(tag) ?: return
        runTask(
            onConflict = { onTagTaken(it) },
        ) {
            val saved = repository.register(draft.toAsset(tag = code, registeredBy = signedIn.name))
            draft.reset()
            resetTo(Screen.Home)
            message = "${saved.name} registered with tag ${saved.tag}."
        }
    }

    // --- Admin: user accounts -----------------------------------------------------------------

    fun openManageUsers() {
        if (!isAdmin) return
        navigate(Screen.ManageUsers)
        refreshAccounts()
    }

    fun refreshAccounts() {
        if (!isAdmin || accountsLoading) return
        viewModelScope.launch {
            accountsLoading = true
            accountsError = null
            try {
                accountList = auth.listAccounts()
            } catch (e: CancellationException) {
                throw e
            } catch (e: AppError.Unauthorized) {
                endSession(e.message)
            } catch (e: AppError) {
                accountsError = e.message
            } catch (e: Exception) {
                accountsError = "Couldn’t load the list of users."
            } finally {
                accountsLoading = false
            }
        }
    }

    fun startNewUser() {
        if (!isAdmin) return
        userDraft.startNew()
        navigate(Screen.UserForm)
    }

    fun startEditUser(staffId: String) {
        if (!isAdmin) return
        val account = accountList.firstOrNull { it.staffId.equals(staffId, ignoreCase = true) } ?: return
        userDraft.startEdit(account)
        navigate(Screen.UserForm)
    }

    /** True when the form is editing the signed-in admin's own account. */
    val isEditingSelf: Boolean
        get() = userDraft.editing?.staffId?.equals(user?.staffId, ignoreCase = true) == true

    fun saveUser() {
        val admin = user ?: return
        if (!admin.isAdmin || busy) return
        val form = userDraft
        form.showErrors = true
        if (form.isNew && accountList.any { it.staffId.equals(form.staffId.trim(), ignoreCase = true) }) {
            form.takenStaffId = form.staffId
        }
        if (!form.isValid) return

        // An admin can't lock themselves out. The server must enforce this too.
        val editingSelf = isEditingSelf
        if (editingSelf) {
            form.role = admin.role
            form.active = true
        }
        val request = form.toRequest()
        val passwordChanged = request.password != null

        runTask(onConflict = { form.takenStaffId = form.staffId }) {
            if (form.isNew) {
                val created = auth.createAccount(request, admin)
                accountList = accountList + created
                message = "Account created for ${created.user.name} (${created.staffId})."
            } else {
                val updated = auth.updateAccount(request, admin)
                accountList = accountList.map { if (it.staffId == updated.staffId) updated else it }
                if (editingSelf) user = updated.user
                message = buildString {
                    append("${updated.user.name}’s account updated")
                    if (passwordChanged) append(", new password set")
                    append(".")
                }
            }
            form.clearPassword()
            back()
        }
    }

    // --- Helpers ------------------------------------------------------------------------------

    /**
     * Runs a save on the main thread's coroutine scope, with [busy] set so a second tap does nothing.
     * Errors become a snackbar message; an ended session signs the user out.
     */
    private fun runTask(onConflict: ((String) -> Unit)? = null, block: suspend () -> Unit) {
        busy = true
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: AppError.Unauthorized) {
                endSession(e.message)
            } catch (e: AppError.Conflict) {
                onConflict?.invoke(e.message.orEmpty())
                message = e.message
            } catch (e: AppError) {
                message = e.message
            } catch (e: Exception) {
                message = "Something went wrong. Try again."
            } finally {
                busy = false
            }
        }
    }

    companion object {
        const val MAX_FAILED_SIGN_INS = 5
        const val LOCKOUT_MS = 30_000L
        const val IDLE_TIMEOUT_MS = 15 * 60_000L

        fun factory(services: AppServices) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AppViewModel(services.assets, services.auth) as T
        }
    }
}
