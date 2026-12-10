package tech.whatfordinner.whatfordinner.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import tech.whatfordinner.whatfordinner.data.repository.AuthRepository

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<LoginUiEffect>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    init {
        observeUser()
    }

    private fun observeUser() {
        viewModelScope.launch {
            authRepository.getLoggedInUser().collect { user ->
                _uiState.update { it.copy(loggedInUser = user) }
            }
        }
    }

    fun onUsernameChanged(value: String) {
        _uiState.update { it.copy(usernameInput = value, errorMessage = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(passwordInput = value, errorMessage = null) }
    }

    fun onLoginClick() {
        val username = _uiState.value.usernameInput.trim()
        val password = _uiState.value.passwordInput.trim()

        if (username.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.login(username, password)
            _uiState.update { it.copy(isLoading = false) }

            result.onSuccess {
                _uiEffect.send(LoginUiEffect.ShowSnackbar("Đăng nhập thành công!"))
                _uiEffect.send(LoginUiEffect.NavigateToHome)
            }.onFailure { error ->
                val msg = error.message ?: "Đăng nhập thất bại, vui lòng thử lại"
                _uiState.update { it.copy(errorMessage = msg) }
                _uiEffect.send(LoginUiEffect.ShowSnackbar(msg))
            }
        }
    }
}
