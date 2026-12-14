package ru.nkartyshov.domain.use_case

import ru.nkartyshov.domain.FavoritesRepository
import ru.nkartyshov.domain.Film

interface SetFavoriteUseCase {

    suspend operator fun invoke(film: Film, favorite: Boolean)
}

internal class SetFavoriteUseCaseImpl(
    private val favoritesRepository: FavoritesRepository,
) : SetFavoriteUseCase {

    override suspend fun invoke(film: Film, favorite: Boolean) =
        favoritesRepository.setFavorite(film, favorite)
}
