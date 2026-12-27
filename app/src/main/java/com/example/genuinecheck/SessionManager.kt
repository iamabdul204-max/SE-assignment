package com.example.genuinecheck

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("genuine_check_session", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TOKEN = "access_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_FULL_NAME = "full_name"
        private const val KEY_COMPANY_NAME = "company_name"
        private const val KEY_EMAIL = "email"
        private const val KEY_PHONE = "phone"
        private const val KEY_STATUS = "status"
        private const val KEY_REJECTION_REASON = "rejection_reason"
    }

    fun saveSession(
        token: String,
        user: UserDto
    ) {
        prefs.edit().apply {
            putString(KEY_TOKEN, token)
            putString(KEY_USER_ID, user.id)
            putString(KEY_FULL_NAME, user.full_name)
            putString(KEY_COMPANY_NAME, user.company_name)
            putString(KEY_EMAIL, user.email)
            putString(KEY_PHONE, user.phone)
            putString(KEY_STATUS, user.status)
            putString(KEY_REJECTION_REASON, user.rejection_reason)
            apply()
        }
    }

    fun updateStatus(status: String, rejectionReason: String? = null) {
        prefs.edit().apply {
            putString(KEY_STATUS, status)
            putString(KEY_REJECTION_REASON, rejectionReason)
            apply()
        }
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun getAuthHeader(): String? {
        val token = getToken() ?: return null
        return if (token.startsWith("Bearer ")) token else "Bearer $token"
    }

    fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)
    fun getFullName(): String? = prefs.getString(KEY_FULL_NAME, "")
    fun getCompanyName(): String? = prefs.getString(KEY_COMPANY_NAME, "")
    fun getStatus(): String = prefs.getString(KEY_STATUS, "pending") ?: "pending"
    fun getRejectionReason(): String? = prefs.getString(KEY_REJECTION_REASON, null)

    fun isLoggedIn(): Boolean = !getToken().isNull_or_blank()

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}

private fun String?.isNull_or_blank(): Boolean = this == null || this.trim().isEmpty()
