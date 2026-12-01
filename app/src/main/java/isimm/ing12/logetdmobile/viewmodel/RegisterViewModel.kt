package isimm.ing12.logetdmobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import isimm.ing12.logetdmobile.data.dto.RegisterResponse
import isimm.ing12.logetdmobile.data.local.SessionManager
import isimm.ing12.logetdmobile.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * UI State for the Register screen.
 */
data class RegisterUiState(
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val role: String = "TENANT",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registerResponse: RegisterResponse? = null,
    val authenticatedRole: String? = null,
    val isSuccess: Boolean = false,
    /** Account created but automatic login failed: ask the user to sign in. */
    val isRegisteredNeedsLogin: Boolean = false
)

/**
 * ViewModel for managing user registration state and validation.
 *
 * Contract: `POST /api/v1/auth/register` returns the created user (no token),
 * then `POST /api/v1/auth/login` is called to obtain the JWT.
 */
class RegisterViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onFirstNameChanged(newValue: String) {
        _uiState.update { it.copy(firstName = newValue, errorMessage = null) }
    }

    fun onLastNameChanged(newValue: String) {
        _uiState.update { it.copy(lastName = newValue, errorMessage = null) }
    }

    fun onPhoneChanged(newValue: String) {
        _uiState.update { it.copy(phone = newValue, errorMessage = null) }
    }

    fun onEmailChanged(newValue: String) {
        _uiState.update { it.copy(email = newValue, errorMessage = null) }
    }

    fun onPasswordChanged(newValue: String) {
        _uiState.update { it.copy(password = newValue, errorMessage = null) }
    }

    fun onConfirmPasswordChanged(newValue: String) {
        _uiState.update { it.copy(confirmPassword = newValue, errorMessage = null) }
    }

    fun onRoleChanged(newRole: String) {
        if (newRole == "TENANT" || newRole == "OWNER") {
            _uiState.update { it.copy(role = newRole) }
        }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun register(sessionManager: SessionManager? = null) {
        val state = _uiState.value
        val firstName = state.firstName.trim()
        val lastName = state.lastName.trim()
        val phone = state.phone.trim()
        val email = state.email.trim()

        if (firstName.isBlank()) {
            fail("Veuillez saisir votre prénom.")
            return
        }
        if (lastName.isBlank()) {
            fail("Veuillez saisir votre nom.")
            return
        }
        if (!PHONE_REGEX.matches(phone)) {
            fail("Veuillez saisir un numéro de téléphone valide (8 à 20 chiffres).")
            return
        }
        if (!EMAIL_REGEX.matches(email)) {
            fail("Veuillez saisir une adresse email valide avec un domaine (ex. nom@exemple.com).")
            return
        }
        if (!PASSWORD_REGEX.matches(state.password)) {
            fail("Le mot de passe doit contenir 8 à 72 caractères, avec une majuscule, une minuscule, un chiffre et un symbole, sans espace.")
            return
        }
        if (state.password != state.confirmPassword) {
            fail("Les mots de passe ne correspondent pas.")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val fullName = "$firstName $lastName".trim()

            repository.register(
                phone = phone,
                email = email,
                password = state.password,
                fullName = fullName,
                role = state.role
            ).fold(
                onSuccess = { created ->
                    if (sessionManager == null) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isSuccess = true,
                                registerResponse = created,
                                authenticatedRole = created.role ?: state.role
                            )
                        }
                        return@launch
                    }
                    // Registration returns no token: sign in automatically with the same credentials.
                    repository.login(identifier = email, password = state.password).fold(
                        onSuccess = { login ->
                            sessionManager.saveSession(
                                response = login,
                                fallbackEmail = email,
                                fallbackRole = login.user?.role ?: state.role
                            )
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isSuccess = true,
                                    registerResponse = created,
                                    authenticatedRole = login.user?.role ?: created.role ?: state.role
                                )
                            }
                        },
                        onFailure = {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    isRegisteredNeedsLogin = true,
                                    registerResponse = created,
                                    errorMessage = "Compte créé, mais la connexion automatique a échoué. Connectez-vous avec votre email et mot de passe."
                                )
                            }
                        }
                    )
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Erreur lors de l'inscription."
                        )
                    }
                }
            )
        }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun fail(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    companion object {
        private val PHONE_REGEX = Regex("^\\+?[0-9 ]{8,20}$")
        private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")
        private val PASSWORD_REGEX = Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9])\\S{8,72}$")
    }
}
