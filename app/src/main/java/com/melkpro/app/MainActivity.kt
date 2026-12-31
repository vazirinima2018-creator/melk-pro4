package com.melkpro.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.melkpro.app.core.design.MelkProColors
import com.melkpro.app.core.design.MelkProTheme
import com.melkpro.app.core.navigation.AppNavigation
import com.melkpro.app.core.session.AppPreferences
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var preferences: AppPreferences

    private var darkMode by mutableStateOf(false)
    private var pinEnabled by mutableStateOf(false)
    private var agencyName by mutableStateOf("")
    private var agencyPhone by mutableStateOf("")
    private var agencyAddress by mutableStateOf("")
    private var managerName by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        darkMode = preferences.isDarkMode
        pinEnabled = preferences.isPinEnabled
        agencyName = preferences.agencyName
        agencyPhone = preferences.agencyPhone
        agencyAddress = preferences.agencyAddress
        managerName = preferences.managerName
        MelkProColors.setDarkMode(darkMode)
        setTheme(
            if (darkMode) android.R.style.Theme_Material_NoActionBar
            else android.R.style.Theme_Material_Light_NoActionBar
        )
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MelkProTheme(darkTheme = darkMode) {
                    AppNavigation(
                        isDark = darkMode,
                        onToggleTheme = {
                            darkMode = !darkMode
                            preferences.setDarkMode(darkMode)
                            MelkProColors.setDarkMode(darkMode)
                        },
                        isPinEnabled = pinEnabled,
                        onEnablePin = { pin ->
                            preferences.setPin(pin)
                            pinEnabled = true
                        },
                        onVerifyPin = { preferences.verifyPin(it) },
                        onDisablePin = {
                            preferences.clearPin()
                            pinEnabled = false
                        },
                        agencyName = agencyName,
                        agencyPhone = agencyPhone,
                        agencyAddress = agencyAddress,
                        managerName = managerName,
                        onSaveSettings = { n, p, a, m ->
                            preferences.agencyName = n; preferences.agencyPhone = p
                            preferences.agencyAddress = a; preferences.managerName = m
                            agencyName = n; agencyPhone = p; agencyAddress = a; managerName = m
                        }
                    )
                }
            }
        }
    }
}
