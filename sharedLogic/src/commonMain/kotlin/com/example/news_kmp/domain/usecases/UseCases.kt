package com.example.news_kmp.domain.usecases

import com.example.news_kmp.domain.entities.Article
import com.example.news_kmp.domain.repositories.Repository
import kotlinx.coroutines.flow.Flow

class ToggleFavouriteArticleUseCase(val repository: Repository) {
     operator fun invoke(article: Article) = repository.toggleFavouriteArticle(article)
}

class GetFavouriteArticlesUseCase(val repository: Repository) {
     operator fun invoke() : Flow<List<Article>> = repository.getFavouriteArticles()
}

class LoadArticlesUseCase(val repository: Repository) {
     operator fun invoke(): Flow<List<Article>> = repository.loadArticles()
}