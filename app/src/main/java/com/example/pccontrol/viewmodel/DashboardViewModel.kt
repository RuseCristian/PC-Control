package com.example.pccontrol.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pccontrol.model.ConnectionConfig
import com.example.pccontrol.network.ConnectionHealthChecker
import com.example.pccontrol.repository.ConnectionRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(
    private val repository: ConnectionRepository = ConnectionRepository(),
    private val healthChecker: ConnectionHealthChecker? = null
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    val filteredConnections: StateFlow<List<ConnectionConfig>> = combine(
        repository.connections,
        _searchQuery
    ) { list, query ->
        if (query.isBlank()) {
            list
        } else {
            list.filter { item ->
                item.name.contains(query, ignoreCase = true) ||
                        item.hostAddress.contains(query, ignoreCase = true) ||
                        item.sshUser.contains(query, ignoreCase = true) ||
                        item.tags.any { tag -> tag.contains(query, ignoreCase = true) }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = repository.connections.value
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onReorder(fromIndex: Int, toIndex: Int) {
        repository.reorderConnections(fromIndex, toIndex)
    }

    fun onCardClick(id: String) {
        viewModelScope.launch {
            healthChecker?.checkSingleConnection(id)
        }
    }

    fun onPullToRefresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            launch {
                healthChecker?.forceRefreshAll()
            }
            delay(2000)
            _isRefreshing.value = false
        }
    }

    fun onDeleteConnection(id: String) {
        repository.deleteConnection(id)
    }

    fun getRepository(): ConnectionRepository = repository
}
