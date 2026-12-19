package com.rmztech.tripmate
import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.rmztech.tripmate.data.*
import com.rmztech.tripmate.db.TripDatabase
import com.rmztech.tripmate.presentation.TripStore
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout

fun createAndroidStore(context: Context): TripStore = buildStore(
    AndroidSqliteDriver(TripDatabase.Schema, context.applicationContext, "tripmate.db"),
    HttpClient(OkHttp) { expectSuccess = true; install(HttpTimeout) { requestTimeoutMillis = 15000; connectTimeoutMillis = 10000 } }
)
