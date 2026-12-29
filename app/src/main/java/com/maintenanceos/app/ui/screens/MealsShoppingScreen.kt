package com.maintenanceos.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maintenanceos.app.data.MaintenanceUiState
import com.maintenanceos.app.data.MealSlot
import com.maintenanceos.app.data.ShoppingStatus
import com.maintenanceos.app.ui.components.BentoCard
import com.maintenanceos.app.ui.theme.MosColors

private val DAYS = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

@Composable
fun MealsShoppingScreen(
    state: MaintenanceUiState,
    onAssignMeal: (Int, MealSlot, String) -> Unit,
    onSetShoppingStatus: (String, ShoppingStatus) -> Unit,
) {
    var mode by remember { mutableStateOf("MEALS") }
    var selectedDay by remember { mutableIntStateOf(0) }
    var shopFilter by remember { mutableStateOf<ShoppingStatus?>(null) }

    val mealMap = state.meals.associateBy { it.id }
    val dayPlan = state.plannedDayMeals[selectedDay].orEmpty()
    val dayMeals = dayPlan.values.mapNotNull { mealMap[it] }
    val kcal = dayMeals.sumOf { it.calories }
    val protein = dayMeals.sumOf { it.proteinG }
    val carbs = dayMeals.sumOf { it.carbsG }
    val fat = dayMeals.sumOf { it.fatG }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(999.dp))
                    .background(MosColors.SurfaceContainerHigh)
                    .border(1.dp, MosColors.Outline, RoundedCornerShape(999.dp))
                    .padding(4.dp),
            ) {
                listOf("MEALS" to "Meal Plan & Macros", "SHOP" to "Shopping Mode").forEach { (key, label) ->
                    val selected = mode == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selected) MosColors.MealCoral else MosColors.SurfaceContainerHigh)
                            .clickable { mode = key }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            color = if (selected) MosColors.Surface else MosColors.OnSurfaceVariant,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        if (mode == "MEALS") {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DAYS.size) { idx ->
                        val active = selectedDay == idx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (active) MosColors.MealCoral else MosColors.SurfaceContainer)
                                .border(1.dp, MosColors.Outline, RoundedCornerShape(999.dp))
                                .clickable { selectedDay = idx }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            Text(
                                DAYS[idx],
                                color = if (active) MosColors.Surface else MosColors.OnSurfaceVariant,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }
            }

            item {
                BentoCard {
                    Text("DAILY MACRO TARGETS", color = MosColors.MealCoral, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "$kcal / ${state.macroTargets.calories} kcal · ${protein}g P · ${carbs}g C · ${fat}g F",
                        color = MosColors.OnSurface,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (kcal.toFloat() / state.macroTargets.calories).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
                        color = MosColors.MealCoral,
                        trackColor = MosColors.SurfaceContainerHighest,
                    )
                }
            }

            items(MealSlot.entries) { slot ->
                val assigned = dayPlan[slot]?.let { mealMap[it] }
                BentoCard {
                    Text(slot.name, color = MosColors.MealTangerine, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    Spacer(Modifier.height(4.dp))
                    if (assigned != null) {
                        Text(assigned.name, color = MosColors.OnSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "${assigned.calories} kcal · ${assigned.proteinG}g P · ${assigned.carbsG}g C · ${assigned.fatG}g F",
                            color = MosColors.OnSurfaceMuted,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                        )
                    } else {
                        val candidate = state.meals.firstOrNull { it.slot == slot } ?: state.meals.firstOrNull()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("No meal assigned", color = MosColors.OnSurfaceMuted, fontSize = 13.sp)
                            if (candidate != null) {
                                Text(
                                    text = "+ Assign ${candidate.name}",
                                    color = MosColors.MealCoral,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.clickable { onAssignMeal(selectedDay, slot, candidate.id) },
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val boughtCount = state.shoppingList.count { it.status == ShoppingStatus.BOUGHT }
            item {
                BentoCard {
                    Text("SHOPPING MODE", color = MosColors.MealTangerine, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    Text(
                        "$boughtCount of ${state.shoppingList.size} items bought",
                        color = MosColors.OnSurface,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            null to "All",
                            ShoppingStatus.NEEDED to "To Buy",
                            ShoppingStatus.HAVE_AT_HOME to "Have",
                            ShoppingStatus.BOUGHT to "Bought",
                        ).forEach { (st, lbl) ->
                            val active = shopFilter == st
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (active) MosColors.MealContainer else MosColors.SurfaceContainerHighest)
                                    .clickable { shopFilter = st }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text(lbl, color = MosColors.OnSurface, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            val visibleItems = state.shoppingList.filter { shopFilter == null || it.status == shopFilter }
            items(visibleItems, key = { it.key }) { item ->
                BentoCard(containerColor = MosColors.SurfaceContainerHighest) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                color = MosColors.OnSurface,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = if (item.status == ShoppingStatus.BOUGHT) TextDecoration.LineThrough else TextDecoration.None,
                            )
                            Text(
                                text = "${item.totalQuantity} ${item.unit}",
                                color = MosColors.MealTangerine,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (item.status == ShoppingStatus.HAVE_AT_HOME) MosColors.HabitContainer else MosColors.SurfaceContainer)
                                    .clickable {
                                        onSetShoppingStatus(
                                            item.key,
                                            if (item.status == ShoppingStatus.HAVE_AT_HOME) ShoppingStatus.NEEDED else ShoppingStatus.HAVE_AT_HOME,
                                        )
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Text("Have", color = MosColors.OnSurface, fontSize = 11.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (item.status == ShoppingStatus.BOUGHT) MosColors.MealCoral else MosColors.SurfaceContainer)
                                    .clickable {
                                        onSetShoppingStatus(
                                            item.key,
                                            if (item.status == ShoppingStatus.BOUGHT) ShoppingStatus.NEEDED else ShoppingStatus.BOUGHT,
                                        )
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    "Bought",
                                    color = if (item.status == ShoppingStatus.BOUGHT) MosColors.Surface else MosColors.OnSurface,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
