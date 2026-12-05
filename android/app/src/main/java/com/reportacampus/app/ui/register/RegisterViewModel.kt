package com.reportacampus.app.ui.register

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reportacampus.app.data.remote.ApiException
import com.reportacampus.app.data.repository.AuthRepository
import kotlinx.coroutines.launch

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmation: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    // errores por campo que manda la API (name, email, password)
    val fieldErrors: Map<String, String> = emptyMap(),
)

class RegisterViewModel(private val repository: AuthRepository) : ViewModel() {

    var state by mutableStateOf(RegisterUiState())
        private set

    fun onNameChange(value: String) {
        state = state.copy(name = value, fieldErrors = state.fieldErrors - "name", error = null)
    }

    fun onEmailChange(value: String) {
        state = state.copy(email = value, fieldErrors = state.fieldErrors - "email", error = null)
    }

    fun onPasswordChange(value: String) {
        state = state.copy(password = value, fieldErrors = state.fieldErrors - "password", error = null)
    }

    fun onConfirmationChange(value: String) {
        state = state.copy(confirmation = value, fieldErrors = state.fieldErrors - "password", error = null)
    }

    fun register() {
        state = state.copy(loading = true, error = null, fieldErrors = emptyMap())
        viewModelScope.launch {
            state = try {
                repository.register(state.name, state.email, state.password, state.confirmation)
                state.copy(loading = false)
            } catch (e: ApiException) {
                state.copy(
                    loading = false,
                    fieldErrors = e.fieldErrors,
                    // si el error no es de un campo (sin internet, por ejemplo) se muestra abajo
                    error = if (e.fieldErrors.isEmpty()) e.message else null,
                )
            }
        }
    }
}
