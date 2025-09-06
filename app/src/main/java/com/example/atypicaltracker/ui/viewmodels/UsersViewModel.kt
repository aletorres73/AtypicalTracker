package com.example.atypicaltracker.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.data.repository.UserRepository
import com.example.atypicaltracker.domain.model.local.Users
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UsersViewModel @Inject constructor(private val repository: UserRepository) : ViewModel() {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> get() = _state

    data class UiState(
        val loading: Boolean = false,
        val user: Users = Users()
    )

    fun init(userEmail: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true)
            Log.d("UserViewModel", "Iniciando recolección de usuario con email: $userEmail")
            repository.user.collect { user ->
                if (user != Users() && user != null) {
                    Log.i("UserViewModel", "Usuario obtenido: $user")
                    _state.value = _state.value.copy(
                        loading = false,
                        user = user
                    )
                } else {
                    Log.w("UserViewModel", "Usuario no obtenido")
                    _state.value = _state.value.copy(loading = false)
                }
            }
        }
    }
}