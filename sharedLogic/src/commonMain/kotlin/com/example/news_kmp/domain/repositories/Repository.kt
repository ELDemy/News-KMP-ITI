package com.example.news_kmp.domain.repositories

import com.example.news_kmp.domain.entities.Article
import kotlinx.coroutines.flow.Flow

interface Repository {

    fun loadTopHeadlines(): Flow<List<Article>>

    suspend fun refreshTopHeadlines()

    suspend fun toggleFavoriteArticle(article: Article)

    fun getFavoriteArticles(): Flow<List<Article>>

}
