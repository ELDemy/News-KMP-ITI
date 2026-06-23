package com.example.news_kmp.domain.usecases

import com.example.news_kmp.domain.entities.Article
import com.example.news_kmp.domain.repositories.Repository
import kotlinx.coroutines.flow.Flow

class ToggleFavoriteArticleUseCase(private val repository: Repository) {
     suspend operator fun invoke(article: Article) = repository.toggleFavoriteArticle(article)
}

class GetFavoriteArticlesUseCase(private val repository: Repository) {
     operator fun invoke() : Flow<List<Article>> = repository.getFavoriteArticles()
}

class LoadTopHeadlinesUseCase(private val repository: Repository) {
     operator fun invoke(): Flow<List<Article>> = repository.loadTopHeadlines()
}

class RefreshTopHeadlinesUseCase(private val repository: Repository) {
     suspend operator fun invoke() = repository.refreshTopHeadlines()
}

data class NewsUseCases(
    val loadTopHeadlines: LoadTopHeadlinesUseCase,
    val refreshTopHeadlines: RefreshTopHeadlinesUseCase,
    val toggleFavoriteArticle: ToggleFavoriteArticleUseCase,
    val getFavoriteArticles: GetFavoriteArticlesUseCase
)

fun Repository.toNewsUseCases() = NewsUseCases(
    loadTopHeadlines = LoadTopHeadlinesUseCase(this),
    refreshTopHeadlines = RefreshTopHeadlinesUseCase(this),
    toggleFavoriteArticle = ToggleFavoriteArticleUseCase(this),
    getFavoriteArticles = GetFavoriteArticlesUseCase(this)
)

