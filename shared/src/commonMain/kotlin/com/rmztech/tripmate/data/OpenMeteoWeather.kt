package com.rmztech.tripmate.data

import com.rmztech.tripmate.domain.*
import io.ktor.client.HttpClient
import io.ktor.client.request.*
import io.ktor.client.statement.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@Serializable internal data class GeoResponse(val results: List<Geo> = emptyList())
@Serializable internal data class Geo(val name: String, val latitude: Double, val longitude: Double, val country: String = "")
@Serializable internal data class Forecast(val current: Current)
@Serializable internal data class Current(val temperature_2m: Double, val wind_speed_10m: Double, val weather_code: Int, val time: String)
internal class OpenMeteoWeather(private val client: HttpClient) : WeatherRepository {
    private val json = Json { ignoreUnknownKeys = true }
    override suspend fun current(destination: String): WeatherInfo {
        val geo: GeoResponse = json.decodeFromString(client.get("https://geocoding-api.open-meteo.com/v1/search") {
            parameter("name", destination); parameter("count", 1); parameter("language", "en")
        }.bodyAsText())
        val city = geo.results.firstOrNull() ?: error("Destination not found. Try a city name.")
        val forecast: Forecast = json.decodeFromString(client.get("https://api.open-meteo.com/v1/forecast") {
            parameter("latitude", city.latitude); parameter("longitude", city.longitude)
            parameter("current", "temperature_2m,wind_speed_10m,weather_code"); parameter("timezone", "auto")
        }.bodyAsText())
        val w = forecast.current
        val label = when(w.weather_code) { 0 -> "Clear"; 1,2,3 -> "Partly cloudy"; 45,48 -> "Fog"; in 51..67 -> "Rain"; in 71..77 -> "Snow"; in 80..82 -> "Showers"; in 95..99 -> "Thunderstorm"; else -> "Mixed conditions" }
        return WeatherInfo(listOf(city.name, city.country).filter { it.isNotBlank() }.joinToString(", "), w.temperature_2m, w.wind_speed_10m, label, w.time)
    }
}
