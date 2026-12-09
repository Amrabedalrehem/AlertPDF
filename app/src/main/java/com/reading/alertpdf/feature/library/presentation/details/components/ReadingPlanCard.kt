package com.reading.alertpdf.feature.library.presentation.details.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.reading.alertpdf.R
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.feature.library.domain.model.ReadingPlan
import com.reading.alertpdf.ui.theme.Dimens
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

    Card(modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(Dimens.SpaceMd),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
        ) {
            Text(stringResource(R.string.details_plan_title), style = MaterialTheme.typography.titleMedium)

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
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (targetDate == null) {
                OutlinedButton(onClick = onEditClick) {
                    Text(stringResource(R.string.details_set_target))
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onEditClick) { Text(stringResource(R.string.details_edit_target)) }
                    TextButton(onClick = onClearClick) { Text(stringResource(R.string.details_clear_target)) }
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