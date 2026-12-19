package ru.nkartyshov.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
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
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.FilmRequestFailure
import ru.nkartyshov.main.resources.Res
import ru.nkartyshov.main.resources.authorization_error
import ru.nkartyshov.main.resources.favorites
import ru.nkartyshov.main.resources.favorites_read_error
import ru.nkartyshov.main.resources.invalid_film_id
import ru.nkartyshov.main.resources.invalid_page
import ru.nkartyshov.main.resources.invalid_page_count
import ru.nkartyshov.main.resources.is_favorite
import ru.nkartyshov.main.resources.load_error
import ru.nkartyshov.main.resources.main_title
import ru.nkartyshov.main.resources.missing_api_key
import ru.nkartyshov.main.resources.network_error
import ru.nkartyshov.main.resources.profile
import ru.nkartyshov.main.resources.rate_limit
import ru.nkartyshov.main.resources.refresh
import ru.nkartyshov.main.resources.refreshing
import ru.nkartyshov.main.resources.response_error
import ru.nkartyshov.main.resources.retry
import ru.nkartyshov.main.resources.serialization_error
import ru.nkartyshov.main.resources.server_error
import ru.nkartyshov.main.resources.timeout
import ru.nkartyshov.main.resources.wrong_film

@Composable
fun MainScreen(
    viewModel: MainViewModel = koinViewModel(),
    onOpenFilm: (String) -> Unit = {},
    onOpenFavorites: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    BoxWithConstraints {
        val compact = maxWidth < 600.dp
        Column {
        TopAppBar(
            title = { Text(text = stringResource(Res.string.main_title, getPlatformName())) },
            actions = {
                if (!compact) MainActions(
                    onOpenFavorites = onOpenFavorites,
                    onOpenProfile = onOpenProfile,
                    onRefresh = viewModel::refresh,
                    refreshEnabled = state != MainState.Loading &&
                        (state as? MainState.Data)?.let { !it.refreshing && !it.loadingNextPage } != false,
                )
            },
        )

        if (compact) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                MainActions(
                    onOpenFavorites = onOpenFavorites,
                    onOpenProfile = onOpenProfile,
                    onRefresh = viewModel::refresh,
                    refreshEnabled = state != MainState.Loading &&
                        (state as? MainState.Data)?.let { !it.refreshing && !it.loadingNextPage } != false,
                )
            }
        }

        when (val actual = state) {
            is MainState.Data -> {
                if (actual.refreshing) Text(text = stringResource(Res.string.refreshing))
                actual.error?.let { Text(text = it.localizedMessage()) }
                MainContent(
                    state = actual,
                    onOpenFilm = onOpenFilm,
                    onLoadNextPage = viewModel::loadNextPage,
                )
            }
            is MainState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = actual.reason.localizedMessage())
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
}

@Composable
private fun MainActions(
    onOpenFavorites: () -> Unit,
    onOpenProfile: () -> Unit,
    onRefresh: () -> Unit,
    refreshEnabled: Boolean,
) {
    TextButton(onClick = onOpenFavorites) { Text(stringResource(Res.string.favorites)) }
    TextButton(onClick = onOpenProfile) { Text(stringResource(Res.string.profile)) }
    TextButton(onClick = onRefresh, enabled = refreshEnabled) {
        Text(stringResource(Res.string.refresh))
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
            FilmCard(film, film.id in state.favoriteIds, onClick = { onOpenFilm(film.id) })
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
                    Text(text = state.nextPageError.localizedMessage())
                    TextButton(onClick = onLoadNextPage) {
                        Text(text = stringResource(Res.string.retry))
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

@Composable
private fun MainError.localizedMessage(): String = stringResource(
    when (this) {
        MainError.FavoritesRead -> Res.string.favorites_read_error
        is MainError.Request -> when (failure) {
            FilmRequestFailure.INVALID_PAGE -> Res.string.invalid_page
            FilmRequestFailure.INVALID_PAGE_COUNT -> Res.string.invalid_page_count
            FilmRequestFailure.INVALID_FILM_ID -> Res.string.invalid_film_id
            FilmRequestFailure.WRONG_FILM -> Res.string.wrong_film
            FilmRequestFailure.MISSING_API_KEY -> Res.string.missing_api_key
            FilmRequestFailure.AUTHORIZATION -> Res.string.authorization_error
            FilmRequestFailure.RATE_LIMIT -> Res.string.rate_limit
            FilmRequestFailure.SERVER -> Res.string.server_error
            FilmRequestFailure.RESPONSE -> Res.string.response_error
            FilmRequestFailure.TIMEOUT -> Res.string.timeout
            FilmRequestFailure.SERIALIZATION -> Res.string.serialization_error
            FilmRequestFailure.NETWORK -> Res.string.network_error
            FilmRequestFailure.UNKNOWN -> Res.string.load_error
        }
    },
)
