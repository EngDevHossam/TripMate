package com.rmztech.tripmate
import com.rmztech.tripmate.data.OpenMeteoWeather
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.*
import io.ktor.http.*
import kotlinx.coroutines.test.runTest
import kotlin.test.*
class WeatherTest {
    @Test fun parsesGeocodingAndForecast() = runTest {
        val client=HttpClient(MockEngine { request ->
            val json=if(request.url.host.startsWith("geocoding")) """{"results":[{"name":"Lisbon","latitude":38.7,"longitude":-9.1,"country":"Portugal"}]}"""
            else """{"current":{"temperature_2m":22.5,"wind_speed_10m":10.0,"weather_code":0,"time":"2026-12-01T12:00"}}"""
            respond(json,HttpStatusCode.OK,headersOf(HttpHeaders.ContentType,"application/json"))
        })
        try { val weather=OpenMeteoWeather(client).current("Lisbon");assertEquals(22.5,weather.temperature);assertEquals("Lisbon, Portugal",weather.place) } finally { client.close() }
    }
}
