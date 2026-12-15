package com.reading.alertpdf.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reading.alertpdf.core.designsystem.theme.AlertPDFTheme
import com.reading.alertpdf.ui.theme.Amber
import com.reading.alertpdf.ui.theme.Dimens
import com.reading.alertpdf.ui.theme.Indigo
import com.reading.alertpdf.ui.theme.IndigoContainer
import com.reading.alertpdf.ui.theme.LinePlaceholder
import com.reading.alertpdf.ui.theme.OutlineSubtle
import com.reading.alertpdf.ui.theme.SurfaceCard

internal enum class ReminderEmptyIllustration {
    BookReminders,
    FinishedReminders,
    UpcomingReminders
}

@Composable
internal fun ReminderEmptyState(
    illustration: ReminderEmptyIllustration,
    title: String,
    modifier: Modifier = Modifier,
    body: String? = null,
    illustrationSize: Dp = 128.dp
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier
                .size(illustrationSize)
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(24.dp),
                    ambientColor = Indigo.copy(alpha = 0.22f),
                    spotColor = Indigo.copy(alpha = 0.22f)
                ),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFFEFECF9),
            border = BorderStroke(1.dp, OutlineSubtle)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                when (illustration) {
                    ReminderEmptyIllustration.BookReminders -> BookRemindersIllustration(
                        modifier = Modifier.fillMaxSize()
                    )
                    ReminderEmptyIllustration.FinishedReminders -> FinishedRemindersIllustration(
                        modifier = Modifier.fillMaxSize()
                    )
                    ReminderEmptyIllustration.UpcomingReminders -> UpcomingRemindersIllustration(
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Spacer(Modifier.height(Dimens.SpaceMd))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        if (!body.isNullOrBlank()) {
            Spacer(Modifier.height(Dimens.SpaceXs))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BookRemindersIllustration(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(84.dp)) {
            val w = size.width
            val h = size.height
            val centerX = w / 2f
            val topY = h * 0.22f
            val bottomY = h * 0.74f
            val leftX = w * 0.12f
            val rightX = w * 0.88f
            val stroke = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

            // Outer book cover
            val coverPath = Path().apply {
                moveTo(leftX - 4.dp.toPx(), topY + 6.dp.toPx())
                lineTo(leftX - 4.dp.toPx(), bottomY + 4.dp.toPx())
                lineTo(centerX, bottomY + 6.dp.toPx())
                lineTo(rightX + 4.dp.toPx(), bottomY + 4.dp.toPx())
                lineTo(rightX + 4.dp.toPx(), topY + 6.dp.toPx())
            }
            drawPath(coverPath, color = Indigo, style = stroke)

            // Left page
            val leftPage = Path().apply {
                moveTo(centerX, topY + 4.dp.toPx())
                quadraticTo(centerX - w * 0.18f, topY - 4.dp.toPx(), leftX, topY + 2.dp.toPx())
                lineTo(leftX, bottomY)
                quadraticTo(centerX - w * 0.18f, bottomY - 4.dp.toPx(), centerX, bottomY + 4.dp.toPx())
                close()
            }
            drawPath(leftPage, color = Color.White)
            drawPath(leftPage, color = Indigo, style = stroke)

            // Right page
            val rightPage = Path().apply {
                moveTo(centerX, topY + 4.dp.toPx())
                quadraticTo(centerX + w * 0.18f, topY - 4.dp.toPx(), rightX, topY + 2.dp.toPx())
                lineTo(rightX, bottomY)
                quadraticTo(centerX + w * 0.18f, bottomY - 4.dp.toPx(), centerX, bottomY + 4.dp.toPx())
                close()
            }
            drawPath(rightPage, color = Color.White)
            drawPath(rightPage, color = Indigo, style = stroke)

            // Mini PDF badge on left page
            val badgeX = leftX + w * 0.06f
            val badgeY = topY + h * 0.08f
            drawRoundRect(
                color = IndigoContainer,
                topLeft = Offset(badgeX, badgeY),
                size = Size(w * 0.14f, h * 0.13f),
                cornerRadius = CornerRadius(3.dp.toPx())
            )

            // Text lines on left & right pages
            val lineStroke = 2.dp.toPx()
            drawLine(
                color = LinePlaceholder,
                start = Offset(leftX + w * 0.06f, topY + h * 0.28f),
                end = Offset(centerX - w * 0.06f, topY + h * 0.28f),
                strokeWidth = lineStroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = LinePlaceholder,
                start = Offset(leftX + w * 0.06f, topY + h * 0.37f),
                end = Offset(centerX - w * 0.09f, topY + h * 0.37f),
                strokeWidth = lineStroke,
                cap = StrokeCap.Round
            )

            val rightLineStart = centerX + w * 0.06f
            val rightLineEnd = rightX - w * 0.06f
            listOf(0.12f, 0.21f, 0.30f, 0.39f).forEach { yFactor ->
                drawLine(
                    color = LinePlaceholder,
                    start = Offset(rightLineStart, topY + h * yFactor),
                    end = Offset(rightLineEnd, topY + h * yFactor),
                    strokeWidth = lineStroke,
                    cap = StrokeCap.Round
                )
            }
        }

        // Amber notification bell badge in bottom-right
        Icon(
            imageVector = Icons.Filled.Notifications,
            contentDescription = null,
            tint = Amber,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp)
                .size(28.dp)
        )
    }
}

