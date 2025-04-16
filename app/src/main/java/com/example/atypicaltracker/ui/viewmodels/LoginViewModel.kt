package com.example.atypicaltracker.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.data.repository.AuthenticationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(private val authRepository: AuthenticationRepository) :
    ViewModel() {
    var state by mutableStateOf(UiState())
        private set

    data class UiState(
        val loading: Boolean = false,
        val isLogged: Boolean = false,
        val email: String = "",
    )

    init {
        viewModelScope.launch {
            state = UiState(loading = true)
            state = if (getCurrentUser()) {
                UiState(
                    loading = false,
                    isLogged = true,
                    email = authRepository.getUserEmail() ?: ""
                )
            } else {
                UiState(
                    loading = false,
                    isLogged = false
                )
            }
        }
    }

    private fun getCurrentUser(): Boolean {
        return authRepository.getCurrentUser()
    }

    fun getUserData(
        email: String,
        password: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            state = UiState(loading = true)
            val isLogged = authRepository.logUser(email, password)
            state = UiState(
                loading = false,
                isLogged = isLogged,
                email = email
            )
            onResult(isLogged)
        }
    }
}