package ru.nkartyshov.domain

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class CachedFilmRepositoryTest {

    private val film = Film("1", "Film", emptyList(), emptyList(), description = "Details")

    @Test
    fun fallsBackToStoredPageAndFilm() = runTest {
        val cache = Cache()
        val remote = Remote()
        val repository = CachedFilmRepository(remote, cache)
        assertEquals(FilmPage(listOf(film), 2), repository.getFilms(1))
        assertEquals(film, repository.getFilm("1"))

        remote.failure = FilmRequestException("Offline")
        val restarted = CachedFilmRepository(remote, cache)
        assertEquals(FilmPage(listOf(film), 2), restarted.getFilms(1))
        assertEquals(film, restarted.getFilm("1"))
        assertFailsWith<FilmRequestException> { restarted.getFilms(2) }
    }

    @Test
    fun distinguishesEmptyPageFromMissingPageAndPreservesCancellation() = runTest {
        val cache = Cache()
        val remote = Remote()
        val repository = CachedFilmRepository(remote, cache)
        assertEquals(FilmPage(emptyList(), 2), repository.getFilms(2))
        remote.failure = FilmRequestException("Offline")
        assertEquals(FilmPage(emptyList(), 2), repository.getFilms(2))
        assertFailsWith<FilmRequestException> { repository.getFilms(3) }
        remote.failure = CancellationException()
        assertFailsWith<CancellationException> { repository.getFilms(2) }
    }

    @Test
    fun doesNotReplaceNotFoundWithStaleFilm() = runTest {
        val cache = Cache()
        val remote = Remote()
        val repository = CachedFilmRepository(remote, cache)
        assertEquals(film, repository.getFilm("1"))
        remote.detail = null
        assertNull(repository.getFilm("1"))
    }

    private inner class Remote : FilmRemoteDataSource {
        var failure: Exception? = null
        var detail: Film? = film

        override suspend fun getFilms(page: Int): FilmPage {
            failure?.let { throw it }
            return FilmPage(if (page == 1) listOf(film) else emptyList(), 2)
        }

        override suspend fun getFilm(id: String): Film? {
            failure?.let { throw it }
            return detail
        }
    }

    private class Cache : FilmCache {
        private val pages = mutableMapOf<Int, FilmPage>()
        private val films = mutableMapOf<String, Film>()

        override suspend fun getPage(page: Int): FilmPage? = pages[page]

        override suspend fun savePage(page: Int, films: FilmPage) {
            pages[page] = films
        }

        override suspend fun getFilm(id: String): Film? = films[id]

        override suspend fun saveFilm(film: Film) {
            films[film.id] = film
        }
    }
}
