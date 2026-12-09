package br.edu.utfpr.patogo.ui.screens

import android.content.res.Configuration
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import br.edu.utfpr.patogo.ui.components.AppCard
import br.edu.utfpr.patogo.ui.components.MetricCard
import br.edu.utfpr.patogo.ui.components.PrimaryActionButton
import br.edu.utfpr.patogo.ui.theme.AppOnSurface
import br.edu.utfpr.patogo.ui.theme.AppBackground
import br.edu.utfpr.patogo.ui.theme.AppAccent
import br.edu.utfpr.patogo.ui.theme.AppSecondaryUi
import br.edu.utfpr.patogo.ui.theme.AppSurfaceHigh
import br.edu.utfpr.patogo.ui.theme.AppTertiaryUi
import br.edu.utfpr.patogo.ui.theme.PatoGoTheme
import br.edu.utfpr.patogo.ui.theme.MetricLarge
import br.edu.utfpr.patogo.ui.viewmodel.MonitoringViewModel
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import br.edu.utfpr.patogo.ui.components.TelemetryUplinkCard

@Composable
fun MonitoringScreen(viewModel: MonitoringViewModel) {
    val state by viewModel.uiState.collectAsState()
    val uplinkStatus by viewModel.uplinkStatus.collectAsState()
    val pendingPackets by viewModel.pendingPackets.collectAsState()

    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { viewModel.toggleSession() }

    val formattedTime = remember(state.elapsedTimeSeconds) {
        val hours = state.elapsedTimeSeconds / 3600
        val minutes = (state.elapsedTimeSeconds % 3600) / 60
        val seconds = state.elapsedTimeSeconds % 60
        String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }
    val hasSession = state.stepCount > 0 || state.elapsedTimeSeconds > 0

    Box(modifier = Modifier.fillMaxSize()) {
      Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
            .padding(bottom = if (hasSession) 144.dp else 84.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        AppCard(color = AppSurfaceHigh) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Sensors, contentDescription = null, tint = AppAccent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SENSOR STREAM", style = MaterialTheme.typography.labelLarge, color = AppAccent)
                }
                Text(if (state.isRunning) "ATIVO" else "PAUSADO", style = MaterialTheme.typography.labelLarge, color = if (state.isRunning) AppTertiaryUi else AppOnSurface)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { state.currentIntensity / 100f },
                    modifier = Modifier.size(190.dp),
                    color = AppAccent,
                    trackColor = AppSurfaceHigh,
                    strokeWidth = 16.dp
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${state.currentIntensity.toInt()}%", style = MetricLarge, color = AppOnSurface)
                    Text("POTÊNCIA ATUAL", style = MaterialTheme.typography.labelMedium, color = AppOnSurface.copy(alpha = 0.75f))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(if (state.currentIntensity > 50f) "Movimento intenso" else "Movimento moderado/baixo", style = MaterialTheme.typography.titleLarge, color = AppOnSurface)
        }

        MonitoringMetricCards(
            formattedTime = formattedTime,
            steps = state.stepCount,
            frequency = if (state.currentIntensity > 60f) "Alta" else "Normal"
        )

        AppCard {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Sensors, contentDescription = null, tint = AppSecondaryUi)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sensores físicos", style = MaterialTheme.typography.titleLarge, color = AppOnSurface)
                }
                Spacer(modifier = Modifier.height(12.dp))
                val r = state.currentReading
                SensorReadingsCard(r.ax, r.ay, r.az)
            }
        }

        TelemetryUplinkCard(status = uplinkStatus, pendingPackets = pendingPackets)

      }

      Column(
          modifier = Modifier
              .align(Alignment.BottomCenter)
              .fillMaxWidth()
              .background(AppBackground)
              .padding(horizontal = 18.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        PrimaryActionButton(
            text = when {
                state.isRunning -> "Pausar sessão"
                state.elapsedTimeSeconds > 0L || state.stepCount > 0 -> "Retomar sessão"
                else -> "Iniciar sessão"
            },
            onClick = {
                val needsPermission = !state.isRunning &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) !=
                        PackageManager.PERMISSION_GRANTED

                if (needsPermission) permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                else viewModel.toggleSession()
            }
        )
        if (!state.isRunning && hasSession) {
            OutlinedButton(
                onClick = { viewModel.finishSession() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Finalizar e salvar treino")
            }
        }
      }
    }
}

@Composable
private fun MonitoringMetricCards(formattedTime: String, steps: Int, frequency: String) {
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val cell = Modifier.weight(1f).fillMaxHeight()
        Box(cell, propagateMinConstraints = true) {
            MetricCard(
                value = formattedTime,
                label = "tempo",
                valueStyle = MaterialTheme.typography.titleSmall.copy(fontSize = 17.sp),
                contentPadding = 8.dp
            )
        }
        Box(cell, propagateMinConstraints = true) {
            MetricCard(
                value = "$steps",
                label = "passos",
                valueStyle = MaterialTheme.typography.titleMedium,
                contentPadding = 8.dp
            )
        }
        Box(cell, propagateMinConstraints = true) {
            MetricCard(
                value = frequency,
                label = "frequência",
                valueStyle = MaterialTheme.typography.titleSmall.copy(fontSize = 16.sp),
                contentPadding = 8.dp
            )
        }
    }
}

@Composable
private fun SensorReadingsCard(x: Float, y: Float, z: Float) {
    Text("Acelerômetro triaxial", style = MaterialTheme.typography.labelLarge, color = AppOnSurface.copy(alpha = 0.75f))
    Spacer(modifier = Modifier.height(6.dp))
    Row(modifier = Modifier.fillMaxWidth()) {
        listOf("Eixo X" to x, "Eixo Y" to y, "Eixo Z" to z).forEach { (axis, value) ->
            Column(modifier = Modifier.weight(1f)) {
                Text(axis, style = MaterialTheme.typography.bodyMedium, color = AppOnSurface)
                Text(String.format("%.2f", value), style = MaterialTheme.typography.bodyMedium, color = AppOnSurface, maxLines = 1)
            }
        }
    }
}

@Preview(name = "Métricas do monitoramento", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MonitoringComponentsPreview() {
    PatoGoTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MonitoringMetricCards("00:23:49", 3424, "Alta")
            AppCard {
                Column(Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Sensors, contentDescription = null, tint = AppSecondaryUi)
                    SensorReadingsCard(0.18f, -9.83f, 1.21f)
                }
            }
        }
    }
}
