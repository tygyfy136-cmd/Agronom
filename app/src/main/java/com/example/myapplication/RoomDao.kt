package com.example.myapplication // ВАШ ПАКЕТ

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RoomDao {
    @Query("SELECT * FROM rooms")
    fun getAllRooms(): Flow<List<RoomEntity>>
    @Insert
    suspend fun insertRoom(room: RoomEntity)
}