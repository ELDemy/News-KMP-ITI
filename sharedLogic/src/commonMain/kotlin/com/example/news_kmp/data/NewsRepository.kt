package com.example.news_kmp.data

import com.example.news_kmp.data.local.FavoriteArticleDao
import com.example.news_kmp.data.remote.ArticleDto
import com.example.news_kmp.data.remote.NewsRemoteDataSource
import com.example.news_kmp.domain.entities.Article
import com.example.news_kmp.domain.repositories.Repository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class NewsRepository(
    private val remoteDataSource: NewsRemoteDataSource,
    private val favoriteArticleDao: FavoriteArticleDao
) : Repository {
    private val topHeadlineDtos = MutableStateFlow<List<ArticleDto>>(emptyList())

    override fun loadTopHeadlines(): Flow<List<Article>> {
        return topHeadlineDtos.combine(favoriteArticleDao.observeFavoriteIds()) { articles, favoriteIds ->
            val favoriteIdSet = favoriteIds.toSet()
            articles.mapNotNull { dto -> dto.toArticle(favorite = dto.url in favoriteIdSet) }
        }
    }

    override suspend fun refreshTopHeadlines() {
        topHeadlineDtos.value = remoteDataSource.getTopHeadlines()
    }

    override suspend fun toggleFavoriteArticle(article: Article) {
        val savedArticle = favoriteArticleDao.getFavorite(article.id)
        if (savedArticle == null) {
            favoriteArticleDao.insert(article.toFavoriteEntity())
        } else {
            favoriteArticleDao.delete(savedArticle)
        }
    }

    override fun getFavoriteArticles(): Flow<List<Article>> {
        return favoriteArticleDao.observeFavorites().map { articles ->
            articles.map { it.toArticle() }
        }
    }
}
