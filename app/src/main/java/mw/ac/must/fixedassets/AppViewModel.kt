package mw.ac.must.fixedassets

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import mw.ac.must.fixedassets.data.Asset
import mw.ac.must.fixedassets.data.AssetRepository
import mw.ac.must.fixedassets.data.AuthService
import mw.ac.must.fixedassets.data.InMemoryAssetRepository
import mw.ac.must.fixedassets.data.InMemoryAuthService
import mw.ac.must.fixedassets.data.RegisterDraft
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
    data class AssetFound(val tag: String) : Screen
    data object RegisterDetails : Screen
    data object RegisterScan : Screen
    data object ManageUsers : Screen
    data object UserForm : Screen
}

class AppViewModel(
    private val repository: AssetRepository = InMemoryAssetRepository(),
    private val auth: AuthService = InMemoryAuthService(),
) : ViewModel() {

    private var backStack by mutableStateOf(listOf<Screen>(Screen.Welcome))

    val currentScreen: Screen get() = backStack.last()
    val canGoBack: Boolean get() = backStack.size > 1

    var user by mutableStateOf<StaffUser?>(null)
        private set

    /** One-off confirmation shown as a snackbar, then cleared. */
    var message by mutableStateOf<String?>(null)

    val draft = RegisterDraft()

    val assets: List<Asset> get() = repository.assets

    /** Admin "Add user" / "Edit user" form. */
    val userDraft = UserDraft()

    /** Everyone with a login, admins first, then by name. */
    val accounts: List<StaffAccount>
        get() = auth.accounts.sortedWith(compareBy<StaffAccount>({ !it.user.isAdmin }, { it.user.name.lowercase() }))

    val isAdmin: Boolean get() = user?.isAdmin == true

    fun navigate(screen: Screen) {
        backStack = backStack + screen
    }

    fun back() {
        if (backStack.size > 1) backStack = backStack.dropLast(1)
    }

    fun resetTo(screen: Screen) {
        backStack = listOf(screen)
    }

    /** Returns null when signed in, otherwise the message to show on the Sign In screen. */
    fun signIn(staffId: String, password: String): String? =
        when (val result = auth.signIn(staffId, password)) {
            is SignInResult.Success -> {
                user = result.user
                resetTo(Screen.Home)
                null
            }
            SignInResult.WrongCredentials -> "That staff ID and password don’t match. Check them and try again."
            SignInResult.Disabled -> "This account has been turned off. Contact the asset office."
        }

    fun signOut() {
        user = null
        draft.reset()
        resetTo(Screen.Welcome)
    }

    fun openManageUsers() {
        if (isAdmin) navigate(Screen.ManageUsers)
    }

    fun startNewUser() {
        if (!isAdmin) return
        userDraft.startNew()
        navigate(Screen.UserForm)
    }

    fun startEditUser(staffId: String) {
        if (!isAdmin) return
        val account = auth.find(staffId) ?: return
        userDraft.startEdit(account)
        navigate(Screen.UserForm)
    }

    /** True when the form is editing the signed-in admin's own account. */
    val isEditingSelf: Boolean
        get() = userDraft.editing?.staffId?.equals(user?.staffId, ignoreCase = true) == true

    fun saveUser() {
        val admin = user ?: return
        if (!admin.isAdmin) return
        val draft = userDraft
        draft.showErrors = true
        if (draft.isNew && auth.find(draft.staffId) != null) draft.takenStaffId = draft.staffId
        if (!draft.isValid) return

        // An admin can't lock themselves out.
        if (isEditingSelf) {
            draft.role = admin.role
            draft.active = true
        }

        val account = draft.toAccount(createdBy = admin.name)
        if (draft.isNew) {
            auth.create(account)
            message = "Account created for ${account.user.name} (${account.staffId})."
        } else {
            val passwordChanged = draft.password.isNotEmpty()
            auth.update(account)
            if (isEditingSelf) user = account.user
            message = buildString {
                append("${account.user.name}’s account updated")
                if (passwordChanged) append(", new password set")
                append(".")
            }
        }
        back()
    }

    fun findAsset(code: String): Asset? = repository.find(code)

    fun confirmPresent(tag: String) {
        val asset = repository.find(tag) ?: return
        repository.markAudited(asset.tag, LocalDate.now(), user?.name.orEmpty())
        message = "Audit recorded: ${asset.name} is present."
    }

    fun registerDraft(tag: String) {
        val asset = draft.toAsset(tag = tag, registeredBy = user?.name.orEmpty())
        repository.add(asset)
        draft.reset()
        resetTo(Screen.Home)
        message = "${asset.name} registered with tag ${asset.tag}."
    }
}
