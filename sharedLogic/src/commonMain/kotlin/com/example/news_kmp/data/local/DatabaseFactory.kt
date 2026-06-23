package com.example.news_kmp.data.local

import androidx.room.RoomDatabase

expect class DatabaseFactory {
    fun createBuilder(): RoomDatabase.Builder<NewsDatabase>
}
