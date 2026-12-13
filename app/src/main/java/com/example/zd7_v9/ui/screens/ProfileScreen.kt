package com.example.zd7_v9.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.zd7_v9.AuthPrefs

@Composable
fun ProfileScreen(onLogout: () -> Unit) {
    val context = LocalContext.current
    val role = AuthPrefs.getRole(context)

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Профиль пользователя", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Ваша роль: ${role?.displayName ?: "Неизвестно"}")
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = {
            AuthPrefs.logout(context)
            onLogout()
        }) {
            Text("Выйти из аккаунта")
        }
    }
}