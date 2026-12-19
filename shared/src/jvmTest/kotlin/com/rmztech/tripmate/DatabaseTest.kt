package com.rmztech.tripmate
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.rmztech.tripmate.db.TripDatabase
import com.rmztech.tripmate.data.SqlTripRepository
import com.rmztech.tripmate.domain.Trip
import kotlin.test.*
class DatabaseTest {
    @Test fun sqliteRoundTrip() {
        val driver=JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        try {
            TripDatabase.Schema.create(driver)
            val repository=SqlTripRepository(driver)
            val trip=Trip("x","Holiday","Lisbon","2026-12-01","2026-12-05",12345,"EUR")
            repository.save(trip);assertEquals(trip,repository.all().single())
            repository.putPref("theme","Dark");assertEquals("Dark",repository.getPref("theme"))
            repository.delete("x");assertTrue(repository.all().isEmpty())
        } finally {driver.close()}
    }
}
