package com.rork.pinevalleychurch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rork.pinevalleychurch.data.PlanningCenterService
import com.rork.pinevalleychurch.data.model.PCOGroupData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GroupsUiState(
    val groups: List<PCOGroupData> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class GroupsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GroupsUiState())
    val uiState: StateFlow<GroupsUiState> = _uiState.asStateFlow()

    private var hasLoaded = false

    fun loadIfNeeded() {
        if (hasLoaded) return
        hasLoaded = true
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val groups = PlanningCenterService.fetchActiveGroups()
                _uiState.update { it.copy(groups = groups, isLoading = false) }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Unable to load groups right now."
                    )
                }
            }
        }
    }
}
