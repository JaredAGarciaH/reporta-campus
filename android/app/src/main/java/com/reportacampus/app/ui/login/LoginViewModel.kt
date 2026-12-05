package com.reportacampus.app.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reportacampus.app.data.remote.ApiException
import com.reportacampus.app.data.repository.AuthRepository
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null,
)

class LoginViewModel(private val repository: AuthRepository) : ViewModel() {

    var state by mutableStateOf(LoginUiState())
        private set

    fun onEmailChange(value: String) {
        state = state.copy(email = value, error = null)
    }

    fun onPasswordChange(value: String) {
        state = state.copy(password = value, error = null)
    }

    // si sale bien se guarda el token y la navegacion cambia sola a la lista
    fun login() {
        if (state.email.isBlank() || state.password.isBlank()) {
            state = state.copy(error = "Escribe tu correo y tu contraseña.")
            return
        }
        state = state.copy(loading = true, error = null)
        viewModelScope.launch {
            state = try {
                repository.login(state.email, state.password)
                state.copy(loading = false)
            } catch (e: ApiException) {
                state.copy(loading = false, error = e.message)
            }
        }
    }
}
