package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.with
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.screens.*
import com.example.ui.theme.JanVaaniNavy
import com.example.ui.theme.JanVaaniSaffron
import com.example.ui.viewmodel.NewsViewModel

enum class NavTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("फ़ीड", Icons.Filled.Newspaper, Icons.Outlined.Newspaper),
    CATEGORIES("श्रेणियां", Icons.Filled.Category, Icons.Outlined.Category),
    BOOKMARKS("सहेजे गए", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
    NOTIFICATIONS("अलर्ट्स", Icons.Filled.Notifications, Icons.Outlined.Notifications),
    ABOUT("हमारे बारे में", Icons.Filled.Info, Icons.Outlined.Info)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun JanVaaniMainApp(
    viewModel: NewsViewModel
) {
    var currentTab by remember { mutableStateOf(NavTab.HOME) }

    val articles by viewModel.articles.collectAsStateWithLifecycle()
    val bookmarkedArticles by viewModel.bookmarkedArticles.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedArticle by viewModel.selectedArticle.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val fontSizeScale by viewModel.fontSizeScale.collectAsStateWithLifecycle()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsStateWithLifecycle()
    val breakingAlertsEnabled by viewModel.breakingAlertsEnabled.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.ttsManager.isSpeaking.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    if (selectedArticle != null) {
        ArticleDetailScreen(
            article = selectedArticle!!,
            fontSizeScale = fontSizeScale,
            isSpeaking = isSpeaking,
            onBackClick = { viewModel.clearSelectedArticle() },
            onBookmarkToggle = { id, current -> viewModel.toggleBookmark(id, current) },
            onIncreaseFontSize = { viewModel.increaseFontSize() },
            onDecreaseFontSize = { viewModel.decreaseFontSize() },
            onSpeakClick = { text -> viewModel.ttsManager.speak(text) },
            onStopSpeechClick = { viewModel.ttsManager.stop() }
        )
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                modifier = Modifier.size(36.dp),
                                shadowElevation = 2.dp
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.janvaani_logo),
                                    contentDescription = "Logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.clip(CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "जनवाणी हब",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "janvaanihub.blogspot.com",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.refreshFeed() },
                            modifier = Modifier.testTag("top_app_bar_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh Feed"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    NavTab.values().forEach { tab ->
                        val selected = currentTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            label = { Text(tab.title, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (tab == NavTab.BOOKMARKS && bookmarkedArticles.isNotEmpty()) {
                                            Badge { Text("${bookmarkedArticles.size}") }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.title,
                                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = { fadeIn() with fadeOut() }
                ) { tab ->
                    when (tab) {
                        NavTab.HOME -> HomeScreen(
                            articles = articles,
                            selectedCategory = selectedCategory,
                            searchQuery = searchQuery,
                            isRefreshing = isRefreshing,
                            onCategorySelect = { viewModel.selectCategory(it) },
                            onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                            onArticleClick = { viewModel.selectArticle(it) },
                            onBookmarkToggle = { id, current -> viewModel.toggleBookmark(id, current) },
                            onRefresh = { viewModel.refreshFeed() },
                            onTestNotification = { viewModel.triggerTestNotification() }
                        )

                        NavTab.CATEGORIES -> CategoriesScreen(
                            onCategorySelect = { cat ->
                                viewModel.selectCategory(cat)
                                currentTab = NavTab.HOME
                            }
                        )

                        NavTab.BOOKMARKS -> BookmarksScreen(
                            bookmarkedArticles = bookmarkedArticles,
                            onArticleClick = { viewModel.selectArticle(it) },
                            onBookmarkToggle = { id, current -> viewModel.toggleBookmark(id, current) }
                        )

                        NavTab.NOTIFICATIONS -> NotificationsScreen(
                            notificationsEnabled = notificationsEnabled,
                            breakingAlertsEnabled = breakingAlertsEnabled,
                            onToggleNotifications = { viewModel.toggleNotifications(it) },
                            onToggleBreakingAlerts = { viewModel.toggleBreakingAlerts(it) },
                            onTriggerTestAlert = { viewModel.triggerTestNotification() }
                        )

                        NavTab.ABOUT -> AboutHubScreen(
                            onClearCacheClick = { viewModel.clearCache() }
                        )
                    }
                }
            }
        }
    }
}
