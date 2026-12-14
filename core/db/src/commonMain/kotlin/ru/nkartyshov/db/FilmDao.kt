package ru.nkartyshov.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
internal interface FilmDao {

    @Upsert
    suspend fun upsert(film: FilmEntity)

    @Query("UPDATE films SET favorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean): Int

    @Query("SELECT * FROM films WHERE favorite = 1 ORDER BY name, id")
    fun observeFavorites(): Flow<List<FilmEntity>>
}
