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
import br.edu.utfpr.patogo.data.model.User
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
    private val currentUser: () -> User
) : ViewModel() {

    private val _uiState = MutableStateFlow(MonitoringUiState())
    val uiState: StateFlow<MonitoringUiState> = _uiState.asStateFlow()

    /** Estado do último envio e quantidade de pacotes aguardando reenvio (card de telemetria). */
    val uplinkStatus: StateFlow<UplinkStatus> = syncManager.uplinkStatus
    val pendingPackets: StateFlow<Int> = syncManager.pendingPackets

    private var sensorJob: Job? = null
    private var timerJob: Job? = null

    private var startedAtMillis = 0L
    private var accumulatedMillis = 0L

    /** Pontuação da sessão enviada ao ranking: 1 ponto por passo. */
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

        // envia a pontuação acumulada ao servidor a cada 10 s enquanto a sessão está ativa
        syncManager.start(currentUser(), { sessionScore })
    }

    /** Para sensores e cronômetro (e o ciclo de envio), sem enviar nada. */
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

    /** Pausar: para tudo e envia o que ainda não foi enviado. */
    private fun stopMonitoring() {
        stopSensors()
        val user = currentUser()
        val score = sessionScore
        viewModelScope.launch { syncManager.flushNow(user, score) }
    }

    /** "Finalizar e salvar treino": envia o restante, zera a sessão e prepara uma nova. */
    fun finishSession() {
        if (_uiState.value.isRunning) stopSensors()
        val user = currentUser()
        val finalScore = sessionScore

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
                    currentUser = container::currentUser
                )
            }
        }
    }
}