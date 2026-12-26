package com.agamy.newsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil3.compose.AsyncImage
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NewsAppTheme {
                Scaffold(
                    containerColor = Color(0xFFF4F7FB)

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

    val savedArticles by viewModel.savedArticles.collectAsState()
    val savedIds = savedArticles.map { it.id }.toSet()


    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf(
        "All", "Launches", "Crewed Missions", "Science", "Mars", "Deep Space"
    )

    val navController = rememberNavController()

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo("list") { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    /*val visibleArticles = articles.filter { article ->

        query.isBlank() ||
                article.title.contains(query, ignoreCase = true) ||
                article.summary.contains(query, ignoreCase = true)
    }*/

    /*  val visibleArticles = articles.filter { article ->
          val matchesQuery = query.isBlank() ||
                  article.title.contains(query, ignoreCase = true) ||
                  article.summary.contains(query, ignoreCase = true)

          val text = "${article.title} ${article.summary}".lowercase()
          val matchesCategory = when (selectedCategory) {
              "All" -> true
              "Launches" -> listOf("launch", "rocket", "starship", "falcon")
                  .any { it in text }

              "Crewed Missions" -> listOf("astronaut", "crew", "iss", "human")
                  .any { it in text }

              "Science" -> listOf("telescope", "research", "study", "scientists")
                  .any { it in text }

              "Mars" -> listOf("mars", "perseverance", "rover")
                  .any { it in text }

              "Deep Space" -> listOf("galaxy", "nebula", "black hole", "deep space")
                  .any { it in text }

              else -> true
          }

          matchesQuery && matchesCategory
      }*/

    val visibleArticles = articles.filter { article ->
        query.isBlank() ||
                article.title.contains(query, ignoreCase = true) ||
                article.summary.contains(query, ignoreCase = true)
    }

    val isRefreshing by viewModel.isRefreshing.collectAsState()



    Column(modifier = modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {

            NavHost(navController = navController, startDestination = "list") {

                composable("list") {
                    Column(
                        modifier = modifier
                            .fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        SpaceNewsHeader(
                            query = query,
                            onQueryChange = { query = it }
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(categories) { category ->
                                FilterChip(
                                    selected = selectedCategory == category,
                                    onClick = {
                                        selectedCategory = category
                                        viewModel.selectCategory(category)
                                    },
                                    label = { Text(category) },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFF062B5B),
                                        selectedLabelColor = Color.White,
                                        containerColor = Color.White,
                                        labelColor = Color(0xFF062B5B)
                                    )
                                )
                            }
                        }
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

                        if (uiState is NewsUiState.Success && visibleArticles.isEmpty()) {

                            Text(text = "No articles found", modifier = Modifier.padding(16.dp))
                        } else {
                            @OptIn(ExperimentalMaterial3Api::class)
                            PullToRefreshBox(
                                isRefreshing = isRefreshing,
                                onRefresh = { viewModel.refreshArticles() },
                                modifier = Modifier.weight(1f)
                            ) {
                                LazyColumn {
                                    items(visibleArticles, key = { it.id }) { article ->
                                        NewsCard(
                                            article = article,
                                            isSaved = article.id in savedIds,
                                            onSaveClick = {
                                                viewModel.toggleSaved(
                                                    article,
                                                    article.id in savedIds
                                                )
                                            },
                                            onClick = { navController.navigate("details/${article.id}") }
                                        )
                                    }

                                    item {
                                        val successState = uiState as? NewsUiState.Success
                                        if (query.isBlank() && successState?.hasMore == true) {
                                            Button(
                                                onClick = { viewModel.loadMoreArticles() },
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

                }
                composable("saved") {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = "Saved Articles",
                            color = Color(0xFF062B5B),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(20.dp)
                        )

                        if (savedArticles.isEmpty()) {
                            Text(
                                text = "No saved articles yet.",
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        } else {
                            LazyColumn {
                                items(savedArticles, key = { it.id }) { saved ->
                                    val article = saved.toArticle()
                                    NewsCard(
                                        article = article,
                                        isSaved = true,
                                        onSaveClick = {
                                            viewModel.toggleSaved(article, true)
                                        },
                                        onClick = {
                                            navController.navigate("details/${article.id}")
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                composable("discover") {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Discover",
                            color = Color(0xFF062B5B),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(16.dp))
                        categories.forEach { category ->
                            Button(
                                onClick = {
                                    selectedCategory = category
                                    viewModel.selectCategory(category)
                                    navigateTopLevel("list")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                            ) {
                                Text(category)
                            }
                        }
                    }
                }

                composable("profile") {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Profile",
                            color = Color(0xFF062B5B),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(16.dp))
                        Text("Saved articles: ${savedArticles.size}")
                    }
                }
                composable(
                    "details/{articleId}",
                    arguments = listOf(navArgument("articleId") { type = NavType.IntType })
                ) { backStackEntry ->

                    val articleId = backStackEntry.arguments?.getInt("articleId")
                    val article = articles.find { it.id == articleId }
                        ?: savedArticles.find { it.id == articleId }?.toArticle()
                    if (article != null) {
                        ArticleDetailScreen(
                            article = article,
                            isSaved = article.id in savedIds,
                            onToggleSaved = {
                                viewModel.toggleSaved(article, article.id in savedIds)
                            },
                            onBack = { navController.popBackStack() },
                            modifier = modifier
                        )
                    }
                }


            }


        }
        if (currentRoute != "details/{articleId}") {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = currentRoute == "list",
                    onClick = { navigateTopLevel("list") },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = currentRoute == "discover",
                    onClick = { navigateTopLevel("discover") },
                    icon = { Icon(Icons.Outlined.Explore, contentDescription = null) },
                    label = { Text("Discover") }
                )
                NavigationBarItem(
                    selected = currentRoute == "saved",
                    onClick = { navigateTopLevel("saved") },
                    icon = { Icon(Icons.Outlined.BookmarkBorder, contentDescription = null) },
                    label = { Text("Saved") }
                )
                NavigationBarItem(
                    selected = currentRoute == "profile",
                    onClick = { navigateTopLevel("profile") },
                    icon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                    label = { Text("Profile") }
                )
            }
        }
    }


}

fun SavedArticleEntity.toArticle(): Article {
    return Article(
        id = id,
        title = title,
        summary = summary,
        url = url,
        imageUrl = imageUrl,
        newsSite = newsSite,
        publishedAt = publishedAt
    )
}
/*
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
}*/
