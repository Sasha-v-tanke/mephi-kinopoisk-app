package ru.nkartyshov.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "films")
internal data class FilmEntity(
    @PrimaryKey val id: String,
    val name: String,
    val genres: List<String>,
    val countries: List<String>,
    val year: Int? = null,
    val ratingKinopoisk: Double? = null,
    val posterUrl: String? = null,
    val description: String? = null,
)
