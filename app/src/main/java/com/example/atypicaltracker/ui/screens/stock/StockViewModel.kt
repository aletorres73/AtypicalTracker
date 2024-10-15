package com.example.atypicaltracker.ui.screens.stock

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.atypicaltracker.data.model.Stock
import com.example.atypicaltracker.domain.remote.AuthenticationRepository
import com.example.atypicaltracker.domain.remote.StockRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StockViewModel @Inject constructor(
    private val repository: StockRepository,
    private val authRepository: AuthenticationRepository
) : ViewModel() {

    var state by mutableStateOf(UiState())
        private set
    var query by mutableStateOf(Query())
        private set
    var searchBarVisible by mutableStateOf(IsSearchBarVisible())
        private set

    private var data by mutableStateOf(Data())


    data class UiState(
        val loading: Boolean = false,
        val stock: List<Stock> = emptyList()
    )

    data class Data(
        val dataList: List<Stock> = emptyList()
    )

    data class Query(
        val value: TextFieldValue = TextFieldValue()
    )

    data class IsSearchBarVisible(
        val value: Boolean = false
    )

    init {
        viewModelScope.launch {
            state = UiState(loading = true)
            data = Data(dataList = repository.fetchStock())
            state = if (data.dataList.isNotEmpty()) {
                UiState(
                    loading = false,
                    stock = data.dataList
                )
            } else {
                UiState(loading = true)
            }
        }
    }

    fun saveQuery(valueQuery: TextFieldValue) {
        query = Query(value = valueQuery)
    }

    fun onCleanQuery() {
        query = Query()
        filterList(query.value)
    }

    fun isQueryEmpty(): Boolean {
        return query.value == TextFieldValue()
    }

    fun onSaveSearchBarVisibility(value: Boolean) {
        searchBarVisible = IsSearchBarVisible(value = value)
    }

    fun saveStockName(key: String) {
        viewModelScope.launch { repository.saveStockName(key) } // probar sin scope
    }

    fun filterList(query: TextFieldValue) { //probar sin scope
        viewModelScope.launch {
            if (query.text.isNotEmpty()) {
                state = UiState(loading = true)
                val listAux = data.dataList
                    .filter { it.name.lowercase().contains(query.text.lowercase()) }
                state = UiState(
                    loading = false,
                    stock = listAux
                )
            } else {
                state = UiState(
                    loading = false,
                    stock = data.dataList
                )
            }
        }
    }

    fun getCompleteList() { //probar sin scope
        viewModelScope.launch {
            state = UiState(loading = true)
            state = UiState(
                loading = false,
                stock = data.dataList
            )
        }
    }

    fun signOut() {//probar sin scope
        viewModelScope.launch {
            authRepository.signOutUser()
        }
    }
}

