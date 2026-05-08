package com.medicalconsultant.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medicalconsultant.api.QueryResponse
import com.medicalconsultant.api.QueryRequest
import com.medicalconsultant.api.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// ── Sealed UI state ───────────────────────────────────────────────────

sealed class ServerStatus {
    object Checking : ServerStatus()
    object Healthy  : ServerStatus()
    data class Unavailable(val reason: String) : ServerStatus()
}

sealed class QueryUiState {
    object Idle    : QueryUiState()
    object Loading : QueryUiState()
    data class Success(val response: QueryResponse) : QueryUiState()
    data class Error(val message: String)           : QueryUiState()
}

// ── ViewModel ─────────────────────────────────────────────────────────

class MedicalViewModel : ViewModel() {

    private val api = RetrofitClient.service

    private val _serverStatus = MutableStateFlow<ServerStatus>(ServerStatus.Checking)
    val serverStatus: StateFlow<ServerStatus> = _serverStatus

    private val _queryState = MutableStateFlow<QueryUiState>(QueryUiState.Idle)
    val queryState: StateFlow<QueryUiState> = _queryState

    init {
        checkServerHealth()
    }

    fun checkServerHealth() {
        viewModelScope.launch {
            _serverStatus.value = ServerStatus.Checking
            try {
                val response = api.checkHealth()
                _serverStatus.value = when {
                    response.isSuccessful && response.body()?.status == "healthy" ->
                        ServerStatus.Healthy
                    response.isSuccessful ->
                        ServerStatus.Unavailable(
                            response.body()?.message ?: "Server not ready"
                        )
                    else ->
                        ServerStatus.Unavailable("Server returned ${response.code()}")
                }
            } catch (e: Exception) {
                _serverStatus.value = ServerStatus.Unavailable(
                    "Cannot reach server. Check your connection."
                )
            }
        }
    }

    fun submitQuery(query: String) {
        if (query.isBlank()) return

        viewModelScope.launch {
            _queryState.value = QueryUiState.Loading
            try {
                val response = api.submitQuery(QueryRequest(query.trim()))
                if (response.isSuccessful && response.body() != null) {
                    _queryState.value = QueryUiState.Success(response.body()!!)
                } else {
                    _queryState.value = QueryUiState.Error(
                        "The server could not process your question. Please try again."
                    )
                }
            } catch (e: Exception) {
                _queryState.value = QueryUiState.Error(
                    "Connection lost. Please check your network and try again."
                )
            }
        }
    }

    fun clearResult() {
        _queryState.value = QueryUiState.Idle
    }
}