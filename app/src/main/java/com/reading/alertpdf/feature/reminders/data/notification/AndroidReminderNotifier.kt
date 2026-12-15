package com.reading.alertpdf.feature.reminders.data.notification

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.reading.alertpdf.R
import com.reading.alertpdf.feature.reader.presentation.ReaderActivity
import com.reading.alertpdf.feature.reminders.data.receiver.ReminderActionReceiver
import com.reading.alertpdf.feature.reminders.data.scheduler.AlarmReminderScheduler
import com.reading.alertpdf.feature.reminders.domain.notification.ReminderNotifier
import com.reading.alertpdf.feature.reminders.domain.repository.ReminderContentRepository
import com.reading.alertpdf.feature.reminders.domain.usecase.SnoozeReminderUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AndroidReminderNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
    private val contentRepository: ReminderContentRepository
) : ReminderNotifier {

    private val manager = NotificationManagerCompat.from(context)

    @SuppressLint("MissingPermission")
    override suspend fun show(reminderId: Long) {
         if (!manager.areNotificationsEnabled()) return

        val content = contentRepository.getContent(reminderId) ?: return
        ensureChannel()

        val requestCode = AlarmReminderScheduler.toRequestCode(reminderId)
        val subtitle = context.getString(
            R.string.reminder_notification_subtitle,
            content.page,
            content.highlightNumber
        )

        val openIntent = ReaderActivity.intent(
            context = context,
            bookId = content.bookId,
            highlightId = content.highlightId
        )
        val openPending = PendingIntent.getActivity(
            context,
            requestCode,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, ReminderActionReceiver::class.java).apply {
            action = ReminderActionReceiver.ACTION_SNOOZE
            putExtra(ReminderActionReceiver.EXTRA_REMINDER_ID, reminderId)
        }
        val snoozePending = PendingIntent.getBroadcast(
            context,
            requestCode,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val quote = "«${content.text.normalized()}»"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .setContentTitle(context.getString(R.string.reminder_notification_title, content.bookTitle))
            .setContentText(subtitle)
            .setStyle(NotificationCompat.BigTextStyle().bigText(quote).setSummaryText(subtitle))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .addAction(0, context.getString(R.string.reminder_action_open), openPending)
            .addAction(
                0,
                context.getString(
                    R.string.reminder_action_snooze,
                    SnoozeReminderUseCase.DEFAULT_SNOOZE_MINUTES.toInt()
                ),
                snoozePending
            )
            .build()

        manager.notify(requestCode, notification)
    }

    override fun cancel(reminderId: Long) {
        manager.cancel(AlarmReminderScheduler.toRequestCode(reminderId))
    }

    private fun ensureChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.reminder_channel_description)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            enableVibration(true)
            enableLights(true)
        }
        manager.createNotificationChannel(channel)
    }

    private fun String.normalized(): String {
        val clean = trim().replace(WHITESPACE, " ")
        return if (clean.length > MAX_QUOTE_LENGTH) clean.take(MAX_QUOTE_LENGTH).trimEnd() + "…" else clean
    }

    private companion object {
        const val CHANNEL_ID = "reminders"
        const val MAX_QUOTE_LENGTH = 300
        val WHITESPACE = Regex("\\s+")
    }
}