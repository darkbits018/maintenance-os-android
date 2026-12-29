package com.maintenanceos.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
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
import com.maintenanceos.app.ui.components.BentoCard
import com.maintenanceos.app.ui.components.HabitRowItem
import com.maintenanceos.app.ui.components.RadialProgressRing
import com.maintenanceos.app.ui.theme.MosColors

private data class MobileChatMsg(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val cardType: String? = null,
)

@Composable
fun AiAssistantScreen(
    state: MaintenanceUiState,
    onToggleHabit: (String) -> Unit,
    onAddHabit: (String) -> Unit,
    onAddDeposit: (String, Long) -> Unit,
) {
    var input by remember { mutableStateOf("") }
    var messages by remember {
        mutableStateOf(
            listOf(
                MobileChatMsg("m-1", false, "Ask me to add habits, log ₹ deposits, or check today's progress:", "TODAY"),
            ),
        )
    }

    fun send(raw: String) {
        val text = raw.trim()
        if (text.isEmpty()) return
        val userMsg = MobileChatMsg("u-${System.currentTimeMillis()}", true, text)
        val lower = text.lowercase()
        val reply = when {
            lower.contains("add") && (lower.contains("daily") || lower.contains("habit")) -> {
                val title = text.replace(Regex("(?i)add\\s+|\\s+to\\s+daily.*|\\s+to\\s+habit.*"), "").trim()
                onAddHabit(title.ifBlank { "Jogging 10 mins" })
                MobileChatMsg("a-${System.currentTimeMillis()}", false, "Added \"$title\" to daily habits:", "HABITS")
            }
            lower.contains("log") || lower.contains("save") -> {
                val goal = state.savingsGoals.firstOrNull()
                if (goal != null) {
                    onAddDeposit(goal.id, 1000L)
                    MobileChatMsg("a-${System.currentTimeMillis()}", false, "Logged ₹1,000 toward ${goal.name}:", "SAVINGS")
                } else {
                    MobileChatMsg("a-${System.currentTimeMillis()}", false, "No goals found.")
                }
            }
            else -> MobileChatMsg("a-${System.currentTimeMillis()}", false, "Here is your live Today telemetry:", "TODAY")
        }
        messages = messages + userMsg + reply
        input = ""
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(messages, key = { it.id }) { msg ->
                BentoCard(
                    containerColor = if (msg.isUser) MosColors.SurfaceContainerHighest else MosColors.SurfaceContainer,
                ) {
                    Text(
                        text = if (msg.isUser) "YOU" else "MAINTENANCE OS AI",
                        color = MosColors.OnSurfaceMuted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(msg.text, color = MosColors.OnSurface, fontSize = 14.sp)

                    if (msg.cardType == "TODAY") {
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            RadialProgressRing(state.habitCompletionPct, "TODAY", size = 64.dp)
                            Text("${state.habits.count { it.completedToday }}/${state.habits.size} Habits Done", color = MosColors.HabitEmerald, fontWeight = FontWeight.Bold)
                        }
                    } else if (msg.cardType == "HABITS") {
                        Spacer(Modifier.height(8.dp))
                        state.habits.lastOrNull()?.let { h ->
                            HabitRowItem(h.title, h.completedToday, h.streakDays) { onToggleHabit(h.id) }
                        }
                    } else if (msg.cardType == "SAVINGS") {
                        Spacer(Modifier.height(8.dp))
                        state.savingsGoals.firstOrNull()?.let { g ->
                            Text(
                                "${g.name} — ${MaintenanceRepository.formatInr(g.savedAmount)} / ${MaintenanceRepository.formatInr(g.targetAmount)}",
                                color = MosColors.SavingsAmber,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("Add jogging 10 mins to daily task", "Log ₹1,000 to Camera", "Show today progress")) { chip ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(MosColors.SurfaceContainer)
                        .border(1.dp, MosColors.Outline, RoundedCornerShape(999.dp))
                        .clickable { send(chip) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(chip, color = MosColors.OnSurfaceVariant, fontSize = 12.sp)
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Ask AI...") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MosColors.ReviewEmber)
                    .clickable { send(input) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Send", tint = MosColors.Surface)
            }
        }
    }
}
