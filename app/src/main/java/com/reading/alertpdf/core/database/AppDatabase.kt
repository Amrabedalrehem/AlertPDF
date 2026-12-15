package com.reading.alertpdf.core.database
import androidx.room3.AutoMigration
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.reading.alertpdf.feature.comment.data.local.CommentDao
import com.reading.alertpdf.feature.comment.data.local.CommentEntity
import com.reading.alertpdf.feature.highlight.data.local.HighlightDao
import com.reading.alertpdf.feature.highlight.data.local.HighlightEntity
import com.reading.alertpdf.feature.library.data.local.BookDao
import com.reading.alertpdf.feature.library.data.local.BookEntity
import com.reading.alertpdf.feature.reminders.data.local.ReminderDao
import com.reading.alertpdf.feature.reminders.data.local.ReminderEntity

@Database(
    entities = [
        BookEntity::class,
        HighlightEntity::class,
        ReminderEntity::class,
        CommentEntity::class
    ],
    version = 6,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4)
    ]
)
internal abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun highlightDao(): HighlightDao
    abstract fun reminderDao(): ReminderDao
    abstract fun commentDao(): CommentDao
}

internal val MIGRATION_4_5 = object : Migration(4, 5) {
    override suspend fun migrate(connection: SQLiteConnection) {
        val existingColumns = mutableSetOf<String>()
        connection.prepare("PRAGMA table_info(`book_comments`)").use { stmt ->
            while (stmt.step()) {
                existingColumns += stmt.getText(1)
            }
        }
        if ("anchorX" !in existingColumns) {
            connection.execSQL("ALTER TABLE `book_comments` ADD COLUMN `anchorX` REAL")
        }
        if ("anchorY" !in existingColumns) {
            connection.execSQL("ALTER TABLE `book_comments` ADD COLUMN `anchorY` REAL")
        }
    }
}

internal val MIGRATION_5_6 = object : Migration(5, 6) {
    override suspend fun migrate(connection: SQLiteConnection) {
        val existingColumns = mutableSetOf<String>()
        connection.prepare("PRAGMA table_info(`books`)").use { stmt ->
            while (stmt.step()) {
                existingColumns += stmt.getText(1)
            }
        }
        if ("passwordHash" !in existingColumns) {
            connection.execSQL("ALTER TABLE `books` ADD COLUMN `passwordHash` TEXT")
        }
        if ("passwordSalt" !in existingColumns) {
            connection.execSQL("ALTER TABLE `books` ADD COLUMN `passwordSalt` TEXT")
        }
    }
}