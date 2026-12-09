package br.edu.utfpr.patogo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import br.edu.utfpr.patogo.ui.components.AppCard
import br.edu.utfpr.patogo.ui.components.MetricCard
import br.edu.utfpr.patogo.ui.components.PrimaryActionButton
import br.edu.utfpr.patogo.ui.components.SectionHeader
import br.edu.utfpr.patogo.data.model.User
import br.edu.utfpr.patogo.data.model.ActivityLevel
import br.edu.utfpr.patogo.data.model.ActivitySession
import br.edu.utfpr.patogo.data.model.GroupSummary
import br.edu.utfpr.patogo.ui.theme.AppOnSurface
import br.edu.utfpr.patogo.ui.theme.AppPrimary
import br.edu.utfpr.patogo.ui.theme.AppSecondary
import br.edu.utfpr.patogo.ui.theme.AppSurfaceHigh
import br.edu.utfpr.patogo.ui.theme.MetricMedium
import br.edu.utfpr.patogo.ui.viewmodel.HomeViewModel
import java.text.NumberFormat
import java.util.Locale
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    user: User,
    sessions: List<ActivitySession>,
    myGroups: List<GroupSummary>,
    viewModel: HomeViewModel,
    onStartMonitoring: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var selectedGroupId by rememberSaveable { mutableStateOf<String?>(null) }
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Olá, ${user.name.substringBefore(' ')}",
                style = MaterialTheme.typography.headlineMedium,
                color = AppOnSurface
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Pronta para movimentar o seu dia?",
                style = MaterialTheme.typography.bodyMedium,
                color = AppOnSurface.copy(alpha = 0.72f)
            )
        }

        AppCard(color = AppSurfaceHigh) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DirectionsRun, contentDescription = null, tint = AppPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("DESAFIO DE HOJE", style = MaterialTheme.typography.labelLarge, color = AppPrimary)
                }
                Text("ATIVO", style = MaterialTheme.typography.labelMedium, color = AppPrimary)
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("Pontuação coletiva de hoje", style = MaterialTheme.typography.bodyMedium, color = AppOnSurface.copy(alpha = 0.72f))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(state.communityScore?.let { formatHomeNumber(it) } ?: "—", style = MetricMedium, color = AppOnSurface)
                Spacer(modifier = Modifier.width(6.dp))
                Text("PTS", style = MaterialTheme.typography.labelMedium, color = AppPrimary, modifier = Modifier.padding(bottom = 5.dp))
            }
            Text("pontos acumulados pela comunidade hoje", style = MaterialTheme.typography.bodyMedium, color = AppOnSurface.copy(alpha = 0.72f))
            if (state.isLoading) {
                Text("Carregando pontuação...", style = MaterialTheme.typography.labelMedium, color = AppOnSurface.copy(alpha = 0.72f))
            }
            if (state.errorMessage != null) {
                Text(state.errorMessage.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = viewModel::refresh) {
                    Text("Tentar novamente", color = AppPrimary)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            PrimaryActionButton(text = "Iniciar monitoramento", onClick = onStartMonitoring)
        }

        if (myGroups.isNotEmpty()) {
            val selectedGroup = myGroups.firstOrNull { it.group.id == selectedGroupId } ?: myGroups.first()
            var groupMenuExpanded by remember { mutableStateOf(false) }
            AppCard {
                Text("Meta do grupo hoje", style = MaterialTheme.typography.titleLarge, color = AppOnSurface)
                Spacer(Modifier.height(8.dp))
                Box {
                    TextButton(onClick = { groupMenuExpanded = true }) {
                        Text(selectedGroup.group.name, color = AppPrimary, style = MaterialTheme.typography.titleMedium)
                    }
                    DropdownMenu(expanded = groupMenuExpanded, onDismissRequest = { groupMenuExpanded = false }) {
                        myGroups.forEach { group ->
                            DropdownMenuItem(
                                text = { Text(group.group.name) },
                                onClick = {
                                    selectedGroupId = group.group.id
                                    groupMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                val stepsGoal = selectedGroup.group.goalSteps
                val minutesGoal = selectedGroup.group.goalMonitoredMinutes
                if (stepsGoal == null && minutesGoal == null) {
                    Text("O administrador ainda não definiu uma meta para este grupo.", color = AppOnSurface.copy(alpha = 0.72f))
                } else {
                    if (stepsGoal != null) {
                        Text("Passos: ${formatHomeNumber(selectedGroup.todaySteps.toLong())} / ${formatHomeNumber(stepsGoal.toLong())}", color = AppOnSurface)
                    }
                    if (minutesGoal != null) {
                        val monitoredSeconds = selectedGroup.todayMonitoredSeconds
                        Text(
                            "Tempo monitorado: ${monitoredSeconds / 60} min ${monitoredSeconds % 60} s / $minutesGoal min",
                            color = AppOnSurface
                        )
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            MetricCard(value = "—", label = "minutos hoje", modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(10.dp))
            MetricCard(value = state.steps?.let { formatHomeNumber(it.toLong()) } ?: "—", label = "passos hoje", modifier = Modifier.weight(1f))
        }

        Text("Os minutos de atividade ainda não estão disponíveis no servidor.", style = MaterialTheme.typography.bodySmall, color = AppOnSurface.copy(alpha = 0.65f))

        SectionHeader(title = "Minha atividade", action = "Hoje")
        if (sessions.isEmpty()) {
            AppCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ActivityIcon(iconColor = AppSecondary) {
                        Icon(Icons.Default.MonitorHeart, contentDescription = null, tint = AppSecondary)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Nenhuma sessão registrada", style = MaterialTheme.typography.titleMedium, color = AppOnSurface)
                        Text("Finalize um treino para ver seu histórico aqui.", style = MaterialTheme.typography.bodyMedium, color = AppOnSurface.copy(alpha = 0.7f))
                    }
                    Icon(Icons.Default.Timer, contentDescription = null, tint = AppOnSurface.copy(alpha = 0.5f))
                }
            }
        } else {
            sessions.sortedByDescending { it.timestamp }.take(5).forEach { session ->
                RecentSessionCard(session)
            }
        }

        SectionHeader(title = "Seu progresso")
        AppCard(color = AppSurfaceHigh) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                ActivityIcon(iconColor = AppPrimary) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AppPrimary)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Posição individual hoje", style = MaterialTheme.typography.bodyMedium, color = AppOnSurface.copy(alpha = 0.7f))
                    Text(
                        text = when {
                            state.isLoading -> "Carregando..."
                            state.errorMessage != null -> "Indisponível"
                            state.position != null -> "${state.position}º lugar"
                            else -> "Ainda não classificado"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = AppOnSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentSessionCard(session: ActivitySession) {
    val date = DateTimeFormatter.ofPattern("dd/MM • HH:mm")
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(session.timestamp))
    val minutes = session.durationSeconds / 60
    val seconds = session.durationSeconds % 60
    val intensity = when (session.activityLevel) {
        ActivityLevel.LOW -> "Leve"
        ActivityLevel.MODERATE -> "Moderada"
        ActivityLevel.HIGH -> "Intensa"
    }

    AppCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ActivityIcon(iconColor = AppSecondary) {
                Icon(Icons.Default.DirectionsRun, contentDescription = null, tint = AppSecondary)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Treino concluído", style = MaterialTheme.typography.titleMedium, color = AppOnSurface)
                Text(date, style = MaterialTheme.typography.bodySmall, color = AppOnSurface.copy(alpha = 0.7f))
                Spacer(Modifier.height(6.dp))
                Text("${minutes}m ${seconds}s  •  ${session.steps} passos  •  $intensity", style = MaterialTheme.typography.bodyMedium, color = AppSecondary)
            }
            Icon(Icons.Default.Timer, contentDescription = null, tint = AppOnSurface.copy(alpha = 0.55f))
        }
    }
}

@Composable
private fun ActivityIcon(
    iconColor: Color,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = iconColor.copy(alpha = 0.12f)
    ) {
        content()
    }
}

private fun formatHomeNumber(value: Long): String =
    NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-BR")).format(value)
