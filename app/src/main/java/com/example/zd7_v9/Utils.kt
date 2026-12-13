package com.example.zd7_v9

import android.content.Context
import android.util.Patterns

// Роли пользователей
enum class Role(val displayName: String) {
    MINISTRY("Министерство"),
    TEACHER("Преподаватель"),
    STUDENT("Студент")
}

// Работа с SharedPreferences (требование задания)
object AuthPrefs {
    private const val PREFS_NAME = "auth_prefs"
    private const val KEY_ROLE = "user_role"
    private const val KEY_EMAIL = "user_email"
    private const val KEY_LOGGED_IN = "is_logged_in"

    fun save(context: Context, role: Role, email: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_ROLE, role.name)
            .putString(KEY_EMAIL, email)
            .putBoolean(KEY_LOGGED_IN, true)
            .apply()
    }

    fun getRole(context: Context): Role? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val roleName = prefs.getString(KEY_ROLE, null) ?: return null
        return try { Role.valueOf(roleName) } catch (e: Exception) { null }
    }

    fun isLoggedIn(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_LOGGED_IN, false)
    }

    fun logout(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }
}

// Валидация (требование задания)
object Validator {
    fun isValidEmail(email: String): Boolean = Patterns.EMAIL_ADDRESS.matcher(email).matches()
    fun isValidLogin(login: String): Boolean = login.length >= 4
    fun isValidPassword(password: String): Boolean = password.length >= 6 && password.any { it.isDigit() }
}