package com.reading.alertpdf.core.database

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.reading.alertpdf.feature.library.data.local.BookDao
import com.reading.alertpdf.feature.library.data.local.BookEntity

@Database(
    entities = [BookEntity::class],
    version = 1,
    exportSchema = true
)
internal abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
}