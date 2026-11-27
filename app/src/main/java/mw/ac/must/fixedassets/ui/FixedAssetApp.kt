package mw.ac.must.fixedassets.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mw.ac.must.fixedassets.AppViewModel
import mw.ac.must.fixedassets.Screen
import mw.ac.must.fixedassets.ui.screens.AssetFoundScreen
import mw.ac.must.fixedassets.ui.screens.AuditScanScreen
import mw.ac.must.fixedassets.ui.screens.HomeScreen
import mw.ac.must.fixedassets.ui.screens.ManageUsersScreen
import mw.ac.must.fixedassets.ui.screens.RegisterDetailsScreen
import mw.ac.must.fixedassets.ui.screens.RegisterScanScreen
import mw.ac.must.fixedassets.ui.screens.SignInScreen
import mw.ac.must.fixedassets.ui.screens.UserFormScreen
import mw.ac.must.fixedassets.ui.screens.WelcomeScreen

@Composable
fun FixedAssetApp(vm: AppViewModel) {
    val snackbarHostState = remember { SnackbarHostState() }
    val message = vm.message
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            vm.message = null
        }
    }

    // While saving, the back button waits so a save can't land on the wrong screen.
    BackHandler(enabled = vm.canGoBack) { if (!vm.busy) vm.back() }

    Box(Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = vm.currentScreen,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
            label = "screen",
        ) { screen ->
            when (screen) {
                Screen.Welcome -> WelcomeScreen(onGetStarted = { vm.navigate(Screen.SignIn) })

                Screen.SignIn -> SignInScreen(
                    error = vm.signInError,
                    busy = vm.busy,
                    onSignIn = { id, password -> vm.signIn(id, password) },
                    onEdit = { vm.clearSignInError() },
                )

                Screen.Home -> HomeScreen(
                    user = vm.user,
                    onAudit = { vm.navigate(Screen.AuditScan) },
                    onRegister = { vm.navigate(Screen.RegisterDetails) },
                    onSignOut = { vm.signOut() },
                    onManageUsers = { vm.openManageUsers() },
                )

                Screen.AuditScan -> AuditScanScreen(
                    lookUp = { vm.lookUp(it) },
                    onFound = { vm.showAsset(it) },
                    onBack = { vm.back() },
                )

                is Screen.AssetFound -> AssetFoundScreen(
                    asset = screen.asset,
                    onBack = { vm.back() },
                    onHome = { vm.resetTo(Screen.Home) },
                    onConfirmPresent = { vm.confirmPresent(screen.asset) },
                    saving = vm.busy,
                )

                Screen.RegisterDetails -> RegisterDetailsScreen(
                    draft = vm.draft,
                    lookups = vm.lookups,
                    onBack = { vm.back() },
                    onNext = { vm.navigate(Screen.RegisterScan) },
                )

                Screen.RegisterScan -> RegisterScanScreen(
                    draft = vm.draft,
                    lookUp = { vm.lookUp(it) },
                    saving = vm.busy,
                    onBack = { vm.back() },
                    onConfirm = { tag, onTagTaken -> vm.registerDraft(tag) { onTagTaken() } },
                )

                Screen.ManageUsers -> ManageUsersScreen(
                    accounts = vm.accounts,
                    currentStaffId = vm.user?.staffId,
                    loading = vm.accountsLoading,
                    error = vm.accountsError,
                    onRetry = { vm.refreshAccounts() },
                    onBack = { vm.back() },
                    onAdd = { vm.startNewUser() },
                    onOpen = { vm.startEditUser(it) },
                )

                Screen.UserForm -> UserFormScreen(
                    draft = vm.userDraft,
                    isEditingSelf = vm.isEditingSelf,
                    onBack = { vm.back() },
                    onSave = { vm.saveUser() },
                    saving = vm.busy,
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 56.dp, start = 8.dp, end = 8.dp),
        )
    }
}
