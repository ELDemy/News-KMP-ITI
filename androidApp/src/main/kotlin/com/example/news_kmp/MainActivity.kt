package com.example.news_kmp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.example.news_kmp.data.local.DatabaseFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            LaunchedEffect(Unit) {
                NewsKoin.initialize(
                    apiKey = BuildConfig.NEWS_API_KEY,
                    databaseFactory = DatabaseFactory(this@MainActivity)
                )
            }

            val viewModel = remember { NewsKoin.createHomeViewModel() }
            App(viewModel)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    AppPreview()
}
