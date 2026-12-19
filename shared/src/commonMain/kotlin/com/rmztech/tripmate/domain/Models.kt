package com.rmztech.tripmate.domain

import kotlinx.serialization.Serializable

@Serializable
data class PlanItem(val id: String, val title: String, val day: String, val time: String, val note: String = "")
@Serializable
data class PackingItem(val id: String, val title: String, val packed: Boolean = false)
@Serializable
data class Expense(val id: String, val title: String, val category: String, val cents: Long)
@Serializable
data class WeatherInfo(val place: String, val temperature: Double, val wind: Double, val condition: String, val observedAt: String)
@Serializable
data class Trip(
    val id: String, val title: String, val destination: String, val start: String, val end: String,
    val budgetCents: Long, val currency: String, val note: String = "",
    val itinerary: List<PlanItem> = emptyList(), val packing: List<PackingItem> = emptyList(),
    val expenses: List<Expense> = emptyList(), val weather: WeatherInfo? = null
) {
    val spentCents: Long get() = expenses.sumOf { it.cents }
    val remainingCents: Long get() = budgetCents - spentCents
    val packedCount: Int get() = packing.count { it.packed }
}
data class TripState(
    val trips: List<Trip> = emptyList(), val theme: String = "System",
    val error: String? = null, val weatherLoadingId: String? = null,
    val onboarded: Boolean = false
)
