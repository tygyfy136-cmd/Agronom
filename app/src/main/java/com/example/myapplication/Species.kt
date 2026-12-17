package com.example.myapplication

/**
 * Лёгкий профиль ухода, используемый UI для расчётов полива/удобрения/пересадки.
 */
data class SpeciesProfile(
    val name: String,
    val waterRate: Float,      // расход воды в час (0-1)
    val fertilizerRate: Float, // расход удобрения в час
    val waterPerCm3: Float = 0.2f, // количество воды (мл) на 1 см³ почвы
    val youngAgeThresholdMonths: Int = 24,
    val youngRepottingIntervalMonths: Int = 12,
    val matureRepottingIntervalMonths: Int = 24
) {
    /** Норма воды (мл) для горшка заданного объема (в литрах). */
    fun waterNormMl(potVolumeLiters: Float): Float = potVolumeLiters * 1000f * waterPerCm3
}

/**
 * Оценка количества воды на 1 см³ почвы по частоте полива (дней между поливами).
 */
fun estimateWaterPerCm3(waterDays: Int): Float = when (waterDays) {
    in 1..5 -> 0.32f
    in 6..7 -> 0.26f
    in 8..10 -> 0.20f
    in 11..14 -> 0.15f
    in 15..21 -> 0.10f
    in 22..28 -> 0.06f
    else -> 0.05f
}

/**
 * Жёстко заданный fallback, если каталог ещё не загружен из БД.
 */
val AllSpeciesFallback = listOf(
    SpeciesProfile("Кактус", 1f / (30f * 24f), 0.002f, waterPerCm3 = 0.05f, youngAgeThresholdMonths = 36, youngRepottingIntervalMonths = 24, matureRepottingIntervalMonths = 36),
    SpeciesProfile("Сансевиерия", 1f / (21f * 24f), 0.005f, waterPerCm3 = 0.10f, youngAgeThresholdMonths = 24, youngRepottingIntervalMonths = 18, matureRepottingIntervalMonths = 24),
    SpeciesProfile("Фикус", 1f / (10f * 24f), 0.015f, waterPerCm3 = 0.20f, youngAgeThresholdMonths = 24, youngRepottingIntervalMonths = 12, matureRepottingIntervalMonths = 24),
    SpeciesProfile("Монстера", 1f / (10f * 24f), 0.03f, waterPerCm3 = 0.20f, youngAgeThresholdMonths = 24, youngRepottingIntervalMonths = 12, matureRepottingIntervalMonths = 24),
    SpeciesProfile("Орхидея", 1f / (14f * 24f), 0.01f, waterPerCm3 = 0.15f, youngAgeThresholdMonths = 18, youngRepottingIntervalMonths = 18, matureRepottingIntervalMonths = 24)
)

/**
 * Преобразует сущность каталога SpeciesEntity в SpeciesProfile для расчётов UI.
 * waterRate рассчитывается из water_days: чем реже полив, тем ниже расход.
 */
fun SpeciesEntity.toSpeciesProfile(): SpeciesProfile {
    // Шкала должна опустошаться за реальный интервал полива (дни), а не за часы.
    // Лето (×1,5) ускоряет расход, зима (×0,5) замедляет его.
    val waterRate = 1f / (water_days.coerceAtLeast(1) * 24f)

    val fertilizerRate = when (difficulty?.lowercase()) {
        "очень легкая", "легкая" -> 0.008f
        "средняя" -> 0.015f
        "высокая" -> 0.025f
        else -> 0.015f
    }

    val (youngThreshold, youngInterval, matureInterval) = when (growth?.lowercase()) {
        "быстрый" -> Triple(12, 6, 12)
        "средний" -> Triple(24, 12, 24)
        "очень медленный", "медленный" -> Triple(36, 24, 36)
        else -> Triple(24, 12, 24)
    }

    return SpeciesProfile(
        name = name_ru,
        waterRate = waterRate,
        fertilizerRate = fertilizerRate,
        waterPerCm3 = if (waterPerCm3 > 0f) waterPerCm3 else estimateWaterPerCm3(water_days),
        youngAgeThresholdMonths = youngThreshold,
        youngRepottingIntervalMonths = youngInterval,
        matureRepottingIntervalMonths = matureInterval
    )
}

/**
 * Находит профиль по имени в списке сущностей (с fallback на жёсткий список).
 */
fun getSpeciesProfile(name: String, available: List<SpeciesEntity> = emptyList()): SpeciesProfile {
    val found = available.firstOrNull { it.name_ru.equals(name, ignoreCase = true) }
        ?: available.firstOrNull { it.name_en.equals(name, ignoreCase = true) }
    return found?.toSpeciesProfile()
        ?: AllSpeciesFallback.firstOrNull { it.name.equals(name, ignoreCase = true) }
        ?: AllSpeciesFallback.first() // "Неизвестное" по умолчанию
}
