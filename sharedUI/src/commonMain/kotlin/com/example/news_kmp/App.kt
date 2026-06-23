package com.example.news_kmp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.news_kmp.domain.entities.Article
import com.example.news_kmp.presentation.home.HomeIntent
import com.example.news_kmp.presentation.home.HomeState
import com.example.news_kmp.presentation.home.HomeViewModel
import org.jetbrains.compose.resources.painterResource
import newskmp.sharedui.generated.resources.Res
import newskmp.sharedui.generated.resources.compose_multiplatform
import newskmp.sharedui.generated.resources.ic_favorite

@Composable
fun App(viewModel: HomeViewModel) {
    val state by viewModel.state.collectAsState()

    MaterialTheme {
        ArticlesScreen(
            state = state,
            onRetry = { viewModel.onIntent(HomeIntent.Retry) },
            onToggleFavorite = { viewModel.onIntent(HomeIntent.ToggleFavorite(it)) }
        )
    }
}

@Composable
private fun ArticlesScreen(
    state: HomeState,
    onRetry: () -> Unit,
    onToggleFavorite: (Article) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBFF))
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, top = 52.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            item {
                Text(
                    text = "Articles",
                    color = Color.Black,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (state.errorMessage != null && state.articles.isEmpty()) {
                item {
                    ErrorState(message = state.errorMessage.toString(), onRetry = onRetry)
                }
            }

            items(state.articles, key = { it.id }) { article ->
                ArticleCard(
                    article = article,
                    onToggleFavorite = { onToggleFavorite(article) }
                )
            }
        }

        if (state.isLoading && state.articles.isEmpty()) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Color.Black
            )
        }
    }
}

@Composable
private fun ArticleCard(
    article: Article,
    onToggleFavorite: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        AsyncImage(
            model = article.imageUrl,
            contentDescription = article.title,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color(0xFFECECEC)),
            contentScale = ContentScale.Crop,
            placeholder = painterResource(Res.drawable.compose_multiplatform),
            error = painterResource(Res.drawable.compose_multiplatform)
        )

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = article.title,
                modifier = Modifier.weight(1f),
                color = Color.Black,
                fontSize = 24.sp,
                lineHeight = 29.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_favorite),
                    contentDescription = if (article.favorite) "Remove favorite" else "Add favorite",
                    tint = if (article.favorite) Color(0xFFD1345B) else Color(0xFF777777)
                )
            }
        }

        article.summary?.takeIf { it.isNotBlank() }?.let { description ->
            Text(
                text = description,
                modifier = Modifier.padding(top = 6.dp),
                color = Color.Black,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(
            text = article.publishedAt.take(10),
            modifier = Modifier
                .align(Alignment.End)
                .padding(top = 8.dp),
            color = Color(0xFF777777),
            fontSize = 14.sp
        )
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = message,
            color = Color(0xFF9A1B30),
            fontSize = 16.sp
        )
        TextButton(onClick = onRetry) {
            Text("Retry")
        }
    }
}

@Preview
@Composable
fun AppPreview() {
    MaterialTheme {
        ArticlesScreen(
            state = HomeState(
                articles = listOf(
                    Article(
                        id = "preview",
                        title = "Stock market today: Live updates - CNBC",
                        summary = "Futures were higher in premarket trading as Wall Street tried to regain its footing.",
                        url = "https://example.com",
                        imageUrl = null,
                        publishedAt = "2023-11-09T00:00:00Z",
                        author = "CNBC",
                        content = null
                    )
                )
            ),
            onRetry = {},
            onToggleFavorite = {}
        )
    }
}
