package ru.nkartyshov.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun DetailScreen(
    id: String,
    viewModel: DetailVewModel = koinViewModel(key = id) { parametersOf(id) },
    onBack: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val title = (state as? DetailState.Data)?.film?.name ?: "Film $id"

    Column {
        TopAppBar(
            title = { Text(text = title) },
            navigationIcon = {
                TextButton(onClick = onBack) {
                    Text(text = "Назад")
                }
            },
        )

        when (val actual = state) {
            is DetailState.Data -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                ) {
                    TextButton(onClick = viewModel::toggleFavorite, enabled = !actual.favoriteUpdating) {
                        Text(text = if (actual.favorite) "Удалить из избранного" else "В избранное")
                    }
                    actual.favoriteError?.let { Text(text = it) }
                    Text(text = actual.film.description ?: "Описание отсутствует")
                }
            }
            DetailState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            DetailState.NotFound -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Фильм не найден")
                }
            }
            is DetailState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = actual.message)
                }
            }
        }
    }
}
