package br.edu.utfpr.patogo.ui.viewmodel

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.utfpr.patogo.data.sensor.ActivitySensorManager
import br.edu.utfpr.patogo.data.sensor.SensorReading
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MonitoringUiState(
    val isRunning: Boolean = false,
    val currentIntensity: Float = 0f,
    val stepCount: Int = 0,
    val elapsedTimeSeconds: Long = 0L,
    val currentReading: SensorReading = SensorReading(0f, 0f, 0f, 0f, 0f, 0f, 0, 0f)
)

class MonitoringViewModel(
    private val sensorManager: ActivitySensorManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MonitoringUiState())
    val uiState: StateFlow<MonitoringUiState> = _uiState.asStateFlow()

    private var sensorJob: Job? = null
    private var timerJob: Job? = null

    private var startedAtMillis = 0L
    private var accumulatedMillis = 0L // time from previous runs, before pauses

    fun toggleSession() {
        if (_uiState.value.isRunning) stopMonitoring() else startMonitoring()
    }

    private fun startMonitoring() {
        _uiState.update { it.copy(isRunning = true) }
        startedAtMillis = SystemClock.elapsedRealtime()

        sensorJob = viewModelScope.launch {
            sensorManager.sensorDataFlow().collect { reading ->
                _uiState.update { current ->
                    current.copy(
                        currentIntensity = reading.intensityScore,
                        stepCount = current.stepCount + reading.stepsIncrement,
                        currentReading = reading
                    )
                }
            }
        }

        timerJob = viewModelScope.launch {
            while (true) {
                delay(250L)
                val totalMillis =
                    accumulatedMillis + SystemClock.elapsedRealtime() - startedAtMillis
                _uiState.update { it.copy(elapsedTimeSeconds = totalMillis / 1000) }
            }
        }
    }

    private fun stopMonitoring() {
        sensorJob?.cancel()
        timerJob?.cancel()
        accumulatedMillis += SystemClock.elapsedRealtime() - startedAtMillis

        _uiState.update {
            it.copy(
                isRunning = false,
                currentIntensity = 0f,
                elapsedTimeSeconds = accumulatedMillis / 1000
            )
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY])
                MonitoringViewModel(ActivitySensorManager(application))
            }
        }
    }
}