@Composable
private fun FinishedRemindersIllustration(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Subtle phone frame, rays, and decorative dots
        Canvas(modifier = Modifier.fillMaxSize()) {
            val phoneW = size.width * 0.50f
            val phoneH = size.height * 0.80f
            val phoneLeft = (size.width - phoneW) / 2f
            val phoneTop = (size.height - phoneH) / 2f

            // Soft radial glow behind the floating card
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Indigo.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.42f
                ),
                radius = size.minDimension * 0.42f,
                center = center
            )

            // Phone body
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.85f),
                        Color(0xFFF6F4FD).copy(alpha = 0.85f)
                    )
                ),
                topLeft = Offset(phoneLeft, phoneTop),
                size = Size(phoneW, phoneH),
                cornerRadius = CornerRadius(14.dp.toPx())
            )
            drawRoundRect(
                color = OutlineSubtle,
                topLeft = Offset(phoneLeft, phoneTop),
                size = Size(phoneW, phoneH),
                cornerRadius = CornerRadius(14.dp.toPx()),
                style = Stroke(width = 1.4.dp.toPx())
            )

            // Phone top speaker pill
            val speakerW = phoneW * 0.28f
            drawRoundRect(
                color = OutlineSubtle,
                topLeft = Offset(center.x - speakerW / 2f, phoneTop + 6.dp.toPx()),
                size = Size(speakerW, 2.5.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx())
            )

            // Subtle radiating sparkle lines around the floating card
            val rayStroke = 1.4.dp.toPx()
            drawLine(
                color = LinePlaceholder,
                start = Offset(size.width * 0.22f, size.height * 0.28f),
                end = Offset(size.width * 0.28f, size.height * 0.34f),
                strokeWidth = rayStroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Amber.copy(alpha = 0.7f),
                start = Offset(size.width * 0.78f, size.height * 0.27f),
                end = Offset(size.width * 0.72f, size.height * 0.33f),
                strokeWidth = rayStroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = LinePlaceholder,
                start = Offset(size.width * 0.20f, size.height * 0.70f),
                end = Offset(size.width * 0.27f, size.height * 0.65f),
                strokeWidth = rayStroke,
                cap = StrokeCap.Round
            )

            // Decorative dots
            drawCircle(color = Indigo.copy(alpha = 0.75f), radius = 2.5.dp.toPx(), center = Offset(size.width * 0.19f, size.height * 0.48f))
            drawCircle(color = Amber, radius = 2.5.dp.toPx(), center = Offset(size.width * 0.80f, size.height * 0.63f))
            drawCircle(color = IndigoContainer, radius = 3.dp.toPx(), center = Offset(size.width * 0.79f, size.height * 0.42f))
            drawCircle(color = Indigo.copy(alpha = 0.35f), radius = 2.dp.toPx(), center = Offset(size.width * 0.24f, size.height * 0.61f))
        }

        // Centered floating notification card with clear soft shadow
        Surface(
            modifier = Modifier
                .size(width = 56.dp, height = 52.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(14.dp),
                    ambientColor = Indigo.copy(alpha = 0.30f),
                    spotColor = Indigo.copy(alpha = 0.30f)
                ),
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            border = BorderStroke(1.dp, OutlineSubtle.copy(alpha = 0.8f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = null,
                    tint = Indigo,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.height(5.dp))
                Box(
                    modifier = Modifier
                        .width(26.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(LinePlaceholder)
                )
                Spacer(Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(2.5.dp)
                        .clip(CircleShape)
                        .background(OutlineSubtle)
                )
            }
        }
    }
}

@Composable
private fun UpcomingRemindersIllustration(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Document card with clear soft shadow
        Surface(
            modifier = Modifier
                .size(width = 64.dp, height = 76.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(12.dp),
                    ambientColor = Indigo.copy(alpha = 0.26f),
                    spotColor = Indigo.copy(alpha = 0.26f)
                ),
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            border = BorderStroke(1.dp, OutlineSubtle.copy(alpha = 0.8f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(28.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(LinePlaceholder)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(Amber)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(LinePlaceholder)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(LinePlaceholder)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(LinePlaceholder)
                )
            }
        }

        // Small indigo clock badge at top-right of the document
        Box(
            modifier = Modifier
                .offset(x = 30.dp, y = (-34).dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(Indigo),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReminderEmptyStatePreview() {
    AlertPDFTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ReminderEmptyState(
                illustration = ReminderEmptyIllustration.BookReminders,
                title = "No reminders for this book yet.",
                illustrationSize = 104.dp,
                modifier = Modifier.weight(1f)
            )
            ReminderEmptyState(
                illustration = ReminderEmptyIllustration.FinishedReminders,
                title = "Nothing here yet",
                body = "Reminders that have fired will show up here.",
                illustrationSize = 104.dp,
                modifier = Modifier.weight(1f)
            )
            ReminderEmptyState(
                illustration = ReminderEmptyIllustration.UpcomingReminders,
                title = "No upcoming reminders",
                body = "Open a book, tap a highlight and add a reminder to review it later.",
                illustrationSize = 104.dp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
