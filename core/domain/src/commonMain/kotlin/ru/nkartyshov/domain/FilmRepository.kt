package ru.nkartyshov.domain

interface FilmRepository {

    fun loadFilms(): List<Film>

    fun getFilm(id: String): Film?
}

internal class FilmRepositoryImpl : FilmRepository {
    override fun loadFilms(): List<Film> {
        TODO("Not yet implemented")
    }

    override fun getFilm(id: String): Film? {
        TODO("Not yet implemented")
    }
}
