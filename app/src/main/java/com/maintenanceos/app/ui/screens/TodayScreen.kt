package com.maintenanceos.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maintenanceos.app.data.MaintenanceRepository
import com.maintenanceos.app.data.MaintenanceUiState
import com.maintenanceos.app.data.MealSlot
import com.maintenanceos.app.data.MobileTab
import com.maintenanceos.app.ui.components.BentoCard
import com.maintenanceos.app.ui.components.HabitRowItem
import com.maintenanceos.app.ui.components.PillBadge
import com.maintenanceos.app.ui.components.RadialProgressRing
import com.maintenanceos.app.ui.theme.MosColors

@Composable
fun TodayScreen(
    state: MaintenanceUiState,
    onToggleHabit: (String) -> Unit,
    onQuickDeposit: (String, Long) -> Unit,
    onNavigate: (MobileTab) -> Unit,
) {
    val doneCount = state.habits.count { it.completedToday }
    val firstGoal = state.savingsGoals.firstOrNull()
    val mealMap = state.meals.associateBy { it.id }
    val mondayMeals = state.plannedDayMeals[0].orEmpty()
    val totalKcal = mondayMeals.values.mapNotNull { mealMap[it]?.calories }.sum()
    val totalProtein = mondayMeals.values.mapNotNull { mealMap[it]?.proteinG }.sum()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp),
    ) {
        // Hero Telemetry Card
        item {
            BentoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "DEC 29 · LOCAL RESET 00:00",
                            color = MosColors.OnSurfaceMuted,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                        )
                        Text(
                            text = "TODAY",
                            color = MosColors.OnSurface,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(Modifier.height(6.dp))
                        PillBadge("SYNCED · STANDALONE", MosColors.HabitContainer, MosColors.HabitEmerald)
                    }
                    RadialProgressRing(
                        pct = state.habitCompletionPct,
                        subLabel = "$doneCount/${state.habits.size} DONE",
                        size = 86.dp,
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "DAY 363 OF 365",
                        color = MosColors.OnSurfaceVariant,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                    )
                    Text(
                        text = "99% OF 2026",
                        color = MosColors.HabitCyan,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { 0.99f },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
                    color = MosColors.HabitEmerald,
                    trackColor = MosColors.SurfaceContainerHighest,
                )
            }
        }

        // Daily Habits Card
        item {
            BentoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("HABITS", color = MosColors.HabitEmerald, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                        Text("Daily Habits", color = MosColors.OnSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "ALL →",
                        color = MosColors.OnSurfaceMuted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        modifier = Modifier.clickable { onNavigate(MobileTab.HABITS) },
                    )
                }
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.habits.forEach { habit ->
                        val resTag = state.resolutions.find { it.id == habit.resolutionId }?.categoryTag
                        HabitRowItem(
                            title = habit.title,
                            completed = habit.completedToday,
                            streakDays = habit.streakDays,
                            resolutionTag = resTag,
                            onClick = { onToggleHabit(habit.id) },
                        )
                    }
                }
            }
        }

        // Savings Highlight Card
        if (firstGoal != null) {
            item {
                val pct = (firstGoal.savedAmount.toFloat() / firstGoal.targetAmount).coerceIn(0f, 1f)
                BentoCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("SAVINGS & GOALS", color = MosColors.SavingsAmber, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                            Text(firstGoal.name, color = MosColors.OnSurface, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${MaintenanceRepository.formatInr(firstGoal.savedAmount)} / ${MaintenanceRepository.formatInr(firstGoal.targetAmount)}",
                                color = MosColors.SavingsAmber,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(MosColors.SavingsContainer)
                                .clickable { onQuickDeposit(firstGoal.id, 1000L) }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Text(
                                "+ ₹1,000",
                                color = MosColors.OnSavingsContainer,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { pct },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
                        color = MosColors.SavingsAmber,
                        trackColor = MosColors.SurfaceContainerHighest,
                    )
                }
            }
        }

        // Meals & Macros Card
        item {
            val lunch = mealMap[mondayMeals[MealSlot.LUNCH]]
            BentoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("MEALS & MACROS", color = MosColors.MealCoral, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                        Text(lunch?.name ?: "Plan Today's Meals", color = MosColors.OnSurface, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "$totalKcal / ${state.macroTargets.calories} kcal · ${totalProtein}g P",
                            color = MosColors.MealTangerine,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(MosColors.MealContainer)
                            .clickable { onNavigate(MobileTab.MEALS) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text("Shop List", color = MosColors.OnMealContainer, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Friday Review Banner
        item {
            BentoCard(borderColor = MosColors.ReviewEmber.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("WEEKLY RITUAL", color = MosColors.ReviewEmber, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                        Text("Friday Weekly Review", color = MosColors.OnSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(MosColors.ReviewEmber)
                            .clickable { onNavigate(MobileTab.REVIEW) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text("Start", color = MosColors.Surface, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
