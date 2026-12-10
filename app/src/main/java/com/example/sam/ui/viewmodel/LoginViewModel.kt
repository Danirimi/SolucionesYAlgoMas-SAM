package com.example.sam.ui.viewmodel

import android.app.Application
import android.content.pm.ApplicationInfo
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sam.data.PasswordHasher
import com.example.sam.data.SeedData
import com.example.sam.data.local.database.DatabaseProvider
import com.example.sam.data.local.entity.UserEntity
import com.example.sam.data.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = DatabaseProvider.getDatabase(application).userDao()
    private val users = UserRepository(dao)
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()
    private var loggingIn = false

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, validationError = null, authenticationError = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, validationError = null, authenticationError = null) }
    }

    fun login() {
        val state = _uiState.value
        val validationError = when {
            state.email.isBlank() -> LoginValidationError.EMAIL_REQUIRED
            state.password.isBlank() -> LoginValidationError.PASSWORD_REQUIRED
            else -> null
        }
        _uiState.update { it.copy(validationError = validationError, authenticationError = null) }
        if (validationError != null || loggingIn) return

        loggingIn = true
        viewModelScope.launch {
            val user = withContext(Dispatchers.Default) { authenticate(state.email, state.password) }
            _uiState.update {
                if (user == null) it.copy(authenticationError = LoginAuthenticationError.INVALID_CREDENTIALS)
                else it.copy(password = "", user = user)
            }
            loggingIn = false
        }
    }

    fun logout() {
        _uiState.value = LoginUiState()
    }

    private suspend fun authenticate(email: String, password: String): UserEntity? {
        val debuggable = getApplication<Application>().applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        if (debuggable) SeedData.insertTestUsers(dao)
        return users.findByEmail(email.trim().lowercase())
            ?.takeIf { it.isActive && PasswordHasher.verify(password, it.passwordHash) }
    }
}
