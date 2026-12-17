package com.example.myapplication // ВАШ ПАКЕТ

import java.util.Calendar

// Возвращает множитель потребления воды в зависимости от месяца
fun getSeasonMultiplier(): Float {
    val month = Calendar.getInstance().get(Calendar.MONTH)
    return when (month) {
        Calendar.DECEMBER, Calendar.JANUARY, Calendar.FEBRUARY -> 0.5f // Зима: пьют мало
        Calendar.MARCH, Calendar.APRIL, Calendar.MAY -> 1.0f // Весна: норма
        Calendar.JUNE, Calendar.JULY, Calendar.AUGUST -> 1.5f // Лето: пьют много
        Calendar.SEPTEMBER, Calendar.OCTOBER, Calendar.NOVEMBER -> 0.8f // Осень: чуть меньше
        else -> 1.0f
    }
}

fun getSeasonName(): String {
    val month = Calendar.getInstance().get(Calendar.MONTH)
    return when (month) {
        Calendar.DECEMBER, Calendar.JANUARY, Calendar.FEBRUARY -> "Зима"
        Calendar.MARCH, Calendar.APRIL, Calendar.MAY -> "Весна"
        Calendar.JUNE, Calendar.JULY, Calendar.AUGUST -> "Лето"
        Calendar.SEPTEMBER, Calendar.OCTOBER, Calendar.NOVEMBER -> "Осень"
        else -> "Неизвестно"
    }
}