package com.reading.alertpdf.feature.library.presentation.details.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.library.domain.model.ReadingPlan
import com.reading.alertpdf.ui.theme.Dimens
import com.reading.alertpdf.ui.theme.IndigoContainer
import com.reading.alertpdf.ui.theme.OutlineSubtle
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun ReadingPlanCard(
    targetDate: LocalDate?,
    plan: ReadingPlan,
    onEditClick: () -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formattedDate = remember(targetDate) {
        targetDate?.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, OutlineSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            Modifier.padding(Dimens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(IndigoContainer.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DateRange,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.details_plan_title),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Text(
                text = if (formattedDate != null) {
                    stringResource(R.string.details_target_label, formattedDate)
                } else {
                    stringResource(R.string.details_target_none)
                },
                style = MaterialTheme.typography.bodyMedium
            )

            when (plan) {
                ReadingPlan.Finished ->
                    Text(
                        stringResource(R.string.details_finished),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                ReadingPlan.NoTarget -> Unit
                is ReadingPlan.Overdue ->
                    Text(
                        pluralStringResource(R.plurals.details_overdue, plan.daysOverdue, plan.daysOverdue),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                is ReadingPlan.OnTrack -> {
                    Text(
                        pluralStringResource(R.plurals.details_pages_per_day, plan.pagesPerDay, plan.pagesPerDay),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        pluralStringResource(R.plurals.details_days_left, plan.daysLeft, plan.daysLeft),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            if (targetDate == null) {
                FilledTonalButton(
                    onClick = onEditClick,
                    shape = CircleShape,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = IndigoContainer.copy(alpha = 0.55f),
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    contentPadding = PaddingValues(horizontal = Dimens.SpaceLg, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(Dimens.SpaceXs))
                    Text(stringResource(R.string.details_set_target))
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
                ) {
                    FilledTonalButton(
                        onClick = onEditClick,
                        shape = CircleShape,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = IndigoContainer.copy(alpha = 0.55f),
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        contentPadding = PaddingValues(horizontal = Dimens.SpaceLg, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(Dimens.SpaceXs))
                        Text(stringResource(R.string.details_edit_target))
                    }
                    TextButton(onClick = onClearClick) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(Dimens.SpaceXs))
                        Text(
                            text = stringResource(R.string.details_clear_target),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun ReadingPlanCardOnTrackPreview() {
    AlertPDFTheme {
        ReadingPlanCard(
            targetDate = LocalDate.of(2026, 12, 31),
            plan = ReadingPlan.OnTrack(pagesPerDay = 12, daysLeft = 20),
            onEditClick = {},
            onClearClick = {}
        )
    }
}

@Preview(locale = "ar", showBackground = true)
@Composable
private fun ReadingPlanCardNoTargetPreview() {
    AlertPDFTheme {
        ReadingPlanCard(targetDate = null, plan = ReadingPlan.NoTarget, onEditClick = {}, onClearClick = {})
    }
}