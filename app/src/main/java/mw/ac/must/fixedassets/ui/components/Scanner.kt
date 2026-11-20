package mw.ac.must.fixedassets.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mw.ac.must.fixedassets.data.PrototypeTag
import mw.ac.must.fixedassets.ui.icons.AppIcons
import mw.ac.must.fixedassets.ui.theme.AppColors
import mw.ac.must.fixedassets.ui.theme.MonoFamily

enum class FrameTone { Idle, Error, Success }

/**
 * The dark scanner screen shared by Audit and Register.
 * Until the camera is wired up, the chips choose which tag is "in front of the camera"
 * and tapping the viewfinder scans it, exactly as in the prototype.
 */
@Composable
fun ScannerLayout(
    title: String,
    hint: String,
    tone: FrameTone,
    scanning: Boolean,
    onBack: () -> Unit,
    onScan: () -> Unit,
    onManualEntry: () -> Unit,
    tags: List<PrototypeTag> = emptyList(),
    selectedTag: Int = 0,
    onSelectTag: (Int) -> Unit = {},
    onBarcodeScanned: ((String) -> Unit)? = null,
    stepLabel: String? = null,
    header: (@Composable () -> Unit)? = null,
    overlay: @Composable BoxScope.() -> Unit = {},
) {
    var torchOn by remember { mutableStateOf(false) }
    SystemBarIcons(darkIcons = false)

    Box(
        Modifier
            .fillMaxSize()
            .background(AppColors.ScannerBg),
    ) {
        CameraBarcodeScanner(
            onCodeScanned = { code ->
                if (!scanning && onBarcodeScanned != null) {
                    onBarcodeScanned(code)
                }
            },
            torchOn = torchOn,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            AppTopBar(title = title, onBack = onBack, dark = true) {
                if (stepLabel != null) {
                    Text(
                        stepLabel,
                        color = AppColors.ScannerMuted,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(end = 16.dp),
                    )
                } else {
                    IconButton(onClick = { torchOn = !torchOn }) {
                        Icon(
                            AppIcons.Zap,
                            contentDescription = if (torchOn) "Turn torch off" else "Turn torch on",
                            tint = if (torchOn) AppColors.TorchOn else Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            if (header != null) {
                Box(Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) { header() }
                HorizontalDivider(thickness = 1.dp, color = AppColors.ScannerDivider)
            }

            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClickLabel = "Scan tag",
                        onClick = onScan,
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                ScannerViewfinder(tone = tone, tagCode = tags.getOrNull(selectedTag)?.code.orEmpty())
                Spacer(Modifier.height(36.dp))
                Text(
                    if (scanning) "Scanning…" else hint,
                    color = AppColors.ScannerText,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 40.dp),
                )
            }

            Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                if (tags.isNotEmpty()) {
                    Text(
                        "Prototype: choose which tag is in front of the camera",
                        color = AppColors.ScannerMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        tags.forEachIndexed { index, tag ->
                            PrototypeTagChip(tag = tag, selected = index == selectedTag, onClick = { onSelectTag(index) })
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
                OutlineActionButton(
                    text = "Enter code manually",
                    onClick = onManualEntry,
                    leadingIcon = AppIcons.Keyboard,
                    dark = true,
                )
            }
        }
        overlay()
    }
}

@Composable
private fun PrototypeTagChip(tag: PrototypeTag, selected: Boolean, onClick: () -> Unit) {
    val fg = if (selected) AppColors.Ink else AppColors.ScannerText
    Box(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) Color.White else AppColors.ScannerChip)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontFamily = MonoFamily, fontWeight = FontWeight.Medium)) { append(tag.code) }
                if (tag.note != null) append(" · ${tag.note}")
            },
            color = fg,
            fontSize = 14.sp,
            maxLines = 1,
        )
    }
}

