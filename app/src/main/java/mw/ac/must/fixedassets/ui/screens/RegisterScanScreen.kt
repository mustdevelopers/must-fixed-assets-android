package mw.ac.must.fixedassets.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import mw.ac.must.fixedassets.data.Asset
import mw.ac.must.fixedassets.data.RegisterDraft
import mw.ac.must.fixedassets.data.SampleData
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
    data class AlreadyUsed(val code: String, val assetName: String) : RegisterSheet
}

@Composable
fun RegisterScanScreen(
    draft: RegisterDraft,
    findAsset: (String) -> Asset?,
    onBack: () -> Unit,
    onConfirm: (tag: String) -> Unit,
) {
    val tags = SampleData.registerPrototypeTags
    var selectedTag by remember { mutableIntStateOf(0) }
    var sheet by remember { mutableStateOf<RegisterSheet?>(null) }
    var scanning by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun capture(code: String) {
        val clean = code.trim().uppercase()
        if (clean.isEmpty()) return
        val existing = findAsset(clean)
        sheet = if (existing != null) {
            RegisterSheet.AlreadyUsed(clean, existing.name)
        } else {
            RegisterSheet.Captured(clean)
        }
    }

    BackHandler(enabled = sheet != null) { sheet = null }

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
        hint = "Stick the tag on the asset, frame it, then tap to scan",
        tags = tags,
        selectedTag = selectedTag,
        onSelectTag = { selectedTag = it },
        tone = when (sheet) {
            is RegisterSheet.Captured -> FrameTone.Success
            is RegisterSheet.AlreadyUsed -> FrameTone.Error
            else -> FrameTone.Idle
        },
        scanning = scanning,
        onBack = onBack,
        onScan = {
            if (!scanning && sheet == null) {
                scope.launch {
                    scanning = true
                    delay(600)
                    scanning = false
                    capture(tags[selectedTag].code)
                }
            }
        },
        onManualEntry = { sheet = RegisterSheet.ManualEntry },
    ) {
        SheetHost(sheet = sheet, onDismiss = { sheet = null }) { current ->
            when (current) {
                RegisterSheet.ManualEntry -> CodeEntrySheet(
                    title = "Enter tag code",
                    placeholder = "FA-000232",
                    confirmLabel = "Use code",
                    onCancel = { sheet = null },
                    onSubmit = { capture(it) },
                )

                is RegisterSheet.Captured -> CapturedSheet(
                    code = current.code,
                    rows = listOf(
                        DetailRow("Asset", draft.name),
                        DetailRow("Category", draft.categoryLine),
                        DetailRow("Location", draft.locationLine),
                    ),
                    onConfirm = { onConfirm(current.code) },
                    onScanAgain = { sheet = null },
                )

                is RegisterSheet.AlreadyUsed -> ProblemSheet(
                    title = "Tag already in use",
                    message = codeMessage(
                        before = "",
                        code = current.code,
                        after = " is already linked to ${current.assetName}. Stick a new, unused tag on this asset and scan that instead.",
                    ),
                    primaryLabel = "Scan again",
                    onPrimary = { sheet = null },
                    secondaryLabel = "Enter code manually",
                    onSecondary = { sheet = RegisterSheet.ManualEntry },
                )
            }
        }
    }
}
