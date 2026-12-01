package com.kivi.kivigalaxyapp.ui.auth

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth        : FirebaseAuth,
    private val googleSignIn: GoogleSignInClient,
    private val db          : FirebaseFirestore,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    fun getGoogleSignInIntent(): Intent {
        return googleSignIn.signInIntent
    }

    fun signInWithGoogle() {
        _uiState.update { it.copy(launchGooglePicker = true) }
    }

    fun onGooglePickerLaunched() {
        _uiState.update { it.copy(launchGooglePicker = false) }
    }

    fun handleGoogleResult(account: GoogleSignInAccount) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                val result = auth.signInWithCredential(credential).await()
                
                val profileComplete = checkProfileComplete()
                val isNew = result.additionalUserInfo?.isNewUser == true || !profileComplete
                
                _uiState.update { it.copy(authSuccess = true, isNewUser = isNew, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage ?: "Google Sign-In failed", isLoading = false) }
            }
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                auth.signInWithEmailAndPassword(email, password).await()
                val profileComplete = checkProfileComplete()
                _uiState.update { it.copy(authSuccess = true, isNewUser = !profileComplete, isLoading = false) }
            } catch (e: Exception) {
                val friendly = when (e) {
                    is FirebaseAuthException -> when (e.errorCode) {
                        "ERROR_WRONG_PASSWORD" -> "Incorrect transmission key"
                        "ERROR_USER_NOT_FOUND" -> "No galaxy found with this email"
                        "ERROR_INVALID_EMAIL" -> "Invalid cosmic coordinates"
                        else -> e.localizedMessage ?: "Connection failed"
                    }
                    else -> "Network disruption. Try again."
                }
                _uiState.update { it.copy(errorMessage = friendly, isLoading = false) }
            }
        }
    }

    fun signUp(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                auth.createUserWithEmailAndPassword(email, password).await()
                _uiState.update { it.copy(authSuccess = true, isNewUser = true, isLoading = false) }
            } catch (e: Exception) {
                val friendly = when (e) {
                    is FirebaseAuthException -> when (e.errorCode) {
                        "ERROR_EMAIL_ALREADY_IN_USE" -> "This email is already in a galaxy. Try signing in."
                        "ERROR_INVALID_EMAIL" -> "Badly formatted email address"
                        "ERROR_WEAK_PASSWORD" -> "Password signal too weak (min 6 chars)"
                        else -> e.localizedMessage ?: "Unknown transmission error"
                    }
                    else -> e.message ?: "Unknown error"
                }
                _uiState.update { it.copy(errorMessage = friendly, isLoading = false) }
            }
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                auth.sendPasswordResetEmail(email).await()
                _uiState.update { it.copy(resetEmailSent = true, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message, isLoading = false) }
            }
        }
    }

    fun navigateTo(screen: AuthScreen) {
        _uiState.update { it.copy(currentScreen = screen, errorMessage = null) }
    }

    fun clearError() { _uiState.update { it.copy(errorMessage = null) } }

    private suspend fun checkProfileComplete(): Boolean {
        val uid = auth.currentUser?.uid ?: return false
        return try {
            val complete = db.collection("users").document(uid)
                .get(Source.DEFAULT).await().getBoolean("profileComplete") == true
            
            if (complete) {
                context.getSharedPreferences("kivigalaxy_prefs", Context.MODE_PRIVATE)
                    .edit().putBoolean("profile_complete_$uid", true).apply()
            }
            complete
        } catch (e: Exception) {
            // Check local preference as fallback
            context.getSharedPreferences("kivigalaxy_prefs", Context.MODE_PRIVATE)
                .getBoolean("profile_complete_$uid", false)
        }
    }
}
