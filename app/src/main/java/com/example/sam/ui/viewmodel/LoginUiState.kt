package com.example.sam.ui.viewmodel

import com.example.sam.data.local.entity.UserEntity

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val validationError: LoginValidationError? = null,
    val authenticationError: LoginAuthenticationError? = null,
    val user: UserEntity? = null
)

enum class LoginValidationError {
    EMAIL_REQUIRED,
    PASSWORD_REQUIRED
}

enum class LoginAuthenticationError {
    INVALID_CREDENTIALS
}
