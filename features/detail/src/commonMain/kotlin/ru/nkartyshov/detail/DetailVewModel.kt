package ru.nkartyshov.detail

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import ru.nkartyshov.domain.Film

sealed interface DetailState {

    data object Loading : DetailState

    data class Data(val film: Film) : DetailState
}

class DetailVewModel : ViewModel() {

    private val _state = MutableStateFlow(DetailState.Loading)

    val state = _state
}