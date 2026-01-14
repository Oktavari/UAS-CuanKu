package com.oktav.cuanku.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("CuanKuPrefs", Context.MODE_PRIVATE)

    fun login(username: String) {
        prefs.edit().putBoolean("isLoggedIn", true).putString("username", username).apply()
    }

    fun logout() {
        prefs.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean("isLoggedIn", false)
    }

    fun getUsername(): String {
        return prefs.getString("username", "") ?: ""
    }
}
