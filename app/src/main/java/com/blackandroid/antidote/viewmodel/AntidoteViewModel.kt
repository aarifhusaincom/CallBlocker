package com.blackandroid.antidote.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.blackandroid.antidote.model.BlockedCallRecord
import com.blackandroid.antidote.model.SettingsManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AntidoteViewModel(private val settingsManager: SettingsManager) : ViewModel() {

    val isAntidoteServiceEnabled: StateFlow<Boolean> = settingsManager.antidoteServiceFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val isBlockUnknown: StateFlow<Boolean> = settingsManager.blockUnknownFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val isBlockSavedSeries: StateFlow<Boolean> = settingsManager.blockSavedSeriesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val isShowInLogs: StateFlow<Boolean> = settingsManager.showInLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val isHangupCall: StateFlow<Boolean> = settingsManager.hangupCallFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val blockedCount: StateFlow<Int> = settingsManager.blockedCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val blockedLogs: StateFlow<List<BlockedCallRecord>> = settingsManager.blockedLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedSeriesList: StateFlow<Set<String>> = settingsManager.savedSeriesListFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    fun setAntidoteService(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setAntidoteService(enabled)
        }
    }

    fun setBlockUnknown(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setBlockUnknown(enabled)
        }
    }

    fun setBlockSavedSeries(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setBlockSavedSeries(enabled)
        }
    }

    fun setShowInLogs(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setShowInLogs(enabled)
        }
    }

    fun setHangupCall(enabled: Boolean) {
        viewModelScope.launch {
            settingsManager.setHangupCall(enabled)
        }
    }

    fun addSeries(series: String) {
        viewModelScope.launch {
            settingsManager.addSeries(series)
        }
    }

    fun removeSeries(series: String) {
        viewModelScope.launch {
            settingsManager.removeSeries(series)
        }
    }

    class Factory(private val settingsManager: SettingsManager) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AntidoteViewModel::class.java)) {
                return AntidoteViewModel(settingsManager) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
