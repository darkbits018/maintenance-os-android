package com.maintenanceos.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MaintenanceDarkScheme = darkColorScheme(
    primary = MosColors.HabitEmerald,
    onPrimary = MosColors.Surface,
    background = MosColors.Surface,
    onBackground = MosColors.OnSurface,
    surface = MosColors.SurfaceContainer,
    onSurface = MosColors.OnSurface,
    surfaceVariant = MosColors.SurfaceContainerHighest,
    onSurfaceVariant = MosColors.OnSurfaceVariant,
    outline = MosColors.Outline,
)

@Composable
fun MaintenanceOsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaintenanceDarkScheme,
        content = content,
    )
}
