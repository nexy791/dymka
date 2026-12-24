package com.ribsky.data.converters

import androidx.room.TypeConverter
import com.squareup.moshi.Moshi

class Converters {

    private val moshi = Moshi.Builder().build()
    private val mapAdapter = moshi.adapter<Map<String, String>>(Map::class.java)
    private val listStringAdapter = moshi.adapter<List<String>>(List::class.java)

    @TypeConverter
    fun fromJson(string: String): Map<String, String> = mapAdapter.fromJson(string)!!

    @TypeConverter
    fun toJson(map: Map<String, String>): String = mapAdapter.toJson(map)

    @TypeConverter
    fun fromJsonList(string: String): List<String> = listStringAdapter.fromJson(string)!!

    @TypeConverter
    fun toJsonList(list: List<String>): String = listStringAdapter.toJson(list)

}
