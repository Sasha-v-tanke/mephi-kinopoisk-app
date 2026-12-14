package ru.nkartyshov.db

import androidx.room.Dao
import androidx.room.Upsert

@Dao
internal interface FilmDao {

    @Upsert
    suspend fun upsert(film: FilmEntity)
}
