package ru.nkartyshov.domain

enum class FilmRequestFailure {
    INVALID_PAGE,
    INVALID_PAGE_COUNT,
    INVALID_FILM_ID,
    WRONG_FILM,
    MISSING_API_KEY,
    AUTHORIZATION,
    RATE_LIMIT,
    SERVER,
    RESPONSE,
    TIMEOUT,
    SERIALIZATION,
    NETWORK,
    UNKNOWN,
}

class FilmRequestException(
    message: String,
    cause: Throwable? = null,
    val failure: FilmRequestFailure = FilmRequestFailure.UNKNOWN,
) : Exception(message, cause)
