package com.shiqu.shiquarticle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.shiqu.shiquarticle.ui.ArticleDetailScreen
import com.shiqu.shiquarticle.viewmodel.ArticleViewModel

class MainActivity : ComponentActivity() {
    private val viewModel = ArticleViewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // 加载文章详情
        viewModel.loadArticleDetail()
        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                ArticleDetailScreen(viewModel = viewModel)
            }
        }
    }
}
