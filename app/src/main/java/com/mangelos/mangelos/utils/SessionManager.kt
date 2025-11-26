package com.mangelos.mangelos.utils

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("MangelOS_Session", Context.MODE_PRIVATE)

    companion object {
        private const val TOKEN = "TOKEN"
        private const val ROLE = "ROLE"
        private const val USER_ID = "USER_ID"
    }

    fun saveSession(token: String, role: String?, userId: Int?) {
        val editor = prefs.edit()
        editor.putString(TOKEN, token)
        editor.putString(ROLE, role)
        userId?.let { editor.putInt(USER_ID, it) }
        editor.apply()
    }

    fun getToken(): String? = prefs.getString(TOKEN, null)

    fun getRole(): String? = prefs.getString(ROLE, null)

    fun getUserId(): Int? {
        val userId = prefs.getInt(USER_ID, -1)
        return if (userId != -1) userId else null
    }

    fun logout() {
        prefs.edit().clear().apply()
    }
}
