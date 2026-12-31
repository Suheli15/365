package com.example

import com.example.data.ComboReason
import com.example.data.CutLookupResult
import com.example.data.SavingsCalculator
import com.example.data.SavingsEntry
import com.example.data.TOTAL_CHALLENGE_NUMBERS
import com.example.data.TOTAL_CHALLENGE_TARGET
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SavingsCalculatorTest {

    @Test
    fun challengeTotalIs66795() {
        val sum = (1..TOTAL_CHALLENGE_NUMBERS).sum()
        assertEquals(TOTAL_CHALLENGE_TARGET, sum)
    }

    @Test
    fun exactMatchWhenNumberIsUncut() {
        val result = SavingsCalculator.lookupAmount(20, emptySet())
        assertTrue(result is CutLookupResult.ExactMatch)
        assertEquals(20, (result as CutLookupResult.ExactMatch).number)
    }

    @Test
    fun suggests299Plus1When300IsAlreadyCut() {
        val result = SavingsCalculator.lookupAmount(300, setOf(300))
        assertTrue(result is CutLookupResult.SuggestedCombination)
        val combo = result as CutLookupResult.SuggestedCombination
        assertEquals(ComboReason.ALREADY_CUT, combo.reason)
        assertEquals(listOf(299, 1), combo.numbers)
        assertEquals(300, combo.numbers.sum())
    }

    @Test
    fun suggestsFewestLargestComboWhenOver365() {
        val result = SavingsCalculator.lookupAmount(500, emptySet())
        assertTrue(result is CutLookupResult.SuggestedCombination)
        val combo = result as CutLookupResult.SuggestedCombination
        assertEquals(ComboReason.OVER_365, combo.reason)
        assertEquals(listOf(365, 135), combo.numbers)
        assertEquals(500, combo.numbers.sum())
    }

    @Test
    fun statsStartEmptyAtZeroSaved() {
        val stats = SavingsCalculator.computeStats(emptyList())
        assertEquals(0, stats.totalSaved)
        assertEquals(TOTAL_CHALLENGE_TARGET, stats.remainingAmount)
        assertEquals(0, stats.cutCount)
        assertEquals(TOTAL_CHALLENGE_NUMBERS, stats.remainingCount)
        assertEquals(0, stats.averageDeposit)
        assertEquals(0f, stats.progressPercent, 0.001f)
    }

    @Test
    fun statsComputeCorrectTotalsAndAverages() {
        val entries = listOf(
            SavingsEntry(id = "20", number = 20L, amount = 20L, cutDateDhaka = "2026-12-30", cutMonthDhaka = "2026-12"),
            SavingsEntry(id = "300", number = 300L, amount = 300L, cutDateDhaka = "2026-12-30", cutMonthDhaka = "2026-12")
        )
        val stats = SavingsCalculator.computeStats(entries)
        assertEquals(320, stats.totalSaved)
        assertEquals(TOTAL_CHALLENGE_TARGET - 320, stats.remainingAmount)
        assertEquals(2, stats.cutCount)
        assertEquals(363, stats.remainingCount)
        assertEquals(160, stats.averageDeposit)
    }

    @Test
    fun impossibleWhenAmountExceedsRemainingTotal() {
        val allBut1And2 = (3..365).toSet()
        val result = SavingsCalculator.lookupAmount(10, allBut1And2)
        assertTrue(result is CutLookupResult.Impossible)
        assertEquals(3, (result as CutLookupResult.Impossible).nearestLower)
    }
}
