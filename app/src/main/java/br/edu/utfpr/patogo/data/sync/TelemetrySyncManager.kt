package br.edu.utfpr.patogo.data.sync

import br.edu.utfpr.patogo.data.model.TelemetryPayload
import br.edu.utfpr.patogo.data.model.UplinkStatus
import br.edu.utfpr.patogo.data.model.User
import br.edu.utfpr.patogo.data.repository.TelemetryRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock









class TelemetrySyncManager(
    private val repository: TelemetryRepository,
    private val scope: CoroutineScope,
    private val clock: () -> Long = { System.currentTimeMillis() }
) {
    private val queue = ArrayDeque<TelemetryPayload>()
    private val mutex = Mutex()
    private var loop: Job? = null
    private var lastSentTotal = 0

    private val _pendingPackets = MutableStateFlow(0)
    val pendingPackets: StateFlow<Int> = _pendingPackets.asStateFlow()

    val uplinkStatus: StateFlow<UplinkStatus> get() = repository.uplinkStatus

    fun start(user: User, totalScoreProvider: () -> Int, intervalMs: Long = 10_000) {
        loop?.cancel()
        loop = scope.launch {
            while (isActive) {
                delay(intervalMs)
                flushNow(user, totalScoreProvider())
            }
        }
    }





    suspend fun finish(user: User, finalTotalScore: Int) {
        loop?.cancel()
        loop = null
        mutex.withLock {
            flushLocked(user, finalTotalScore)
            lastSentTotal = 0
        }
    }


    fun pause() {
        loop?.cancel()
        loop = null
    }

    suspend fun flushNow(user: User, totalScore: Int) = mutex.withLock {
        flushLocked(user, totalScore)
    }

    private suspend fun flushLocked(user: User, totalScore: Int) {
        val delta = totalScore - lastSentTotal
        if (delta > 0) {
            queue.addLast(TelemetryPayload(user.id, user.name, clock(), delta))
            lastSentTotal = totalScore
        } else if (delta < 0) {
            lastSentTotal = totalScore
        }
        _pendingPackets.value = queue.size

        while (queue.isNotEmpty()) {
            if (repository.send(queue.first()).isSuccess) {
                queue.removeFirst()
                _pendingPackets.value = queue.size
            } else {
                break
            }
        }
    }
}