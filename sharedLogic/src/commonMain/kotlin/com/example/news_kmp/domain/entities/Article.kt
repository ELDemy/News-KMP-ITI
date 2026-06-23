package com.example.news_kmp.domain.entities

data class Article(
    val id: String,
    val title: String,
    val summary: String?,
    val url: String,
    val imageUrl: String?,
    val publishedAt: String,
    val author: String?,
    val content: String?,
    val favorite: Boolean = false
)
