package com.reading.alertpdf.core.designsystem.component

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.reading.alertpdf.feature.settings.domain.model.AppBackground
import com.reading.alertpdf.feature.settings.domain.model.BackgroundPreset
import com.reading.alertpdf.ui.theme.Background
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun AppBackgroundContainer(
    background: AppBackground,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    when (background) {
        is AppBackground.PresetColor -> {
            val bgColor = background.preset.toContainerColor()
            MaterialTheme(
                colorScheme = MaterialTheme.colorScheme.copy(background = bgColor)
            ) {
                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .background(bgColor)
                ) {
                    content()
                }
            }
        }
        is AppBackground.CustomImage -> {
            val imageBitmap by produceState<ImageBitmap?>(
                initialValue = null,
                key1 = background.imagePath
            ) {
                value = withContext(Dispatchers.IO) {
                    decodeSampledBitmap(background.imagePath)
                }
            }

            MaterialTheme(
                colorScheme = MaterialTheme.colorScheme.copy(
                    background = if (imageBitmap != null) Color.Transparent else Background
                )
            ) {
                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .background(Background)
                ) {
                    imageBitmap?.let { bitmap ->
                        Image(
                            bitmap = bitmap,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Subtle scrim so text and cards stay readable over any photo
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White.copy(alpha = 0.65f))
                        )
                    }
                    content()
                }
            }
        }
    }
}

private fun BackgroundPreset.toContainerColor(): Color = when (this) {
    BackgroundPreset.WHITE -> Background
    BackgroundPreset.LAVENDER -> Color(0xFFF3F0FA)
    BackgroundPreset.WARM -> Color(0xFFFFF8E6)
    BackgroundPreset.INDIGO -> Color(0xFFECEBFF)
}

private fun decodeSampledBitmap(path: String, maxDimension: Int = 1440): ImageBitmap? =
    try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        var sampleSize = 1
        while (bounds.outWidth / sampleSize > maxDimension || bounds.outHeight / sampleSize > maxDimension) {
            sampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        BitmapFactory.decodeFile(path, opts)?.asImageBitmap()
    } catch (_: Exception) {
        null
    }
