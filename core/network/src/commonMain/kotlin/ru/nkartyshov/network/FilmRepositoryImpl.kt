package ru.nkartyshov.network

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.FilmPage
import ru.nkartyshov.domain.FilmRemoteDataSource
import ru.nkartyshov.domain.FilmRequestException

internal class FilmRepositoryImpl(
    private val kinopoiskApi: KinopoiskApi
) : FilmRemoteDataSource {

    override suspend fun getFilms(page: Int): FilmPage = request {
        if (page <= 0) throw FilmRequestException("Некорректный номер страницы")

        val response = kinopoiskApi.getFilms(page)
        if (response.totalPages < 0) throw FilmRequestException("Некорректное количество страниц")

        FilmPage(response.items.map { it.toFilm() }, response.totalPages)
    }

    override suspend fun getFilm(id: String): Film? = request {
        val filmId = id.toIntOrNull()?.takeIf { it > 0 }
            ?: throw FilmRequestException("Некорректный идентификатор фильма")

        val response = try {
            kinopoiskApi.getFilm(filmId)
        } catch (e: ClientRequestException) {
            if (e.response.status == HttpStatusCode.NotFound) return@request null
            throw e
        }

        if (response.kinopoiskId != filmId) {
            throw FilmRequestException("Получен другой фильм")
        }

        response.toFilm()
    }

    private suspend fun <T> request(block: suspend () -> T): T =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: FilmRequestException) {
            throw e
        } catch (e: ResponseException) {
            val message = when (e.response.status.value) {
                401, 403 -> "Ошибка авторизации Kinopoisk API"
                429 -> "Превышен лимит запросов"
                in 500..599 -> "Ошибка сервера Kinopoisk"
                else -> "Не удалось получить данные"
            }
            throw FilmRequestException(message, e)
        } catch (e: HttpRequestTimeoutException) {
            throw FilmRequestException("Истекло время ожидания ответа", e)
        } catch (e: SerializationException) {
            throw FilmRequestException("Не удалось прочитать ответ сервера", e)
        } catch (e: Exception) {
            throw FilmRequestException("Не удалось получить данные из Kinopoisk", e)
        }
}
