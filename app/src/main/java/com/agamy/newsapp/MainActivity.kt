package com.agamy.newsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agamy.newsapp.ui.theme.NewsAppTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil3.compose.AsyncImage
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NewsAppTheme {
                Scaffold(
                    topBar = { TopAppBar(title = { Text("Space News") }) }
                ) { innerPadding ->
                    Greeting(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(modifier: Modifier = Modifier) {

    val viewModel: NewsViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val articles = (uiState as? NewsUiState.Success)?.articles ?: emptyList()

    var query by remember { mutableStateOf("") }
    val navController = rememberNavController()

    val visibleArticles = articles.filter { article ->

        query.isBlank() ||
                article.title.contains(query, ignoreCase = true) ||
                article.summary.contains(query, ignoreCase = true)
    }

    NavHost(navController = navController, startDestination = "list") {

        composable("list") {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search news") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )

                when (val state = uiState) {
                    NewsUiState.Loading -> CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally)

                    )

                    is NewsUiState.Error -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(state.message)
                        Button(onClick = { viewModel.loadArticles() }) {
                            Text("Retry")
                        }


                    }

                    is NewsUiState.Success -> Unit

                }

                if (visibleArticles.isEmpty()) {
                    Text(text = "No articles found", modifier = Modifier.padding(16.dp))
                } else {
                    LazyColumn {
                        items(visibleArticles, key = { it.id }) { article ->
                            NewsCard(
                                article = article,
                                onClick = { navController.navigate("details/${article.id}") }
                            )
                        }

                        item {
                            val successState = uiState as? NewsUiState.Success
                            if (query.isBlank() && successState?.hasMore == true) {
                                Button(
                                    onClick = { viewModel.loadMoreArticles()  },
                                    enabled = !successState.isLoadingMore,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(if (successState.isLoadingMore) "Loading..." else "Load more")

                                }
                            }
                            successState?.loadMoreError.let { message ->
                                message?.let { text ->
                                    Text(
                                        text = text,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }

                            }

                        }
                    }


                }


            }

        }

        composable(
            "details/{articleId}",
            arguments = listOf(navArgument("articleId") { type = NavType.IntType })
        ) { backStackEntry ->

            val articleId = backStackEntry.arguments?.getInt("articleId")
            val article = articles.find { it.id == articleId }
            if (article != null) {
                ArticleDetailScreen(
                    article = article,
                    onBack = { navController.popBackStack() },
                    modifier = modifier
                )
            }
        }
    }


}

@Composable
fun NewsCard(
    article: Article,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        onClick = onClick

    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            AsyncImage(
                model = article.imageUrl,
                contentDescription = article.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            Text(text = article.title, fontWeight = FontWeight.Bold)
            Text(text = article.summary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(text = article.newsSite)
            Text(
                text = article.publishedAt.take(10),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )

        }
    }
}