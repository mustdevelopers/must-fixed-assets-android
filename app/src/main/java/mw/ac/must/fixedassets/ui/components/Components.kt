package mw.ac.must.fixedassets.ui.components

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import mw.ac.must.fixedassets.ui.Formats
import mw.ac.must.fixedassets.ui.icons.AppIcons
import mw.ac.must.fixedassets.ui.theme.AppColors
import mw.ac.must.fixedassets.ui.theme.MonoFamily
import java.time.LocalDate
import java.time.ZoneId

val FieldShape = RoundedCornerShape(12.dp)
private val ButtonShape = RoundedCornerShape(12.dp)

// ---------------------------------------------------------------------------------------------
// System bars
// ---------------------------------------------------------------------------------------------

/** Dark status/nav bar icons on light screens, light icons on the dark scanner screens. */
@Composable
fun SystemBarIcons(darkIcons: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val activity = view.context.findActivity() ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(activity.window, view)
        controller.isAppearanceLightStatusBars = darkIcons
        controller.isAppearanceLightNavigationBars = darkIcons
    }
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

// ---------------------------------------------------------------------------------------------
// Brand
// ---------------------------------------------------------------------------------------------

@Composable
fun LogoTile(size: Dp, iconSize: Dp, corner: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(AppColors.Primary),
        contentAlignment = Alignment.Center,
    ) {
        Icon(AppIcons.Boxes, contentDescription = null, tint = AppColors.OnPrimary, modifier = Modifier.size(iconSize))
    }
}

// ---------------------------------------------------------------------------------------------
// Buttons
// ---------------------------------------------------------------------------------------------

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    /** Shows a spinner and ignores taps, e.g. while saving to the server. */
    loading: Boolean = false,
) {
    Button(
        onClick = { if (!loading) onClick() },
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = ButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = AppColors.Primary,
            contentColor = AppColors.OnPrimary,
            disabledContainerColor = AppColors.PrimaryDisabled,
            disabledContentColor = AppColors.OnPrimary.copy(alpha = 0.5f),
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(
                color = AppColors.OnPrimary,
                strokeWidth = 2.5.dp,
                modifier = Modifier
                    .size(22.dp)
                    .semantics { contentDescription = "$text, in progress" },
            )
        } else {
            ButtonContent(text, leadingIcon, trailingIcon)
        }
    }
}

@Composable
fun OutlineActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    dark: Boolean = false,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = ButtonShape,
        border = BorderStroke(1.dp, if (dark) AppColors.ScannerBorder else AppColors.Border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (dark) Color.Transparent else Color.White,
            contentColor = if (dark) Color.White else AppColors.Ink,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        ButtonContent(text, leadingIcon, null)
    }
}

@Composable
private fun RowScope.ButtonContent(text: String, leadingIcon: ImageVector?, trailingIcon: ImageVector?) {
    if (leadingIcon != null) {
        Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
    }
    Text(text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    if (trailingIcon != null) {
        Spacer(Modifier.width(10.dp))
        Icon(trailingIcon, contentDescription = null, modifier = Modifier.size(20.dp))
    }
}

// ---------------------------------------------------------------------------------------------
// Top bar
// ---------------------------------------------------------------------------------------------

@Composable
fun AppTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    dark: Boolean = false,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val fg = if (dark) Color.White else AppColors.Ink
    Row(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(AppIcons.ChevronLeft, contentDescription = "Back", tint = fg, modifier = Modifier.size(24.dp))
        }
        Text(
            title,
            color = fg,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp),
        )
        trailing()
    }
}

// ---------------------------------------------------------------------------------------------
// Form fields
// ---------------------------------------------------------------------------------------------

@Composable
fun LabeledField(
    label: String,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    error: String? = null,
    content: @Composable () -> Unit,
) {
    Column(modifier.fillMaxWidth()) {
        Text(
            if (required) "$label *" else label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = AppColors.Ink,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        content()
        FieldError(error)
    }
}

@Composable
fun FieldError(text: String?) {
    if (text != null) {
        Text(
            text,
            color = AppColors.Danger,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
    }
}

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    mono: Boolean = false,
    isError: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: (@Composable () -> Unit)? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor = when {
        isError -> AppColors.Danger
        focused -> AppColors.PrimaryText
        else -> AppColors.Border
    }
    val style = TextStyle(
        fontSize = 16.sp,
        color = AppColors.Ink,
        fontFamily = if (mono) MonoFamily else null,
    )
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = style,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        interactionSource = interaction,
        cursorBrush = SolidColor(AppColors.PrimaryText),
        decorationBox = { innerTextField ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .background(Color.White, FieldShape)
                    .border(if (focused || isError) 1.5.dp else 1.dp, borderColor, FieldShape)
                    .padding(start = 16.dp, end = if (trailing != null) 4.dp else 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(placeholder, style = style.copy(color = AppColors.Placeholder), maxLines = 1)
                    }
                    innerTextField()
                }
                if (trailing != null) trailing()
            }
        },
    )
}

