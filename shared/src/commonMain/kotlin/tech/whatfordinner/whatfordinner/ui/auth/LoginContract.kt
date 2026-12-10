package tech.whatfordinner.whatfordinner.ui.auth

import tech.whatfordinner.whatfordinner.data.local.entity.UserEntity

data class LoginUiState(
    val usernameInput: String = "",
    val passwordInput: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loggedInUser: UserEntity? = null
)

sealed interface LoginUiEffect {
    data class ShowSnackbar(val message: String) : LoginUiEffect
    data object NavigateToHome : LoginUiEffect
}
