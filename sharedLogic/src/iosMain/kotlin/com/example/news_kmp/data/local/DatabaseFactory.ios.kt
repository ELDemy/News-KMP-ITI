package com.example.news_kmp.data.local

import androidx.room.Room
import androidx.room.RoomDatabase
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

actual class DatabaseFactory {
    actual fun createBuilder(): RoomDatabase.Builder<NewsDatabase> {
        val documentDirectory = NSFileManager.defaultManager.URLForDirectory(
            directory = NSDocumentDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = false,
            error = null
        )
        val dbFile = requireNotNull(documentDirectory).path + "/news.db"
        return Room.databaseBuilder<NewsDatabase>(name = dbFile)
    }
}
