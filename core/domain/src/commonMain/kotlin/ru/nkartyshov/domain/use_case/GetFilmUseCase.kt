package ru.nkartyshov.domain.use_case

import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.FilmRepository

interface GetFilmUseCase {

    operator fun invoke(id: String): Film?
}

internal class GetFilmUseCaseImpl(
    private val filmRepository: FilmRepository
) : GetFilmUseCase {

    override fun invoke(id: String): Film? {
        TODO("Not yet implemented")
    }
}
