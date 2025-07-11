package ru.yandex.buggyweatherapp.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WeatherIconMapper {

    private val dateFormatter = ThreadLocal.withInitial {
        SimpleDateFormat("HH:mm", Locale.getDefault())
    }

    fun formatTimestamp(timestamp: Long): String {
        val date = Date(timestamp * 1000)
        return dateFormatter.get()?.format(date) ?: ""
    }
}