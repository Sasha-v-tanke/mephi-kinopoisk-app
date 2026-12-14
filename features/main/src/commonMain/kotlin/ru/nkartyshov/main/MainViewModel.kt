package ru.nkartyshov.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.FilmRequestException
import ru.nkartyshov.domain.use_case.GetFilmsUseCase

sealed interface MainState {

    data object Loading : MainState

    data class Data(val films: List<Film>) : MainState

    data class Error(val message: String) : MainState
}

class MainViewModel(
    private val getFilmsUseCase: GetFilmsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<MainState>(MainState.Loading)

    val state: StateFlow<MainState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                _state.value = MainState.Data(getFilmsUseCase(1))
            } catch (e: CancellationException) {
                throw e
            } catch (e: FilmRequestException) {
                _state.value = MainState.Error(e.message ?: "Не удалось загрузить фильмы")
            } catch (e: Exception) {
                _state.value = MainState.Error("Не удалось загрузить фильмы")
            }
        }
    }
}
