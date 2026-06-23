package com.example.news_kmp

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.example.news_kmp.data.NewsRepository
import com.example.news_kmp.data.local.DatabaseFactory
import com.example.news_kmp.data.local.NewsDatabase
import com.example.news_kmp.data.remote.NewsRemoteDataSource
import com.example.news_kmp.domain.repositories.Repository
import com.example.news_kmp.domain.usecases.NewsUseCases
import com.example.news_kmp.domain.usecases.toNewsUseCases
import com.example.news_kmp.presentation.home.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

class NewsAppModule(
    apiKey: String,
    databaseFactory: DatabaseFactory
) {
    private val database: NewsDatabase = databaseFactory
        .createBuilder()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

    private val repository: Repository = NewsRepository(
        remoteDataSource = NewsRemoteDataSource(apiKey),
        favoriteArticleDao = database.favoriteArticleDao()
    )

    private val useCases: NewsUseCases = repository.toNewsUseCases()

    fun createHomeViewModel(): HomeViewModel = HomeViewModel(useCases)
}
