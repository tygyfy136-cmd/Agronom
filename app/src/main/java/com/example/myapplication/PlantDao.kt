package com.example.myapplication // ВАШ ПАКЕТ

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PlantDao {
    @Query("SELECT * FROM plants WHERE roomId = :roomId")
    fun getPlantsByRoom(roomId: Int): Flow<List<PlantEntity>>

    @Insert
    suspend fun insertPlant(plant: PlantEntity)
    @Update
    suspend fun updatePlant(plant: PlantEntity)
    @Delete
    suspend fun deletePlant(plant: PlantEntity)
}