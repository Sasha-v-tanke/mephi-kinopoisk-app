package ru.nkartyshov.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import ru.nkartyshov.network.di.configureKinopoisk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class KinopoiskApiTest {

    @Test
    fun loadsFilmDetails() = runTest {
        val engine = MockEngine { request ->
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("https://kinopoiskapiunofficial.tech/api/v2.2/films/123", request.url.toString())
            assertEquals("test", request.headers["X-API-KEY"])
            respond(
                content = """{"kinopoiskId":123,"description":"Full description","unknown":true}""",
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }

        val client = HttpClient(engine) { configureKinopoisk("test") }
        try {
            val dto = KinopoiskApiImpl(client).getFilm(123)
            assertEquals(123, dto.kinopoiskId)
            assertEquals("Full description", dto.description)
        } finally {
            client.close()
        }
    }

    @Test
    fun sendsPageAsQueryParameter() = runTest {
        val engine = MockEngine { request ->
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("https://kinopoiskapiunofficial.tech/api/v2.2/films?page=2", request.url.toString())
            assertEquals("2", request.url.parameters["page"])
            assertNull(request.headers["page"])
            respond(
                content = """{"total":21,"totalPages":2,"items":[{"kinopoiskId":123}]}""",
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }

        val client = HttpClient(engine) { configureKinopoisk("test") }
        try {
            val response = KinopoiskApiImpl(client).getFilms(2)
            assertEquals(123, response.items.single().kinopoiskId)
            assertEquals(2, response.totalPages)
        } finally {
            client.close()
        }
    }
}
