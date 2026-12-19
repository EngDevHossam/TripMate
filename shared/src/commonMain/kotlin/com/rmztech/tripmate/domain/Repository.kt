package com.rmztech.tripmate.domain

interface TripRepository {
    fun all(): List<Trip>
    fun save(trip: Trip)
    fun delete(id: String)
    fun getPref(key: String): String?
    fun putPref(key: String, value: String)
}
interface WeatherRepository { suspend fun current(destination: String): WeatherInfo }
