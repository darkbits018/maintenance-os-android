package com.maintenanceos.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maintenanceos.app.ui.components.BentoCard
import com.maintenanceos.app.ui.components.PillBadge
import com.maintenanceos.app.ui.theme.MosColors

@Composable
fun AuthScreen(
    onSignIn: (String) -> Unit,
) {
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("abhay@maintenance.os") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MosColors.Surface)
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        BentoCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PillBadge("MAINTENANCE OS", MosColors.HabitContainer, MosColors.HabitEmerald)
                TextButton(onClick = { isSignUp = !isSignUp }) {
                    Text(
                        text = if (isSignUp) "Switch to Sign In" else "Create Account",
                        color = MosColors.OnSurfaceVariant,
                        fontSize = 12.sp,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = if (isSignUp) "START YOUR OS" else "WELCOME BACK",
                color = MosColors.OnSurface,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "Local-first personal OS synced across Phone, Desktop & Web.",
                color = MosColors.OnSurfaceMuted,
                fontSize = 13.sp,
            )

            Spacer(Modifier.height(18.dp))
            Button(
                onClick = { onSignIn(email.ifBlank { "google-user@maintenance.os" }) },
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MosColors.OnSurface,
                    contentColor = MosColors.Surface,
                ),
            ) {
                Text("Continue with Google", fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "OR EMAIL (ARGON2ID)",
                color = MosColors.OnSurfaceMuted,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            if (isSignUp) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "TIMEZONE: ASIA/KOLKATA · MIDNIGHT RESET 00:00",
                    color = MosColors.HabitCyan,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                )
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { onSignIn(email.ifBlank { "abhay@maintenance.os" }) },
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MosColors.HabitEmerald,
                    contentColor = MosColors.Surface,
                ),
            ) {
                Text(
                    if (isSignUp) "Create Account" else "Sign In",
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
