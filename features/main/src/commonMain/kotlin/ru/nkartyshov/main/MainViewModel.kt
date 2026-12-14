package ru.nkartyshov.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.FilmRequestException
import ru.nkartyshov.domain.FilmRequestFailure
import ru.nkartyshov.domain.use_case.GetFavoritesUseCase
import ru.nkartyshov.domain.use_case.GetFilmsUseCase

sealed interface MainError {
    data class Request(val failure: FilmRequestFailure) : MainError
    data object FavoritesRead : MainError
}

sealed interface MainState {

    data object Loading : MainState

    data class Data(
        val films: List<Film>,
        val favoriteIds: Set<String> = emptySet(),
        val refreshing: Boolean = false,
        val error: MainError? = null,
        val page: Int = 1,
        val totalPages: Int? = null,
        val loadingNextPage: Boolean = false,
        val endReached: Boolean = false,
        val nextPageError: MainError? = null,
    ) : MainState

    data class Error(val reason: MainError) : MainState
}

class MainViewModel(
    private val getFilmsUseCase: GetFilmsUseCase,
    getFavoritesUseCase: GetFavoritesUseCase,
) : ViewModel() {

    private val catalog = MutableStateFlow<MainState>(MainState.Loading)
    private var loadJob: Job? = null

    val state: StateFlow<MainState> = combine(catalog, getFavoritesUseCase()) { current, favorites ->
        if (current is MainState.Data) {
            current.copy(favoriteIds = favorites.map { it.id }.toSet())
        } else {
            current
        }
    }.catch {
        emit(MainState.Error(MainError.FavoritesRead))
    }.stateIn(viewModelScope, SharingStarted.Eagerly, MainState.Loading)

    init {
        refresh()
    }

    fun refresh() {
        if (loadJob?.isActive == true) return

        val previous = catalog.value as? MainState.Data
        catalog.value = previous?.copy(refreshing = true, error = null) ?: MainState.Loading
        loadJob = viewModelScope.launch {
            try {
                val result = getFilmsUseCase(1)
                catalog.value = MainState.Data(
                    films = result.films.distinctBy { it.id },
                    totalPages = result.totalPages,
                    endReached = result.totalPages?.let { it <= 1 } ?: result.films.isEmpty(),
                )
            } catch (e: CancellationException) {
                catalog.value = previous ?: MainState.Loading
                throw e
            } catch (e: Exception) {
                val reason = MainError.Request((e as? FilmRequestException)?.failure ?: FilmRequestFailure.UNKNOWN)
                catalog.value = previous?.copy(refreshing = false, error = reason) ?: MainState.Error(reason)
            }
        }
    }

    fun loadNextPage() {
        val previous = catalog.value as? MainState.Data ?: return
        if (loadJob?.isActive == true || previous.refreshing || previous.loadingNextPage || previous.endReached) return

        val page = previous.page + 1
        catalog.value = previous.copy(loadingNextPage = true, nextPageError = null)
        loadJob = viewModelScope.launch {
            try {
                val result = getFilmsUseCase(page)
                val totalPages = result.totalPages ?: previous.totalPages
                catalog.value = previous.copy(
                    films = (previous.films + result.films).distinctBy { it.id },
                    page = page,
                    totalPages = totalPages,
                    loadingNextPage = false,
                    endReached = totalPages?.let { page >= it } ?: result.films.isEmpty(),
                    nextPageError = null,
                )
            } catch (e: CancellationException) {
                catalog.value = previous
                throw e
            } catch (e: Exception) {
                val reason = MainError.Request((e as? FilmRequestException)?.failure ?: FilmRequestFailure.UNKNOWN)
                catalog.value = previous.copy(loadingNextPage = false, nextPageError = reason)
            }
        }
    }
}
