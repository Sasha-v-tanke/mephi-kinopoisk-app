package ru.nkartyshov.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import ru.nkartyshov.domain.FilmRequestException
import ru.nkartyshov.domain.FilmRequestFailure
import ru.nkartyshov.network.di.configureKinopoisk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class FilmRepositoryTest {

    @Test
    fun returnsPageWithTotalPages() = runTest {
        val client = client(HttpStatusCode.OK, """{"total":21,"totalPages":2,"items":[{"kinopoiskId":123}]}""")
        try {
            val page = FilmRepositoryImpl(KinopoiskApiImpl(client)).getFilms(2)
            assertEquals(2, page.totalPages)
            assertEquals(listOf("123"), page.films.map { it.id })
        } finally {
            client.close()
        }
    }

    @Test
    fun returnsDomainFilm() = runTest {
        val client = client(HttpStatusCode.OK, """{"kinopoiskId":123,"description":"Description"}""")
        try {
            val film = assertNotNull(FilmRepositoryImpl(KinopoiskApiImpl(client)).getFilm("123"))
            assertEquals("123", film.id)
            assertEquals("Description", film.description)
        } finally {
            client.close()
        }
    }

    @Test
    fun returnsNullForNotFound() = runTest {
        val client = client(HttpStatusCode.NotFound)
        try {
            assertNull(FilmRepositoryImpl(KinopoiskApiImpl(client)).getFilm("123"))
        } finally {
            client.close()
        }
    }

    @Test
    fun reportsHttpErrors() = runTest {
        val statuses = mapOf(
            HttpStatusCode.Unauthorized to FilmRequestFailure.AUTHORIZATION,
            HttpStatusCode.Forbidden to FilmRequestFailure.AUTHORIZATION,
            HttpStatusCode.TooManyRequests to FilmRequestFailure.RATE_LIMIT,
            HttpStatusCode.InternalServerError to FilmRequestFailure.SERVER,
        )
        for ((status, failure) in statuses) {
            val client = client(status)
            try {
                val error = assertFailsWith<FilmRequestException> {
                    FilmRepositoryImpl(KinopoiskApiImpl(client)).getFilm("123")
                }
                assertEquals(failure, error.failure)
            } finally {
                client.close()
            }
        }
    }

    @Test
    fun rejectsInvalidIdWithoutRequest() = runTest {
        val engine = MockEngine { error("Unexpected HTTP request") }
        val client = HttpClient(engine) { configureKinopoisk("test") }
        try {
            val repository = FilmRepositoryImpl(KinopoiskApiImpl(client))
            for (id in listOf("", "abc", "0", "-1", "2147483648")) {
                assertFailsWith<FilmRequestException> { repository.getFilm(id) }
            }
            assertEquals(0, engine.requestHistory.size)
        } finally {
            client.close()
        }
    }

    @Test
    fun rejectsMissingApiKeyWithoutRequest() = runTest {
        val engine = MockEngine { error("Unexpected HTTP request") }
        val client = HttpClient(engine) { configureKinopoisk("") }
        try {
            val error = assertFailsWith<FilmRequestException> {
                FilmRepositoryImpl(KinopoiskApiImpl(client)).getFilm("123")
            }
            assertEquals("Не настроен ключ Kinopoisk API", error.message)
            assertEquals(FilmRequestFailure.MISSING_API_KEY, error.failure)
            assertEquals(0, engine.requestHistory.size)
        } finally {
            client.close()
        }
    }

    @Test
    fun rejectsInvalidResponse() = runTest {
        for (body in listOf("not JSON", """{"kinopoiskId":456}""")) {
            val client = client(HttpStatusCode.OK, body)
            try {
                assertFailsWith<FilmRequestException> {
                    FilmRepositoryImpl(KinopoiskApiImpl(client)).getFilm("123")
                }
            } finally {
                client.close()
            }
        }
    }

    @Test
    fun preservesCancellation() = runTest {
        val api = object : KinopoiskApi {
            override suspend fun getFilms(page: Int): FilmSearchResponseDto =
                throw CancellationException()

            override suspend fun getFilm(id: Int): FilmDetailDto =
                throw CancellationException()
        }

        val repository = FilmRepositoryImpl(api)
        assertFailsWith<CancellationException> { repository.getFilm("123") }
        assertFailsWith<CancellationException> { repository.getFilms(1) }
    }

    private fun client(status: HttpStatusCode, body: String = "{}"): HttpClient =
        HttpClient(MockEngine {
            respond(
                content = body,
                status = status,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }) {
            configureKinopoisk("test")
        }
}
