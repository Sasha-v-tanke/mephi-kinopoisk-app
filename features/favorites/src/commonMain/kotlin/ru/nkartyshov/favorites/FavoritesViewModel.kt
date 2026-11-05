package ru.nkartyshov.favorites

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface FavoritesState {
    data object Empty : FavoritesState
}

class FavoritesViewModel : ViewModel() {
    private val _state = MutableStateFlow<FavoritesState>(FavoritesState.Empty)

    val state: StateFlow<FavoritesState> = _state.asStateFlow()
}
