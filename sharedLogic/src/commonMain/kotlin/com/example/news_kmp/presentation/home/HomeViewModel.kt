package com.example.news_kmp.presentation.home

import com.example.news_kmp.domain.entities.Article
import com.example.news_kmp.domain.usecases.NewsUseCases
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

data class HomeState(
    val isLoading: Boolean = false,
    val articles: List<Article> = emptyList(),
    val errorMessage: String? = null
)

sealed interface HomeIntent {
    data object LoadArticles : HomeIntent
    data object Retry : HomeIntent
    data class ToggleFavorite(val article: Article) : HomeIntent
}

fun interface DisposableHandle {
    fun dispose()
}

class HomeViewModel(
    private val useCases: NewsUseCases
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(HomeState())

    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        useCases.loadTopHeadlines()
            .onEach { articles ->
                _state.value = _state.value.copy(
                    articles = articles,
                    isLoading = false
                )
            }
            .launchIn(scope)

        onIntent(HomeIntent.LoadArticles)
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.LoadArticles,
            HomeIntent.Retry -> refresh()
            is HomeIntent.ToggleFavorite -> toggleFavorite(intent.article)
        }
    }

    fun retry() = onIntent(HomeIntent.Retry)

    fun toggleFavoriteArticle(article: Article) = onIntent(HomeIntent.ToggleFavorite(article))

    fun watchState(onEach: (HomeState) -> Unit): DisposableHandle {
        val job = state.onEach(onEach).launchIn(scope)
        return DisposableHandle { job.cancel() }
    }

    fun clear() {
        scope.coroutineContext[Job]?.cancel()
    }

    private fun refresh() {
        scope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)
            runCatching { useCases.refreshTopHeadlines() }
                .onFailure { throwable ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Could not load articles"
                    )
                }
        }
    }

    private fun toggleFavorite(article: Article) {
        scope.launch {
            runCatching { useCases.toggleFavoriteArticle(article) }
                .onFailure { throwable ->
                    _state.value = _state.value.copy(
                        errorMessage = throwable.message ?: "Could not update favorite"
                    )
                }
        }
    }
}
