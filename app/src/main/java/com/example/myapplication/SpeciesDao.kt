package com.example.myapplication

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SpeciesDao {

    @Query("SELECT * FROM species ORDER BY id ASC")
    fun getAllSpecies(): Flow<List<SpeciesEntity>>

    @Query("SELECT * FROM species WHERE id = :id LIMIT 1")
    fun getSpeciesById(id: Int): Flow<SpeciesEntity?>

    @Query("""
        SELECT * FROM species
        WHERE name_ru LIKE :query OR name_en LIKE :query OR scientific_name LIKE :query
        ORDER BY id ASC
    """)
    fun searchSpecies(query: String): Flow<List<SpeciesEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpecies(species: SpeciesEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSpecies(species: List<SpeciesEntity>)

    @Query("DELETE FROM species")
    suspend fun clearAllSpecies()
}
