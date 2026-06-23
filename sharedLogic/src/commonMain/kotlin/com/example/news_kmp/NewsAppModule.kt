package com.example.news_kmp

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.example.news_kmp.data.NewsRepository
import com.example.news_kmp.data.local.DatabaseFactory
import com.example.news_kmp.data.local.NewsDatabase
import com.example.news_kmp.data.remote.NewsRemoteDataSource
import com.example.news_kmp.domain.repositories.Repository
import com.example.news_kmp.domain.usecases.toNewsUseCases
import com.example.news_kmp.presentation.home.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.context.startKoin
import org.koin.dsl.module

fun newsModule(apiKey: String, databaseFactory: DatabaseFactory) = module {
    single<NewsDatabase> {
        databaseFactory
            .createBuilder()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }

    single { get<NewsDatabase>().favoriteArticleDao() }
    single { NewsRemoteDataSource(apiKey) }
    single<Repository> {
        NewsRepository(
            remoteDataSource = get(),
            favoriteArticleDao = get()
        )
    }
    single { get<Repository>().toNewsUseCases() }
    factory { HomeViewModel(useCases = get()) }
}

object NewsKoin : KoinComponent {
    private var isStarted = false

    fun initialize(apiKey: String, databaseFactory: DatabaseFactory) {
        if (isStarted) return

        startKoin {
            modules(newsModule(apiKey, databaseFactory))
        }
        isStarted = true
    }

    fun createHomeViewModel(): HomeViewModel {
        return get()
    }
}
