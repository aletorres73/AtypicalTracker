package com.example.atypicaltracker.ui.screens.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.domain.remote.AuthenticationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(private val authRepository: AuthenticationRepository) :
    ViewModel() {
    var state by mutableStateOf(UiState())
        private set

    var user by mutableStateOf(DataUser())
        private set

    data class UiState(
        val loading: Boolean = false,
    )

    data class DataUser(
        var email: String = "",
        var password: String = "",
        var isLogged: Boolean = false
    )

    init {
        viewModelScope.launch {
            state = UiState(loading = true)
            user = DataUser(isLogged = authRepository.getCurrentUser())
            state = UiState(loading = false)
        }
    }

    fun getUserData(email: String, password: String) {
        viewModelScope.launch {
            user.email = email
            user.password = password
            user.isLogged = authRepository.logUser(email, password)
        }
    }
}