package ru.nkartyshov.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.use_case.GetFavoritesPageUseCase

sealed interface FavoritesState {
    data object Loading : FavoritesState

    data class Data(
        val films: List<Film>,
        val loadingNextPage: Boolean = false,
        val endReached: Boolean = false,
        val error: Boolean = false,
        val nextPageError: Boolean = false,
    ) : FavoritesState

    data object Error : FavoritesState
}

class FavoritesViewModel(
    private val getFavoritesPage: GetFavoritesPageUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow<FavoritesState>(FavoritesState.Loading)
    val state: StateFlow<FavoritesState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        if (loadJob?.isActive == true) return
        val previous = _state.value as? FavoritesState.Data
        _state.value = FavoritesState.Loading
        loadJob = viewModelScope.launch {
            try {
                val films = getFavoritesPage(0, PAGE_SIZE)
                _state.value = FavoritesState.Data(films, endReached = films.size < PAGE_SIZE)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = previous?.copy(error = true) ?: FavoritesState.Error
            }
        }
    }

    fun loadNextPage() {
        val previous = _state.value as? FavoritesState.Data ?: return
        if (loadJob?.isActive == true || previous.loadingNextPage || previous.endReached) return
        _state.value = previous.copy(loadingNextPage = true, nextPageError = false)
        loadJob = viewModelScope.launch {
            try {
                val next = getFavoritesPage(previous.films.size, PAGE_SIZE)
                _state.value = previous.copy(
                    films = previous.films + next,
                    endReached = next.size < PAGE_SIZE,
                    nextPageError = false,
                )
            } catch (e: CancellationException) {
                _state.value = previous
                throw e
            } catch (e: Exception) {
                _state.value = previous.copy(nextPageError = true)
            }
        }
    }

    companion object {
        const val PAGE_SIZE = 20
    }
}
