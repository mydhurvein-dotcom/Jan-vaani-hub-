package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.NewsArticleEntity
import com.example.data.repository.NewsRepository
import com.example.notification.NewsNotificationManager
import com.example.util.TextToSpeechManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NewsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NewsRepository
    val notificationManager: NewsNotificationManager
    val ttsManager: TextToSpeechManager

    private val _selectedCategory = MutableStateFlow("सभी")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedArticleId = MutableStateFlow<String?>(null)
    val selectedArticleId: StateFlow<String?> = _selectedArticleId.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _fontSizeScale = MutableStateFlow(1.0f) // 1.0f, 1.2f, 1.4f
    val fontSizeScale: StateFlow<Float> = _fontSizeScale.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(true)
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    private val _breakingAlertsEnabled = MutableStateFlow(true)
    val breakingAlertsEnabled: StateFlow<Boolean> = _breakingAlertsEnabled.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = NewsRepository(database.newsDao())
        notificationManager = NewsNotificationManager(application)
        ttsManager = TextToSpeechManager(application)

        viewModelScope.launch {
            repository.initializeDatabaseIfNeeded()
            refreshFeed()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val articles: StateFlow<List<NewsArticleEntity>> = combine(
        _selectedCategory,
        _searchQuery
    ) { category, query ->
        Pair(category, query)
    }.flatMapLatest { (category, query) ->
        if (query.isNotBlank()) {
            repository.searchArticles(query)
        } else {
            repository.getArticlesByCategory(category)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val bookmarkedArticles: StateFlow<List<NewsArticleEntity>> = repository.bookmarkedArticles
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedArticle: StateFlow<NewsArticleEntity?> = _selectedArticleId
        .flatMapLatest { id ->
            if (id != null) repository.getArticleById(id) else flowOf(null)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectArticle(articleId: String) {
        _selectedArticleId.value = articleId
        viewModelScope.launch {
            repository.markAsRead(articleId)
        }
    }

    fun clearSelectedArticle() {
        ttsManager.stop()
        _selectedArticleId.value = null
    }

    fun toggleBookmark(articleId: String, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.toggleBookmark(articleId, currentStatus)
            _statusMessage.value = if (!currentStatus) "लेख ऑफलाइन सहेजा गया" else "सहेजा गया लेख हटाया गया"
        }
    }

    fun refreshFeed() {
        viewModelScope.launch {
            _isRefreshing.value = true
            val success = repository.refreshNewsFromBlog()
            _isRefreshing.value = false
            if (success) {
                _statusMessage.value = "जनवाणी हब फ़ीड अपडेट हो गई है"
            }
        }
    }

    fun triggerTestNotification() {
        if (_notificationsEnabled.value) {
            notificationManager.triggerTestNotification()
            _statusMessage.value = "टेस्ट पुश नोटिफिकेशन भेजा गया!"
        } else {
            _statusMessage.value = "कृपया पहले नोटिफिकेशन ऑन करें"
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        _notificationsEnabled.value = enabled
        _statusMessage.value = if (enabled) "न्यूज़ अलर्ट्स चालू किए गए" else "न्यूज़ अलर्ट्स बंद किए गए"
    }

    fun toggleBreakingAlerts(enabled: Boolean) {
        _breakingAlertsEnabled.value = enabled
    }

    fun increaseFontSize() {
        if (_fontSizeScale.value < 1.5f) {
            _fontSizeScale.value += 0.15f
        }
    }

    fun decreaseFontSize() {
        if (_fontSizeScale.value > 0.85f) {
            _fontSizeScale.value -= 0.15f
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun clearCache() {
        viewModelScope.launch {
            repository.clearCache()
            _statusMessage.value = "स्थानीय कैश साफ़ किया गया"
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
