package com.example.zd7_v9

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.zd7_v9.ui.screens.HomeScreen
import com.example.zd7_v9.ui.screens.LoginScreen
import com.example.zd7_v9.ui.screens.ManagementScreen
import com.example.zd7_v9.ui.screens.ProfileScreen
import com.example.zd7_v9.ui.screens.SpecialtyScreen
import com.example.zd7_v9.ui.theme.Zd7_v9Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Zd7_v9Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = androidx.compose.ui.platform.LocalContext.current
    val isLoggedIn = AuthPrefs.isLoggedIn(context)

    val startDestination = if (isLoggedIn) Routes.HOME else Routes.LOGIN

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // Главный экран
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToManagement = {
                    navController.navigate(Routes.MANAGEMENT)
                },
                onNavigateToProfile = {
                    navController.navigate(Routes.PROFILE)
                },
                onUniversityClick = { id ->
                    // Переход на экран специальностей с передачей ID
                    navController.navigate("specialties/$id")
                }
            )
        }

        // Экран Специальностей
        composable("specialties/{universityId}") { backStackEntry ->
            // Получаем ID из аргументов навигации
            val uniId = backStackEntry.arguments?.getString("universityId")?.toLongOrNull() ?: 1L
            SpecialtyScreen(
                universityId = uniId,
                onBack = { navController.popBackStack() }
            )
        }

        // Экран Управления (CRUD)
        composable(Routes.MANAGEMENT) {
            ManagementScreen()
        }

        // Экран Профиля (с кнопкой выхода)
        composable(Routes.PROFILE) {
            ProfileScreen(
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}