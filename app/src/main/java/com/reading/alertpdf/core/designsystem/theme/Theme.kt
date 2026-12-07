package com.reading.alertpdf.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.reading.alertpdf.ui.theme.Background
import com.reading.alertpdf.ui.theme.Brown
import com.reading.alertpdf.ui.theme.BrownContainer
import com.reading.alertpdf.ui.theme.ErrorRed
import com.reading.alertpdf.ui.theme.Indigo
import com.reading.alertpdf.ui.theme.IndigoContainer
import com.reading.alertpdf.ui.theme.OnSurface
import com.reading.alertpdf.ui.theme.Outline
import com.reading.alertpdf.ui.theme.Shapes
import com.reading.alertpdf.ui.theme.Surface

private val LightColors = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = Indigo,
    secondary = Brown,
    onSecondary = Color.White,
    secondaryContainer = BrownContainer,
    onSecondaryContainer = Brown,
    error = ErrorRed,
    background = Background,
    onBackground = OnSurface,
    surface = Surface,
    onSurface = OnSurface,
    outline = Outline
)

@Composable
fun AlertPDFTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
