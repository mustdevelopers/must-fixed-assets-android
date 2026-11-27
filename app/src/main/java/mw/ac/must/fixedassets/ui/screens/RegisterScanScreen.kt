package mw.ac.must.fixedassets.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import mw.ac.must.fixedassets.data.Lookup
import mw.ac.must.fixedassets.data.RegisterDraft
import mw.ac.must.fixedassets.ui.components.CapturedSheet
import mw.ac.must.fixedassets.ui.components.CodeEntrySheet
import mw.ac.must.fixedassets.ui.components.DetailRow
import mw.ac.must.fixedassets.ui.components.FrameTone
import mw.ac.must.fixedassets.ui.components.ProblemSheet
import mw.ac.must.fixedassets.ui.components.ScannerLayout
import mw.ac.must.fixedassets.ui.components.SheetHost
import mw.ac.must.fixedassets.ui.components.codeMessage
import mw.ac.must.fixedassets.ui.theme.AppColors

private sealed interface RegisterSheet {
    data object ManualEntry : RegisterSheet
    data class Captured(val code: String) : RegisterSheet
    data class AlreadyUsed(val code: String, val assetName: String?) : RegisterSheet
    data class Failed(val code: String, val message: String) : RegisterSheet
}

@Composable
fun RegisterScanScreen(
    draft: RegisterDraft,
    lookUp: suspend (String) -> Lookup,
    saving: Boolean,
    onBack: () -> Unit,
    /** Saves the asset; calls back if the server says the tag was taken in the meantime. */
    onConfirm: (tag: String, onTagTaken: () -> Unit) -> Unit,
) {
    var sheet by remember { mutableStateOf<RegisterSheet?>(null) }
    var looking by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val busy = looking || saving

    fun capture(code: String) {
        if (looking || code.isBlank()) return
        looking = true
        scope.launch {
            try {
                sheet = when (val result = lookUp(code)) {
                    is Lookup.Found -> RegisterSheet.AlreadyUsed(result.asset.tag, result.asset.name)
                    is Lookup.NotFound -> RegisterSheet.Captured(result.code)
                    is Lookup.Failed -> RegisterSheet.Failed(result.code, result.message)
                }
            } finally {
                looking = false
            }
        }
    }

    BackHandler(enabled = sheet != null && !saving) { sheet = null }

    ScannerLayout(
        title = "Scan asset tag",
        stepLabel = "Barcode",
        header = {
            Column {
                Text(
                    draft.name.ifBlank { "New asset" },
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    draft.summaryLine,
                    color = AppColors.ScannerMuted,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        hint = "Stick the tag on the asset, then hold it inside the frame",
        tone = when (sheet) {
            is RegisterSheet.Captured -> FrameTone.Success
            is RegisterSheet.AlreadyUsed, is RegisterSheet.Failed -> FrameTone.Error
            else -> FrameTone.Idle
        },
        scanning = looking,
        onBack = { if (!saving) onBack() },
        onBarcodeScanned = { code -> if (sheet == null) capture(code) },
        onManualEntry = { sheet = RegisterSheet.ManualEntry },
    ) {
        SheetHost(sheet = sheet, onDismiss = { if (!busy) sheet = null }) { current ->
            when (current) {
                RegisterSheet.ManualEntry -> CodeEntrySheet(
                    title = "Enter tag code",
                    placeholder = "FA-000232",
                    confirmLabel = "Use code",
                    onCancel = { sheet = null },
                    onSubmit = { capture(it) },
                    busy = looking,
                )

                is RegisterSheet.Captured -> CapturedSheet(
                    code = current.code,
                    rows = listOf(
                        DetailRow("Asset", draft.name),
                        DetailRow("Category", draft.categoryLine),
                        DetailRow("Location", draft.locationLine),
                    ),
                    onConfirm = {
                        onConfirm(current.code) { sheet = RegisterSheet.AlreadyUsed(current.code, null) }
                    },
                    onScanAgain = { if (!saving) sheet = null },
                    busy = saving,
                )

                is RegisterSheet.AlreadyUsed -> ProblemSheet(
                    title = "Tag already in use",
                    message = codeMessage(
                        before = "",
                        code = current.code,
                        after = " is already linked to ${current.assetName ?: "another asset"}. Stick a new, unused tag on this asset and scan that instead.",
                    ),
                    primaryLabel = "Scan again",
                    onPrimary = { sheet = null },
                    secondaryLabel = "Enter code manually",
                    onSecondary = { sheet = RegisterSheet.ManualEntry },
                )

                is RegisterSheet.Failed -> ProblemSheet(
                    title = "Couldn’t check this tag",
                    message = codeMessage(before = "", code = current.code, after = ": ${current.message}"),
                    primaryLabel = "Try again",
                    onPrimary = { capture(current.code) },
                    secondaryLabel = "Scan again",
                    onSecondary = { sheet = null },
                    busy = looking,
                )
            }
        }
    }
}
