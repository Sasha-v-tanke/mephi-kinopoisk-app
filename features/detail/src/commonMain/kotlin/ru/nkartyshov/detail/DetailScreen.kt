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
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import ru.nkartyshov.detail.resources.Res
import ru.nkartyshov.detail.resources.add_favorite
import ru.nkartyshov.detail.resources.authorization_error
import ru.nkartyshov.detail.resources.back
import ru.nkartyshov.detail.resources.favorites_read_error
import ru.nkartyshov.detail.resources.favorites_update_error
import ru.nkartyshov.detail.resources.film_not_found
import ru.nkartyshov.detail.resources.film_title
import ru.nkartyshov.detail.resources.invalid_film_id
import ru.nkartyshov.detail.resources.invalid_page
import ru.nkartyshov.detail.resources.invalid_page_count
import ru.nkartyshov.detail.resources.load_error
import ru.nkartyshov.detail.resources.missing_api_key
import ru.nkartyshov.detail.resources.network_error
import ru.nkartyshov.detail.resources.no_description
import ru.nkartyshov.detail.resources.rate_limit
import ru.nkartyshov.detail.resources.remove_favorite
import ru.nkartyshov.detail.resources.response_error
import ru.nkartyshov.detail.resources.serialization_error
import ru.nkartyshov.detail.resources.server_error
import ru.nkartyshov.detail.resources.timeout
import ru.nkartyshov.detail.resources.wrong_film
import ru.nkartyshov.domain.FilmRequestFailure

@Composable
fun DetailScreen(
    id: String,
    viewModel: DetailVewModel = koinViewModel(key = id) { parametersOf(id) },
    onBack: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val title = (state as? DetailState.Data)?.film?.name ?: stringResource(Res.string.film_title, id)

    Column {
        TopAppBar(
            title = { Text(text = title) },
            navigationIcon = {
                TextButton(onClick = onBack) {
                    Text(text = stringResource(Res.string.back))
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
                        Text(text = stringResource(if (actual.favorite) Res.string.remove_favorite else Res.string.add_favorite))
                    }
                    actual.favoriteError?.let { Text(text = it.localizedMessage()) }
                    Text(text = actual.film.description ?: stringResource(Res.string.no_description))
                }
            }
            DetailState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            DetailState.NotFound -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = stringResource(Res.string.film_not_found))
                }
            }
            is DetailState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = actual.reason.localizedMessage())
                }
            }
        }
    }
}

@Composable
private fun DetailError.localizedMessage(): String = stringResource(
    when (this) {
        DetailError.FavoritesRead -> Res.string.favorites_read_error
        DetailError.FavoritesUpdate -> Res.string.favorites_update_error
        is DetailError.Request -> when (failure) {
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
