package com.example.news_kmp.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

actual class DatabaseFactory(private val context: Context) {
    actual fun createBuilder(): RoomDatabase.Builder<NewsDatabase> {
        val appContext = context.applicationContext
        val dbFile = appContext.getDatabasePath("news.db")
        return Room.databaseBuilder<NewsDatabase>(
            context = appContext,
            name = dbFile.absolutePath
        )
    }
}
