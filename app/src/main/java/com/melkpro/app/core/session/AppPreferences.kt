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

    /** Remembers the last signed-in local account so the app reopens straight into the dashboard. */
    var signedInUserId: String
        get() = prefs.getString("signed_in_user", "") ?: ""
        set(v) { prefs.edit().putString("signed_in_user", v).apply() }

    val isDarkMode: Boolean get() = prefs.getBoolean("dark_mode", false)
    fun setDarkMode(enabled: Boolean) { prefs.edit().putBoolean("dark_mode", enabled).apply() }

    val isPinEnabled: Boolean get() = prefs.getString("pin_hash", null) != null
    fun setPin(pin: String) {
        val salt = security.generateSalt()
        prefs.edit().putString("pin_salt", salt).putString("pin_hash", security.hashPassword(pin, salt)).apply()
    }
    fun verifyPin(pin: String): Boolean {
        val salt = prefs.getString("pin_salt", null) ?: return false
        val hash = prefs.getString("pin_hash", null) ?: return false
        return security.hashPassword(pin, salt) == hash
    }
    fun clearPin() { prefs.edit().remove("pin_hash").remove("pin_salt").apply() }

    // Agency profile / settings
    var agencyName: String
        get() = prefs.getString("agency_name", "ملک پرو") ?: "ملک پرو"
        set(v) { prefs.edit().putString("agency_name", v).apply() }
    var agencyPhone: String
        get() = prefs.getString("agency_phone", "") ?: ""
        set(v) { prefs.edit().putString("agency_phone", v).apply() }
    var agencyAddress: String
        get() = prefs.getString("agency_address", "") ?: ""
        set(v) { prefs.edit().putString("agency_address", v).apply() }
    var managerName: String
        get() = prefs.getString("manager_name", "مدیر بنگاه") ?: "مدیر بنگاه"
        set(v) { prefs.edit().putString("manager_name", v).apply() }
    var currencyUnit: String
        get() = prefs.getString("currency_unit", "تومان") ?: "تومان"
        set(v) { prefs.edit().putString("currency_unit", v).apply() }
    var notificationsEnabled: Boolean
        get() = prefs.getBoolean("notifications_enabled", true)
        set(v) { prefs.edit().putBoolean("notifications_enabled", v).apply() }
    var autoLockEnabled: Boolean
        get() = prefs.getBoolean("auto_lock_enabled", false)
        set(v) { prefs.edit().putBoolean("auto_lock_enabled", v).apply() }
    var lastBackupAt: Long
        get() = prefs.getLong("last_backup_at", 0L)
        set(v) { prefs.edit().putLong("last_backup_at", v).apply() }
}
