package com.maintenanceos.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maintenanceos.app.data.MaintenanceRepository
import com.maintenanceos.app.data.MaintenanceUiState
import com.maintenanceos.app.data.ShoppingStatus
import com.maintenanceos.app.ui.components.BentoCard
import com.maintenanceos.app.ui.theme.MosColors

@Composable
fun WeeklyReviewScreen(
    state: MaintenanceUiState,
    onSetShoppingStatus: (String, ShoppingStatus) -> Unit,
) {
    var step by remember { mutableIntStateOf(1) }
    var completed by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp),
    ) {
        item {
            BentoCard(borderColor = MosColors.ReviewEmber.copy(alpha = 0.55f)) {
                Text("FRIDAY EVENING RITUAL", color = MosColors.ReviewEmber, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                Text("Weekly Review", color = MosColors.OnSurface, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1 to "1. Recap", 2 to "2. Meals", 3 to "3. List").forEach { (idx, label) ->
                        val active = step == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) MosColors.ReviewEmber else MosColors.SurfaceContainerHighest)
                                .clickable { step = idx }
                                .padding(vertical = 8.dp),
                        ) {
                            Text(
                                text = label,
                                color = if (active) MosColors.Surface else MosColors.OnSurfaceMuted,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp),
                            )
                        }
                    }
                }
            }
        }

        when (step) {
            1 -> item {
                BentoCard {
                    Text("STEP 1 · HABITS & SAVINGS", color = MosColors.HabitEmerald, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("${state.habitCompletionPct}% Today", color = MosColors.OnSurface, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(10.dp))
                    state.savingsGoals.take(3).forEach { g ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(g.name, color = MosColors.OnSurfaceVariant, fontSize = 13.sp)
                            Text(MaintenanceRepository.formatInr(g.savedAmount), color = MosColors.SavingsAmber, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { step = 2 },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MosColors.ReviewEmber, contentColor = MosColors.Surface),
                    ) {
                        Text("Next: Plan Meals →", fontWeight = FontWeight.Bold)
                    }
                }
            }
            2 -> item {
                BentoCard {
                    Text("STEP 2 · NEXT WEEK MEALS", color = MosColors.MealCoral, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("${state.plannedDayMeals.size} days planned", color = MosColors.OnSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { step = 1 }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(999.dp)) {
                            Text("← Back")
                        }
                        Button(
                            onClick = { step = 3 },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MosColors.ReviewEmber, contentColor = MosColors.Surface),
                        ) {
                            Text("Next: List →", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            else -> item {
                BentoCard {
                    Text("STEP 3 · WEEKEND SHOPPING LIST", color = MosColors.MealTangerine, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    Spacer(Modifier.height(8.dp))
                    state.shoppingList.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetShoppingStatus(
                                        item.key,
                                        if (item.status == ShoppingStatus.HAVE_AT_HOME) ShoppingStatus.NEEDED else ShoppingStatus.HAVE_AT_HOME,
                                    )
                                }
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("${item.name} (${item.totalQuantity} ${item.unit})", color = MosColors.OnSurface, fontSize = 13.sp)
                            Text(
                                if (item.status == ShoppingStatus.HAVE_AT_HOME) "HAVE ✓" else "NEED",
                                color = if (item.status == ShoppingStatus.HAVE_AT_HOME) MosColors.HabitEmerald else MosColors.OnSurfaceMuted,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { completed = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MosColors.ReviewEmber, contentColor = MosColors.Surface),
                    ) {
                        Text(if (completed) "Completed & Synced ✓" else "Complete & Sync ✓", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
