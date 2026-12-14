package ru.nkartyshov.domain

internal class CachedFilmRepository(
    private val remote: FilmRemoteDataSource,
    private val cache: FilmCache,
) : FilmRepository {

    override suspend fun getFilms(page: Int): List<Film> {
        if (page <= 0) throw FilmRequestException("Некорректный номер страницы")

        val films = try {
            remote.getFilms(page)
        } catch (e: FilmRequestException) {
            return cache.getPage(page) ?: throw e
        }

        cache.savePage(page, films)
        return films
    }

    override suspend fun getFilm(id: String): Film? {
        if (id.toIntOrNull()?.let { it > 0 } != true) {
            throw FilmRequestException("Некорректный идентификатор фильма")
        }

        val film = try {
            remote.getFilm(id)
        } catch (e: FilmRequestException) {
            return cache.getFilm(id) ?: throw e
        }

        if (film != null) cache.saveFilm(film)
        return film
    }
}
