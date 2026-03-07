package com.flip7.scorekeeper.data.db

import androidx.room.TypeConverter
import com.flip7.scorekeeper.data.db.entities.EndReason

class Converters {

    @TypeConverter
    fun fromEndReason(value: EndReason?): String? = value?.name

    @TypeConverter
    fun toEndReason(value: String?): EndReason? =
        value?.let { name -> EndReason.entries.firstOrNull { it.name == name } }
}
