package ru.nkartyshov.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import ru.nkartyshov.favorites.resources.Res
import ru.nkartyshov.favorites.resources.back
import ru.nkartyshov.favorites.resources.favorites
import ru.nkartyshov.favorites.resources.favorites_screen
import ru.nkartyshov.favorites.resources.load_error
import ru.nkartyshov.favorites.resources.retry

@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel = koinViewModel(),
    onOpenFilm: (String) -> Unit = {},
    onBack: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }

    Column {
        TopAppBar(
            title = { Text(text = stringResource(Res.string.favorites)) },
            navigationIcon = {
                TextButton(onClick = onBack) {
                    Text(text = stringResource(Res.string.back))
                }
            },
        )

        when (val actual = state) {
            FavoritesState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            FavoritesState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                TextButton(onClick = viewModel::refresh) { Text(stringResource(Res.string.retry)) }
            }
            is FavoritesState.Data -> {
                if (actual.error) {
                    Text(stringResource(Res.string.load_error))
                    TextButton(onClick = viewModel::refresh) { Text(stringResource(Res.string.retry)) }
                }
                if (actual.films.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(stringResource(Res.string.favorites_screen))
                    }
                } else {
                    FavoritesGrid(
                        state = actual,
                        onOpenFilm = onOpenFilm,
                        onLoadNextPage = viewModel::loadNextPage,
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoritesGrid(
    state: FavoritesState.Data,
    onOpenFilm: (String) -> Unit,
    onLoadNextPage: () -> Unit,
) {
    val gridState = rememberLazyGridState()
    val films = state.films
    val canLoadNextPage = !state.loadingNextPage && !state.endReached && !state.nextPageError

    LaunchedEffect(gridState, films.size, canLoadNextPage) {
        if (canLoadNextPage) {
            snapshotFlow {
                gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index?.let {
                    it >= (films.size - 4).coerceAtLeast(0)
                } ?: false
            }.first { it }
            onLoadNextPage()
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(160.dp),
        state = gridState,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(films, key = { it.id }) { film ->
            FavoriteFilmCard(film, onClick = { onOpenFilm(film.id) })
        }
        if (state.loadingNextPage) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            }
        } else if (state.nextPageError) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(Res.string.load_error))
                    TextButton(onClick = onLoadNextPage) { Text(stringResource(Res.string.retry)) }
                }
            }
        }
    }
}
