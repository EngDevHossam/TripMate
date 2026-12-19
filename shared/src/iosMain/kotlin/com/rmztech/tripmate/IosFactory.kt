package com.rmztech.tripmate
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.rmztech.tripmate.data.*
import com.rmztech.tripmate.db.TripDatabase
import com.rmztech.tripmate.presentation.TripStore
import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin
import io.ktor.client.plugins.HttpTimeout

class IosFactory {
    fun create(): TripStore = buildStore(NativeSqliteDriver(TripDatabase.Schema, "tripmate.db"),
        HttpClient(Darwin) { expectSuccess = true; install(HttpTimeout) { requestTimeoutMillis = 15000 } })
}
