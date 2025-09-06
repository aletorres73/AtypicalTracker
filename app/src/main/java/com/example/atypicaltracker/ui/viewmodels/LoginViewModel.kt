package com.example.atypicaltracker.ui.viewmodels

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.data.repository.AuthenticationRepository
import com.example.atypicaltracker.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthenticationRepository,
    private val userRepository: UserRepository
) :
    ViewModel() {
    var state by mutableStateOf(UiState())
        private set

    private val _event = MutableStateFlow<UiEvent>(UiEvent.CheckUserLogged)
    val event: StateFlow<UiEvent> = _event.asStateFlow()

    sealed class UiEvent {
        data object Login : UiEvent()
        data object UserNotLogged : UiEvent()
        data object CheckDataUser : UiEvent()
        data object CheckUserLogged : UiEvent()
    }

    data class UiState(
        val loading: Boolean = false,
        val isLogged: Boolean = false,
        val email: String = "",
    )

    init {
        viewModelScope.launch {
            state = state.copy(loading = true)
            if (getCurrentUser()) {
                Log.i("LoginViewModel", "GetCurrentuser logged")
                val email = authRepository.getUserEmail() ?: ""
                state = state.copy(
                    loading = false,
                    isLogged = true,
                    email = email
                )
                userRepository.getUserByEmail(email)
                eventUpdate(UiEvent.CheckUserLogged)
            } else {
                Log.i("LoginViewModel", "GetCurrentuser not logged")
                eventUpdate(UiEvent.Login)
            }
        }
    }

    fun eventUpdate(event: UiEvent) {
        _event.update { event }
    }

    private fun getCurrentUser(): Boolean {
        return authRepository.getCurrentUser()
    }

    fun getUserData(
        email: String,
        password: String,
    ) {
        viewModelScope.launch {
            state = UiState(loading = true)
            state = if (authRepository.logUser(email, password)
            ) {
                userRepository.getUserByEmail(email)
                eventUpdate(UiEvent.CheckUserLogged)
                UiState(
                    loading = false,
                    isLogged = true,
                    email = email
                )
            } else {
                eventUpdate(UiEvent.UserNotLogged)
                UiState(
                    loading = false,
                    isLogged = false
                )
            }
        }
    }
}