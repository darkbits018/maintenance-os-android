package com.maintenanceos.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.NumberFormat
import java.util.Locale

data class MaintenanceUiState(
    val isAuthenticated: Boolean = true,
    val userEmail: String = "abhay@maintenance.os",
    val timezone: String = "Asia/Kolkata",
    val activeTab: MobileTab = MobileTab.TODAY,
    val resolutions: List<Resolution> = defaultResolutions(),
    val habits: List<Habit> = defaultHabits(),
    val savingsGoals: List<SavingsGoal> = defaultSavingsGoals(),
    val transactions: List<SavingsTransaction> = defaultTransactions(),
    val meals: List<Meal> = defaultMeals(),
    val plannedDayMeals: Map<Int, Map<MealSlot, String>> = defaultMealPlan(),
    val shoppingStatuses: Map<String, ShoppingStatus> = emptyMap(),
    val macroTargets: MacroTargets = MacroTargets(),
    val upiListenerEnabled: Boolean = true,
    val pendingUpiPromptAmount: Long? = null,
    val savingsReminderEnabled: Boolean = true,
) {
    val habitCompletionPct: Int
        get() = if (habits.isEmpty()) 0 else ((habits.count { it.completedToday } * 100f) / habits.size).toInt()

    val shoppingList: List<ShoppingListItem>
        get() {
            val mealMap = meals.associateBy { it.id }
            val combined = linkedMapOf<String, ShoppingListItem>()
            plannedDayMeals.values.forEach { daySlots ->
                daySlots.values.forEach { mealId ->
                    val meal = mealMap[mealId] ?: return@forEach
                    meal.ingredients.forEach { ing ->
                        val key = "${ing.name.lowercase()}__${ing.unit.lowercase()}"
                        val prev = combined[key]
                        if (prev == null) {
                            combined[key] = ShoppingListItem(
                                key = key,
                                name = ing.name,
                                totalQuantity = ing.quantity,
                                unit = ing.unit,
                                status = shoppingStatuses[key] ?: ShoppingStatus.NEEDED,
                            )
                        } else {
                            combined[key] = prev.copy(totalQuantity = prev.totalQuantity + ing.quantity)
                        }
                    }
                }
            }
            return combined.values.sortedBy { it.name }
        }
}

object MaintenanceRepository {
    private val _state = MutableStateFlow(MaintenanceUiState())
    val state: StateFlow<MaintenanceUiState> = _state.asStateFlow()

    fun setTab(tab: MobileTab) {
        _state.update { it.copy(activeTab = tab) }
    }

    fun signIn(email: String) {
        _state.update { it.copy(isAuthenticated = true, userEmail = email) }
    }

    fun signOut() {
        _state.update { it.copy(isAuthenticated = false) }
    }

    fun toggleHabit(habitId: String) {
        _state.update { s ->
            s.copy(
                habits = s.habits.map { h ->
                    if (h.id == habitId) {
                        val nextDone = !h.completedToday
                        h.copy(
                            completedToday = nextDone,
                            streakDays = if (nextDone) h.streakDays + 1 else maxOf(0, h.streakDays - 1),
                        )
                    } else h
                },
            )
        }
    }

    fun addHabit(title: String, resolutionId: String? = null) {
        if (title.isBlank()) return
        _state.update { s ->
            s.copy(
                habits = s.habits + Habit(
                    title = title.trim(),
                    resolutionId = resolutionId,
                    streakDays = 0,
                    completedToday = false,
                ),
            )
        }
    }

    fun addDeposit(goalId: String, amount: Long, source: String = "MANUAL", note: String = "Quick deposit") {
        _state.update { s ->
            val goal = s.savingsGoals.find { it.id == goalId } ?: return@update s
            s.copy(
                savingsGoals = s.savingsGoals.map { g ->
                    if (g.id == goalId) g.copy(savedAmount = g.savedAmount + amount, savedThisMonth = true) else g
                },
                transactions = listOf(
                    SavingsTransaction(
                        goalName = goal.name,
                        amount = amount,
                        source = source,
                        note = note,
                    ),
                ) + s.transactions,
                pendingUpiPromptAmount = null,
            )
        }
    }

    fun triggerSimulatedUpiPrompt(amount: Long = 1000L) {
        _state.update { it.copy(pendingUpiPromptAmount = amount) }
    }

    fun dismissUpiPrompt() {
        _state.update { it.copy(pendingUpiPromptAmount = null) }
    }

    fun setShoppingStatus(key: String, status: ShoppingStatus) {
        _state.update { s ->
            s.copy(shoppingStatuses = s.shoppingStatuses + (key to status))
        }
    }

