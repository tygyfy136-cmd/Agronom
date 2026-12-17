package com.example.myapplication

import android.content.Context
import android.content.res.AssetManager
import androidx.room.RoomDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Загружает каталог из 100 растений из assets/houseplants_100.json в Room при первом запуске.
 */
object SpeciesDatabaseSeeder {

    private const val ASSET_NAME = "houseplants_100.json"

    suspend fun seedIfEmpty(database: AppDatabase, context: Context) {
        val dao = database.speciesDao()
        val json = readJsonFromAssets(context, ASSET_NAME) ?: return
        val speciesList = parseSpeciesJson(json)
        // REPLACE обновляет и нормы воды (water_per_cm3) для уже установленных приложений
        dao.insertAllSpecies(speciesList)
    }

    private fun readJsonFromAssets(context: Context, fileName: String): String? {
        return try {
            val am: AssetManager = context.assets
            val inputStream = am.open(fileName)
            BufferedReader(InputStreamReader(inputStream)).use { reader ->
                reader.readText()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun parseSpeciesJson(json: String): List<SpeciesEntity> {
        val root = JSONObject(json)
        val array = root.getJSONArray("plants")
        val list = mutableListOf<SpeciesEntity>()

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(
                SpeciesEntity(
                    id = obj.optInt("id", 0),
                    name_ru = obj.optString("name_ru", ""),
                    name_en = obj.optString("name_en", ""),
                    scientific_name = optStringNullable(obj, "scientific_name"),
                    family = optStringNullable(obj, "family"),
                    origin = optStringNullable(obj, "origin"),
                    light = optStringNullable(obj, "light"),
                    water = optStringNullable(obj, "water"),
                    humidity = optStringNullable(obj, "humidity"),
                    temp = optStringNullable(obj, "temp"),
                    soil = optStringNullable(obj, "soil"),
                    difficulty = optStringNullable(obj, "difficulty"),
                    growth = optStringNullable(obj, "growth"),
                    height = optStringNullable(obj, "height"),
                    toxicity = optStringNullable(obj, "toxicity"),
                    pet_safe = obj.optBoolean("pet_safe", false),
                    water_days = obj.optInt("water_days", 7),
                    waterPerCm3 = obj.optDouble("water_per_cm3", Double.NaN)
                        .takeIf { !it.isNaN() && it > 0.0 }
                        ?.toFloat()
                        ?: estimateWaterPerCm3(obj.optInt("water_days", 7)),
                    fertilize = optStringNullable(obj, "fertilize"),
                    repot = optStringNullable(obj, "repot"),
                    propagate = optStringNullable(obj, "propagate"),
                    issues = optStringNullable(obj, "issues"),
                    tip = optStringNullable(obj, "tip")
                )
            )
        }
        return list
    }

    private fun optStringNullable(obj: JSONObject, key: String): String? {
        return if (obj.isNull(key) || !obj.has(key)) null else obj.optString(key)
    }

    @JvmStatic
    fun seed(database: AppDatabase, context: Context) = run {
        // Сеем в фоновом потоке, чтобы не блокировать UI
        CoroutineScope(Dispatchers.IO).launch {
            seedIfEmpty(database, context)
        }
    }
}
