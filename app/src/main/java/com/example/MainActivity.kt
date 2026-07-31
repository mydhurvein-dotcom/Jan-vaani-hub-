package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.notification.NewsNotificationManager
import com.example.ui.JanVaaniMainApp
import com.example.ui.theme.JanVaaniTheme
import com.example.ui.viewmodel.NewsViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: NewsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        handleIntentExtra(intent)

        setContent {
            JanVaaniTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    JanVaaniMainApp(viewModel = viewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntentExtra(intent)
    }

    private fun handleIntentExtra(intent: Intent?) {
        val targetArticleId = intent?.getStringExtra(NewsNotificationManager.EXTRA_ARTICLE_ID)
        if (!targetArticleId.isNullOrEmpty()) {
            viewModel.selectArticle(targetArticleId)
        }
    }
}
