package com.maintenanceos.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maintenanceos.app.data.MaintenanceUiState
import com.maintenanceos.app.ui.components.BentoCard
import com.maintenanceos.app.ui.components.HabitRowItem
import com.maintenanceos.app.ui.components.PillBadge
import com.maintenanceos.app.ui.theme.MosColors

@Composable
fun HabitsResolutionsScreen(
    state: MaintenanceUiState,
    onToggleHabit: (String) -> Unit,
    onAddHabit: (String) -> Unit,
    onAddResolution: (String, String) -> Unit,
) {
    var mode by remember { mutableStateOf("HABITS") }
    var newInput by remember { mutableStateOf("") }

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
                listOf("HABITS" to "Habits", "RESOLUTIONS" to "Resolutions").forEach { (key, label) ->
                    val selected = mode == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selected) MosColors.OnSurface else MosColors.SurfaceContainerHigh)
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

        if (mode == "HABITS") {
            item {
                BentoCard {
                    Text("2026 IN DAYS", color = MosColors.HabitEmerald, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                    Text("Consistency Heatmap", color = MosColors.OnSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(4) { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                repeat(14) { col ->
                                    val filled = (row * 14 + col) % 3 != 0
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(if (filled) MosColors.HabitEmerald.copy(alpha = 0.75f) else MosColors.SurfaceContainerHighest),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            items(state.habits, key = { it.id }) { habit ->
                val tag = state.resolutions.find { it.id == habit.resolutionId }?.categoryTag
                HabitRowItem(
                    title = habit.title,
                    completed = habit.completedToday,
                    streakDays = habit.streakDays,
                    resolutionTag = tag,
                    onClick = { onToggleHabit(habit.id) },
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = newInput,
                        onValueChange = { newInput = it },
                        placeholder = { Text("Add daily habit...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = {
                            onAddHabit(newInput)
                            newInput = ""
                        },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MosColors.HabitEmerald, contentColor = MosColors.Surface),
                    ) {
                        Text("Add")
                    }
                }
            }
        } else {
            items(state.resolutions, key = { it.id }) { res ->
                val linkedCount = state.habits.count { it.resolutionId == res.id }
                BentoCard {
                    PillBadge(res.categoryTag, MosColors.ResolutionContainer, MosColors.OnResolutionContainer)
                    Spacer(Modifier.height(8.dp))
                    Text(res.title, color = MosColors.OnSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "$linkedCount linked daily habits",
                        color = MosColors.OnSurfaceMuted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = newInput,
                        onValueChange = { newInput = it },
                        placeholder = { Text("Add 2026 resolution...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = {
                            onAddResolution(newInput, "Personal")
                            newInput = ""
                        },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MosColors.ResolutionViolet, contentColor = MosColors.Surface),
                    ) {
                        Text("Add")
                    }
                }
            }
        }
    }
}
