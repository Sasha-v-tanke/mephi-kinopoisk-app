package ru.nkartyshov.domain.use_case

import kotlinx.coroutines.test.runTest
import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.FilmPage
import ru.nkartyshov.domain.FilmRepository
import ru.nkartyshov.domain.FilmRequestException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class GetFilmUseCaseTest {

    @Test
    fun delegatesIdAndResult() = runTest {
        val expected = Film("123", "Film", emptyList(), emptyList(), description = "Description")
        val repository = repository { id ->
            assertEquals("123", id)
            expected
        }
        assertEquals(expected, GetFilmUseCaseImpl(repository)("123"))
    }

    @Test
    fun preservesMissingFilm() = runTest {
        assertNull(GetFilmUseCaseImpl(repository { null })("123"))
    }

    @Test
    fun preservesError() = runTest {
        val error = FilmRequestException("Error")
        val result = assertFailsWith<FilmRequestException> {
            GetFilmUseCaseImpl(repository { throw error })("123")
        }
        assertEquals(error, result)
    }

    private fun repository(get: suspend (String) -> Film?): FilmRepository =
        object : FilmRepository {
            override suspend fun getFilms(page: Int): FilmPage = FilmPage(emptyList(), 0)

            override suspend fun getFilm(id: String): Film? = get(id)
        }
}
