package com.example.news_kmp.domain.repositories

import com.example.news_kmp.domain.entities.Article
import kotlinx.coroutines.flow.Flow

interface Repository {

    fun loadArticles(): Flow<List<Article>>

    fun toggleFavouriteArticle(article: Article)

    fun getFavouriteArticles(): Flow<List<Article>>

}