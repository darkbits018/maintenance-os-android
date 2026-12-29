package com.maintenanceos.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maintenanceos.app.data.MaintenanceRepository
import com.maintenanceos.app.data.MobileTab
import com.maintenanceos.app.ui.screens.*
import com.maintenanceos.app.ui.theme.MaintenanceOsTheme
import com.maintenanceos.app.ui.theme.MosColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaintenanceOsTheme {
                MaintenanceOsRoot()
            }
        }
    }
}

@Composable
fun MaintenanceOsRoot() {
    val state by MaintenanceRepository.state.collectAsState()

    if (!state.isAuthenticated) {
        AuthScreen(onSignIn = { MaintenanceRepository.signIn(it) })
        return
    }

    Scaffold(
        containerColor = MosColors.Surface,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MosColors.SurfaceContainerHigh),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.GridView,
                            contentDescription = null,
                            tint = MosColors.HabitEmerald,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        text = "Maintenance OS",
                        color = MosColors.OnSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (state.activeTab == MobileTab.REVIEW) MosColors.ReviewEmber else MosColors.SurfaceContainer)
                            .clickable { MaintenanceRepository.setTab(MobileTab.REVIEW) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            "REVIEW",
                            color = if (state.activeTab == MobileTab.REVIEW) MosColors.Surface else MosColors.ReviewEmber,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    IconButton(
                        onClick = { MaintenanceRepository.setTab(MobileTab.SETTINGS) },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = if (state.activeTab == MobileTab.SETTINGS) MosColors.HabitEmerald else MosColors.OnSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MosColors.SurfaceContainerHigh,
                tonalElevation = 0.dp,
            ) {
                val navItems: List<Triple<MobileTab, String, ImageVector>> = listOf(
                    Triple(MobileTab.TODAY, "Today", Icons.Rounded.Home),
                    Triple(MobileTab.HABITS, "Habits", Icons.Rounded.CheckCircle),
                    Triple(MobileTab.SAVINGS, "Savings", Icons.Rounded.Savings),
                    Triple(MobileTab.MEALS, "Meals", Icons.Rounded.Restaurant),
                    Triple(MobileTab.AI, "AI", Icons.Rounded.AutoAwesome),
                )
                navItems.forEach { (tab, label, icon) ->
                    val selected = state.activeTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { MaintenanceRepository.setTab(tab) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MosColors.HabitEmerald,
                            selectedTextColor = MosColors.HabitEmerald,
                            indicatorColor = MosColors.HabitContainer,
                            unselectedIconColor = MosColors.OnSurfaceMuted,
                            unselectedTextColor = MosColors.OnSurfaceMuted,
                        ),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (state.activeTab) {
                MobileTab.TODAY -> TodayScreen(
                    state = state,
                    onToggleHabit = { MaintenanceRepository.toggleHabit(it) },
                    onQuickDeposit = { id, amt -> MaintenanceRepository.addDeposit(id, amt) },
                    onNavigate = { MaintenanceRepository.setTab(it) },
                )
                MobileTab.HABITS -> HabitsResolutionsScreen(
                    state = state,
                    onToggleHabit = { MaintenanceRepository.toggleHabit(it) },
                    onAddHabit = { MaintenanceRepository.addHabit(it) },
                    onAddResolution = { title, tag -> MaintenanceRepository.addResolution(title, tag) },
                )
                MobileTab.SAVINGS -> SavingsScreen(
                    state = state,
                    onAddDeposit = { id, amt, src -> MaintenanceRepository.addDeposit(id, amt, src) },
                    onSimulateUpi = { MaintenanceRepository.triggerSimulatedUpiPrompt(1000L) },
                    onDismissUpi = { MaintenanceRepository.dismissUpiPrompt() },
                )
                MobileTab.MEALS -> MealsShoppingScreen(
                    state = state,
                    onAssignMeal = { day, slot, mealId -> MaintenanceRepository.assignMeal(day, slot, mealId) },
                    onSetShoppingStatus = { key, st -> MaintenanceRepository.setShoppingStatus(key, st) },
                )
                MobileTab.AI -> AiAssistantScreen(
                    state = state,
                    onToggleHabit = { MaintenanceRepository.toggleHabit(it) },
                    onAddHabit = { MaintenanceRepository.addHabit(it) },
                    onAddDeposit = { id, amt -> MaintenanceRepository.addDeposit(id, amt) },
                )
                MobileTab.REVIEW -> WeeklyReviewScreen(
                    state = state,
                    onSetShoppingStatus = { key, st -> MaintenanceRepository.setShoppingStatus(key, st) },
                )
                MobileTab.SETTINGS -> SettingsScreen(
                    state = state,
                    onToggleUpiListener = { MaintenanceRepository.setUpiListenerEnabled(it) },
                    onToggleSavingsReminder = { MaintenanceRepository.setSavingsReminderEnabled(it) },
                    onSignOut = { MaintenanceRepository.signOut() },
                )
            }
        }
    }
}
