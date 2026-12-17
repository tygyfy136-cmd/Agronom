package com.example.myapplication // ВАШ ПАКЕТ

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "plants")
data class PlantEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val roomId: Int,
    val speciesId: Int? = null, // Ссылка на каталог видов (SpeciesEntity)
    val name: String,
    val imageUri: String? = null,
    val waterLevel: Float,
    val fertilizerLevel: Float,
    val lastWatered: Long = System.currentTimeMillis(),
    val lastFertilized: Long = System.currentTimeMillis(),
    val lastRepottingDate: Long = System.currentTimeMillis(),
    val ageInMonths: Int,
    @ColumnInfo(defaultValue = "1.0") val potVolumeLiters: Float = 1.0f, // Объем горшка в литрах (1 л = 1000 см³)
    val createdAt: Long = System.currentTimeMillis() // НОВОЕ: время добавления растения в приложение
)