package com.example.news_kmp.data

import com.example.news_kmp.data.local.FavoriteArticleEntity
import com.example.news_kmp.data.remote.ArticleDto
import com.example.news_kmp.domain.entities.Article

fun ArticleDto.toArticle(favorite: Boolean = false): Article? {
    val cleanTitle = title?.takeIf { it.isNotBlank() } ?: return null
    val cleanUrl = url?.takeIf { it.isNotBlank() } ?: return null

    return Article(
        id = cleanUrl,
        title = cleanTitle,
        summary = description,
        url = cleanUrl,
        imageUrl = imageUrl,
        publishedAt = publishedAt.orEmpty(),
        author = author ?: source?.name,
        content = content,
        favorite = favorite
    )
}

fun Article.toFavoriteEntity() = FavoriteArticleEntity(
    id = id,
    title = title,
    description = summary,
    url = url,
    imageUrl = imageUrl,
    publishedAt = publishedAt,
    author = author,
    content = content
)

fun FavoriteArticleEntity.toArticle() = Article(
    id = id,
    title = title,
    summary = description,
    url = url,
    imageUrl = imageUrl,
    publishedAt = publishedAt,
    author = author,
    content = content,
    favorite = true
)
