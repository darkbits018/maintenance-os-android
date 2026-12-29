package com.maintenanceos.app.widgets

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.maintenanceos.app.MainActivity
import com.maintenanceos.app.data.MaintenanceRepository
import kotlin.math.roundToInt

private val BgOuter = Color(0xFF0E0B0A)
private val BgCard = Color(0xFF171413)
private val BgCardElevated = Color(0xFF211C1A)
private val BorderTrack = Color(0xFF2B2624)
private val TextPrimary = Color(0xFFFFFFFF)
private val TextVariant = Color(0xFFCFC7C0)
private val TextMuted = Color(0xFFA39A92)

private val Emerald = Color(0xFF10B981)
private val EmeraldContainer = Color(0xFF003824)
private val Cyan = Color(0xFF22D3EE)
private val Amber = Color(0xFFF59E0B)
private val AmberContainer = Color(0xFF472A00)
private val Coral = Color(0xFFFB7185)
private val CoralContainer = Color(0xFF3B111A)

private val PARAM_HABIT_ID = ActionParameters.Key<String>("habit_id")
private val PARAM_GOAL_ID = ActionParameters.Key<String>("goal_id")

class ToggleHabitAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val habitId = parameters[PARAM_HABIT_ID] ?: return
        MaintenanceRepository.toggleHabit(habitId)
        updateAllWidgets(context)
    }
}

class AddDepositAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val goalId = parameters[PARAM_GOAL_ID] ?: return
        MaintenanceRepository.addDeposit(goalId, 1000L, "WIDGET", "Home widget +₹1,000")
        updateAllWidgets(context)
    }
}

private suspend fun updateAllWidgets(context: Context) {
    val manager = GlanceAppWidgetManager(context)
    listOf(
        TodayDialWidget(),
        HabitsChecklistWidget(),
        SavingsGoalWidget(),
        FullBentoWidget(),
    ).forEach { widget ->
        manager.getGlanceIds(widget.javaClass).forEach { id ->
            widget.update(context, id)
        }
    }
}

private fun renderRingBitmap(pct: Int, ringColor: Color, sizePx: Int = 220): Bitmap {
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val stroke = sizePx * 0.11f
    val pad = stroke / 2f + 4f
    val rect = RectF(pad, pad, sizePx - pad, sizePx - pad)

    val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = stroke
        color = BorderTrack.toArgb()
        strokeCap = Paint.Cap.ROUND
    }
    val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = stroke
        color = ringColor.toArgb()
        strokeCap = Paint.Cap.ROUND
    }
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = TextPrimary.toArgb()
        textSize = sizePx * 0.27f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    canvas.drawArc(rect, 0f, 360f, false, trackPaint)
    val sweep = (pct.coerceIn(0, 100) / 100f) * 360f
    canvas.drawArc(rect, -90f, sweep, false, arcPaint)

    val textY = sizePx / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
    canvas.drawText("$pct%", sizePx / 2f, textY, textPaint)
    return bmp
}

private fun renderProgressBarBitmap(fraction: Float, fillColor: Color, widthPx: Int = 480, heightPx: Int = 18): Bitmap {
    val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val radius = heightPx / 2f
    val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = BorderTrack.toArgb() }
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillColor.toArgb() }
    canvas.drawRoundRect(RectF(0f, 0f, widthPx.toFloat(), heightPx.toFloat()), radius, radius, trackPaint)
    val fillW = (widthPx * fraction.coerceIn(0.03f, 1f)).roundToInt().toFloat()
    canvas.drawRoundRect(RectF(0f, 0f, fillW, heightPx.toFloat()), radius, radius, fillPaint)
    return bmp
}

@Composable
private fun BentoHabitPill(
    id: String,
    title: String,
    completed: Boolean,
    streak: Int,
) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .background(BgCardElevated)
            .cornerRadius(14.dp)
            .clickable(actionRunCallback<ToggleHabitAction>(actionParametersOf(PARAM_HABIT_ID to id)))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = GlanceModifier
                .size(18.dp)
                .background(if (completed) Emerald else BorderTrack)
                .cornerRadius(99.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (completed) {
                Text("✓", style = TextStyle(color = ColorProvider(BgOuter), fontSize = 11.sp, fontWeight = FontWeight.Bold))
            }
        }
        Spacer(GlanceModifier.width(10.dp))
        Text(
            text = title,
            style = TextStyle(
                color = ColorProvider(if (completed) TextPrimary else TextVariant),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            ),
            maxLines = 1,
            modifier = GlanceModifier.defaultWeight(),
        )
        Text(
            text = "${streak}d",
            style = TextStyle(
                color = ColorProvider(if (completed) Emerald else TextMuted),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
    }
}

class TodayDialWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = MaintenanceRepository.state.value
        val ringBmp = renderRingBitmap(state.habitCompletionPct, Emerald, 200)
        val yearBarBmp = renderProgressBarBitmap(0.99f, Cyan, 320, 14)

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(BgOuter)
                    .cornerRadius(26.dp)
                    .clickable(actionStartActivity<MainActivity>())
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("DEC 29", style = TextStyle(color = ColorProvider(TextPrimary), fontSize = 13.sp, fontWeight = FontWeight.Bold))
                    Spacer(GlanceModifier.defaultWeight())
                    Text("TODAY", style = TextStyle(color = ColorProvider(Emerald), fontSize = 10.sp, fontWeight = FontWeight.Bold))
                }
                Spacer(GlanceModifier.defaultWeight())
                Image(
                    provider = ImageProvider(ringBmp),
                    contentDescription = "Today completion",
                    modifier = GlanceModifier.size(84.dp),
                )
                Spacer(GlanceModifier.defaultWeight())
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    Text("DAY 363/365", style = TextStyle(color = ColorProvider(TextMuted), fontSize = 10.sp))
                    Spacer(GlanceModifier.defaultWeight())
                    Text("99%", style = TextStyle(color = ColorProvider(Cyan), fontSize = 10.sp, fontWeight = FontWeight.Bold))
                }
                Spacer(GlanceModifier.height(4.dp))
                Image(
                    provider = ImageProvider(yearBarBmp),
                    contentDescription = "Year progress",
                    modifier = GlanceModifier.fillMaxWidth().height(6.dp),
                )
            }
        }
    }
}

class HabitsChecklistWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = MaintenanceRepository.state.value
        val doneCount = state.habits.count { it.completedToday }

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(BgOuter)
                    .cornerRadius(26.dp)
                    .padding(14.dp),
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth().clickable(actionStartActivity<MainActivity>()),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("DAILY HABITS", style = TextStyle(color = ColorProvider(Emerald), fontSize = 11.sp, fontWeight = FontWeight.Bold))
                    Spacer(GlanceModifier.defaultWeight())
                    Box(
                        modifier = GlanceModifier.background(EmeraldContainer).cornerRadius(99.dp).padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            "$doneCount/${state.habits.size} · ${state.habitCompletionPct}%",
                            style = TextStyle(color = ColorProvider(Emerald), fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        )
                    }
                }
                Spacer(GlanceModifier.height(10.dp))
                Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                    state.habits.take(3).forEachIndexed { idx, h ->
                        BentoHabitPill(h.id, h.title, h.completedToday, h.streakDays)
                        if (idx < 2) Spacer(GlanceModifier.height(6.dp))
                    }
                }
            }
        }
    }
}

class SavingsGoalWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val goal = MaintenanceRepository.state.value.savingsGoals.firstOrNull()
        val pct = if (goal != null && goal.targetAmount > 0) goal.savedAmount.toFloat() / goal.targetAmount else 0f
        val barBmp = renderProgressBarBitmap(pct, Amber, 320, 16)

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(BgOuter)
                    .cornerRadius(26.dp)
                    .clickable(actionStartActivity<MainActivity>())
                    .padding(14.dp),
            ) {
                Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = GlanceModifier.background(AmberContainer).cornerRadius(99.dp).padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text("NEED TO BUY", style = TextStyle(color = ColorProvider(Amber), fontSize = 9.sp, fontWeight = FontWeight.Bold))
                    }
                    Spacer(GlanceModifier.defaultWeight())
                    Text("${(pct * 100).roundToInt()}%", style = TextStyle(color = ColorProvider(Amber), fontSize = 11.sp, fontWeight = FontWeight.Bold))
                }
                Spacer(GlanceModifier.defaultWeight())
                Text(
                    goal?.name ?: "Camera",
                    style = TextStyle(color = ColorProvider(TextPrimary), fontSize = 16.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                )
                Spacer(GlanceModifier.height(2.dp))
                Text(
                    if (goal != null) "${MaintenanceRepository.formatInr(goal.savedAmount)} / ${MaintenanceRepository.formatInr(goal.targetAmount)}" else "—",
                    style = TextStyle(color = ColorProvider(Amber), fontSize = 12.sp, fontWeight = FontWeight.Medium),
                )
                Spacer(GlanceModifier.height(8.dp))
                Image(
                    provider = ImageProvider(barBmp),
                    contentDescription = "Savings progress",
                    modifier = GlanceModifier.fillMaxWidth().height(7.dp),
                )
                Spacer(GlanceModifier.defaultWeight())
                if (goal != null) {
                    Box(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .background(AmberContainer)
                            .cornerRadius(99.dp)
                            .clickable(actionRunCallback<AddDepositAction>(actionParametersOf(PARAM_GOAL_ID to goal.id)))
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("+ ₹1,000", style = TextStyle(color = ColorProvider(Amber), fontSize = 12.sp, fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}

class FullBentoWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = MaintenanceRepository.state.value
        val goal = state.savingsGoals.firstOrNull()
        val ringBmp = renderRingBitmap(state.habitCompletionPct, Emerald, 180)
        val goalPct = if (goal != null && goal.targetAmount > 0) goal.savedAmount.toFloat() / goal.targetAmount else 0f
        val goalBarBmp = renderProgressBarBitmap(goalPct, Amber, 280, 14)
        val macroBarBmp = renderProgressBarBitmap(0.68f, Coral, 280, 14)
        val yearBarBmp = renderProgressBarBitmap(0.99f, Emerald, 560, 14)

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(BgOuter)
                    .cornerRadius(28.dp)
                    .padding(14.dp),
            ) {
                // Hero Telemetry Row
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(BgCard)
                        .cornerRadius(20.dp)
                        .clickable(actionStartActivity<MainActivity>())
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text("TUESDAY · RESET 00:00", style = TextStyle(color = ColorProvider(TextMuted), fontSize = 9.sp))
                        Text("DEC 29", style = TextStyle(color = ColorProvider(TextPrimary), fontSize = 26.sp, fontWeight = FontWeight.Bold))
                        Spacer(GlanceModifier.height(4.dp))
                        Box(
                            modifier = GlanceModifier.background(EmeraldContainer).cornerRadius(99.dp).padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text("LIVE OS", style = TextStyle(color = ColorProvider(Emerald), fontSize = 9.sp, fontWeight = FontWeight.Bold))
                        }
                    }
                    Image(
                        provider = ImageProvider(ringBmp),
                        contentDescription = "Today %",
                        modifier = GlanceModifier.size(72.dp),
                    )
                }

                Spacer(GlanceModifier.height(10.dp))

                // Habits Sub-Card
                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(BgCard)
                        .cornerRadius(20.dp)
                        .padding(12.dp),
                ) {
                    Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("HABITS", style = TextStyle(color = ColorProvider(Emerald), fontSize = 10.sp, fontWeight = FontWeight.Bold))
                        Spacer(GlanceModifier.defaultWeight())
                        Text("${state.habits.count { it.completedToday }}/${state.habits.size} TODAY", style = TextStyle(color = ColorProvider(TextMuted), fontSize = 10.sp))
                    }
                    Spacer(GlanceModifier.height(8.dp))
                    state.habits.take(3).forEachIndexed { idx, h ->
                        BentoHabitPill(h.id, h.title, h.completedToday, h.streakDays)
                        if (idx < 2) Spacer(GlanceModifier.height(6.dp))
                    }
                }

                Spacer(GlanceModifier.height(10.dp))

                // Split Row: Savings + Macros
                Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                    Column(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .fillMaxHeight()
                            .background(BgCard)
                            .cornerRadius(20.dp)
                            .padding(12.dp),
                    ) {
                        Text("SAVINGS", style = TextStyle(color = ColorProvider(Amber), fontSize = 9.sp, fontWeight = FontWeight.Bold))
                        Spacer(GlanceModifier.height(3.dp))
                        Text(goal?.name ?: "Camera", style = TextStyle(color = ColorProvider(TextPrimary), fontSize = 13.sp, fontWeight = FontWeight.Bold), maxLines = 1)
                        Text(
                            if (goal != null) "${MaintenanceRepository.formatInr(goal.savedAmount)} / ${MaintenanceRepository.formatInr(goal.targetAmount)}" else "—",
                            style = TextStyle(color = ColorProvider(Amber), fontSize = 10.sp),
                            maxLines = 1,
                        )
                        Spacer(GlanceModifier.defaultWeight())
                        Image(provider = ImageProvider(goalBarBmp), contentDescription = null, modifier = GlanceModifier.fillMaxWidth().height(6.dp))
                    }

                    Spacer(GlanceModifier.width(10.dp))

                    Column(
                        modifier = GlanceModifier
                            .defaultWeight()
                            .fillMaxHeight()
                            .background(BgCard)
                            .cornerRadius(20.dp)
                            .clickable(actionStartActivity<MainActivity>())
                            .padding(12.dp),
                    ) {
                        Text("MACROS", style = TextStyle(color = ColorProvider(Coral), fontSize = 9.sp, fontWeight = FontWeight.Bold))
                        Spacer(GlanceModifier.height(3.dp))
                        Text("1,510 / ${state.macroTargets.calories}", style = TextStyle(color = ColorProvider(TextPrimary), fontSize = 13.sp, fontWeight = FontWeight.Bold), maxLines = 1)
                        Text("102g / ${state.macroTargets.proteinG}g P", style = TextStyle(color = ColorProvider(Coral), fontSize = 10.sp))
                        Spacer(GlanceModifier.defaultWeight())
                        Image(provider = ImageProvider(macroBarBmp), contentDescription = null, modifier = GlanceModifier.fillMaxWidth().height(6.dp))
                    }
                }

                Spacer(GlanceModifier.height(10.dp))

                // Year Footer
                Column(modifier = GlanceModifier.fillMaxWidth()) {
                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        Text("DAY 363 OF 365", style = TextStyle(color = ColorProvider(TextMuted), fontSize = 10.sp))
                        Spacer(GlanceModifier.defaultWeight())
                        Text("99% OF 2026", style = TextStyle(color = ColorProvider(Cyan), fontSize = 10.sp, fontWeight = FontWeight.Bold))
                    }
                    Spacer(GlanceModifier.height(4.dp))
                    Image(provider = ImageProvider(yearBarBmp), contentDescription = null, modifier = GlanceModifier.fillMaxWidth().height(5.dp))
                }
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
