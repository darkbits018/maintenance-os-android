package com.maintenanceos.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maintenanceos.app.data.MaintenanceUiState
import com.maintenanceos.app.ui.components.BentoCard
import com.maintenanceos.app.ui.components.PillBadge
import com.maintenanceos.app.ui.theme.MosColors

@Composable
fun SettingsScreen(
    state: MaintenanceUiState,
    onToggleUpiListener: (Boolean) -> Unit,
    onToggleSavingsReminder: (Boolean) -> Unit,
    onSignOut: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp),
    ) {
        item {
            BentoCard {
                Text("ANDROID OS INTEGRATIONS", color = MosColors.SavingsAmber, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("UPI / Bank Notification Capture", color = MosColors.OnSurface, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text("Uses NotificationListenerService", color = MosColors.OnSurfaceMuted, fontSize = 12.sp)
                    }
                    Switch(checked = state.upiListenerEnabled, onCheckedChange = onToggleUpiListener)
                }
                Spacer(Modifier.height(8.dp))
                PillBadge("4 NOVA GLANCE WIDGETS READY", MosColors.HabitContainer, MosColors.HabitEmerald)
            }
        }

        item {
            BentoCard {
                Text("LOCAL-FIRST SYNC", color = MosColors.HabitCyan, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                Spacer(Modifier.height(6.dp))
                Text("Account: ${state.userEmail}", color = MosColors.OnSurface, fontSize = 14.sp)
                Text("Timezone: ${state.timezone} (Reset 00:00)", color = MosColors.OnSurfaceMuted, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("25th Savings Nudge", color = MosColors.OnSurface, fontSize = 14.sp)
                    Switch(checked = state.savingsReminderEnabled, onCheckedChange = onToggleSavingsReminder)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = onSignOut, shape = RoundedCornerShape(999.dp)) {
                    Text("Sign Out (Preview Auth)")
                }
            }
        }
    }
}
