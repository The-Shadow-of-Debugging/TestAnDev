package ui.catalog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import domain.CatalogUiState
import domain.Movie

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    viewModel: CatalogViewModel,
    onMovieClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isRefreshing = state is CatalogUiState.Loading

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Каталог фильмов") },
                actions = {
                    // Кнопка избранного в правом верхнем углу
                    IconButton(onClick = onFavoritesClick) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Избранное"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChanged(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Поиск фильмов...") },
                singleLine = true,
            )

            if (searchQuery.isNotBlank()) {
                CatalogContent(
                    state = searchResults,
                    onMovieClick = onMovieClick,
                )
            } else {
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { viewModel.loadMovies() },
                ) {
                    CatalogContent(
                        state = state,
                        onMovieClick = onMovieClick,
                    )
                }
            }
        }
    }
}

@Composable
fun CatalogContent(
    state: CatalogUiState,
    onMovieClick: (Int) -> Unit,
) {
    when (val s = state) {
        is CatalogUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }

        is CatalogUiState.Empty -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text("Фильмы не найдены")
            }
        }

        is CatalogUiState.Success -> {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(s.movies, key = { it.id }) { movie ->
                    CatalogMovieCard(movie, onClick = {
                        onMovieClick(movie.id)
                    })
                    HorizontalDivider()
                }
            }
        }

        is CatalogUiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text("Ошибка ${s.msg}")
            }
        }
    }
}

@Composable
fun CatalogMovieCard(
    movie: Movie,
    onClick: () -> Unit,
    onRemoveFromFavoriteClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            }
            .padding(8.dp),
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(movie.thumbnail)
                .setHeader("User-Agent", "Mozilla/5.0 (Android) MyMovieApp/1.0")
                .crossfade(true)
                .build(),
            contentDescription = movie.title,
            modifier = Modifier.size(80.dp, 120.dp),
            contentScale = ContentScale.Crop,
            placeholder = ColorPainter(Color.LightGray),
            error = rememberVectorPainter(Icons.Default.Movie),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(
            modifier = Modifier
                .weight(1f),
        ) {
            Text(
                text = movie.title,
                fontSize = 20.sp,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Год выпуска: ${movie.year}",
            )
            Text(
                text = "Рейтинг: ${movie.rating}",
            )
        }

        if (onRemoveFromFavoriteClick != null) {
            Box (
                modifier = Modifier
                    .size(32.dp)
                    .clickable { onRemoveFromFavoriteClick() },
                contentAlignment = Alignment.TopEnd,
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Удалить из избранного",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}