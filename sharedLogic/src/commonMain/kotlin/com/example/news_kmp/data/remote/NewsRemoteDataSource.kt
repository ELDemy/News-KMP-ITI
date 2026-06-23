package com.example.news_kmp.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class NewsRemoteDataSource(
    private val apiKey: String,
    private val client: HttpClient = defaultHttpClient()
) {
    suspend fun getTopHeadlines(country: String = "us"): List<ArticleDto> {
        require(apiKey.isNotBlank()) { "Missing NEWS_API_KEY. Add it to local.properties or the iOS xcconfig." }

        val response = client.get("https://newsapi.org/v2/top-headlines") {
            parameter("country", country)
            parameter("apiKey", apiKey)
        }.body<TopHeadlinesResponseDto>()

        return response.articles
    }
}

fun defaultHttpClient() = HttpClient {
    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                explicitNulls = false
            }
        )
    }
}
