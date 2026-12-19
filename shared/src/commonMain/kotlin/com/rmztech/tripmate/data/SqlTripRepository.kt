package com.rmztech.tripmate.data

import app.cash.sqldelight.db.SqlDriver
import com.rmztech.tripmate.db.TripDatabase
import com.rmztech.tripmate.domain.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString

internal class SqlTripRepository(driver: SqlDriver) : TripRepository {
    private val db = TripDatabase(driver)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    override fun all() = db.ledgerQueries.allTrips().executeAsList().map { json.decodeFromString<Trip>(it) }
    override fun save(trip: Trip) { db.ledgerQueries.upsertTrip(trip.id, json.encodeToString(trip)) }
    override fun delete(id: String) { db.ledgerQueries.deleteTrip(id) }
    override fun getPref(key: String) = db.ledgerQueries.pref(key).executeAsOneOrNull()
    override fun putPref(key: String, value: String) { db.ledgerQueries.putPref(key, value) }
}
