package com.reading.alertpdf.feature.highlight.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.highlight.domain.model.HighlightColor
import com.reading.alertpdf.ui.theme.Dimens
import kotlin.math.roundToInt

private val PresetColors: List<List<Color>> = listOf(
    listOf(
        Color(0xFF000000), Color(0xFF5CE600), Color(0xFFFFD600),
        Color(0xFFFF7A00), Color(0xFFE5251A), Color(0xFFAD207A)
    ),
    listOf(
        Color(0xFF2CE6FF), Color(0xFF0B8043), Color(0xFFFFF57A),
        Color(0xFFFFCCA6), Color(0xFFFF88A8), Color(0xFFFF80FF)
    ),
    listOf(
        Color(0xFFFFFFFF), Color(0xFFD2D2D2), Color(0xFFA8A8A8),
        Color(0xFF757575), Color(0xFF424242), Color(0xFF2B60FF)
    )
)

private val HueSpectrum = listOf(
    Color(0xFFFF0000),
    Color(0xFFFFFF00),
    Color(0xFF00FF00),
    Color(0xFF00FFFF),
    Color(0xFF0000FF),
    Color(0xFFFF00FF),
    Color(0xFFFF0000)
)

@Composable
internal fun HighlightColorDialog(
    onColorPicked: (HighlightColor) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onColorPickedWithReminder: ((HighlightColor) -> Unit)? = null
) {
    var selectedColor by remember { mutableStateOf(Color(0xFFFFD600)) }
    var hue by remember { mutableFloatStateOf(50f) }
    var opacity by remember { mutableFloatStateOf(0.30f) }

    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.reader_highlight_color_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)) {
                PresetColorGrid(
                    selectedColor = selectedColor,
                    onColorSelected = { selectedColor = it }
                )

                Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)) {
                    Text(
                        text = stringResource(R.string.reader_highlight_custom_color),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HueSliderBar(
                        hue = hue,
                        onHueChanged = { newHue ->
                            hue = newHue
                            selectedColor = Color.hsv(newHue, 0.85f, 1f)
                        }
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.reader_highlight_opacity),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(opacity * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OpacitySliderBar(
                        baseColor = selectedColor,
                        opacity = opacity,
                        onOpacityChanged = { opacity = it }
                    )
                }

                HighlightPreviewStrip(
                    color = selectedColor.blendWithWhite(opacity)
                )

                if (onColorPickedWithReminder != null) {
                    OutlinedButton(
                        onClick = {
                            val argb = selectedColor.blendWithWhite(opacity).toArgb()
                            onColorPickedWithReminder(HighlightColor(argb))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.reader_highlight_apply_remind))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val argb = selectedColor.blendWithWhite(opacity).toArgb()
                    onColorPicked(HighlightColor(argb))
                }
            ) {
                Text(stringResource(R.string.reader_highlight_apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.library_cancel))
            }
        }
    )
}

@Composable
private fun PresetColorGrid(
    selectedColor: Color,
    onColorSelected: (Color) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
    ) {
        PresetColors.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
            ) {
                row.forEach { color ->
                    val isSelected = color == selectedColor
                    val shape = RoundedCornerShape(8.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(shape)
                            .background(color)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                },
                                shape = shape
                            )
                            .clickable(role = Role.Button) { onColorSelected(color) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HueSliderBar(
    hue: Float,
    onHueChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    SliderBar(
        fraction = (hue / 360f).coerceIn(0f, 1f),
        onFractionChanged = { onHueChanged(it * 360f) },
        thumbColor = Color.hsv(hue, 0.85f, 1f),
        modifier = modifier
    ) { cornerRadius ->
        drawRoundRect(
            brush = Brush.horizontalGradient(HueSpectrum),
            cornerRadius = cornerRadius
        )
    }
}

@Composable
private fun OpacitySliderBar(
    baseColor: Color,
    opacity: Float,
    onOpacityChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val minAlpha = 0.10f
    val fraction = ((opacity - minAlpha) / (1f - minAlpha)).coerceIn(0f, 1f)
    SliderBar(
        fraction = fraction,
        onFractionChanged = { f -> onOpacityChanged(minAlpha + f * (1f - minAlpha)) },
        thumbColor = baseColor.copy(alpha = opacity),
        modifier = modifier
    ) { cornerRadius ->
        val cellSize = 6.dp.toPx()
        val cols = (size.width / cellSize).toInt() + 1
        val rows = (size.height / cellSize).toInt() + 1
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val light = (r + c) % 2 == 0
                drawRect(
                    color = if (light) Color(0xFFE0E0E0) else Color(0xFFB0B0B0),
                    topLeft = Offset(c * cellSize, r * cellSize),
                    size = Size(cellSize, cellSize)
                )
            }
        }
        drawRoundRect(
            brush = Brush.horizontalGradient(
                listOf(baseColor.copy(alpha = minAlpha), baseColor.copy(alpha = 1f))
            ),
            cornerRadius = cornerRadius
        )
    }
}

@Composable
private fun SliderBar(
    fraction: Float,
    onFractionChanged: (Float) -> Unit,
    thumbColor: Color,
    modifier: Modifier = Modifier,
    drawTrack: androidx.compose.ui.graphics.drawscope.DrawScope.(CornerRadius) -> Unit
) {
    val trackShape = RoundedCornerShape(Dimens.SpaceSm)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .clip(trackShape)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onFractionChanged((offset.x / size.width).coerceIn(0f, 1f))
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    onFractionChanged((change.position.x / size.width).coerceIn(0f, 1f))
                }
            }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
        ) {
            val corner = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            drawTrack(corner)
            val thumbRadius = 11.dp.toPx()
            val thumbX = (fraction * (size.width - thumbRadius * 2)) + thumbRadius
            val center = Offset(thumbX, size.height / 2f)
            drawCircle(color = Color.White, radius = thumbRadius, center = center)
            drawCircle(color = thumbColor, radius = thumbRadius - 2.dp.toPx(), center = center)
            drawCircle(
                color = Color.Black.copy(alpha = 0.25f),
                radius = thumbRadius,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        }
    }
}

@Composable
private fun HighlightPreviewStrip(
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            .padding(horizontal = Dimens.SpaceMd, vertical = Dimens.SpaceSm),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = stringResource(R.string.reader_highlight_preview_sample),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Black,
            modifier = Modifier
                .background(color, RoundedCornerShape(4.dp))
                .padding(horizontal = Dimens.SpaceXs, vertical = 2.dp)
        )
    }
}

private fun Color.blendWithWhite(opacity: Float): Color =
    lerp(Color.White, this, opacity.coerceIn(0f, 1f)).copy(alpha = 1f)

@Preview(showBackground = true)
@Composable
private fun HighlightColorDialogPreview() {
    AlertPDFTheme {
        HighlightColorDialog(
            onColorPicked = {},
            onDismiss = {}
        )
    }
}