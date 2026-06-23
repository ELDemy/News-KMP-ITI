package com.example.news_kmp.di

import com.example.news_kmp.data.local.DatabaseFactory
import org.koin.core.context.startKoin


fun initKoin(apiKey: String, databaseFactory: DatabaseFactory) = startKoin {
    modules(newsModule(apiKey, databaseFactory))
}
