package ru.nkartyshov.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import kotlinx.coroutines.flow.first
import org.koin.compose.viewmodel.koinViewModel
import ru.nkartyshov.domain.Film

@Composable
fun MainScreen(
    viewModel: MainViewModel = koinViewModel(),
    onOpenFilm: (String) -> Unit = {},
    onOpenFavorites: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column {
        TopAppBar(
            title = { Text(text = "Kinopoisk " + getPlatformName()) },
            actions = {
                TextButton(onClick = onOpenFavorites) {
                    Text(text = "Избранное")
                }
                val data = state as? MainState.Data
                TextButton(
                    onClick = viewModel::refresh,
                    enabled = state != MainState.Loading && data?.refreshing != true && data?.loadingNextPage != true,
                ) {
                    Text(text = "Обновить")
                }
            },
        )

        when (val actual = state) {
            is MainState.Data -> {
                if (actual.refreshing) Text(text = "Обновление…")
                actual.error?.let { Text(text = it) }
                MainContent(
                    state = actual,
                    onOpenFilm = onOpenFilm,
                    onLoadNextPage = viewModel::loadNextPage,
                )
            }
            is MainState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = actual.message)
                }
            }
            MainState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@Composable
private fun MainContent(
    state: MainState.Data,
    onOpenFilm: (String) -> Unit,
    onLoadNextPage: () -> Unit = {},
) {
    val gridState = rememberLazyGridState()
    val films = state.films
    val canLoadNextPage = !state.refreshing && !state.loadingNextPage && !state.endReached &&
        state.nextPageError == null && state.error == null

    LaunchedEffect(gridState, state.page, films.size, canLoadNextPage) {
        if (canLoadNextPage) {
            snapshotFlow {
                val lastVisible = gridState.layoutInfo.visibleItemsInfo
                    .lastOrNull { it.index < films.size }?.index
                films.isEmpty() || lastVisible != null && lastVisible >= (films.size - 4).coerceAtLeast(0)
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
            Column(
                modifier = Modifier.clickable { onOpenFilm(film.id) },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AsyncImage(
                    modifier = Modifier.fillMaxWidth().aspectRatio(2f / 3f),
                    model = film.posterUrl,
                    contentDescription = film.name,
                )

                Text(text = film.name)
                if (film.id in state.favoriteIds) Text(text = "В избранном")
            }
        }
        if (state.loadingNextPage) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        } else if (state.nextPageError != null && !state.refreshing) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = state.nextPageError)
                    TextButton(onClick = onLoadNextPage) {
                        Text(text = "Повторить")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MainScreenPreview() {
    MaterialTheme {
        MainContent(
            state = MainState.Data(
                films = List(10) { Film(it.toString(), "Test", emptyList(), emptyList()) },
                endReached = true,
            ),
            onOpenFilm = {},
        )
    }
}
