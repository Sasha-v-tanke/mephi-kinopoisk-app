package ru.nkartyshov.domain.use_case

import kotlinx.coroutines.flow.Flow
import ru.nkartyshov.domain.FavoritesRepository
import ru.nkartyshov.domain.Film

interface GetFavoritesUseCase {

    operator fun invoke(): Flow<List<Film>>
}

internal class GetFavoritesUseCaseImpl(
    private val favoritesRepository: FavoritesRepository,
) : GetFavoritesUseCase {

    override fun invoke(): Flow<List<Film>> = favoritesRepository.observeFavorites()
}
