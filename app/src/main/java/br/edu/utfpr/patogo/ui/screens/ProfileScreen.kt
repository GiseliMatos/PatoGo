package br.edu.utfpr.patogo.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.edu.utfpr.patogo.data.model.User
import br.edu.utfpr.patogo.ui.components.AppCard
import br.edu.utfpr.patogo.ui.theme.AppBackground
import br.edu.utfpr.patogo.ui.theme.AppOnSurface
import br.edu.utfpr.patogo.ui.theme.AppPrimary
import br.edu.utfpr.patogo.ui.theme.AppSecondary
import br.edu.utfpr.patogo.ui.theme.AppSurface
import br.edu.utfpr.patogo.ui.theme.AppSurfaceHigh

@Composable
fun ProfileScreen(
    user: User,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
    onStartTraining: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = AppOnSurface)
            }
            Text("Meu perfil", style = MaterialTheme.typography.headlineSmall, color = AppOnSurface)
        }

        AppCard(color = AppSurfaceHigh) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(68.dp).clip(CircleShape),
                    color = AppSurface
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = AppPrimary,
                        modifier = Modifier.padding(17.dp)
                    )
                }
                Column(Modifier.weight(1f).padding(start = 16.dp)) {
                    Text(user.name, style = MaterialTheme.typography.titleLarge, color = AppOnSurface, fontWeight = FontWeight.SemiBold)
                    Text("Perfil pessoal", style = MaterialTheme.typography.bodyMedium, color = AppSecondary)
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
                    SummaryTile("Treinos", "—", Modifier.weight(1f))
                    SummaryTile("Tempo ativo", "—", Modifier.weight(1f))
                    SummaryTile("Passos", "—", Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "Seu resumo será atualizado conforme os treinos forem registrados.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AppOnSurface.copy(alpha = 0.7f)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionTitle("Treinos recentes")
            AppCard(color = AppSurface) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.DirectionsRun, contentDescription = null, tint = AppSecondary, modifier = Modifier.size(32.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("Nenhum treino registrado ainda", style = MaterialTheme.typography.titleMedium, color = AppOnSurface)
                    Spacer(Modifier.height(4.dp))
                    Text("Finalize uma sessão para começar seu histórico.", style = MaterialTheme.typography.bodyMedium, color = AppOnSurface.copy(alpha = 0.7f))
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onStartTraining,
                        colors = ButtonDefaults.buttonColors(containerColor = AppPrimary, contentColor = AppBackground)
                    ) {
                        Text("Começar treino")
                    }
                }
            }
        }

        TextButton(onClick = onSignOut, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Sair da conta", color = AppSecondary, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(8.dp))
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
        Icon(icon, contentDescription = null, tint = AppPrimary, modifier = Modifier.size(22.dp))
        Column(Modifier.padding(start = 14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = AppSecondary)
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
        Text(value, style = MaterialTheme.typography.headlineSmall, color = AppPrimary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = AppOnSurface.copy(alpha = 0.75f))
    }
}
