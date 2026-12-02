package br.edu.utfpr.patogo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.utfpr.patogo.ui.components.AppCard
import br.edu.utfpr.patogo.ui.components.MetricCard
import br.edu.utfpr.patogo.ui.components.PrimaryActionButton
import br.edu.utfpr.patogo.ui.theme.AppOnSurface
import br.edu.utfpr.patogo.ui.theme.AppPrimary
import br.edu.utfpr.patogo.ui.theme.AppSecondary
import br.edu.utfpr.patogo.ui.theme.AppSurfaceHigh
import br.edu.utfpr.patogo.ui.theme.AppTertiary
import br.edu.utfpr.patogo.ui.theme.MetricLarge

@Composable
fun MonitoringScreen() {
    var isRunning by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AppCard(color = AppSurfaceHigh) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Sensors, contentDescription = null, tint = AppPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SENSOR STREAM", style = MaterialTheme.typography.labelLarge, color = AppPrimary)
                }
                Text(if (isRunning) "ATIVO" else "PAUSADO", style = MaterialTheme.typography.labelLarge, color = if (isRunning) AppTertiary else AppOnSurface)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = 0.83f,
                    modifier = Modifier.size(190.dp),
                    color = AppPrimary,
                    trackColor = AppSurfaceHigh,
                    strokeWidth = 16.dp
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("83%", style = MetricLarge, color = AppOnSurface)
                    Text("POTÊNCIA ATUAL", style = MaterialTheme.typography.labelMedium, color = AppOnSurface.copy(alpha = 0.75f))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text("Movimento intenso", style = MaterialTheme.typography.titleLarge, color = AppOnSurface)
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            MetricCard(value = "00:23:49", label = "tempo", modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(8.dp))
            MetricCard(value = "3.424", label = "passos", modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(8.dp))
            MetricCard(value = "Alta", label = "frequência", modifier = Modifier.weight(1f))
        }

        AppCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Sensors, contentDescription = null, tint = AppSecondary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sensores físicos", style = MaterialTheme.typography.titleLarge, color = AppOnSurface)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("Acelerômetro triaxial", style = MaterialTheme.typography.labelLarge, color = AppOnSurface.copy(alpha = 0.75f))
            Spacer(modifier = Modifier.height(6.dp))
            Text("Eixo X  +0.18      Eixo Y  -9.83      Eixo Z  +1.21", style = MaterialTheme.typography.bodyMedium, color = AppOnSurface)
        }

        PrimaryActionButton(
            text = if (isRunning) "Pausar sessão" else "Iniciar sessão",
            onClick = { isRunning = !isRunning }
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Icon(if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null, tint = AppPrimary)
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isRunning) "Monitoramento em andamento" else "Pronto para começar", color = AppOnSurface.copy(alpha = 0.75f))
        }
    }
}
