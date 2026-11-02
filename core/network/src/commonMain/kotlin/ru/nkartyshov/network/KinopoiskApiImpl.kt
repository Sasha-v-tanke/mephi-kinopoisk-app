package ru.nkartyshov.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header

internal interface KinopoiskApi {

    suspend fun getFilms(page: Int): FilmSearchResponseDto

    suspend fun getFilm(id: String): FilmDto?
}

internal class KinopoiskApiImpl(
    private val httpClient: HttpClient
) : KinopoiskApi {

    override suspend  fun getFilms(page: Int): FilmSearchResponseDto =
        httpClient.get("films") {
            header("page", page)
        }.body()

    override suspend  fun getFilm(id: String): FilmDto? {
        TODO("Not yet implemented")
    }
}