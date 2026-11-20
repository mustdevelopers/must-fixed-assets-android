package mw.ac.must.fixedassets.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import mw.ac.must.fixedassets.data.Asset
import mw.ac.must.fixedassets.data.SampleData
import mw.ac.must.fixedassets.ui.components.CodeEntrySheet
import mw.ac.must.fixedassets.ui.components.FrameTone
import mw.ac.must.fixedassets.ui.components.ProblemSheet
import mw.ac.must.fixedassets.ui.components.ScannerLayout
import mw.ac.must.fixedassets.ui.components.SheetHost
import mw.ac.must.fixedassets.ui.components.codeMessage

private sealed interface AuditSheet {
    data object ManualEntry : AuditSheet
    data class NotFound(val code: String) : AuditSheet
}

@Composable
fun AuditScanScreen(
    findAsset: (String) -> Asset?,
    onFound: (Asset) -> Unit,
    onBack: () -> Unit,
) {
    val tags = SampleData.auditPrototypeTags
    var selectedTag by remember { mutableIntStateOf(0) }
    var sheet by remember { mutableStateOf<AuditSheet?>(null) }
    var scanning by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun lookUp(code: String) {
        val clean = code.trim().uppercase()
        if (clean.isEmpty()) return
        val asset = findAsset(clean)
        if (asset != null) {
            sheet = null
            onFound(asset)
        } else {
            sheet = AuditSheet.NotFound(clean)
        }
    }

    BackHandler(enabled = sheet != null) { sheet = null }

    ScannerLayout(
        title = "Audit asset",
        hint = "Point the camera at the asset tag, then tap to scan",
        tags = tags,
        selectedTag = selectedTag,
        onSelectTag = { selectedTag = it },
        tone = if (sheet is AuditSheet.NotFound) FrameTone.Error else FrameTone.Idle,
        scanning = scanning,
        onBack = onBack,
        onScan = {
            if (!scanning && sheet == null) {
                scope.launch {
                    scanning = true
                    delay(600)
                    scanning = false
                    lookUp(tags[selectedTag].code)
                }
            }
        },
        onManualEntry = { sheet = AuditSheet.ManualEntry },
    ) {
        SheetHost(sheet = sheet, onDismiss = { sheet = null }) { current ->
            when (current) {
                AuditSheet.ManualEntry -> CodeEntrySheet(
                    title = "Enter asset code",
                    placeholder = "FA-000231",
                    confirmLabel = "Look up",
                    onCancel = { sheet = null },
                    onSubmit = { lookUp(it) },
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
            }
        }
    }
}
