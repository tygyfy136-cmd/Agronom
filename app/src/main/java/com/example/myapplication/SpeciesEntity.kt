package com.example.myapplication

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Справочник из 100 популярных комнатных растений (каталог ухода).
 * Данные загружаются из assets/houseplants_100.json при первом запуске.
 */
@Entity(tableName = "species")
data class SpeciesEntity(
    @PrimaryKey val id: Int,
    val name_ru: String,
    val name_en: String,
    val scientific_name: String?,
    val family: String?,
    val origin: String?,
    val light: String?,
    val water: String?,
    val humidity: String?,
    val temp: String?,
    val soil: String?,
    val difficulty: String?,
    val growth: String?,
    val height: String?,
    val toxicity: String?,
    val pet_safe: Boolean = false,
    val water_days: Int = 7,
    // Количество воды (мл) на 1 см³ почвы для данного вида растения
    @ColumnInfo(name = "water_per_cm3", defaultValue = "0.2") val waterPerCm3: Float = 0.2f,
    val fertilize: String?,
    val repot: String?,
    val propagate: String?,
    val issues: String?,
    val tip: String?
)
