package br.edu.utfpr.patogo.ui.viewmodel

import androidx.lifecycle.ViewModel
import br.edu.utfpr.patogo.data.model.ActivityLevel
import br.edu.utfpr.patogo.data.model.ActivitySession
import br.edu.utfpr.patogo.data.repository.ActivityRepository

class MonitoringViewModel(
    private val activityRepository: ActivityRepository
) : ViewModel() {

    fun saveCurrentActivity(
        userName: String,
        activityLevel: ActivityLevel,
        steps: Int,
        timestamp: Long
    ): Result<ActivitySession> = activityRepository.saveSession(
        ActivitySession(
            userName = userName,
            activityLevel = activityLevel,
            steps = steps,
            timestamp = timestamp
        )
    )
}
