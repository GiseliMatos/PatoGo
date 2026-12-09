package br.edu.utfpr.patogo.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import br.edu.utfpr.patogo.data.model.UplinkStatus
import br.edu.utfpr.patogo.ui.theme.AppBackground
import br.edu.utfpr.patogo.ui.theme.AppError
import br.edu.utfpr.patogo.ui.theme.AppOnSurface
import br.edu.utfpr.patogo.ui.theme.AppSecondaryUi
import br.edu.utfpr.patogo.ui.theme.AppSurfaceHigh
import br.edu.utfpr.patogo.ui.theme.AppTertiaryUi
import br.edu.utfpr.patogo.ui.theme.PatoGoTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault())


@Composable
fun TelemetryUplinkCard(
    status: UplinkStatus,
    pendingPackets: Int,
    modifier: Modifier = Modifier
) {
    val badge: String
    val color = when (status) {
        UplinkStatus.Idle -> AppOnSurface.copy(alpha = 0.7f)
        UplinkStatus.Sending -> AppSecondaryUi
        is UplinkStatus.Success -> AppTertiaryUi
        is UplinkStatus.Failure -> AppError
    }
    val icon = when (status) {
        is UplinkStatus.Success -> Icons.Default.CloudDone
        is UplinkStatus.Failure -> Icons.Default.CloudOff
        else -> Icons.Default.CloudUpload
    }
    val detail: String
    when (status) {
        UplinkStatus.Idle -> { badge = "UPLINK"; detail = "Nenhum pacote enviado ainda" }
        UplinkStatus.Sending -> { badge = "ENVIANDO"; detail = "Enviando pacote de telemetria…" }
        is UplinkStatus.Success -> {
            badge = "HTTP ${status.httpCode}"
            detail = "Último envio às ${timeFormatter.format(Instant.ofEpochMilli(status.timestamp))}"
        }
        is UplinkStatus.Failure -> { badge = "FALHA"; detail = status.message }
    }

    AppCard(modifier = modifier, color = AppSurfaceHigh) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = color)
                Spacer(modifier = Modifier.width(8.dp))
                Text("TELEMETRIA REMOTA", style = MaterialTheme.typography.labelLarge, color = color)
            }
            Text(badge, style = MaterialTheme.typography.labelLarge, color = color)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = AppOnSurface)
        if (pendingPackets > 0) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "$pendingPackets pacote(s) na fila para reenvio",
                style = MaterialTheme.typography.labelMedium,
                color = AppOnSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Preview(name = "Telemetria remota", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TelemetryUplinkCardPreview() {
    PatoGoTheme {
        Column(
            modifier = Modifier.fillMaxWidth().background(AppBackground).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TelemetryUplinkCard(status = UplinkStatus.Idle, pendingPackets = 2)
            TelemetryUplinkCard(
                status = UplinkStatus.Success(httpCode = 200, timestamp = System.currentTimeMillis()),
                pendingPackets = 0
            )
        }
    }
}
