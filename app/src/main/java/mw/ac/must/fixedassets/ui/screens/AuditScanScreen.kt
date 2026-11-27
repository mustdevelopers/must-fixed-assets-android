package mw.ac.must.fixedassets.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import mw.ac.must.fixedassets.data.Asset
import mw.ac.must.fixedassets.data.Lookup
import mw.ac.must.fixedassets.ui.components.CodeEntrySheet
import mw.ac.must.fixedassets.ui.components.FrameTone
import mw.ac.must.fixedassets.ui.components.ProblemSheet
import mw.ac.must.fixedassets.ui.components.ScannerLayout
import mw.ac.must.fixedassets.ui.components.SheetHost
import mw.ac.must.fixedassets.ui.components.codeMessage

private sealed interface AuditSheet {
    data object ManualEntry : AuditSheet
    data class NotFound(val code: String) : AuditSheet
    data class Failed(val code: String, val message: String) : AuditSheet
}

@Composable
fun AuditScanScreen(
    lookUp: suspend (String) -> Lookup,
    onFound: (Asset) -> Unit,
    onBack: () -> Unit,
) {
    var sheet by remember { mutableStateOf<AuditSheet?>(null) }
    var looking by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun check(code: String) {
        if (looking || code.isBlank()) return
        looking = true
        scope.launch {
            try {
                when (val result = lookUp(code)) {
                    is Lookup.Found -> {
                        sheet = null
                        onFound(result.asset)
                    }
                    is Lookup.NotFound -> sheet = AuditSheet.NotFound(result.code)
                    is Lookup.Failed -> sheet = AuditSheet.Failed(result.code, result.message)
                }
            } finally {
                looking = false
            }
        }
    }

    BackHandler(enabled = sheet != null) { sheet = null }

    ScannerLayout(
        title = "Audit asset",
        hint = "Point the camera at the asset tag",
        tone = if (sheet is AuditSheet.NotFound || sheet is AuditSheet.Failed) FrameTone.Error else FrameTone.Idle,
        scanning = looking,
        onBack = onBack,
        // Ignore the camera while a sheet is open or a lookup is running.
        onBarcodeScanned = { code -> if (sheet == null) check(code) },
        onManualEntry = { sheet = AuditSheet.ManualEntry },
    ) {
        SheetHost(sheet = sheet, onDismiss = { if (!looking) sheet = null }) { current ->
            when (current) {
                AuditSheet.ManualEntry -> CodeEntrySheet(
                    title = "Enter asset code",
                    placeholder = "FA-000231",
                    confirmLabel = "Look up",
                    onCancel = { sheet = null },
                    onSubmit = { check(it) },
                    busy = looking,
                )

                is AuditSheet.NotFound -> ProblemSheet(
                    title = "Item not found",
                    message = codeMessage(
                        before = "No asset on the register matches ",
                        code = current.code,
                        after = ". Check the tag is clean and undamaged, or try entering the code.",
                    ),
                    primaryLabel = "Scan again",
                    onPrimary = { sheet = null },
                    secondaryLabel = "Enter code manually",
                    onSecondary = { sheet = AuditSheet.ManualEntry },
                )

                is AuditSheet.Failed -> ProblemSheet(
                    title = "Couldn’t check this tag",
                    message = codeMessage(before = "", code = current.code, after = ": ${current.message}"),
                    primaryLabel = "Try again",
                    onPrimary = { check(current.code) },
                    secondaryLabel = "Scan again",
                    onSecondary = { sheet = null },
                    busy = looking,
                )
            }
        }
    }
}
