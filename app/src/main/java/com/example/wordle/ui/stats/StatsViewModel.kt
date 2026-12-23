package com.example.wordle.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.wordle.data.StatsRepository
import com.example.wordle.model.PlayerStats
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StatsViewModel(
    private val repository: StatsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerStats())
    val uiState: StateFlow<PlayerStats> = _uiState.asStateFlow()

    private var job: Job? = null

    // İstatistik ekranı açılırken çağrılır, o anki kullanıcının verisini dinler
    fun load() {
        job?.cancel()
        _uiState.value = PlayerStats()
        job = viewModelScope.launch {
            repository.observeStats().collect { _uiState.value = it }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { StatsViewModel(StatsRepository()) }
        }
    }
}
