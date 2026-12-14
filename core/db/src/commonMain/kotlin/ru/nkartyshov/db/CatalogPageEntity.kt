package ru.nkartyshov.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "catalog_pages")
internal data class CatalogPageEntity(
    @PrimaryKey val page: Int,
    val filmIds: List<String>,
    val totalPages: Int?,
)

internal data class StoredCatalogPage(
    val films: List<FilmEntity>,
    val totalPages: Int?,
)
