package ru.nkartyshov.domain

import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {

    suspend fun setFavorite(film: Film, favorite: Boolean)

    fun observeFavorites(): Flow<List<Film>>

    suspend fun getFavoritesPage(offset: Int, limit: Int): List<Film>
}
