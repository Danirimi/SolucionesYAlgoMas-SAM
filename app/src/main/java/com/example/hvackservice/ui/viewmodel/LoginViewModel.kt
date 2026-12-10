package com.example.hvackservice.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LoginViewModel : ViewModel (){
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow <LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange (email: String){
        _uiState.update {
            currentState -> currentState.copy(email = email)
        }
    }

    fun onPasswordChange (password: String){
        _uiState.update {
                currentState -> currentState.copy(password = password)
        }
    }
    fun validateInput(){
        val currentState = _uiState.value
        val validationError = when{
            currentState.email.isBlank() -> LoginValidationError.EMAIL_REQUIRED
            currentState.password.isBlank() -> LoginValidationError.PASSWORD_REQUIRED
            else -> null

        }
        _uiState.update {
            it.copy(validationError = validationError)
        }
    }
}