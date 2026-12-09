package ui.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import domain.CatalogUiState
import domain.Movie
import domain.findMovie
import ui.catalog.CatalogViewModel


@Composable
fun DetailScreen(
    movieId: Int,
    viewModel: CatalogViewModel,
    onBackClick: () -> Unit,
) {
    val catalogState by viewModel.state.collectAsStateWithLifecycle()
    val favoritesState by viewModel.favoritesUiState.collectAsStateWithLifecycle()

    val favoriteMovie = favoritesState.findMovie(movieId)
    val isFavorite = favoriteMovie != null

    Scaffold(
        topBar = {
            TopMovieBar(onBackClick)
        }
    ) { innerPadding ->
        when (val state = catalogState) {
            is CatalogUiState.Loading -> {
                if (favoriteMovie != null) {
                    // FALLBACK: Если грузится каталог, но фильм есть в избранном — показываем его
                    DetailContent(
                        movie = favoriteMovie,
                        isFavorite = true,
                        viewModel = viewModel,
                        innerPadding = innerPadding,
                    )
                } else {
                    Box(
                        modifier = Modifier.padding(innerPadding).fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            is CatalogUiState.Error -> {
                if (favoriteMovie != null) {
                    // FALLBACK: Если грузится каталог, но фильм есть в избранном — показываем его
                    DetailContent(
                        movie = favoriteMovie,
                        isFavorite = true,
                        viewModel = viewModel,
                        innerPadding = innerPadding,
                    )
                }
                else {
                    Box(
                        modifier = Modifier.padding(innerPadding).fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Ошибка: ${state.msg}")
                    }
                }
            }

            is CatalogUiState.Success -> {
                val movie = state.movies.find { it.id == movieId }

                if (movie == null) {
                    Box(
                        modifier = Modifier.padding(innerPadding).fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Фильм не найден")
                    }
                } else {
                    DetailContent(
                        movie = movie,
                        isFavorite = isFavorite,
                        innerPadding = innerPadding,
                        viewModel = viewModel
                    )
                }
            }

            is CatalogUiState.Empty -> {
                if (favoriteMovie != null) {
                    // FALLBACK: Если грузится каталог, но фильм есть в избранном — показываем его
                    DetailContent(
                        movie = favoriteMovie,
                        isFavorite = true,
                        viewModel = viewModel,
                        innerPadding = innerPadding,
                    )
                }
                else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Каталог пуст"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DetailContent(
    movie: Movie,
    isFavorite: Boolean,
    viewModel: CatalogViewModel,
    innerPadding: PaddingValues,
) {
    Column(
        modifier = Modifier
            .padding(innerPadding)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        MovieCard(movie, isFavorite, onFavoriteClick = {
            viewModel.toggleFavorite(movie)
        })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopMovieBar(onBackClick: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = "О фильме",
            )
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
            }
        }
    )
}

@Composable
fun MovieCard(
    movie: Movie,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(movie.thumbnail)
            .setHeader("User-Agent", "Mozilla/5.0 (Android) MyMovieApp/1.0")
            .crossfade(true)
            .build(),
        contentDescription = movie.title,
        modifier = Modifier
            .fillMaxWidth()
            .height(400.dp),
        contentScale = ContentScale.Crop,
        placeholder = ColorPainter(Color.LightGray),
        error = rememberVectorPainter(Icons.Default.Movie),
    )

    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = movie.title,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
    )

    Spacer(modifier = Modifier.height(8.dp))

    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "Дата выхода: ${movie.releaseDate}",
            style = MaterialTheme.typography.bodyLarge,
        )

        Text(
            text = "Рейтинг: ${movie.rating}",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = "Жанры: ${movie.genres.joinToString(", ")}",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.secondary
    )

    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = movie.extract,
        style = MaterialTheme.typography.bodyLarge,
    )

    Spacer(modifier = Modifier.height(24.dp))

    FilledTonalButton(
        onClick = onFavoriteClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarOutline,
            contentDescription = null
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(if (isFavorite) "Удалить из избранного" else "Добавить в избранное")
    }

    Spacer(modifier = Modifier.height(32.dp))
}