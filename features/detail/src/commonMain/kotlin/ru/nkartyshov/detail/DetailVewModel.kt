package ru.nkartyshov.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.FilmRequestException
import ru.nkartyshov.domain.FilmRequestFailure
import ru.nkartyshov.domain.use_case.GetFavoritesUseCase
import ru.nkartyshov.domain.use_case.GetFilmUseCase
import ru.nkartyshov.domain.use_case.SetFavoriteUseCase

sealed interface DetailError {
    data class Request(val failure: FilmRequestFailure) : DetailError
    data object FavoritesRead : DetailError
    data object FavoritesUpdate : DetailError
}

sealed interface DetailState {

    data object Loading : DetailState

    data class Data(
        val film: Film,
        val favorite: Boolean = false,
        val favoriteUpdating: Boolean = false,
        val favoriteError: DetailError? = null,
    ) : DetailState

    data object NotFound : DetailState

    data class Error(val reason: DetailError) : DetailState
}

class DetailVewModel(
    private val id: String,
    private val getFilmUseCase: GetFilmUseCase,
    getFavoritesUseCase: GetFavoritesUseCase,
    private val setFavoriteUseCase: SetFavoriteUseCase,
) : ViewModel() {

    private val filmState = MutableStateFlow<DetailState>(DetailState.Loading)
    private val favoritesFailed = MutableStateFlow(false)
    private val favorites = getFavoritesUseCase()
        .catch {
            favoritesFailed.value = true
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
    private val updating = MutableStateFlow(false)
    private val favoriteError = MutableStateFlow<DetailError?>(null)

    val state: StateFlow<DetailState> = combine(filmState, favorites, updating, favoriteError, favoritesFailed) {
            current, films, pending, error, failed ->
        if (failed) {
            DetailState.Error(DetailError.FavoritesRead)
        } else if (current is DetailState.Data) {
            if (films == null) DetailState.Loading else current.copy(
                favorite = films.any { it.id == id },
                favoriteUpdating = pending,
                favoriteError = error,
            )
        } else {
            current
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, DetailState.Loading)

    init {
        viewModelScope.launch {
            try {
                val film = getFilmUseCase(id)
                filmState.value = if (film == null) DetailState.NotFound else DetailState.Data(film)
            } catch (e: CancellationException) {
                throw e
            } catch (e: FilmRequestException) {
                filmState.value = DetailState.Error(DetailError.Request(e.failure))
            } catch (e: Exception) {
                filmState.value = DetailState.Error(DetailError.Request(FilmRequestFailure.UNKNOWN))
            }
        }
    }

    fun toggleFavorite() {
        val current = state.value as? DetailState.Data ?: return
        if (updating.value) return
        val actual = favorites.value ?: return
        val target = actual.none { it.id == id }
        updating.value = true
        favoriteError.value = null

        viewModelScope.launch {
            try {
                setFavoriteUseCase(current.film, target)
                combine(favorites, favoritesFailed) { films, failed ->
                    if (failed) error("Не удалось прочитать избранное")
                    films != null && films.any { it.id == id } == target
                }.first { it }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                favoriteError.value = DetailError.FavoritesUpdate
            } finally {
                updating.value = false
            }
        }
    }
}
