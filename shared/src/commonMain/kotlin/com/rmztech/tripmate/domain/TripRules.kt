package com.rmztech.tripmate.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

object TripRules {
    val currencies = listOf("USD", "EUR", "GBP", "EGP", "SAR", "AED")
    val categories = listOf("Transport", "Stay", "Food", "Activities", "Other")
    fun money(raw: String): Long {
        val input = raw.trim()
        require(Regex("[0-9]{1,9}(\\.[0-9]{1,2})?").matches(input)) { "Enter a valid amount (up to 2 decimals)." }
        val parts = input.split(".")
        return parts[0].toLong() * 100 + (parts.getOrNull(1)?.padEnd(2, '0')?.toLong() ?: 0)
    }
    fun validateTrip(title: String, destination: String, start: String, end: String, currency: String) {
        require(title.isNotBlank() && destination.isNotBlank()) { "Enter a trip name and destination." }
        val first = date(start); val last = date(end)
        require(last >= first) { "End date must be on or after start date." }
        require(currency in currencies) { "Choose a supported currency." }
    }
    fun date(raw: String): LocalDate = runCatching { LocalDate.parse(raw) }
        .getOrElse { throw IllegalArgumentException("Use YYYY-MM-DD for the date.") }
    fun validatePlan(trip: Trip, title: String, day: String, time: String) {
        require(title.isNotBlank()) { "Enter an activity name." }
        require(date(day) in date(trip.start)..date(trip.end)) { "Activity must be within trip dates." }
        require(Regex("[0-9]{2}:[0-9]{2}").matches(time) && runCatching { LocalTime.parse(time) }.isSuccess) { "Use HH:MM (24-hour time)." }
    }
    fun format(cents: Long, currency: String): String {
        val magnitude = if (cents < 0) -cents else cents
        return "${if (cents < 0) "-" else ""}$currency ${magnitude / 100}.${(magnitude % 100).toString().padStart(2, '0')}"
    }
    fun search(trips: List<Trip>, query: String): List<Trip> = trips.filter {
        it.title.contains(query.trim(), true) || it.destination.contains(query.trim(), true)
    }.sortedBy { it.start }
    fun summary(t: Trip): String = buildString {
        appendLine("${t.title} — ${t.destination}")
        appendLine("${t.start} to ${t.end}")
        appendLine("Budget: ${format(t.budgetCents, t.currency)} • Spent: ${format(t.spentCents, t.currency)}")
        t.itinerary.sortedWith(compareBy({ it.day }, { it.time })).forEach { appendLine("${it.day} ${it.time} — ${it.title}") }
        appendLine("Packed: ${t.packedCount}/${t.packing.size}")
        if (t.note.isNotBlank()) appendLine(t.note)
    }
}
