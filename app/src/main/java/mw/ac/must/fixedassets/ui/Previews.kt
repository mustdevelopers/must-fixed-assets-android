package mw.ac.must.fixedassets.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import mw.ac.must.fixedassets.AppViewModel
import mw.ac.must.fixedassets.data.Lookup
import mw.ac.must.fixedassets.data.RegisterDraft
import mw.ac.must.fixedassets.data.Role
import mw.ac.must.fixedassets.data.UserDraft
import mw.ac.must.fixedassets.data.SampleData
import mw.ac.must.fixedassets.data.StaffUser
import mw.ac.must.fixedassets.ui.components.CapturedSheet
import mw.ac.must.fixedassets.ui.components.CodeEntrySheet
import mw.ac.must.fixedassets.ui.components.DetailRow
import mw.ac.must.fixedassets.ui.components.FrameTone
import mw.ac.must.fixedassets.ui.components.ProblemSheet
import mw.ac.must.fixedassets.ui.components.ScannerLayout
import mw.ac.must.fixedassets.ui.components.SheetHost
import mw.ac.must.fixedassets.ui.components.codeMessage
import mw.ac.must.fixedassets.ui.screens.AssetFoundScreen
import mw.ac.must.fixedassets.ui.screens.AuditScanScreen
import mw.ac.must.fixedassets.ui.screens.HomeScreen
import mw.ac.must.fixedassets.ui.screens.ManageUsersScreen
import mw.ac.must.fixedassets.ui.screens.RegisterDetailsScreen
import mw.ac.must.fixedassets.ui.screens.RegisterScanScreen
import mw.ac.must.fixedassets.ui.screens.SignInScreen
import mw.ac.must.fixedassets.ui.screens.UserFormScreen
import mw.ac.must.fixedassets.ui.screens.WelcomeScreen
import mw.ac.must.fixedassets.ui.theme.FixedAssetTheme

/*
 * Every screen from the design, rendered in Android Studio without an emulator.
 * Open this file and choose Split or Design (top right of the editor).
 * The first preview is the whole app: switch it to Interactive Mode to click through it.
 */

private const val W = 390
private const val H = 844

private val sampleUser = StaffUser(staffId = "MUST001", name = "Tamani Chinyengo", role = Role.Admin)

private fun sampleDraft() = RegisterDraft().apply {
    selectCategory("ICT Equipment")
    subcategory = "Desktop"
    selectSite("Ndata Campus – Thyolo")
    building = "Administration Block"
}

@Preview(name = "0 · Whole app (use Interactive Mode)", widthDp = W, heightDp = H, showBackground = true)
@Composable
private fun WholeAppPreview() {
    FixedAssetTheme { FixedAssetApp(AppViewModel()) }
}

@Preview(name = "1 · Welcome", widthDp = W, heightDp = H, showBackground = true)
@Composable
private fun WelcomePreview() {
    FixedAssetTheme { WelcomeScreen(onGetStarted = {}) }
}

@Preview(name = "2 · Sign in", widthDp = W, heightDp = H, showBackground = true)
@Composable
private fun SignInPreview() {
    FixedAssetTheme { SignInScreen(error = null, busy = false, onSignIn = { _, _ -> }) }
}

@Preview(name = "3 · Home", widthDp = W, heightDp = H, showBackground = true)
@Composable
private fun HomePreview() {
    FixedAssetTheme {
        HomeScreen(user = sampleUser, onAudit = {}, onRegister = {}, onSignOut = {})
    }
}

@Preview(name = "4 · Audit asset (scanner)", widthDp = W, heightDp = H, showBackground = true)
@Composable
private fun AuditScanPreview() {
    FixedAssetTheme { AuditScanScreen(lookUp = { Lookup.NotFound(it) }, onFound = {}, onBack = {}) }
}

@Preview(name = "5 · Enter asset code", widthDp = W, heightDp = H, showBackground = true)
@Composable
private fun EnterAssetCodePreview() {
    FixedAssetTheme {
        ScannerSheetPreview(tone = FrameTone.Idle, title = "Audit asset") {
            CodeEntrySheet(title = "Enter asset code", placeholder = "FA-000231", confirmLabel = "Look up", onCancel = {}, onSubmit = {})
        }
    }
}

