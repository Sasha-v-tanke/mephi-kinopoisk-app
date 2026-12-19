package ru.nkartyshov.domain.use_case

import ru.nkartyshov.domain.FavoritesRepository
import ru.nkartyshov.domain.Film

interface GetFavoritesPageUseCase {
    suspend operator fun invoke(offset: Int, limit: Int): List<Film>
}

internal class GetFavoritesPageUseCaseImpl(
    private val favoritesRepository: FavoritesRepository,
) : GetFavoritesPageUseCase {
    override suspend fun invoke(offset: Int, limit: Int): List<Film> {
        require(offset >= 0 && limit > 0)
        return favoritesRepository.getFavoritesPage(offset, limit)
    }
}
