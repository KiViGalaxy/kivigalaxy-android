package com.kivi.kivigalaxyapp.ui.auth

data class AuthUiState(
    val currentScreen: AuthScreen = AuthScreen.LANDING,
    val isLoading: Boolean = false,
    val authSuccess: Boolean = false,
    val isNewUser: Boolean = false,
    val errorMessage: String? = null,
    val resetEmailSent: Boolean = false,
    val launchGooglePicker: Boolean = false
)

enum class AuthScreen { LANDING, LOGIN, SIGNUP, FORGOT }
