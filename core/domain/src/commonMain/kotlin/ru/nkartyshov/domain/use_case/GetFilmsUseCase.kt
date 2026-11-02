package ru.nkartyshov.domain.use_case

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.FilmRepository

interface GetFilmsUseCase {

    suspend operator fun invoke(page: Int): List<Film>
}

internal class GetFilmsUseCaseIml(
    private val filmRepository: FilmRepository,
) : GetFilmsUseCase {

    override suspend fun invoke(page: Int): List<Film> =
        withContext(Dispatchers.IO) {
            filmRepository.getFilms(page)
        }
}