package ru.nkartyshov.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import org.koin.compose.viewmodel.koinViewModel
import ru.nkartyshov.domain.Film

@Composable
fun MainScreen(
    viewModel: MainViewModel = koinViewModel(),
    onOpenFilm: (String) -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column {
        TopAppBar(
            title = { Text(text = "Kinopoisk " + getPlatformName()) },
            actions = {
                TextButton(onClick = viewModel::refresh, enabled = (state as? MainState.Data)?.refreshing != true) {
                    Text(text = "Обновить")
                }
            },
        )

        when (val actual = state) {
            is MainState.Data -> {
                if (actual.refreshing) Text(text = "Обновление…")
                actual.error?.let { Text(text = it) }
                MainContent(actual.films, onOpenFilm, actual.favoriteIds)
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
    films: List<Film>,
    onOpenFilm: (String) -> Unit,
    favoriteIds: Set<String> = emptySet(),
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(160.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(films) { film ->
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
                if (film.id in favoriteIds) Text(text = "В избранном")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MainScreenPreview() {
    MaterialTheme {
        MainContent(
            films = List(10) { Film(it.toString(), "Test", emptyList(), emptyList()) },
            onOpenFilm = {},
        )
    }
}
