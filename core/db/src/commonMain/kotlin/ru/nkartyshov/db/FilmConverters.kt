package ru.nkartyshov.db

import androidx.room.TypeConverter
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

internal class FilmConverters {

    private val serializer = ListSerializer(String.serializer())

    @TypeConverter
    fun encode(value: List<String>): String = Json.encodeToString(serializer, value)

    @TypeConverter
    fun decode(value: String): List<String> = Json.decodeFromString(serializer, value)
}
