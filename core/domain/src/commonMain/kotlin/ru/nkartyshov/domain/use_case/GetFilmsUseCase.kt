package ru.nkartyshov.domain.use_case

import ru.nkartyshov.domain.FilmPage
import ru.nkartyshov.domain.FilmRepository

interface GetFilmsUseCase {

    suspend operator fun invoke(page: Int): FilmPage
}

internal class GetFilmsUseCaseIml(
    private val filmRepository: FilmRepository,
) : GetFilmsUseCase {

    override suspend fun invoke(page: Int): FilmPage =
        filmRepository.getFilms(page)
}
