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
import com.maintenanceos.app.data.MaintenanceRepository
import com.maintenanceos.app.data.MaintenanceUiState
import com.maintenanceos.app.data.SavingsCategory
import com.maintenanceos.app.ui.components.BentoCard
import com.maintenanceos.app.ui.components.PillBadge
import com.maintenanceos.app.ui.theme.MosColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingsScreen(
    state: MaintenanceUiState,
    onAddDeposit: (String, Long, String) -> Unit,
    onSimulateUpi: () -> Unit,
    onDismissUpi: () -> Unit,
) {
    var selectedGoalForUpi by remember { mutableStateOf(state.savingsGoals.firstOrNull()?.id ?: "") }
    val pendingAmount = state.pendingUpiPromptAmount

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp),
    ) {
        item {
            val totalSaved = state.savingsGoals.sumOf { it.savedAmount }
            BentoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("TOTAL SAVED & INVESTED", color = MosColors.SavingsAmber, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                        Text(
                            text = MaintenanceRepository.formatInr(totalSaved),
                            color = MosColors.OnSurface,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(MosColors.HabitContainer)
                            .clickable(onClick = onSimulateUpi)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            "Test UPI Prompt",
                            color = MosColors.HabitEmerald,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                        )
                    }
                }
            }
        }

        // 25th Reminder Banner
        val unlogged = state.savingsGoals.firstOrNull { !it.savedThisMonth }
        if (unlogged != null) {
            item {
                BentoCard(
                    containerColor = MosColors.SavingsContainer,
                    borderColor = MosColors.SavingsAmber,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("25TH REMINDER", color = MosColors.SavingsAmber, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                            Text(
                                text = "You haven't saved for ${unlogged.name} this month.",
                                color = MosColors.OnSavingsContainer,
                                fontSize = 13.sp,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { onAddDeposit(unlogged.id, unlogged.monthlyTarget ?: 1000L, "MANUAL") },
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MosColors.SavingsAmber, contentColor = MosColors.Surface),
                        ) {
                            Text("+ Log", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        items(state.savingsGoals, key = { it.id }) { goal ->
            val pct = (goal.savedAmount.toFloat() / goal.targetAmount).coerceIn(0f, 1f)
            val accent = when (goal.category) {
                SavingsCategory.NEED_TO_BUY -> MosColors.SavingsAmber
                SavingsCategory.INVESTMENT -> MosColors.HabitEmerald
                SavingsCategory.SAVINGS -> MosColors.HabitCyan
            }
            BentoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PillBadge(
                            goal.category.name.replace('_', ' '),
                            MosColors.SurfaceContainerHighest,
                            accent,
                        )
                        if (!goal.resolutionTag.isNullOrBlank()) {
                            PillBadge("#${goal.resolutionTag}", MosColors.ResolutionContainer, MosColors.OnResolutionContainer)
                        }
                    }
                    Text("${(pct * 100).toInt()}%", color = accent, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                }
                Spacer(Modifier.height(8.dp))
                Text(goal.name, color = MosColors.OnSurface, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "${MaintenanceRepository.formatInr(goal.savedAmount)} / ${MaintenanceRepository.formatInr(goal.targetAmount)}",
                    color = accent,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                )
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { pct },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
                    color = accent,
                    trackColor = MosColors.SurfaceContainerHighest,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (goal.savedThisMonth) "Saved this month ✓" else "Monthly pending",
                        color = MosColors.OnSurfaceMuted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(MosColors.SurfaceContainerHighest)
                            .border(1.dp, MosColors.Outline, RoundedCornerShape(999.dp))
                            .clickable { onAddDeposit(goal.id, 1000L, "MANUAL") }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text("+ ₹1,000", color = MosColors.OnSurface, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    // UPI NotificationListener Bottom Sheet
    if (pendingAmount != null) {
        ModalBottomSheet(
            onDismissRequest = onDismissUpi,
            containerColor = MosColors.SurfaceContainerHigh,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PillBadge(
                    "UPI DEBIT DETECTED · ${MaintenanceRepository.formatInr(pendingAmount)}",
                    MosColors.SavingsContainer,
                    MosColors.SavingsAmber,
                )
                Text(
                    "Add ${MaintenanceRepository.formatInr(pendingAmount)} to a Goal?",
                    color = MosColors.OnSurface,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
                state.savingsGoals.take(3).forEach { g ->
                    val selected = selectedGoalForUpi == g.id
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) MosColors.SavingsContainer else MosColors.SurfaceContainerHighest)
                            .border(
                                1.dp,
                                if (selected) MosColors.SavingsAmber else MosColors.Outline,
                                RoundedCornerShape(16.dp),
                            )
                            .clickable { selectedGoalForUpi = g.id }
                            .padding(14.dp),
                    ) {
                        Text(g.name, color = MosColors.OnSurface, fontWeight = FontWeight.SemiBold)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismissUpi,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text("Ignore", color = MosColors.OnSurfaceVariant)
                    }
                    Button(
                        onClick = { onAddDeposit(selectedGoalForUpi, pendingAmount, "UPI") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MosColors.SavingsAmber, contentColor = MosColors.Surface),
                    ) {
                        Text("Add ${MaintenanceRepository.formatInr(pendingAmount)}", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
