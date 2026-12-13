package com.example.zd7_v9.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.zd7_v9.AuthPrefs
import com.example.zd7_v9.Role
import com.example.zd7_v9.ui.viewmodel.ManagementViewModel
import kotlinx.coroutines.launch
import android.util.Patterns

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(onLoginSuccess: () -> Unit, viewModel: ManagementViewModel = viewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(Role.STUDENT) }

    // Состояния для ошибок
    var emailError by remember { mutableStateOf<String?>(null) }
    var loginError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    // Функция для проверки почты (стандартная проверка Android)
    fun isValidEmail(text: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(text).matches()
    }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("Вход в систему", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))

        Text("Выберите роль:")
        Column(modifier = Modifier.fillMaxWidth()) {
            Role.values().forEach { role ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    RadioButton(selected = selectedRole == role, onClick = { selectedRole = role; emailError = null; errorMessage = null })
                    Text(role.displayName)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Поле Email (активно только для Министерства)
        OutlinedTextField(
            value = email,
            onValueChange = { email = it; emailError = null },
            label = { Text("Email") },
            enabled = selectedRole == Role.MINISTRY,
            isError = emailError != null,
            supportingText = { emailError?.let { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = login,
            onValueChange = { login = it; loginError = null },
            label = { Text("Логин") },
            isError = loginError != null,
            supportingText = { loginError?.let { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; passwordError = null },
            label = { Text("Пароль") },
            visualTransformation = PasswordVisualTransformation(),
            isError = passwordError != null,
            supportingText = { passwordError?.let { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))

        if (errorMessage != null) {
            Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = {
                // Сброс ошибок
                emailError = null
                loginError = null
                passwordError = null
                errorMessage = null

                // Валидация
                if (login.isBlank()) {
                    loginError = "Введите логин"
                    return@Button
                }
                if (password.isBlank()) {
                    passwordError = "Введите пароль"
                    return@Button
                }
                if (selectedRole == Role.MINISTRY) {
                    if (email.isBlank()) {
                        emailError = "Введите email"
                        return@Button
                    } else if (!isValidEmail(email)) {
                        emailError = "Неверный формат почты (пример: admin@mail.ru)"
                        return@Button
                    }
                }

                isLoading = true
                scope.launch {
                    var isSuccess = false

                    if (selectedRole == Role.MINISTRY) {
                        // Жестко заданная проверка для Админа
                        if (email == "admin@mail.ru" && login == "admin" && password == "123456") {
                            isSuccess = true
                        } else {
                            errorMessage = "Неверные данные Министерства (ожидается admin@mail.ru / admin / 123456)"
                        }
                    } else if (selectedRole == Role.STUDENT) {
                        val student = viewModel.loginStudent(login, password)
                        if (student != null) isSuccess = true else errorMessage = "Студент не найден"
                    } else if (selectedRole == Role.TEACHER) {
                        val teacher = viewModel.loginTeacher(login, password)
                        if (teacher != null) isSuccess = true else errorMessage = "Преподаватель не найден"
                    }

                    if (isSuccess) {
                        AuthPrefs.save(context, selectedRole, email)
                        onLoginSuccess()
                    }
                    isLoading = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp)) else Text("Войти")
        }
    }
}