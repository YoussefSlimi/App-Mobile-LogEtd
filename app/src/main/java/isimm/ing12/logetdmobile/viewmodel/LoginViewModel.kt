package isimm.ing12.logetdmobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import isimm.ing12.logetdmobile.data.dto.LoginResponse
import isimm.ing12.logetdmobile.data.local.SessionManager
import isimm.ing12.logetdmobile.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI State for the Login screen.
 */
data class LoginUiState(
    val identifier: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loginResponse: LoginResponse? = null,
    val isSuccess: Boolean = false
)

/**
 * ViewModel for managing Login state and authentication flow.
 */
class LoginViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onIdentifierChanged(newIdentifier: String) {
        _uiState.update { it.copy(identifier = newIdentifier, errorMessage = null) }
    }

    fun onPasswordChanged(newPassword: String) {
        _uiState.update { it.copy(password = newPassword, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun login(sessionManager: SessionManager? = null) {
        val currentState = _uiState.value
        if (currentState.identifier.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Veuillez saisir votre adresse email / identifiant.") }
            return
        }
        if (currentState.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Veuillez saisir votre mot de passe.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.login(currentState.identifier.trim(), currentState.password)
            result.fold(
                onSuccess = { response ->
                    sessionManager?.saveSession(
                        response = response,
                        fallbackEmail = currentState.identifier.trim(),
                        fallbackRole = response.user?.role ?: "TENANT"
                    )
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = true,
                            loginResponse = response
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Erreur de connexion, impossible de joindre le serveur."
                        )
                    }
                }
            )
        }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
