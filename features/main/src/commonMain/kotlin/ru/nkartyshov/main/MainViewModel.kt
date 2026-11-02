package ru.nkartyshov.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.nkartyshov.domain.Film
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

    val state: StateFlow<MainState> = _state

    init {
        viewModelScope.launch {
            runCatching {
                getFilmsUseCase(1)
            }.onSuccess { list ->
                _state.update { MainState.Data(list) }
            }.onFailure { throwable ->
                _state.update { MainState.Error(throwable.message ?: "Что-то пошло не так") }
            }
        }
    }

    fun onOpenFilm(id: String) {
        // навигация на экран деталей по фильму
    }
}