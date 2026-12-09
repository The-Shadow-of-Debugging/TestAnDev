package ui.catalog

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import data.FavoritesManager
import data.MovieRepository
import domain.CatalogUiState
import domain.FavoritesUiState
import domain.Movie
import domain.toFavoritesUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class CatalogViewModel(
    private val repository: MovieRepository,
    private val favoritesManager: FavoritesManager,
): ViewModel() {
    private val _state = MutableStateFlow<CatalogUiState>(CatalogUiState.Loading)
    val state: StateFlow<CatalogUiState> = _state

    val favoritesUiState: StateFlow<FavoritesUiState> = favoritesManager.favorites
        .map { it.toFavoritesUiState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = FavoritesUiState.Loading,
        )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val searchResults: StateFlow<CatalogUiState> = _searchQuery
        .debounce(300)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            flow {
                if (query.isBlank()) {
                    emit(CatalogUiState.Success(emptyList()))
                }
                else {
                    emit(CatalogUiState.Loading)

                    val currentMovies = (state.value as? CatalogUiState.Success)?.movies ?: emptyList()

                    val filtered = currentMovies.filter {
                        it.title.contains(query, ignoreCase = true)
                    }

                    if (filtered.isEmpty()) {
                        emit(CatalogUiState.Empty)
                    }
                    else {
                        emit(CatalogUiState.Success(filtered))
                    }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CatalogUiState.Success(emptyList())
        )

    init {
        loadMovies()

        viewModelScope.launch {
            favoritesManager.loadFavorites()
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(movie: Movie) {
        viewModelScope.launch {
            favoritesManager.toggleFavorites(movie)
        }
    }

    fun loadMovies() {
        viewModelScope.launch {
            _state.value = CatalogUiState.Loading
            delay(500) // имитация сетевой задержки для демонстрации

            try {
                val movies = repository.loadMovies()
                _state.value = if (movies.isEmpty()) {
                    CatalogUiState.Empty
                } else {
                    CatalogUiState.Success(movies)
                }
            }
            catch (e: Exception) {
                _state.value = CatalogUiState.Error(e.message ?: "Ошибка при загрузке данных")
            }
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val appContext = context.applicationContext
                    @Suppress("UNCHECKED_CAST")
                    return CatalogViewModel(
                        MovieRepository(appContext),
                        FavoritesManager(appContext),
                    ) as T
                }
            }
    }
}
