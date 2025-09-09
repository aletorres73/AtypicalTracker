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
import com.example.atypicaltracker.domain.model.mappers.usersmappers.isIncomplete
import com.example.atypicaltracker.domain.model.mappers.usersmappers.nextId
import com.example.atypicaltracker.ui.viewmodels.SetOrderViewModel.UiEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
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

    private val _event = MutableStateFlow<UiEvent>(UiEvent.CheckUser())
    val event: StateFlow<UiEvent> = _event.asStateFlow()

    sealed class UiEvent {
        data object Init : UiEvent()
        data class CheckUser(val message: String = "") : UiEvent()
        data class Stock(val message: String) : UiEvent()
        data class ShowError(val message: String) : UiEvent()
        data class LoadingUser(val message: String) : UiEvent()
    }

    data class UiState(
        val loading: Boolean = false,
        val loadingUser: Boolean = false,
        val updatingDataUser: Boolean = false,
        val stock: List<StockModel> = emptyList(),
        val dataList: List<StockModel> = emptyList(),
        val user: Users = Users(),
        val lastId: String = "",
        val isSearchBarVisible: Boolean = false,
        val query: TextFieldValue = TextFieldValue(),
        val selectedTabIndex: Int = 0,
        val lastUpdate: String = "",
        val isReadyListenerToRefresh: Boolean = false
    )

    init {
        userRepository.user
            .onEach { user ->
                state = state.copy(user = user ?: Users())
                if (state.user.isIncomplete())
                    _event.update { UiEvent.Init }
                else
                    _event.update { UiEvent.Stock("Stock") }
            }
            .launchIn(viewModelScope)
    }

    fun setSelectedTabIndex(index: Int) {
        if (index == 0)
            loadStock(true, index)
        else
            loadStock(false, index)
    }

    fun loadStock(onSeason: Boolean, index: Int) {

        state = state.copy(loading = true, selectedTabIndex = index)
        viewModelScope.launch {
            try {
                state = state.copy(
                    dataList = repository.fetchStockBySeason(onSeason),
                    lastUpdate = repository.lastUpdateDate(),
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
            } catch (e: Exception) {
                Log.e("StockViewModel", "Error en init(): ${e.message}", e)
                state = state.copy(user = Users())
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
            if (authRepository.signOutUser())
                userRepository.clearUser()
        }
    }

    suspend fun getLastUserId() {
        userRepository.getLastUserID()
        userRepository.lastUserID.collect { lastId ->
            if (lastId != null) {
                state = state.copy(lastId = lastId.nextId())
            }
        }
    }

    fun updateDataUser(user: Users) {
        viewModelScope.launch {
            state = state.copy(updatingDataUser = true)
            Log.i("StockViewModel", "updateDataUser: $user")
            val result = userRepository.saveUser(user)
            state = if (result) {
                checkUser(user.email)
                state.copy(user = user, updatingDataUser = false)
            } else {
                checkUser(user.email)
                state.copy(updatingDataUser = false)
            }
        }
    }

    fun checkUser(email: String) {
        viewModelScope.launch {
            _event.update { UiEvent.LoadingUser("Cargando datos de usuario") }
            state = state.copy(loadingUser = true)
            userRepository.user.collect { user ->
                if (user == null) {
                    userRepository.getUserByEmail(email)
                } else
                    state = state.copy(user = user, loading = false)
                if (user != null) {
                    if (!user.isIncomplete()) {
                        _event.update { UiEvent.Stock("Stock") }
                    } else {
                        _event.update { UiEvent.CheckUser("Completar datos de usuario") }
                    }
                }
            }
        }
    }

}