@Composable
fun ScannerViewfinder(tone: FrameTone, tagCode: String, modifier: Modifier = Modifier) {
    val frameColor = when (tone) {
        FrameTone.Idle -> Color.White
        FrameTone.Error -> AppColors.ErrorFrame
        FrameTone.Success -> AppColors.SuccessFrame
    }
    val transition = rememberInfiniteTransition(label = "scan-line")
    val progress by transition.animateFloat(
        initialValue = 0.12f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scan-line-progress",
    )
    val isEditMode = LocalInspectionMode.current
    Box(modifier.size(width = 290.dp, height = 156.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(width = 290.dp, height = 156.dp)) { drawFrameCorners(frameColor) }
        if (isEditMode && tagCode.isNotEmpty()) {
            BarcodeTag(code = tagCode, modifier = Modifier.size(width = 228.dp, height = 62.dp))
        }
        if (tone == FrameTone.Idle) {
            Canvas(Modifier.size(width = 290.dp, height = 156.dp)) {
                val y = size.height * progress
                val inset = 6.dp.toPx()
                drawLine(
                    color = AppColors.ScanLine,
                    start = Offset(inset, y),
                    end = Offset(size.width - inset, y),
                    strokeWidth = 2.dp.toPx(),
                )
            }
        }
    }
}

private fun DrawScope.drawFrameCorners(color: Color) {
    val stroke = 4.dp.toPx()
    val arm = 26.dp.toPx()
    val radius = 6.dp.toPx()
    val half = stroke / 2f
    val corner = Path().apply {
        moveTo(half, arm)
        lineTo(half, half + radius)
        quadraticTo(half, half, half + radius, half)
        lineTo(arm, half)
    }
    val style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val pivot = Offset(size.width / 2f, size.height / 2f)
    drawPath(corner, color, style = style)
    withTransform({ scale(scaleX = -1f, scaleY = 1f, pivot = pivot) }) { drawPath(corner, color, style = style) }
    withTransform({ scale(scaleX = 1f, scaleY = -1f, pivot = pivot) }) { drawPath(corner, color, style = style) }
    withTransform({ scale(scaleX = -1f, scaleY = -1f, pivot = pivot) }) { drawPath(corner, color, style = style) }
}

/** A printed asset tag with a barcode drawn from its code (same code, same bars). */
@Composable
fun BarcodeTag(code: String, modifier: Modifier = Modifier) {
    val bars = remember(code) {
        val random = java.util.Random(code.hashCode().toLong())
        List(30) { (1 + random.nextInt(3)) to (1 + random.nextInt(2)) }
    }
    Canvas(
        modifier
            .clip(RoundedCornerShape(6.dp))
            .background(AppColors.TagLight),
    ) {
        val left = 10.dp.toPx()
        val right = size.width * 0.66f
        val top = 8.dp.toPx()
        val bottom = size.height - 8.dp.toPx()
        val units = bars.sumOf { it.first + it.second }.toFloat()
        val unit = (right - left) / units
        var x = left
        bars.forEach { (bar, gap) ->
            drawRect(
                color = AppColors.ScannerBg,
                topLeft = Offset(x, top),
                size = Size(bar * unit, bottom - top),
            )
            x += (bar + gap) * unit
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Bottom sheets over the scanner
// ---------------------------------------------------------------------------------------------

/** Slides a white sheet up over a dimmed scanner. [sheet] = null hides it. */
@Composable
fun <T : Any> BoxScope.SheetHost(
    sheet: T?,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.(T) -> Unit,
) {
    var retained by remember { mutableStateOf(sheet) }
    LaunchedEffect(sheet) { if (sheet != null) retained = sheet }

    AnimatedVisibility(visible = sheet != null, enter = fadeIn(), exit = fadeOut()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
        )
    }
    AnimatedVisibility(
        visible = sheet != null,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
    ) {
        val shown = sheet ?: retained
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color.White)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .navigationBarsPadding()
                .imePadding()
                .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 24.dp),
        ) {
            if (shown != null) content(shown)
        }
    }
}
