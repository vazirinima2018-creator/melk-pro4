package com.melkpro.app.feature.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.melkpro.app.core.auth.AuthRepository
import com.melkpro.app.core.session.ActiveSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AuthState {
    data object Loading : AuthState
    data object Setup : AuthState
    data object Login : AuthState
    data object Ready : AuthState
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repo: AuthRepository,
    val session: ActiveSession
) : ViewModel() {

    var state by mutableStateOf<AuthState>(AuthState.Loading)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var busy by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            state = when {
                repo.restoreSession() -> AuthState.Ready
                repo.hasAccounts() -> AuthState.Login
                else -> AuthState.Setup
            }
        }
    }

    fun clearError() { error = null }

    fun setupAgency(agencyName: String, managerName: String, phone: String, username: String, password: String) {
        if (busy) return
        busy = true; error = null
        viewModelScope.launch {
            val failure = repo.setupAgency(agencyName, managerName, phone, username, password)
            error = failure
            state = if (failure == null) AuthState.Ready else AuthState.Setup
            busy = false
        }
    }

    fun login(username: String, password: String) {
        if (busy) return
        busy = true; error = null
        viewModelScope.launch {
            val failure = repo.login(username, password)
            error = failure
            state = if (failure == null) AuthState.Ready else AuthState.Login
            busy = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            repo.logout()
            error = null
            state = AuthState.Login
        }
    }
}
