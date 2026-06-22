package com.example.news_kmp.domain.entities

data class Article(
    val title: String,
    val description: String,
    val url: String,
    val urlToImage: String,
    val publishedAt: String,
    val content: String,
    val isFavourite: Boolean
) {

}