package ru.nkartyshov.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.FilmRequestException
import ru.nkartyshov.domain.use_case.GetFilmUseCase

sealed interface DetailState {

    data object Loading : DetailState

    data class Data(val film: Film) : DetailState

    data object NotFound : DetailState

    data class Error(val message: String) : DetailState
}

class DetailVewModel(
    private val id: String,
    private val getFilmUseCase: GetFilmUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<DetailState>(DetailState.Loading)

    val state: StateFlow<DetailState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val film = getFilmUseCase(id)
                _state.value = if (film == null) DetailState.NotFound else DetailState.Data(film)
            } catch (e: CancellationException) {
                throw e
            } catch (e: FilmRequestException) {
                _state.value = DetailState.Error(e.message ?: "Не удалось загрузить фильм")
            } catch (e: Exception) {
                _state.value = DetailState.Error("Не удалось загрузить фильм")
            }
        }
    }
}
