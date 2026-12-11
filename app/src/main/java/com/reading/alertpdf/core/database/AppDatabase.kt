package com.reading.alertpdf.core.database
import androidx.room3.AutoMigration
import com.reading.alertpdf.feature.highlight.data.local.HighlightDao
import com.reading.alertpdf.feature.highlight.data.local.HighlightEntity
import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.reading.alertpdf.feature.library.data.local.BookDao
import com.reading.alertpdf.feature.library.data.local.BookEntity
import com.reading.alertpdf.feature.reminders.data.local.ReminderDao
import com.reading.alertpdf.feature.reminders.data.local.ReminderEntity
@Database(
    entities = [BookEntity::class, HighlightEntity::class, ReminderEntity::class],
    version = 3,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3)
    ]
)
internal abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun highlightDao(): HighlightDao
    abstract fun reminderDao(): ReminderDao
}