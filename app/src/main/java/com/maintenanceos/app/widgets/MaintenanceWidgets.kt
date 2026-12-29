package com.maintenanceos.app.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.maintenanceos.app.data.MaintenanceRepository

private val GlanceBg = Color(0xFF141414)
private val GlanceText = Color(0xFFFFFFFF)
private val GlanceMuted = Color(0xFFA39A92)
private val GlanceEmerald = Color(0xFF10B981)
private val GlanceAmber = Color(0xFFF59E0B)
private val GlanceCoral = Color(0xFFFB7185)

class TodayDialWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = MaintenanceRepository.state.value
        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(GlanceBg)
                    .cornerRadius(24.dp)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("DEC 29", style = TextStyle(color = ColorProvider(GlanceMuted), fontSize = 11.sp))
                Text(
                    "${state.habitCompletionPct}%",
                    style = TextStyle(color = ColorProvider(GlanceEmerald), fontSize = 32.sp, fontWeight = FontWeight.Bold),
                )
                Text("DAY 363 / 365", style = TextStyle(color = ColorProvider(GlanceText), fontSize = 10.sp))
            }
        }
    }
}

class HabitsChecklistWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = MaintenanceRepository.state.value
        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(GlanceBg)
                    .cornerRadius(24.dp)
                    .padding(14.dp),
            ) {
                Text(
                    "TODAY HABITS · ${state.habitCompletionPct}%",
                    style = TextStyle(color = ColorProvider(GlanceEmerald), fontSize = 11.sp, fontWeight = FontWeight.Bold),
                )
                Spacer(GlanceModifier.height(6.dp))
                state.habits.take(3).forEach { h ->
                    val prefix = if (h.completedToday) "✓ " else "○ "
                    Text(
                        "$prefix${h.title} (${h.streakDays}d)",
                        style = TextStyle(color = ColorProvider(GlanceText), fontSize = 13.sp),
                        maxLines = 1,
                    )
                    Spacer(GlanceModifier.height(4.dp))
                }
            }
        }
    }
}

class SavingsGoalWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val goal = MaintenanceRepository.state.value.savingsGoals.firstOrNull()
        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(GlanceBg)
                    .cornerRadius(24.dp)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("SAVINGS GOAL", style = TextStyle(color = ColorProvider(GlanceAmber), fontSize = 10.sp, fontWeight = FontWeight.Bold))
                Text(goal?.name ?: "Camera", style = TextStyle(color = ColorProvider(GlanceText), fontSize = 15.sp, fontWeight = FontWeight.Bold), maxLines = 1)
                Spacer(GlanceModifier.height(4.dp))
                Text(
                    if (goal != null) "${MaintenanceRepository.formatInr(goal.savedAmount)} / ${MaintenanceRepository.formatInr(goal.targetAmount)}" else "—",
                    style = TextStyle(color = ColorProvider(GlanceAmber), fontSize = 12.sp),
                )
            }
        }
    }
}

class FullBentoWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = MaintenanceRepository.state.value
        val goal = state.savingsGoals.firstOrNull()
        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(GlanceBg)
                    .cornerRadius(28.dp)
                    .padding(16.dp),
            ) {
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    Text(
                        "DEC 29 · ${state.habitCompletionPct}% TODAY",
                        style = TextStyle(color = ColorProvider(GlanceEmerald), fontSize = 14.sp, fontWeight = FontWeight.Bold),
                    )
                }
                Spacer(GlanceModifier.height(8.dp))
                state.habits.take(3).forEach { h ->
                    Text(
                        "${if (h.completedToday) "✓" else "○"} ${h.title}",
                        style = TextStyle(color = ColorProvider(GlanceText), fontSize = 13.sp),
                        maxLines = 1,
                    )
                }
                Spacer(GlanceModifier.height(10.dp))
                if (goal != null) {
                    Text(
                        "${goal.name}: ${MaintenanceRepository.formatInr(goal.savedAmount)} / ${MaintenanceRepository.formatInr(goal.targetAmount)}",
                        style = TextStyle(color = ColorProvider(GlanceAmber), fontSize = 12.sp),
                    )
                }
                Spacer(GlanceModifier.height(6.dp))
                Text(
                    "Macro Target: ${state.macroTargets.calories} kcal · ${state.macroTargets.proteinG}g P",
                    style = TextStyle(color = ColorProvider(GlanceCoral), fontSize = 11.sp),
                )
            }
        }
    }
}

class TodayDialWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodayDialWidget()
}

class HabitsChecklistWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HabitsChecklistWidget()
}

class SavingsGoalWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SavingsGoalWidget()
}

class FullBentoWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = FullBentoWidget()
}
