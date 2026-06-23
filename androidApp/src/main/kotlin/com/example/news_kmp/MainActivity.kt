package com.example.news_kmp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.example.news_kmp.data.local.DatabaseFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val module = remember {
                NewsAppModule(
                    apiKey = BuildConfig.NEWS_API_KEY,
                    databaseFactory = DatabaseFactory(this)
                )
            }
            val viewModel = remember { module.createHomeViewModel() }
            App(viewModel)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    AppPreview()
}
