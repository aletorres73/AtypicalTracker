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

    fun setSelectedTabIndex(index: Int, email: String) {
        if (index == 0)
            init(true, email, index)
        else
            init(false, email, index)
    }

    fun init(onSeason: Boolean, email: String, index: Int, enable: Boolean = true) {
        if (enable) {
            state = state.copy(loading = true, selectedTabIndex = index)
            viewModelScope.launch {
                try {
                    state = state.copy(
                        dataList = repository.fetchStockBySeason(onSeason),
                        lastUpdate = repository.lastUpdateDate()
                    )
                    if (state.dataList.isNotEmpty()) {
                        state = state.copy(
                            loading = false,
                            stock = state.dataList,
                            isReadyListenerToRefresh = false,
                        )
                    }

                    // Escuchar actualizaciones en paralelo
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

                    userRepository.getUserByEmail(email).collect { user ->
                        state = state.copy(user = user)
                    }

                } catch (e: Exception) {
                    Log.e("StockViewModel", "Error en init(): ${e.message}", e)
                    state = state.copy(user = Users())
                }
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

    fun isQueryEmpty() = state.query.text.isEmpty()

    fun onSaveSearchBarVisibility(value: Boolean) {
        state = state.copy(isSearchBarVisible = value)
    }

    fun saveStockId(key: String) {
        viewModelScope.launch {
            repository.saveStockId(key)
        }
    }

    fun filterList(query: TextFieldValue) {
        viewModelScope.launch {
            state = state.copy(loading = true)
            val filtered = if (query.text.isNotEmpty()) {
                state.dataList.filter {
                    it.name.lowercase().contains(query.text.lowercase())
                }
            } else {
                state.dataList
            }
            state = state.copy(
                loading = false,
                stock = filtered
            )
        }
    }

    fun getCompleteList() {
        viewModelScope.launch {
            state = state.copy(
                loading = false,
                stock = state.dataList
            )
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOutUser()
        }
    }
}

