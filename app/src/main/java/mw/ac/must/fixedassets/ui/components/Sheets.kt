package mw.ac.must.fixedassets.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mw.ac.must.fixedassets.ui.icons.AppIcons
import mw.ac.must.fixedassets.ui.theme.AppColors
import mw.ac.must.fixedassets.ui.theme.MonoFamily

/** "Enter asset code" / "Enter tag code". */
@Composable
fun CodeEntrySheet(
    title: String,
    placeholder: String,
    confirmLabel: String,
    onCancel: () -> Unit,
    onSubmit: (String) -> Unit,
    busy: Boolean = false,
) {
    var code by rememberSaveable { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }

    Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
    Spacer(Modifier.height(6.dp))
    Text("Type the code printed under the barcode.", fontSize = 16.sp, color = AppColors.InkSecondary)
    Spacer(Modifier.height(20.dp))
    AppTextField(
        value = code,
        // Don't change the case while typing (some keyboards then drop letters); lookups upper-case it.
        onValueChange = { code = it.take(64) },
        modifier = Modifier.focusRequester(focusRequester),
        placeholder = placeholder,
        mono = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { if (code.isNotBlank() && !busy) onSubmit(code) }),
    )
    Spacer(Modifier.height(20.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlineActionButton(text = "Cancel", onClick = onCancel, modifier = Modifier.weight(1f))
        PrimaryButton(
            text = confirmLabel,
            onClick = { onSubmit(code) },
            modifier = Modifier.weight(1f),
            enabled = code.isNotBlank(),
            loading = busy,
        )
    }
}

/** "Item not found" / "Tag already in use". */
@Composable
fun ProblemSheet(
    title: String,
    message: AnnotatedString,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String,
    onSecondary: () -> Unit,
    busy: Boolean = false,
) {
    IconBadge(icon = AppIcons.SearchX, background = AppColors.DangerSoft, tint = AppColors.Danger)
    Spacer(Modifier.height(16.dp))
    Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
    Spacer(Modifier.height(8.dp))
    Text(message, fontSize = 16.sp, lineHeight = 23.sp, color = AppColors.InkSecondary)
    Spacer(Modifier.height(24.dp))
    PrimaryButton(text = primaryLabel, onClick = onPrimary, loading = busy)
    Spacer(Modifier.height(12.dp))
    OutlineActionButton(text = secondaryLabel, onClick = onSecondary)
}

/** "Barcode captured · Register this asset?" */
@Composable
fun CapturedSheet(
    code: String,
    rows: List<DetailRow>,
    onConfirm: () -> Unit,
    onScanAgain: () -> Unit,
    busy: Boolean = false,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon = AppIcons.Barcode, background = AppColors.PrimarySoft, tint = AppColors.PrimaryText)
        Spacer(Modifier.width(14.dp))
        Column {
            Text("Barcode captured", fontSize = 14.sp, color = AppColors.InkSecondary)
            Text(code, fontSize = 20.sp, fontFamily = MonoFamily, fontWeight = FontWeight.SemiBold, color = AppColors.Ink)
        }
    }
    Spacer(Modifier.height(20.dp))
    Text("Register this asset?", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
    Spacer(Modifier.height(14.dp))
    DetailCard(rows = rows, bordered = true)
    Spacer(Modifier.height(24.dp))
    PrimaryButton(text = "Confirm & register", onClick = onConfirm, loading = busy)
    Spacer(Modifier.height(12.dp))
    OutlineActionButton(text = "Scan again", onClick = onScanAgain)
}

/** Message text with the code set in bold monospace, as in the design. */
fun codeMessage(before: String, code: String, after: String): AnnotatedString = buildAnnotatedString {
    append(before)
    withStyle(SpanStyle(fontFamily = MonoFamily, fontWeight = FontWeight.SemiBold, color = AppColors.Ink)) {
        append(code)
    }
    append(after)
}
