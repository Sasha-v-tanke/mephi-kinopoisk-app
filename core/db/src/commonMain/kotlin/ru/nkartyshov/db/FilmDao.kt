package ru.nkartyshov.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
internal abstract class FilmDao {

    @Upsert
    abstract suspend fun upsert(film: FilmEntity)

    @Query("UPDATE films SET favorite = :favorite WHERE id = :id")
    abstract suspend fun setFavorite(id: String, favorite: Boolean): Int

    @Query("SELECT * FROM films WHERE favorite = 1 ORDER BY name, id")
    abstract fun observeFavorites(): Flow<List<FilmEntity>>

    @Query("SELECT * FROM films WHERE favorite = 1 ORDER BY name, id LIMIT :limit OFFSET :offset")
    abstract suspend fun getFavoritesPage(offset: Int, limit: Int): List<FilmEntity>

    @Query("SELECT * FROM films WHERE id = :id")
    abstract suspend fun getFilm(id: String): FilmEntity?

    @Query("SELECT * FROM films WHERE id IN (:ids)")
    abstract suspend fun getFilms(ids: List<String>): List<FilmEntity>

    @Query("SELECT * FROM catalog_pages WHERE page = :page")
    abstract suspend fun getPage(page: Int): CatalogPageEntity?

    @Upsert
    abstract suspend fun upsertPage(page: CatalogPageEntity)

    @Transaction
    open suspend fun readPage(page: Int): StoredCatalogPage? {
        val stored = getPage(page) ?: return null
        val ids = stored.filmIds
        if (ids.isEmpty()) return StoredCatalogPage(emptyList(), stored.totalPages)

        val films = getFilms(ids).associateBy { it.id }
        return StoredCatalogPage(ids.map { films.getValue(it) }, stored.totalPages)
    }

    @Transaction
    open suspend fun savePage(page: Int, films: List<FilmEntity>, totalPages: Int?) {
        films.forEach { mergeFilm(it) }
        upsertPage(CatalogPageEntity(page, films.map { it.id }, totalPages))
    }

    @Transaction
    open suspend fun saveFilm(film: FilmEntity) {
        mergeFilm(film)
    }

    @Transaction
    open suspend fun saveFavorite(film: FilmEntity, favorite: Boolean) {
        if (setFavorite(film.id, favorite) == 0 && favorite) {
            upsert(film.copy(favorite = true))
        }
    }

    private suspend fun mergeFilm(film: FilmEntity) {
        val stored = getFilm(film.id)
        upsert(film.copy(
            favorite = stored?.favorite ?: false,
            description = film.description ?: stored?.description,
        ))
    }
}
