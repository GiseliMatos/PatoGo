package br.edu.utfpr.patogo.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import br.edu.utfpr.patogo.data.model.User
import br.edu.utfpr.patogo.data.model.ActivityLevel
import br.edu.utfpr.patogo.data.model.ActivitySession
import br.edu.utfpr.patogo.ui.components.AppCard
import br.edu.utfpr.patogo.ui.theme.AppBackground
import br.edu.utfpr.patogo.ui.theme.AppOnSurface
import br.edu.utfpr.patogo.ui.theme.AppAccent
import br.edu.utfpr.patogo.ui.theme.AppSecondaryUi
import br.edu.utfpr.patogo.ui.theme.AppSurface
import br.edu.utfpr.patogo.ui.theme.AppSurfaceHigh
import br.edu.utfpr.patogo.ui.theme.PatoGoTheme
import coil.compose.AsyncImage
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.LocalDateTime

@Composable
fun ProfileScreen(
    user: User,
    sessions: List<ActivitySession>,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
    onStartTraining: () -> Unit
) {
    BackHandler(onBack = onBack)
    val totalDurationSeconds = sessions.sumOf { it.durationSeconds }
    val activeTime = "${totalDurationSeconds / 60} min ${totalDurationSeconds % 60} s"
    val totalSteps = sessions.sumOf { it.steps }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        AppCard(color = AppSurfaceHigh) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(68.dp).clip(CircleShape),
                    color = AppSurface
                ) {
                    if (!user.photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = user.photoUrl,
                            contentDescription = "Foto de ${user.name}",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = AppAccent,
                            modifier = Modifier.padding(17.dp)
                        )
                    }
                }
                Column(Modifier.weight(1f).padding(start = 16.dp)) {
                    Text(user.name, style = MaterialTheme.typography.titleLarge, color = AppOnSurface, fontWeight = FontWeight.SemiBold)
                    Text("Perfil pessoal", style = MaterialTheme.typography.bodyMedium, color = AppSecondaryUi)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionTitle("Informações pessoais")
            AppCard(modifier = Modifier.fillMaxWidth(), color = AppSurface) {
                ProfileInfoRow(icon = Icons.Default.Person, label = "Nome", value = user.name)
                Spacer(Modifier.height(18.dp))
                ProfileInfoRow(icon = Icons.Default.Email, label = "E-mail", value = user.email.ifBlank { "Não informado" })
                Spacer(Modifier.height(18.dp))
                ProfileInfoRow(icon = Icons.Default.FitnessCenter, label = "Conta conectada", value = "Google")
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionTitle("Resumo da atividade")
            AppCard(color = AppSurface) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryTile("Treinos", sessions.size.toString(), Modifier.weight(1f))
                    SummaryTile("Tempo ativo", activeTime, Modifier.weight(1f))
                    SummaryTile("Passos", totalSteps.toString(), Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    if (sessions.isEmpty()) "Finalize um treino para começar a ver suas estatísticas." else "Totais das sessões finalizadas neste uso do app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AppOnSurface.copy(alpha = 0.7f)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionTitle("Treinos recentes")
            if (sessions.isEmpty()) {
                AppCard(color = AppSurface) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.DirectionsRun, contentDescription = null, tint = AppSecondaryUi, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("Nenhum treino registrado ainda", style = MaterialTheme.typography.titleMedium, color = AppOnSurface)
                        Spacer(Modifier.height(4.dp))
                        Text("Finalize uma sessão para começar seu histórico.", style = MaterialTheme.typography.bodyMedium, color = AppOnSurface.copy(alpha = 0.7f))
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onStartTraining,
                            colors = ButtonDefaults.buttonColors(containerColor = AppAccent, contentColor = br.edu.utfpr.patogo.ui.theme.AppAccentOn)
                        ) {
                            Text("Começar treino")
                        }
                    }
                }
            } else {
                sessions.sortedByDescending { it.timestamp }.take(5).forEach { session ->
                    ProfileSessionCard(session)
                }
            }
        }

        TextButton(onClick = onSignOut, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Sair da conta", color = AppSecondaryUi, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ProfileSessionCard(session: ActivitySession) {
    val date = DateTimeFormatter.ofPattern("dd/MM/yyyy • HH:mm")
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(session.timestamp))
    val durationMinutes = session.durationSeconds / 60
    val durationSeconds = session.durationSeconds % 60
    val level = when (session.activityLevel) {
        ActivityLevel.LOW -> "Leve"
        ActivityLevel.MODERATE -> "Moderada"
        ActivityLevel.HIGH -> "Intensa"
    }

    AppCard(modifier = Modifier.fillMaxWidth(), color = AppSurface) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.DirectionsRun, contentDescription = null, tint = AppSecondaryUi, modifier = Modifier.size(28.dp))
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text("Treino concluído", style = MaterialTheme.typography.titleMedium, color = AppOnSurface)
                Text(date, style = MaterialTheme.typography.bodySmall, color = AppOnSurface.copy(alpha = 0.7f))
                Spacer(Modifier.height(5.dp))
                Text("${durationMinutes}m ${durationSeconds}s • ${session.steps} passos • $level", style = MaterialTheme.typography.bodyMedium, color = AppSecondaryUi)
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleLarge, color = AppOnSurface)
}

@Composable
private fun ProfileInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = AppAccent, modifier = Modifier.size(22.dp))
        Column(Modifier.padding(start = 14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = AppSecondaryUi)
            Text(value, style = MaterialTheme.typography.bodyLarge, color = AppOnSurface)
        }
    }
}

@Composable
private fun SummaryTile(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = AppAccent)
        Text(label, style = MaterialTheme.typography.labelSmall, color = AppOnSurface.copy(alpha = 0.75f))
    }
}

@Preview(name = "Perfil com treinos", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProfileScreenPreview() {
    val now = LocalDateTime.now().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    PatoGoTheme {
        ProfileScreen(
            user = User(id = "preview-user", name = "Mariana Silva", email = "mariana@example.com"),
            sessions = listOf(
                ActivitySession(userName = "Mariana Silva", activityLevel = ActivityLevel.MODERATE, steps = 1240, timestamp = now, durationSeconds = 1540),
                ActivitySession(userName = "Mariana Silva", activityLevel = ActivityLevel.HIGH, steps = 2180, timestamp = now - 86_400_000L, durationSeconds = 2100)
            ),
            onBack = {},
            onSignOut = {},
            onStartTraining = {}
        )
    }
}
