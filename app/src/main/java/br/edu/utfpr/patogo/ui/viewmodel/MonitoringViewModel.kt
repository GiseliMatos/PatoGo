package br.edu.utfpr.patogo.ui.viewmodel

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.utfpr.patogo.PatoGoApplication
import br.edu.utfpr.patogo.data.model.UplinkStatus
import br.edu.utfpr.patogo.data.model.ActivityLevel
import br.edu.utfpr.patogo.data.model.ActivitySession
import br.edu.utfpr.patogo.data.model.User
import br.edu.utfpr.patogo.data.repository.ActivityRepository
import br.edu.utfpr.patogo.data.sensor.ActivitySensorManager
import br.edu.utfpr.patogo.data.sensor.SensorReading
import br.edu.utfpr.patogo.data.sync.TelemetrySyncManager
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
    val currentReading: SensorReading = SensorReading(0f, 0f, 0f, 0, 0f)
)

class MonitoringViewModel(
    private val sensorManager: ActivitySensorManager,
    private val syncManager: TelemetrySyncManager,
    private val activityRepository: ActivityRepository,
    private val currentUser: () -> User
) : ViewModel() {

    private val _uiState = MutableStateFlow(MonitoringUiState())
    val uiState: StateFlow<MonitoringUiState> = _uiState.asStateFlow()


    val uplinkStatus: StateFlow<UplinkStatus> = syncManager.uplinkStatus
    val pendingPackets: StateFlow<Int> = syncManager.pendingPackets

    private var sensorJob: Job? = null
    private var timerJob: Job? = null

    private var startedAtMillis = 0L
    private var accumulatedMillis = 0L


    private val sessionScore: Int get() = _uiState.value.stepCount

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


        syncManager.start(currentUser(), { sessionScore })
    }


    private fun stopSensors() {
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
        syncManager.pause()
    }


    private fun stopMonitoring() {
        stopSensors()
        val user = currentUser()
        val score = sessionScore
        viewModelScope.launch { syncManager.flushNow(user, score) }
    }


    fun finishSession() {
        val finalIntensity = _uiState.value.currentIntensity
        if (_uiState.value.isRunning) stopSensors()
        val user = currentUser()
        val finishedState = _uiState.value
        val finalScore = sessionScore

        if (finishedState.elapsedTimeSeconds > 0L || finishedState.stepCount > 0) {
            val activityLevel = when {
                finalIntensity >= 65f -> ActivityLevel.HIGH
                finalIntensity >= 30f -> ActivityLevel.MODERATE
                else -> ActivityLevel.LOW
            }
            activityRepository.saveSession(
                ActivitySession(
                    userId = user.id,
                    userName = user.name,
                    activityLevel = activityLevel,
                    steps = finishedState.stepCount,
                    timestamp = System.currentTimeMillis(),
                    durationSeconds = finishedState.elapsedTimeSeconds
                )
            )
        }

        accumulatedMillis = 0L
        startedAtMillis = 0L
        _uiState.value = MonitoringUiState()

        viewModelScope.launch { syncManager.finish(user, finalScore) }
    }

    override fun onCleared() {
        syncManager.pause()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY]) as PatoGoApplication
                val container = application.appContainer
                MonitoringViewModel(
                    sensorManager = ActivitySensorManager(application),
                    syncManager = container.telemetrySyncManager,
                    activityRepository = container.activityRepository,
                    currentUser = container::currentUser
                )
            }
        }
    }
}