@Preview(name = "6 · Asset found", widthDp = W, heightDp = H, showBackground = true)
@Composable
private fun AssetFoundPreview() {
    FixedAssetTheme {
        AssetFoundScreen(asset = SampleData.assets.first(), onBack = {}, onHome = {}, onConfirmPresent = {})
    }
}

@Preview(name = "7 · Item not found", widthDp = W, heightDp = H, showBackground = true)
@Composable
private fun NotFoundPreview() {
    FixedAssetTheme {
        ScannerSheetPreview(tone = FrameTone.Error, title = "Audit asset") {
            ProblemSheet(
                title = "Item not found",
                message = codeMessage(
                    before = "No asset on the register matches ",
                    code = "000000",
                    after = ". Check the tag is clean and undamaged, or try entering the code.",
                ),
                primaryLabel = "Scan again",
                onPrimary = {},
                secondaryLabel = "Enter code manually",
                onSecondary = {},
            )
        }
    }
}

@Preview(name = "8 · Register asset (details)", widthDp = W, heightDp = H, showBackground = true)
@Composable
private fun RegisterDetailsPreview() {
    FixedAssetTheme { RegisterDetailsScreen(draft = RegisterDraft(), lookups = SampleData.lookups, onBack = {}, onNext = {}) }
}

@Preview(name = "9 · Scan asset tag", widthDp = W, heightDp = H, showBackground = true)
@Composable
private fun RegisterScanPreview() {
    FixedAssetTheme {
        RegisterScanScreen(draft = sampleDraft(), lookUp = { Lookup.NotFound(it) }, saving = false, onBack = {}, onConfirm = { _, _ -> })
    }
}

@Preview(name = "10 · Enter tag code", widthDp = W, heightDp = H, showBackground = true)
@Composable
private fun EnterTagCodePreview() {
    FixedAssetTheme {
        ScannerSheetPreview(tone = FrameTone.Idle, title = "Scan asset tag") {
            CodeEntrySheet(title = "Enter tag code", placeholder = "FA-000232", confirmLabel = "Use code", onCancel = {}, onSubmit = {})
        }
    }
}

@Preview(name = "11 · Barcode captured", widthDp = W, heightDp = H, showBackground = true)
@Composable
private fun CapturedPreview() {
    val draft = sampleDraft()
    FixedAssetTheme {
        ScannerSheetPreview(tone = FrameTone.Success, title = "Scan asset tag") {
            CapturedSheet(
                code = "FA-000232",
                rows = listOf(
                    DetailRow("Asset", draft.name),
                    DetailRow("Category", draft.categoryLine),
                    DetailRow("Location", draft.locationLine),
                ),
                onConfirm = {},
                onScanAgain = {},
            )
        }
    }
}

/** A scanner screen with a sheet already open, for the sheet previews. */
@Composable
private fun ScannerSheetPreview(tone: FrameTone, title: String, sheet: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        ScannerLayout(
            title = title,
            hint = "Point the camera at the asset tag",
            tone = tone,
            scanning = false,
            onBack = {},
            onManualEntry = {},
        ) {
            SheetHost(sheet = Unit, onDismiss = {}) { sheet() }
        }
    }
}

@Preview(name = "Admin · Manage users", widthDp = W, heightDp = H, showBackground = true)
@Composable
private fun ManageUsersPreview() {
    FixedAssetTheme {
        ManageUsersScreen(accounts = SampleData.staffAccounts, currentStaffId = "MUST001", loading = false, error = null, onRetry = {}, onBack = {}, onAdd = {}, onOpen = {})
    }
}

@Preview(name = "Admin · Add user", widthDp = W, heightDp = H, showBackground = true)
@Composable
private fun AddUserPreview() {
    FixedAssetTheme {
        UserFormScreen(draft = UserDraft().apply { startNew() }, isEditingSelf = false, onBack = {}, onSave = {})
    }
}

@Preview(name = "Admin · Edit user", widthDp = W, heightDp = H, showBackground = true)
@Composable
private fun EditUserPreview() {
    FixedAssetTheme {
        UserFormScreen(draft = UserDraft().apply { startEdit(SampleData.staffAccounts[1]) }, isEditingSelf = false, onBack = {}, onSave = {})
    }
}
