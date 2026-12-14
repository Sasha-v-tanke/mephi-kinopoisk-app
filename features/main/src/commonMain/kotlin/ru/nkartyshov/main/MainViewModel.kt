package ru.nkartyshov.main

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import ru.nkartyshov.domain.Film

sealed interface MainState {

    data object Loading : MainState

    data class Data(val films: List<Film>) : MainState
}

class MainViewModel : ViewModel() {

    private val _state = MutableStateFlow<MainState>(MainState.Loading)

    val state: StateFlow<MainState> = _state

    fun onOpenFilm(id: String) {
        // навигация на экран деталей по фильму
    }
}