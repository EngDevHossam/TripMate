package com.rmztech.tripmate
import com.rmztech.tripmate.domain.*
import com.rmztech.tripmate.presentation.TripStore
import kotlinx.coroutines.test.*
import kotlin.test.*

private class MemoryRepository : TripRepository {
    val data = mutableMapOf<String,Trip>(); val prefs = mutableMapOf<String,String>()
    override fun all() = data.values.toList()
    override fun save(trip:Trip) { data[trip.id]=trip }
    override fun delete(id:String) { data.remove(id) }
    override fun getPref(key:String)=prefs[key]
    override fun putPref(key:String,value:String){prefs[key]=value}
}
private class FakeWeather : WeatherRepository {
    override suspend fun current(destination:String)=WeatherInfo(destination,22.0,5.0,"Clear","2026-12-01T10:00")
}
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class TripStoreTest {
    @Test fun CRUDAndPersistence() = runTest {
        val repo=MemoryRepository()
        val store=TripStore(repo,FakeWeather(),StandardTestDispatcher(testScheduler))
        assertTrue(store.saveTrip("","Holiday","Lisbon","2026-12-01","2026-12-05","100","EUR",""))
        val id=store.snapshot().trips.single().id
        assertTrue(store.saveActivity(id,"","Walk","2026-12-01","12:00",""))
        assertTrue(store.addPacking(id,"Passport"))
        assertTrue(store.togglePacking(id,store.snapshot().trips.single().packing.single().id))
        assertTrue(store.saveExpense(id,"","Food","Food","12.30"))
        assertEquals(8770L,store.snapshot().trips.single().remainingCents)
        assertEquals(1,store.snapshot().trips.single().packedCount)
        store.close()
        val reopened=TripStore(repo,FakeWeather(),StandardTestDispatcher(testScheduler))
        assertEquals(1,reopened.snapshot().trips.single().itinerary.size)
        assertTrue(reopened.deleteTrip(id));assertTrue(reopened.snapshot().trips.isEmpty());reopened.close()
    }
    @Test fun invalidActionLeavesStateUnchanged() = runTest {
        val store=TripStore(MemoryRepository(),FakeWeather(),StandardTestDispatcher(testScheduler))
        assertFalse(store.saveTrip("","", "Lisbon","2026-12-01","2026-12-05","100","EUR",""))
        assertNotNull(store.snapshot().error);assertTrue(store.snapshot().trips.isEmpty());store.close()
    }
    @Test fun weatherUpdatesTripAndStopsLoading() = runTest {
        val store=TripStore(MemoryRepository(),FakeWeather(),StandardTestDispatcher(testScheduler))
        store.saveTrip("","Holiday","Lisbon","2026-12-01","2026-12-05","100","EUR","")
        val id=store.snapshot().trips.single().id
        store.loadWeather(id);assertEquals(id,store.snapshot().weatherLoadingId)
        advanceUntilIdle();assertNull(store.snapshot().weatherLoadingId);assertEquals(22.0,store.snapshot().trips.single().weather?.temperature);store.close()
    }
}