    fun assignMeal(dayIndex: Int, slot: MealSlot, mealId: String) {
        _state.update { s ->
            val dayMap = s.plannedDayMeals[dayIndex].orEmpty() + (slot to mealId)
            s.copy(plannedDayMeals = s.plannedDayMeals + (dayIndex to dayMap))
        }
    }

    fun addResolution(title: String, tag: String) {
        if (title.isBlank()) return
        _state.update { s ->
            s.copy(resolutions = s.resolutions + Resolution(title = title.trim(), categoryTag = tag))
        }
    }

    fun setUpiListenerEnabled(enabled: Boolean) {
        _state.update { it.copy(upiListenerEnabled = enabled) }
    }

    fun setSavingsReminderEnabled(enabled: Boolean) {
        _state.update { it.copy(savingsReminderEnabled = enabled) }
    }

    fun formatInr(amount: Long): String {
        val fmt = NumberFormat.getNumberInstance(Locale("en", "IN"))
        return "₹${fmt.format(amount)}"
    }
}

private fun defaultResolutions() = listOf(
    Resolution("res-health", "Run a half marathon & stay under 16% body fat", "Health"),
    Resolution("res-career", "Ship Maintenance OS across Desktop, Web & Android", "Career"),
    Resolution("res-finance", "Build ₹2L emergency fund & automate monthly SIPs", "Finance"),
)

private fun defaultHabits() = listOf(
    Habit("hab-1", "Morning Mobility (15m)", "res-health", 127, 11, true),
    Habit("hab-2", "Deep Work 90m", "res-career", 31, 7, true),
    Habit("hab-3", "Read 20 Pages", "res-career", 127, 18, true),
    Habit("hab-4", "No Refined Sugar", "res-health", 127, 5, false),
)

private fun defaultSavingsGoals() = listOf(
    SavingsGoal("goal-camera", "Mirrorless Camera", SavingsCategory.NEED_TO_BUY, 60000, 10000, 5000, false, "Creative"),
    SavingsGoal("goal-sip", "Nifty 50 Index SIP", SavingsCategory.INVESTMENT, 100000, 45000, 10000, true, "Finance"),
    SavingsGoal("goal-emergency", "Emergency Fund", SavingsCategory.SAVINGS, 200000, 120000, 10000, true, "Security"),
    SavingsGoal("goal-shoes", "Running Shoes", SavingsCategory.NEED_TO_BUY, 8000, 4500, 2000, false, "Health"),
)

private fun defaultTransactions() = listOf(
    SavingsTransaction("tx-1", "Nifty 50 Index SIP", 5000, "UPI", "Groww Auto-SIP"),
    SavingsTransaction("tx-2", "Emergency Fund", 5000, "MANUAL", "Monthly reserve"),
    SavingsTransaction("tx-3", "Mirrorless Camera", 2500, "MANUAL", "Side fund"),
)

private fun defaultMeals() = listOf(
    Meal(
        "meal-oats", "Protein Oats Bowl", MealSlot.BREAKFAST, 420, 26, 54, 10,
        listOf(MealIngredient("Oats", 50.0, "g"), MealIngredient("Milk", 200.0, "ml"), MealIngredient("Banana", 1.0, "pcs")),
    ),
    Meal(
        "meal-eggs", "Scrambled Eggs & Toast", MealSlot.BREAKFAST, 390, 24, 30, 18,
        listOf(MealIngredient("Eggs", 3.0, "pcs"), MealIngredient("Sourdough", 2.0, "slices")),
    ),
    Meal(
        "meal-chicken", "Grilled Chicken Rice Bowl", MealSlot.LUNCH, 620, 46, 64, 16,
        listOf(MealIngredient("Chicken Breast", 200.0, "g"), MealIngredient("Basmati Rice", 150.0, "g"), MealIngredient("Greek Yogurt", 100.0, "g")),
    ),
    Meal(
        "meal-dal", "Dal Tadka + 2 Roti", MealSlot.DINNER, 510, 22, 72, 14,
        listOf(MealIngredient("Toor Dal", 100.0, "g"), MealIngredient("Wheat Flour", 80.0, "g")),
    ),
)

private fun defaultMealPlan(): Map<Int, Map<MealSlot, String>> = mapOf(
    0 to mapOf(MealSlot.BREAKFAST to "meal-oats", MealSlot.LUNCH to "meal-chicken", MealSlot.DINNER to "meal-dal"),
    1 to mapOf(MealSlot.BREAKFAST to "meal-eggs", MealSlot.LUNCH to "meal-chicken"),
    2 to mapOf(MealSlot.BREAKFAST to "meal-eggs", MealSlot.DINNER to "meal-dal"),
)
