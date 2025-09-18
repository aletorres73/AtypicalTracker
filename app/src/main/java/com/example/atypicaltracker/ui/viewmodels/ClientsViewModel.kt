package com.example.atypicaltracker.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.data.repository.ClientRepository
import com.example.atypicaltracker.data.repository.UserRepository
import com.example.atypicaltracker.domain.model.local.ClientModel
import com.example.atypicaltracker.domain.model.mappers.clientmappers.nextClientId
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClientsViewModel @Inject constructor(
    private val clientRepository: ClientRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    data class UiState(
        val clients: List<ClientModel> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null,
        val userId: String? = null,
        val lastClientID: String? = null
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            userRepository.user.collect { user ->
                if (user != null) {
                    _state.update { it.copy(userId = user.userId) }
                    getDataClients(user.userId)
                    Log.i("ClientsViewModel", "User: ${user.userId}")
                } else {
                    _state.update { it.copy(isLoading = false, error = "Usuario no encontrado") }
                    Log.i("ClientsViewModel", "User: null")
                }
            }
        }
    }

    private suspend fun getDataClients(userId: String) {
        val clients = clientRepository.getClients(userId)
        getLastId()
        if (clients.isNotEmpty()) {
            _state.update {
                it.copy(
                    clients = clients,
                    isLoading = false,
                    error = null
                )
            }
        } else {
            _state.update {
                it.copy(
                    isLoading = false,
                    error = "No hay clientes disponibles"
                )
            }
        }
    }

    private fun getLastId() {
        viewModelScope.launch {
            if (_state.value.userId != null) {
                var result = clientRepository.getLastClientID(_state.value.userId!!)
                if (result.isEmpty()) {
                    _state.update { it.copy(lastClientID = "C1") }
                } else {
                    result = result.nextClientId()
                    _state.update { it.copy(lastClientID = result) }
                }
                Log.i("ClientsViewModel", "Next Client ID: ${_state.value.lastClientID}")
            } else
                Log.w("ClientsViewModel", "Client ID is null")
        }
    }

    fun addClient(clientName: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            if (_state.value.userId != null && _state.value.lastClientID != null) {
                val newClient = ClientModel(id = _state.value.lastClientID!!, name = clientName)
                val result = clientRepository.addClient(_state.value.userId!!, newClient)
                when (result) {
                    true -> {
                        _state.update { it.copy(error = null, isLoading = false) }
                        getDataClients(_state.value.userId!!)
                        getLastId()
                    }

                    false -> {
                        _state.update {
                            it.copy(
                                error = "Error al agregar cliente",
                                isLoading = false
                            )
                        }
                    }
                }
            } else {
                _state.update {
                    it.copy(
                        error = "Error al agregar cliente",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun updateClient(client: ClientModel) {
        Log.i("ClientsViewModel", "updateClient id: ${client.id}, value: ${client.name}")
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            if (_state.value.userId != null) {
                val result = clientRepository.updateClient(_state.value.userId!!, client)
                when (result) {
                    true -> {
                        _state.update { it.copy(error = null, isLoading = false) }
                        getDataClients(_state.value.userId!!)
                    }

                    false -> {
                        _state.update {
                            it.copy(
                                error = "Error al actualizar cliente",
                                isLoading = false
                            )
                        }
                    }
                }
            }
        }
    }
}