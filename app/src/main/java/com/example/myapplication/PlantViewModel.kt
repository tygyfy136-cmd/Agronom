package com.example.myapplication

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

@OptIn(ExperimentalCoroutinesApi::class)
class PlantViewModel(application: Application) : AndroidViewModel(application) {
    private val plantDao = AppDatabase.getDatabase(application).plantDao()
    private val roomDao = AppDatabase.getDatabase(application).roomDao()
    private val speciesDao = AppDatabase.getDatabase(application).speciesDao()

    // Комнаты
    val rooms: StateFlow<List<RoomEntity>> = roomDao.getAllRooms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Каталог видов (100 растений)
    val species: StateFlow<List<SpeciesEntity>> = speciesDao.getAllSpecies()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentRoomId = MutableStateFlow<Int?>(null)
    val currentRoomId = _currentRoomId.asStateFlow()

    val currentPlants: StateFlow<List<PlantEntity>> = _currentRoomId
        .flatMapLatest { roomId ->
            if (roomId == null) flowOf(emptyList())
            else plantDao.getPlantsByRoom(roomId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectRoom(roomId: Int?) { _currentRoomId.value = roomId }

    fun addRoom(name: String) {
        viewModelScope.launch { roomDao.insertRoom(RoomEntity(name = name)) }
    }

    fun addPlant(
        name: String,
        speciesId: Int?,
        imageUri: String?,
        ageInMonths: Int,
        potVolumeLiters: Float,
        lastRepottingDate: Long
    ) {
        val roomId = _currentRoomId.value ?: return
        viewModelScope.launch {
            plantDao.insertPlant(
                PlantEntity(
                    roomId = roomId,
                    speciesId = speciesId,
                    name = name,
                    imageUri = imageUri,
                    waterLevel = 1.0f,
                    fertilizerLevel = 1.0f,
                    ageInMonths = ageInMonths,
                    potVolumeLiters = potVolumeLiters,
                    lastRepottingDate = lastRepottingDate
                )
            )
        }
    }

    fun updatePlant(plant: PlantEntity) {
        viewModelScope.launch { plantDao.updatePlant(plant) }
    }

    fun deletePlant(plant: PlantEntity) {
        viewModelScope.launch { plantDao.deletePlant(plant) }
    }

    /** Поиск видов по названию (для выпадающего списка при добавлении растения) */
    fun searchSpecies(query: String): List<SpeciesEntity> {
        return species.value.filter {
            it.name_ru.contains(query, ignoreCase = true) ||
                it.name_en.contains(query, ignoreCase = true) ||
                (it.scientific_name != null && it.scientific_name!!.contains(query, ignoreCase = true))
        }
    }

    /** Получить профиль ухода для растения по его имени (из каталога или fallback) */
    fun getSpeciesProfileForPlant(plant: PlantEntity): SpeciesProfile {
        val entity = species.value.firstOrNull { it.id == plant.speciesId }
        return getSpeciesProfile(plant.name, if (entity != null) listOf(entity) else emptyList())
    }
}
