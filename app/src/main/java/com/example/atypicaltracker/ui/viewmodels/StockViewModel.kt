package com.example.atypicaltracker.ui.viewmodels

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.data.repository.AuthenticationRepository
import com.example.atypicaltracker.data.repository.StockRepository
import com.example.atypicaltracker.data.repository.UserRepository
import com.example.atypicaltracker.domain.model.local.StockModel
import com.example.atypicaltracker.domain.model.local.Users
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StockViewModel @Inject constructor(
    private val repository: StockRepository,
    private val userRepository: UserRepository,
    private val authRepository: AuthenticationRepository
) : ViewModel() {

    var state by mutableStateOf(UiState())
        private set

    data class UiState(
        val loading: Boolean = false,
        val stock: List<StockModel> = emptyList(),
        val dataList: List<StockModel> = emptyList(),
        val user: Users = Users(),
        val isSearchBarVisible: Boolean = false,
        val query: TextFieldValue = TextFieldValue(),
        val selectedTabIndex: Int = 0,
        val lastUpdate: String = "",
        val isReadyListenerToRefresh: Boolean = false

    )

    fun setSelectedTabIndex(index: Int) {
        state = state.copy(selectedTabIndex = index)
    }

    fun init(onSeason: Boolean, email: String) {
        viewModelScope.launch {
            try {
                state = state.copy(
                    loading = true,
                    dataList = repository.fetchStockBySeason(onSeason),
                    lastUpdate = repository.lastUpdateDate()
                )

                // Stock inicial
                state = state.copy(
                    loading = false,
                    stock = state.dataList,
                    isReadyListenerToRefresh = false
                )

                // Escuchar actualizaciones del stock en paralelo
                launch {
                    repository.lastUpdateListener().collect { result ->
                        if (result.isNotEmpty()) {
                            state = state.copy(
                                lastUpdate = result,
                                isReadyListenerToRefresh = true
                            )
                        }
                    }
                }

                // Buscar usuario por email
                Log.d("StockViewModel", "Iniciando recolección de usuario con email: $email")
                userRepository.getUserByEmail(email).collect { user ->
                    Log.i("StockViewModel", "User from repository: $user")
                    state = state.copy(user = user)
                }

            } catch (e: Exception) {
                Log.e("StockViewModel", "Error en init(): ${e.message}", e)
            }
        }
    }

    fun saveQuery(valueQuery: TextFieldValue) {
        state = state.copy(query = valueQuery)
    }

    fun onCleanQuery() {
        state = state.copy(query = TextFieldValue())
        filterList(state.query)
    }

    fun isQueryEmpty() = state.query == TextFieldValue()

    fun onSaveSearchBarVisibility(value: Boolean) {
        state = state.copy(isSearchBarVisible = value)
    }

    fun saveStockId(key: String) {
        viewModelScope.launch { repository.saveStockId(key) } // probar sin scope
    }

    fun filterList(query: TextFieldValue) { //probar sin scope
        viewModelScope.launch {
            if (query.text.isNotEmpty()) {
                state = state.copy(loading = true)
                val listAux = state.dataList
                    .filter { it.name.lowercase().contains(query.text.lowercase()) }
                state = state.copy(
                    loading = false,
                    stock = listAux
                )
            } else {
                state = state.copy(
                    loading = false,
                    stock = state.dataList
                )
            }
        }
    }

    fun getCompleteList() { //probar sin scope
        viewModelScope.launch {
            state = state.copy(loading = true)
            state = state.copy(
                loading = false,
                stock = state.dataList
            )
        }
    }

    fun signOut() {//probar sin scope
        viewModelScope.launch {
            authRepository.signOutUser()
        }
    }
}

