package com.example.dreamjournal

import android.content.Context
import android.content.SharedPreferences

class UserPreferences(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences("dream_user_prefs", Context.MODE_PRIVATE)

    fun saveSession(session: UserSession) {
        prefs.edit().apply {
            putString("uid", session.uid)
            putString("email", session.email)
            putString("displayName", session.displayName)
            putBoolean("isAnonymous", session.isAnonymous)
            apply()
        }
    }

    fun getSession(): UserSession {
        val uid = prefs.getString("uid", "guest_user_id") ?: "guest_user_id"
        val email = prefs.getString("email", "guest@dreamjournal.local") ?: "guest@dreamjournal.local"
        val displayName = prefs.getString("displayName", "Guest Explorer") ?: "Guest Explorer"
        val isAnonymous = prefs.getBoolean("isAnonymous", true)
        return UserSession(uid = uid, email = email, displayName = displayName, isAnonymous = isAnonymous)
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
