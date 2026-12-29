package com.maintenanceos.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MaintenanceRepositoryTest {
    @Test
    fun `calculates habit completion percentage and auto-combines shopping list`() {
        val state = MaintenanceUiState()
        assertEquals(75, state.habitCompletionPct) // 3 of 4 done

        val eggs = state.shoppingList.find { it.name == "Eggs" }
        assertEquals(6.0, eggs?.totalQuantity ?: 0.0, 0.01) // 3 Tue + 3 Wed
    }

    @Test
    fun `toggling habit updates percentage and adding deposit updates goal`() {
        MaintenanceRepository.toggleHabit("hab-4")
        assertEquals(100, MaintenanceRepository.state.value.habitCompletionPct)

        val before = MaintenanceRepository.state.value.savingsGoals.first { it.id == "goal-camera" }.savedAmount
        MaintenanceRepository.addDeposit("goal-camera", 1000L, "UPI", "Test")
        val after = MaintenanceRepository.state.value.savingsGoals.first { it.id == "goal-camera" }.savedAmount
        assertEquals(before + 1000L, after)
        assertTrue(MaintenanceRepository.state.value.savingsGoals.first { it.id == "goal-camera" }.savedThisMonth)
    }
}
