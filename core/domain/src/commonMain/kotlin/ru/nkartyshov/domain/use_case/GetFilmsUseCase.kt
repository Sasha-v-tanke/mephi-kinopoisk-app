package ru.nkartyshov.domain.use_case

import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.FilmRepository

interface GetFilmsUseCase {

    operator fun invoke(): List<Film>
}

internal class GetFilmsUseCaseIml(
    private val filmRepository: FilmRepository,
) : GetFilmsUseCase {

    override fun invoke(): List<Film> {
        TODO("Not yet implemented")
    }
}