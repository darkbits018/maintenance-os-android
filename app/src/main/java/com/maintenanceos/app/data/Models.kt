package com.maintenanceos.app.data

import java.util.UUID

enum class SavingsCategory { NEED_TO_BUY, INVESTMENT, SAVINGS }
enum class MealSlot { BREAKFAST, LUNCH, DINNER, SNACK }
enum class ShoppingStatus { NEEDED, HAVE_AT_HOME, BOUGHT }
enum class MobileTab { TODAY, HABITS, SAVINGS, MEALS, AI, REVIEW, SETTINGS }

data class Resolution(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val categoryTag: String,
    val year: Int = 2026,
)

data class Habit(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val resolutionId: String? = null,
    /** 7-bit mask: bit 0 = Mon .. bit 6 = Sun. 127 = Every day */
    val scheduledDays: Int = 127,
    val streakDays: Int = 0,
    val completedToday: Boolean = false,
)

data class SavingsGoal(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val category: SavingsCategory,
    val targetAmount: Long,
    val savedAmount: Long,
    val monthlyTarget: Long? = null,
    val savedThisMonth: Boolean = false,
    val resolutionTag: String? = null,
)

data class SavingsTransaction(
    val id: String = UUID.randomUUID().toString(),
    val goalName: String,
    val amount: Long,
    val source: String, // "MANUAL" | "UPI"
    val note: String,
)

data class MealIngredient(
    val name: String,
    val quantity: Double,
    val unit: String,
)

data class Meal(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val slot: MealSlot,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val ingredients: List<MealIngredient>,
)

data class ShoppingListItem(
    val key: String,
    val name: String,
    val totalQuantity: Double,
    val unit: String,
    val status: ShoppingStatus = ShoppingStatus.NEEDED,
)

data class MacroTargets(
    val calories: Int = 2200,
    val proteinG: Int = 150,
    val carbsG: Int = 220,
    val fatG: Int = 70,
)
