package com.rmztech.tripmate
import com.rmztech.tripmate.domain.*
import kotlin.test.*

class TripRulesTest {
    private val t = Trip("1","Escape","Lisbon","2026-12-01","2026-12-05",10000,"EUR",expenses=listOf(Expense("x","Hotel","Stay",2000)))
    @Test fun exactMoney() { assertEquals(1234L,TripRules.money("12.34"));assertEquals(120L,TripRules.money("1.2")) }
    @Test fun badMoneyRejected() { listOf("-1","1.001","NaN","1e2","").forEach { assertFailsWith<IllegalArgumentException>{TripRules.money(it)} } }
    @Test fun budgets() { assertEquals(2000L,t.spentCents);assertEquals(8000L,t.remainingCents) }
    @Test fun dateValidation() { assertFailsWith<IllegalArgumentException>{TripRules.validateTrip("x","y","2026-12-10","2026-12-01","EUR")} }
    @Test fun outsideTripRejected() { assertFailsWith<IllegalArgumentException>{TripRules.validatePlan(t,"Walk","2026-12-06","10:00")} }
    @Test fun timeValidation() { assertFailsWith<IllegalArgumentException>{TripRules.validatePlan(t,"Walk","2026-12-03","25:00")} }
    @Test fun caseInsensitiveSearch() { assertEquals(listOf(t), TripRules.search(listOf(t)," LISBON ")) }
    @Test fun summary() { assertTrue(TripRules.summary(t).contains("Budget: EUR 100.00")) }
}
