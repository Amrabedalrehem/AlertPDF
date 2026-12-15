package com.reading.alertpdf.feature.settings.presentation.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.component.AppScreenHeader
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.settings.domain.model.AppBackground
import com.reading.alertpdf.feature.settings.domain.model.AppLanguage
import com.reading.alertpdf.feature.settings.domain.model.BackgroundPreset
import com.reading.alertpdf.feature.settings.presentation.components.LanguagePickerSheet
import com.reading.alertpdf.feature.settings.presentation.components.labelRes
import com.reading.alertpdf.ui.theme.Brown
import com.reading.alertpdf.ui.theme.BrownContainer
import com.reading.alertpdf.ui.theme.Dimens
import com.reading.alertpdf.ui.theme.Indigo
import com.reading.alertpdf.ui.theme.IndigoContainer
import com.reading.alertpdf.ui.theme.Outline
import com.reading.alertpdf.ui.theme.OutlineSubtle
import com.reading.alertpdf.ui.theme.SurfaceCard

@Composable
internal fun SettingsScreen(
    state: SettingsState,
    onIntent: (SettingsIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimens.SpaceMd, vertical = Dimens.SpaceMd),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)
    ) {
        AppScreenHeader(
            iconRes = R.drawable.ic_settings,
            title = stringResource(R.string.settings_title)
        )

        SectionTitle(text = stringResource(R.string.settings_section_app))
        LanguageCard(
            currentLanguage = state.currentLanguage,
            onClick = { onIntent(SettingsIntent.LanguageRowClicked) }
        )

        SectionTitle(text = stringResource(R.string.settings_section_appearance))
        AppearanceCustomizationCard(
            currentBackground = state.currentBackground,
            onPresetSelected = { onIntent(SettingsIntent.BackgroundPresetSelected(it)) },
            onAddImageClick = { onIntent(SettingsIntent.AddBackgroundImageClicked) }
        )

        Spacer(modifier = Modifier.height(Dimens.SpaceMd))
    }

    if (state.isLanguageSheetVisible) {
        LanguagePickerSheet(
            selectedLanguage = state.currentLanguage,
            onLanguageSelected = { onIntent(SettingsIntent.LanguageSelected(it)) },
            onDismiss = { onIntent(SettingsIntent.LanguageSheetDismissed) }
        )
    }
}

@Composable
private fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = Indigo,
        modifier = modifier.padding(top = Dimens.SpaceXs)
    )
}

@Composable
private fun LanguageCard(
    currentLanguage: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(20.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(onClick = onClick),
        shape = cardShape,
        color = SurfaceCard,
        border = BorderStroke(1.dp, OutlineSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.SpaceMd, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingIconBadge(
                icon = Icons.Outlined.Language,
                containerColor = IndigoContainer.copy(alpha = 0.7f),
                iconTint = Indigo
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.settings_language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = CircleShape,
                color = IndigoContainer
            ) {
                Text(
                    text = stringResource(currentLanguage.labelRes()),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Indigo,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            Spacer(modifier = Modifier.width(Dimens.SpaceSm))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = Outline
            )
        }
    }
}

@Composable
private fun AppearanceCustomizationCard(
    currentBackground: AppBackground,
    onPresetSelected: (BackgroundPreset) -> Unit,
    onAddImageClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedPreset = (currentBackground as? AppBackground.PresetColor)?.preset
    val subtitleRes = when (currentBackground) {
        is AppBackground.CustomImage -> R.string.settings_background_custom_subtitle
        is AppBackground.PresetColor -> when (currentBackground.preset) {
            BackgroundPreset.WHITE -> R.string.settings_background_white_subtitle
            BackgroundPreset.LAVENDER -> R.string.settings_background_lavender_subtitle
            BackgroundPreset.WARM -> R.string.settings_background_warm_subtitle
            BackgroundPreset.INDIGO -> R.string.settings_background_indigo_subtitle
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, OutlineSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)
        ) {
            SettingHeaderRow(
                icon = Icons.Outlined.AddPhotoAlternate,
                containerColor = BrownContainer,
                iconTint = Brown,
                title = stringResource(R.string.settings_app_background),
                subtitle = stringResource(subtitleRes)
            )

            BackgroundColorPreviewRow(
                selectedPreset = selectedPreset,
                onPresetSelected = onPresetSelected
            )

            DashedAddBackgroundButton(
                isCustomActive = currentBackground is AppBackground.CustomImage,
                onClick = onAddImageClick
            )
        }
    }
}

@Composable
private fun SettingHeaderRow(
    icon: ImageVector,
    containerColor: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingIconBadge(
            icon = icon,
            containerColor = containerColor,
            iconTint = iconTint
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Outline
            )
        }
    }
}

@Composable
private fun SettingIconBadge(
    icon: ImageVector,
    containerColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun BackgroundColorPreviewRow(
    selectedPreset: BackgroundPreset?,
    onPresetSelected: (BackgroundPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
    ) {
        BackgroundColorTile(
            label = stringResource(R.string.settings_bg_white),
            swatchColor = Color.White,
            isSelected = selectedPreset == BackgroundPreset.WHITE,
            onClick = { onPresetSelected(BackgroundPreset.WHITE) },
            modifier = Modifier.weight(1f)
        )
        BackgroundColorTile(
            label = stringResource(R.string.settings_bg_lavender),
            swatchColor = Color(0xFFF1EEF9),
            isSelected = selectedPreset == BackgroundPreset.LAVENDER,
            onClick = { onPresetSelected(BackgroundPreset.LAVENDER) },
            modifier = Modifier.weight(1f)
        )
        BackgroundColorTile(
            label = stringResource(R.string.settings_bg_warm),
            swatchColor = Color(0xFFFFECB3),
            isSelected = selectedPreset == BackgroundPreset.WARM,
            onClick = { onPresetSelected(BackgroundPreset.WARM) },
            modifier = Modifier.weight(1f)
        )
        BackgroundColorTile(
            label = stringResource(R.string.settings_bg_indigo),
            swatchColor = Color(0xFFD5D4FA),
            isSelected = selectedPreset == BackgroundPreset.INDIGO,
            onClick = { onPresetSelected(BackgroundPreset.INDIGO) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun BackgroundColorTile(
    label: String,
    swatchColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = modifier
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) Indigo else OutlineSubtle
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(swatchColor)
                    .border(1.dp, OutlineSubtle, CircleShape)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Indigo else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DashedAddBackgroundButton(
    isCustomActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(if (isCustomActive) IndigoContainer.copy(alpha = 0.4f) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRoundRect(
                color = if (isCustomActive) Indigo else Indigo.copy(alpha = 0.35f),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                style = Stroke(
                    width = if (isCustomActive) 1.6.dp.toPx() else 1.2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
        ) {
            Icon(
                imageVector = Icons.Outlined.AddPhotoAlternate,
                contentDescription = null,
                tint = Indigo,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(
                    if (isCustomActive) R.string.settings_change_bg_image
                    else R.string.settings_add_bg_image
                ),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = Indigo
            )
        }
    }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun SettingsScreenArabicPreview() {
    AlertPDFTheme {
        SettingsScreen(
            state = SettingsState(currentLanguage = AppLanguage.ARABIC),
            onIntent = {}
        )
    }
}

@Preview(locale = "en", showBackground = true)
@Composable
private fun SettingsScreenEnglishPreview() {
    AlertPDFTheme {
        SettingsScreen(
            state = SettingsState(currentLanguage = AppLanguage.ENGLISH),
            onIntent = {}
        )
    }
}
