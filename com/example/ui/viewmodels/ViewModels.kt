package com.example.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.FavoriteEntity
import com.example.data.Repository
import com.example.data.WatchHistoryEntity
import com.example.models.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = Repository(db)

    // UI state for language & theme & notifications
    val language: StateFlow<String> = repository.observeLanguage()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "ar")

    val isDarkTheme: StateFlow<Boolean> = repository.observeTheme()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val notificationsEnabled: StateFlow<Boolean> = repository.observeNotifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    // Auth flows
    val loggedInUser: StateFlow<User?> = repository.observeLoggedInUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Core lists
    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies.asStateFlow()

    private val _series = MutableStateFlow<List<Series>>(emptyList())
    val series: StateFlow<List<Series>> = _series.asStateFlow()

    private val _matches = MutableStateFlow<List<SportMatch>>(emptyList())
    val matches: StateFlow<List<SportMatch>> = _matches.asStateFlow()

    // Room observable lists
    val favorites: StateFlow<List<FavoriteEntity>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchHistory: StateFlow<List<WatchHistoryEntity>> = repository.watchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Filter categories
    private val _selectedMovieCategory = MutableStateFlow<String?>(null)
    val selectedMovieCategory: StateFlow<String?> = _selectedMovieCategory.asStateFlow()

    private val _selectedSeriesCategory = MutableStateFlow<String?>(null)
    val selectedSeriesCategory: StateFlow<String?> = _selectedSeriesCategory.asStateFlow()

    init {
        // Load our mock data immediately
        _movies.value = repository.getMovies()
        _series.value = repository.getSeries()
        _matches.value = repository.getMatches()
    }

    // Language & Theme functions
    fun toggleLanguage() {
        viewModelScope.launch {
            val nextLang = if (language.value == "ar") "en" else "ar"
            repository.saveLanguage(nextLang)
        }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            repository.saveLanguage(lang)
        }
    }

    fun toggleTheme() {
        viewModelScope.launch {
            repository.saveTheme(!isDarkTheme.value)
        }
    }

    fun toggleNotifications() {
        viewModelScope.launch {
            repository.saveNotifications(!notificationsEnabled.value)
        }
    }

    // Favorites Room handlers
    fun toggleFavorite(id: String, type: String) {
        viewModelScope.launch {
            val favs = favorites.value
            val isFav = favs.any { it.id == id }
            if (isFav) {
                repository.removeFavorite(id)
            } else {
                repository.addFavorite(id, type)
            }
        }
    }

    fun isItemFavorite(id: String): Flow<Boolean> {
        return repository.isFavorite(id)
    }

    // History handlers
    fun markAsWatched(id: String, type: String, titleAr: String, titleEn: String) {
        viewModelScope.launch {
            repository.addToHistory(id, type, titleAr, titleEn)
        }
    }

    fun removeHistoryItem(id: String) {
        viewModelScope.launch {
            repository.deleteHistoryItem(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    // Search input handler
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Category selectors
    fun selectMovieCategory(category: String?) {
        _selectedMovieCategory.value = category
    }

    fun selectSeriesCategory(category: String?) {
        _selectedSeriesCategory.value = category
    }

    // Login Register action handlers
    fun login(username: String, email: String) {
        viewModelScope.launch {
            repository.loginUser(username, email)
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logoutUser()
        }
    }
}
