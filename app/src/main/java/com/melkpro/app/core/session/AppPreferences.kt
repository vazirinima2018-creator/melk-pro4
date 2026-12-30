package com.melkpro.app.core.session

import android.content.Context
import com.melkpro.app.core.security.SecurityManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext context: Context,
    private val security: SecurityManager
) {
    private val prefs = context.getSharedPreferences("melkpro_prefs", Context.MODE_PRIVATE)

    val isDarkMode: Boolean get() = prefs.getBoolean("dark_mode", false)

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean("dark_mode", enabled).apply()
    }

    val isPinEnabled: Boolean get() = prefs.getString("pin_hash", null) != null

    fun setPin(pin: String) {
        val salt = security.generateSalt()
        prefs.edit()
            .putString("pin_salt", salt)
            .putString("pin_hash", security.hashPassword(pin, salt))
            .apply()
    }

    fun verifyPin(pin: String): Boolean {
        val salt = prefs.getString("pin_salt", null) ?: return false
        val hash = prefs.getString("pin_hash", null) ?: return false
        return security.hashPassword(pin, salt) == hash
    }

    fun clearPin() {
        prefs.edit().remove("pin_hash").remove("pin_salt").apply()
    }
}
