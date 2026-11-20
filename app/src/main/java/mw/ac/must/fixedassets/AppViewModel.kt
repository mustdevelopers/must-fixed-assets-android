package mw.ac.must.fixedassets

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import mw.ac.must.fixedassets.data.Asset
import mw.ac.must.fixedassets.data.AssetRepository
import mw.ac.must.fixedassets.data.AuthService
import mw.ac.must.fixedassets.data.InMemoryAssetRepository
import mw.ac.must.fixedassets.data.RegisterDraft
import mw.ac.must.fixedassets.data.SampleAuthService
import mw.ac.must.fixedassets.data.StaffUser
import java.time.LocalDate

sealed interface Screen {
    data object Welcome : Screen
    data object SignIn : Screen
    data object Home : Screen
    data object AuditScan : Screen
    data class AssetFound(val tag: String) : Screen
    data object RegisterDetails : Screen
    data object RegisterScan : Screen
}

class AppViewModel(
    private val repository: AssetRepository = InMemoryAssetRepository(),
    private val auth: AuthService = SampleAuthService(),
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

    fun navigate(screen: Screen) {
        backStack = backStack + screen
    }

    fun back() {
        if (backStack.size > 1) backStack = backStack.dropLast(1)
    }

    fun resetTo(screen: Screen) {
        backStack = listOf(screen)
    }

    fun signIn(staffId: String, password: String): Boolean {
        val signedIn = auth.signIn(staffId, password) ?: return false
        user = signedIn
        resetTo(Screen.Home)
        return true
    }

    fun signOut() {
        user = null
        draft.reset()
        resetTo(Screen.Welcome)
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
