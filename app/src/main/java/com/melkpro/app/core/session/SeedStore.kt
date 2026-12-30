package com.melkpro.app.core.session

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Remembers which sample-data sets were already created so deleted items don't come back. */
@Singleton
class SeedStore @Inject constructor(@ApplicationContext context: Context) {
    private val prefs = context.getSharedPreferences("melkpro_seeds", Context.MODE_PRIVATE)

    fun seedOnce(key: String, action: () -> Unit) {
        if (prefs.getBoolean(key, false)) return
        action()
        prefs.edit().putBoolean(key, true).apply()
    }
}
