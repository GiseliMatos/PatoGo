package br.edu.utfpr.patogo.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.utfpr.patogo.PatoGoApplication
import br.edu.utfpr.patogo.data.model.GroupSummary
import br.edu.utfpr.patogo.data.model.User
import br.edu.utfpr.patogo.ui.components.AppCard
import br.edu.utfpr.patogo.ui.components.PrimaryActionButton
import br.edu.utfpr.patogo.ui.theme.AppOnSurface
import br.edu.utfpr.patogo.ui.theme.AppPrimary
import br.edu.utfpr.patogo.ui.theme.AppSecondary
import br.edu.utfpr.patogo.ui.theme.AppSurface
import br.edu.utfpr.patogo.ui.theme.AppSurfaceHigh
import br.edu.utfpr.patogo.ui.theme.RankBronze
import br.edu.utfpr.patogo.ui.theme.RankGold
import br.edu.utfpr.patogo.ui.theme.RankSilver
import br.edu.utfpr.patogo.ui.viewmodel.GroupsViewModel
import java.text.NumberFormat
import java.util.Locale

private fun pointsText(value: Int): String = NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-BR")).format(value)

@Composable
fun GroupsScreen(currentUser: User = User(id = "seed-1", name = "Camila Rocha")) {
    val app = LocalContext.current.applicationContext as PatoGoApplication
    val groupsViewModel: GroupsViewModel = viewModel(
        key = "groups-${currentUser.id}",
        factory = viewModelFactory {
            initializer { GroupsViewModel(app.appContainer.groupRepository, currentUser) }
        }
    )
    val state by groupsViewModel.uiState.collectAsState()
    var activeDialog by rememberSaveable { mutableStateOf<String?>(null) }
    var groupName by rememberSaveable { mutableStateOf("") }
    var inviteCode by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(state.successCount) {
        if (state.successCount > 0) {
            activeDialog = null
            groupName = ""
            inviteCode = ""
        }
    }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Classificação por Grupos", style = MaterialTheme.typography.headlineLarge, color = AppOnSurface)
        Text(
            "Conquiste o pódio somando energia com sua equipe, empresa ou comunidade.",
            color = AppOnSurface.copy(alpha = 0.75f),
            style = MaterialTheme.typography.bodyMedium
        )

        PrimaryActionButton(text = "+ Criar Novo Grupo", onClick = {
            groupsViewModel.clearNotice()
            groupName = ""
            activeDialog = "create"
        })
        OutlinedButton(
            onClick = {
                groupsViewModel.clearNotice()
                inviteCode = ""
                activeDialog = "join"
            },
            modifier = Modifier.fillMaxWidth(),
            shape = CircleShape,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AppOnSurface)
        ) {
            Icon(Icons.Default.GroupAdd, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Entrar com Código", style = MaterialTheme.typography.titleMedium)
        }

        if (state.notice != null && activeDialog == null) {
            AppCard(color = AppSurfaceHigh) {
                Text(state.notice ?: "", color = AppOnSurface)
                TextButton(onClick = { groupsViewModel.clearNotice() }) {
                    Text("Fechar", color = AppPrimary)
                }
            }
        }

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppPrimary)
            }
        } else if (state.errorMessage != null) {
            AppCard(color = AppSurface) {
                Text(state.errorMessage ?: "Erro ao carregar grupos", color = AppOnSurface)
            }
        } else {
            val myGroups = state.groups.filter { currentUser.id in it.group.memberIds }
            if (myGroups.isNotEmpty()) {
                OwnGroupCard(myGroups.first(), state.groups.indexOf(myGroups.first()) + 1)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AppPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Top Equipes", color = AppOnSurface, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                Text("TOP 5 GERAL", color = AppPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }

            if (state.groups.isEmpty()) {
                AppCard(color = AppSurface) {
                    Text("Nenhum grupo cadastrado ainda.", color = AppOnSurface)
                }
            } else {
                state.groups.take(5).forEachIndexed { index, team ->
                    TeamCard(team, index + 1, currentUser.id in team.group.memberIds)
                }
            }

            AppCard(color = AppSurface) {
                Text(
                    "Classificação pela média de pontos de todos os integrantes, incluindo participantes que ainda não pontuaram.",
                    color = AppOnSurface.copy(alpha = 0.72f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }

    when (activeDialog) {
        "create" -> GroupInputDialog(
            title = "Criar novo grupo",
            fieldLabel = "Nome do grupo",
            value = groupName,
            onValueChange = { groupName = it },
            submitting = state.isSubmitting,
            errorMessage = state.notice,
            onDismiss = { activeDialog = null },
            onConfirm = { groupsViewModel.createGroup(groupName) }
        )
        "join" -> GroupInputDialog(
            title = "Entrar com código",
            fieldLabel = "Código de convite",
            value = inviteCode,
            onValueChange = { inviteCode = it },
            submitting = state.isSubmitting,
            errorMessage = state.notice,
            onDismiss = { activeDialog = null },
            onConfirm = { groupsViewModel.joinGroup(inviteCode) }
        )
    }
}

@Composable
private fun GroupInputDialog(
    title: String,
    fieldLabel: String,
    value: String,
    onValueChange: (String) -> Unit,
    submitting: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!submitting) onDismiss() },
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    label = { Text(fieldLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = value.isNotBlank() && !submitting) {
                Text(if (submitting) "Salvando..." else "Confirmar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !submitting) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun OwnGroupCard(group: GroupSummary, position: Int) {
    AppCard(color = AppSurfaceHigh) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("SEU GRUPO", color = AppPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text("● Participando", color = AppPrimary, fontSize = 10.sp)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            GroupLogo(group.group.name.take(2).uppercase(), AppSecondary, Modifier.size(50.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(group.group.name, color = AppOnSurface, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${position}º lugar na classificação geral", color = AppSecondary, style = MaterialTheme.typography.bodySmall)
                Text("Código: ${group.group.code}", color = AppOnSurface.copy(alpha = 0.72f), fontSize = 11.sp)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GroupMetric("MÉDIA DO GRUPO", pointsText(group.averageScore), "PTS", Modifier.weight(1f))
            GroupMetric("INTEGRANTES", "${group.memberCount}", "PESSOAS", Modifier.weight(1f))
        }
    }
}

@Composable
private fun GroupMetric(label: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(14.dp), color = AppSurface) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, color = AppOnSurface.copy(alpha = 0.72f), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, color = AppOnSurface, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                Spacer(modifier = Modifier.width(3.dp))
                Text(unit, color = AppPrimary, fontSize = 9.sp, modifier = Modifier.padding(bottom = 4.dp))
            }
        }
    }
}

@Composable
private fun TeamCard(team: GroupSummary, position: Int, isMember: Boolean) {
    val positionColor = when (position) {
        1 -> RankGold
        2 -> RankSilver
        3 -> RankBronze
        else -> AppOnSurface.copy(alpha = 0.8f)
    }
    AppCard(color = if (isMember) AppSurfaceHigh else AppSurface) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("${position}º", color = positionColor, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.width(28.dp))
            GroupLogo(team.group.name.take(2).uppercase(), positionColor, Modifier.size(44.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(team.group.name, color = AppOnSurface, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    if (isMember) {
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("VOCÊ", color = AppPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text("${team.memberCount} integrantes", color = AppSecondary, fontSize = 10.sp)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(pointsText(team.averageScore), color = if (isMember) AppPrimary else AppOnSurface, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                Text("MÉDIA PTS", color = AppOnSurface.copy(alpha = 0.7f), fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun GroupLogo(initials: String, accent: Color, modifier: Modifier = Modifier) {
    Box(modifier = modifier.clip(CircleShape).background(accent.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
        Text(initials, color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
