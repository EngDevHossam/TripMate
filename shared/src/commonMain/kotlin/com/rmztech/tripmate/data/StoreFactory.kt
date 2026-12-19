package com.rmztech.tripmate.data
import app.cash.sqldelight.db.SqlDriver
import com.rmztech.tripmate.presentation.TripStore
import io.ktor.client.HttpClient

internal fun buildStore(driver: SqlDriver, client: HttpClient): TripStore = TripStore(SqlTripRepository(driver), OpenMeteoWeather(client), release = { client.close(); driver.close() })
