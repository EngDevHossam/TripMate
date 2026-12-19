package com.rmztech.tripmate.presentation

import com.rmztech.tripmate.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.datetime.*
import kotlin.random.Random

interface TripObserver { fun onState(state: TripState) }
class TripSubscription internal constructor(private val job: Job) { fun close() = job.cancel() }

class TripStore internal constructor(
    private val repo: TripRepository, private val weatherRepo: WeatherRepository,
    dispatcher: CoroutineDispatcher = Dispatchers.Main, private val release: () -> Unit = {}
) {
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    private val mutable = MutableStateFlow(TripState())
    val state: StateFlow<TripState> = mutable.asStateFlow()
    init { perform { reload(); mutable.update { it.copy(theme = repo.getPref("theme") ?: "System", onboarded = repo.getPref("onboarded") == "true") } } }
    fun snapshot(): TripState = mutable.value
    fun observe(observer: TripObserver): TripSubscription = TripSubscription(scope.launch { state.collect { observer.onState(it) } })
    private var closed = false
    fun close() { if (!closed) { closed = true; scope.cancel(); release() } }
    fun clearError() { mutable.update { it.copy(error = null) } }
    private fun reload() { mutable.update { it.copy(trips = repo.all().sortedBy { t -> t.start }) } }
    private fun perform(block: () -> Unit): Boolean = try { clearError(); block(); true } catch(e: Exception) { mutable.update { it.copy(error = e.message ?: "Something went wrong.") }; false }
    private fun id() = "${Clock.System.now().toEpochMilliseconds()}-${Random.nextLong()}"
    private fun find(id: String) = mutable.value.trips.firstOrNull { it.id == id } ?: error("Trip no longer exists.")
    private fun update(id: String, transform: (Trip)->Trip): Boolean = perform { repo.save(transform(find(id))); reload() }
    fun search(query: String): List<Trip> = TripRules.search(snapshot().trips, query)
    fun currencies(): List<String> = TripRules.currencies
    fun categories(): List<String> = TripRules.categories
    fun format(cents: Long, currency: String) = TripRules.format(cents, currency)
    fun amount(cents: Long): String = TripRules.format(cents, "").trim()
    fun today(): String = Clock.System.todayIn(TimeZone.currentSystemDefault()).toString()
    fun summary(id: String): String = snapshot().trips.firstOrNull { it.id == id }?.let(TripRules::summary) ?: ""
    fun finishWelcome(demo: Boolean): Boolean = perform {
        if (demo && repo.all().isEmpty()) seed()
        repo.putPref("onboarded", "true")
        reload(); mutable.update { it.copy(onboarded = true) }
    }
    fun setTheme(theme: String): Boolean = perform {
        require(theme in listOf("System", "Light", "Dark")); repo.putPref("theme", theme); mutable.update { it.copy(theme = theme) }
    }
    fun saveTrip(id: String, title: String, destination: String, start: String, end: String, budget: String, currency: String, note: String): Boolean = perform {
        TripRules.validateTrip(title, destination, start, end, currency)
        val cents = TripRules.money(budget)
        val old = if (id.isBlank()) null else find(id)
        require(old == null || old.currency == currency || old.expenses.isEmpty()) { "Remove expenses before changing currency." }
        require(old == null || old.itinerary.all { it.day >= start && it.day <= end }) { "Existing activities fall outside these dates." }
        val trip = old?.let { it.copy(title = title.trim(), destination = destination.trim(), start = start, end = end, budgetCents = cents, currency = currency, note = note.trim(), weather = it.weather.takeIf { _ -> it.destination == destination.trim() }) }
            ?: Trip(this.id(), title.trim(), destination.trim(), start, end, cents, currency, note.trim())
        repo.save(trip); reload()
    }
    fun deleteTrip(id: String): Boolean = perform { repo.delete(id); reload() }
    fun saveActivity(tripId: String, itemId: String, title: String, day: String, time: String, note: String): Boolean = update(tripId) {
        TripRules.validatePlan(it, title, day, time)
        val item = PlanItem(itemId.ifBlank { id() }, title.trim(), day, time, note.trim())
        it.copy(itinerary = (it.itinerary.filterNot { p -> p.id == item.id } + item).sortedWith(compareBy({ p -> p.day }, { p -> p.time })))
    }
    fun removeActivity(tripId: String, itemId: String): Boolean = update(tripId) { it.copy(itinerary = it.itinerary.filterNot { p -> p.id == itemId }) }
    fun addPacking(tripId: String, title: String): Boolean = update(tripId) {
        require(title.isNotBlank()) { "Enter an item name." }
        it.copy(packing = it.packing + PackingItem(id(), title.trim()))
    }
    fun togglePacking(tripId: String, itemId: String): Boolean = update(tripId) { it.copy(packing = it.packing.map { p -> if (p.id == itemId) p.copy(packed = !p.packed) else p }) }
    fun removePacking(tripId: String, itemId: String): Boolean = update(tripId) { it.copy(packing = it.packing.filterNot { p -> p.id == itemId }) }
    fun saveExpense(tripId: String, itemId: String, title: String, category: String, amount: String): Boolean = update(tripId) {
        val cents = TripRules.money(amount)
        require(title.isNotBlank() && cents > 0 && category in TripRules.categories) { "Enter a name, positive amount and category." }
        val item = Expense(itemId.ifBlank { id() }, title.trim(), category, cents)
        it.copy(expenses = it.expenses.filterNot { p -> p.id == item.id } + item)
    }
    fun removeExpense(tripId: String, itemId: String): Boolean = update(tripId) { it.copy(expenses = it.expenses.filterNot { p -> p.id == itemId }) }
    fun loadWeather(tripId: String) {
        if (snapshot().weatherLoadingId != null) return
        val dest = snapshot().trips.firstOrNull { it.id == tripId }?.destination ?: return
        mutable.update { it.copy(weatherLoadingId = tripId, error = null) }
        scope.launch {
            try {
                val weather = weatherRepo.current(dest)
                snapshot().trips.firstOrNull { it.id == tripId && it.destination == dest }?.let { update(tripId) { t -> t.copy(weather = weather) } }
            } catch(e: CancellationException) { throw e }
            catch(e: Exception) { mutable.update { it.copy(error = "Weather unavailable. Try again or check your connection.") } }
            finally { mutable.update { it.copy(weatherLoadingId = null) } }
        }
    }
    private fun seed() {
        val now = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val start = now.plus(10, DateTimeUnit.DAY); val end = start.plus(4, DateTimeUnit.DAY)
        repo.save(Trip(id(), "Lisbon escape", "Lisbon", start.toString(), end.toString(), 120000, "EUR", "Explore the old town and waterfront.",
            listOf(PlanItem(id(), "Explore Alfama", start.toString(), "10:00", "Walk through the old town"), PlanItem(id(), "Riverside sunset", start.plus(1, DateTimeUnit.DAY).toString(), "18:30")),
            listOf(PackingItem(id(), "Passport", true), PackingItem(id(), "Charger"), PackingItem(id(), "Walking shoes")),
            listOf(Expense(id(), "Hotel deposit", "Stay", 24000), Expense(id(), "Airport transfer", "Transport", 3500))))
        val next = now.plus(40, DateTimeUnit.DAY)
        repo.save(Trip(id(), "Weekend in Cairo", "Cairo", next.toString(), next.plus(2, DateTimeUnit.DAY).toString(), 450000, "EGP", "Museums, coffee and city walks."))
    }
}
