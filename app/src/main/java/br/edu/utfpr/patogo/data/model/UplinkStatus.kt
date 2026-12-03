package br.edu.utfpr.patogo.data.model

sealed class UplinkStatus {
    data object Idle : UplinkStatus()
    data object Sending : UplinkStatus()
    data class Success(
        val httpCode: Int,
        val timestamp: Long
    ) : UplinkStatus()

    data class Failure(
        val message: String
    ) : UplinkStatus()
}