/** Tappable field shell used by dropdowns and the date field. */
@Composable
private fun FieldBox(
    text: String,
    isPlaceholder: Boolean,
    trailingIcon: ImageVector,
    enabled: Boolean,
    highlighted: Boolean,
    isError: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = when {
        isError -> AppColors.Danger
        highlighted -> AppColors.PrimaryText
        else -> AppColors.Border
    }
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(FieldShape)
            .background(if (enabled) Color.White else AppColors.Canvas)
            .border(if (isError || highlighted) 1.5.dp else 1.dp, borderColor, FieldShape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(start = 16.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text,
            color = if (isPlaceholder) AppColors.Placeholder else AppColors.Ink,
            fontSize = 16.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Icon(
            trailingIcon,
            contentDescription = null,
            tint = if (enabled) AppColors.InkSecondary else AppColors.Placeholder,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
fun SelectField(
    value: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    isError: Boolean = false,
) {
    var expanded by remember { mutableStateOf(false) }
    var widthPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    Box(
        modifier
            .fillMaxWidth()
            .onGloballyPositioned { widthPx = it.size.width },
    ) {
        FieldBox(
            text = value.ifEmpty { placeholder },
            isPlaceholder = value.isEmpty(),
            trailingIcon = AppIcons.ChevronDown,
            enabled = enabled,
            highlighted = expanded,
            isError = isError,
            onClick = { expanded = true },
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .width(with(density) { widthPx.toDp() })
                .background(Color.White),
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            option,
                            fontSize = 16.sp,
                            color = AppColors.Ink,
                            fontWeight = if (option == value) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
fun DateField(
    value: LocalDate?,
    onChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
) {
    val context = LocalContext.current
    FieldBox(
        text = value?.let { Formats.date(it) } ?: "Pick a date",
        isPlaceholder = value == null,
        trailingIcon = AppIcons.Calendar,
        enabled = true,
        highlighted = false,
        isError = isError,
        onClick = {
            val initial = value ?: LocalDate.now()
            val dialog = DatePickerDialog(
                context,
                { _, year, month, day -> onChange(LocalDate.of(year, month + 1, day)) },
                initial.year,
                initial.monthValue - 1,
                initial.dayOfMonth,
            )
            dialog.datePicker.maxDate = LocalDate.now()
                .plusDays(1)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli() - 1
            dialog.show()
        },
        modifier = modifier,
    )
}

// ---------------------------------------------------------------------------------------------
// Detail cards & chips
// ---------------------------------------------------------------------------------------------

data class DetailRow(val label: String, val value: String, val mono: Boolean = false)

@Composable
fun DetailCard(rows: List<DetailRow>, modifier: Modifier = Modifier, bordered: Boolean = false) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White)
            .then(if (bordered) Modifier.border(1.dp, AppColors.Border, shape) else Modifier)
            .padding(horizontal = 16.dp),
    ) {
        rows.forEachIndexed { index, row ->
            if (index > 0) HorizontalDivider(thickness = 1.dp, color = AppColors.Border)
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 46.dp)
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(row.label, color = AppColors.InkSecondary, fontSize = 16.sp)
                Spacer(Modifier.width(16.dp))
                Text(
                    row.value,
                    color = AppColors.Ink,
                    fontSize = 16.sp,
                    fontFamily = if (row.mono) MonoFamily else null,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
fun DetailSection(title: String, rows: List<DetailRow>, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Text(
            title,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.InkSecondary,
            modifier = Modifier.padding(start = 4.dp, bottom = 10.dp),
        )
        DetailCard(rows)
    }
}

@Composable
fun StatusChip(text: String, background: Color, content: Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .widthIn(min = 120.dp)
            .clip(RoundedCornerShape(50))
            .background(background)
            .padding(horizontal = 12.dp, vertical = 5.dp),
    ) {
        Text(text, color = content, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
fun IconBadge(icon: ImageVector, background: Color, tint: Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = AppColors.InkMuted, fontSize = 16.sp)
        Spacer(Modifier.width(16.dp))
        Text(
            value,
            color = AppColors.Ink,
            fontSize = 16.sp,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
