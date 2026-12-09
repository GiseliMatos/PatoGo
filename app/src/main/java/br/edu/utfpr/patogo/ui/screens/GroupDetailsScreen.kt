package br.edu.utfpr.patogo.ui.screens

import android.content.res.Configuration
import android.content.Intent
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import br.edu.utfpr.patogo.data.model.GroupSummary
import br.edu.utfpr.patogo.data.model.RankingEntry
import br.edu.utfpr.patogo.data.model.RankingFilter
import br.edu.utfpr.patogo.data.model.User
import br.edu.utfpr.patogo.data.repository.RankingRepository
import br.edu.utfpr.patogo.data.repository.PublicUserProfile
import br.edu.utfpr.patogo.data.repository.UserProfileRepository
import br.edu.utfpr.patogo.ui.components.AppCard
import br.edu.utfpr.patogo.ui.components.UserAvatar
import br.edu.utfpr.patogo.ui.theme.AppOnSurface
import br.edu.utfpr.patogo.ui.theme.AppAccent
import br.edu.utfpr.patogo.ui.theme.AppSurface
import br.edu.utfpr.patogo.ui.theme.AppSurfaceHigh
import br.edu.utfpr.patogo.ui.theme.PatoGoTheme
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate

@Composable
internal fun GroupDetailsScreen(
    summary: GroupSummary,
    position: Int,
    currentUser: User,
    rankingRepository: RankingRepository,
    userProfileRepository: UserProfileRepository,
    onBack: () -> Unit,
    onNotice: (String) -> Unit,
    onRename: () -> Unit,
    onEditGoals: () -> Unit,
    onDelete: () -> Unit,
    onLeave: () -> Unit,
    onRemove: (String, String) -> Unit,
    actionsEnabled: Boolean
) {
    val group = summary.group
    val isMember = currentUser.id in group.memberIds
    val isOwner = isMember && group.ownerId == currentUser.id
    var showGoalCelebration by remember(group.id) { mutableStateOf(false) }
    var groupMenuExpanded by remember(group.id, currentUser.id, isMember, isOwner) { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(group.id) {
        val stepsReached = group.goalSteps?.let { summary.todaySteps >= it } ?: false
        val minutesReached = group.goalMonitoredMinutes?.let {
            summary.todayMonitoredSeconds >= it.toLong() * 60L
        } ?: false
        val hasGoal = group.goalSteps != null || group.goalMonitoredMinutes != null
        if (isMember && hasGoal && (stepsReached || minutesReached)) {
            val key = "${currentUser.id}_${group.id}_${LocalDate.now()}"
            val preferences = context.getSharedPreferences("group_goal_celebrations", Context.MODE_PRIVATE)
            if (!preferences.getBoolean(key, false)) {
                preferences.edit().putBoolean(key, true).apply()
                showGoalCelebration = true
            }
        }
    }
    val clipboard = LocalClipboardManager.current
    var rankingError by remember(group.id, currentUser.id, isMember) { mutableStateOf(false) }
    val rankingFlow = remember(rankingRepository, currentUser.id, group.id, isMember) {
        if (isMember) {
            rankingRepository.observeRanking(RankingFilter.GENERAL, currentUser.id)
                .catch { rankingError = true }
        } else {
            flowOf(emptyList())
        }
    }
    val ranking = key(rankingFlow) {
        rankingFlow.collectAsState(initial = null as List<RankingEntry>?).value
    }
    val profileIds = group.memberIds.filter { it != currentUser.id }.distinct().sorted()
    var profileError by remember(group.id, currentUser.id, isMember, profileIds) { mutableStateOf(false) }
    val profilesFlow = remember(userProfileRepository, currentUser.id, group.id, isMember, profileIds) {
        if (isMember) {
            userProfileRepository.observeProfiles(profileIds)
                .catch { profileError = true }
        } else {
            flowOf(emptyMap<String, PublicUserProfile>())
        }
    }
    val profiles = key(profilesFlow) {
        profilesFlow.collectAsState(initial = null as Map<String, PublicUserProfile>?).value
    }
    val scores = ranking.orEmpty().associateBy { it.userId }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                GroupPageHeader("Detalhes do grupo", onBack)
            }
            if (isMember) {
                Box {
                    IconButton(onClick = { groupMenuExpanded = true }, enabled = actionsEnabled) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Opções do grupo", tint = AppOnSurface)
                    }
                    DropdownMenu(expanded = groupMenuExpanded, onDismissRequest = { groupMenuExpanded = false }) {
                        if (isOwner) {
                            DropdownMenuItem(text = { Text("Definir metas do grupo") }, onClick = {
                                groupMenuExpanded = false
                                onEditGoals()
                            })
                            DropdownMenuItem(text = { Text("Editar nome do grupo") }, onClick = {
                                groupMenuExpanded = false
                                onRename()
                            })
                            DropdownMenuItem(text = { Text("Excluir grupo", color = MaterialTheme.colorScheme.error) }, onClick = {
                                groupMenuExpanded = false
                                onDelete()
                            })
                        } else {
                            DropdownMenuItem(text = { Text("Sair do grupo", color = MaterialTheme.colorScheme.error) }, onClick = {
                                groupMenuExpanded = false
                                onLeave()
                            })
                        }
                    }
                }
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(top = 8.dp, bottom = 72.dp)) {
            item {
                AnimatedVisibility(
                    visible = showGoalCelebration,
                    enter = fadeIn() + scaleIn(initialScale = 0.88f),
                    exit = fadeOut()
                ) {
                    AppCard(color = AppSurfaceHigh) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AppAccent)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Meta batida!", color = AppAccent, style = MaterialTheme.typography.titleLarge)
                                Text("Parabéns! O grupo ${group.name} alcançou a meta de hoje.", color = AppOnSurface)
                            }
                        }
                    }
                }
            }
            item {
                Text(group.name, style = MaterialTheme.typography.headlineMedium, color = AppOnSurface)
                Text("${position}º lugar na classificação geral", color = AppAccent)
                if (isMember) Text(if (group.ownerId == currentUser.id) "Administrador" else "Integrante", color = AppOnSurface)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DetailMetric("Média de pontos", pointsText(summary.averageScore), Modifier.weight(1f))
                    DetailMetric("Integrantes", summary.memberCount.toString(), Modifier.weight(1f))
                }
            }
            item { DetailMetric("Pontuação total", pointsText(summary.totalScore), Modifier.fillMaxWidth()) }
            item {
                AppCard(color = AppSurfaceHigh) {
                    Text("Progresso das metas de hoje", color = AppOnSurface, style = MaterialTheme.typography.titleLarge)
                    val stepsGoal = group.goalSteps
                    val minutesGoal = group.goalMonitoredMinutes
                    if (stepsGoal == null && minutesGoal == null) {
                        Text("O administrador ainda não definiu metas.", color = AppOnSurface.copy(alpha = 0.72f))
                    } else {
                        if (stepsGoal != null) {
                            GoalProgress("Passos", summary.todaySteps.toLong(), stepsGoal.toLong(), pointsText(summary.todaySteps), pointsText(stepsGoal))
                        }
                        if (minutesGoal != null) {
                            val targetSeconds = minutesGoal.toLong() * 60L
                            GoalProgress(
                                title = "Tempo monitorado",
                                current = summary.todayMonitoredSeconds,
                                target = targetSeconds,
                                currentText = formatMonitoredTime(summary.todayMonitoredSeconds),
                                targetText = "$minutesGoal min"
                            )
                        }
                    }
                }
            }
            if (isMember) {
                item {
                    AppCard(color = AppSurface) {
                        Text("Código de convite", color = AppOnSurface)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(group.code, modifier = Modifier.weight(1f), color = AppAccent, style = MaterialTheme.typography.headlineSmall)
                            TextButton(onClick = {
                                clipboard.setText(AnnotatedString(group.code))
                                onNotice("Código copiado!")
                            }) { Text("Copiar", color = AppAccent) }
                        }
                        OutlinedButton(onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Participe do grupo ${group.name} no PatoGo! Código: ${group.code}")
                            }
                            context.startActivity(Intent.createChooser(intent, "Compartilhar convite"))
                        }, modifier = Modifier.fillMaxWidth()) { Text("Compartilhar convite", color = AppAccent) }
                    }
                }
                item { Text("Participantes (${summary.memberCount})", style = MaterialTheme.typography.titleLarge, color = AppOnSurface) }
                if (rankingError) {
                    item { Text("Não foi possível carregar a pontuação dos participantes.", color = AppOnSurface) }
                } else if (ranking == null) {
                    item { CircularProgressIndicator(color = AppAccent) }
                } else {
                    val members = group.memberIds.sortedByDescending { scores[it]?.totalScore ?: 0 }
                    items(members.size, key = { members[it] }) { index ->
                        val id = members[index]
                        val entry = scores[id]
                        val name = if (id == currentUser.id) {
                            "${currentUser.name} (você)"
                        } else {
                            profiles?.get(id)?.name ?: entry?.userName ?: if (profiles == null && !profileError) {
                                "Carregando nome..."
                            } else {
                                "Nome indisponível"
                            }
                        }
                        val photoUrl = if (id == currentUser.id) currentUser.photoUrl else profiles?.get(id)?.photoUrl
                        AppCard(color = AppSurface) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                UserAvatar(name, photoUrl, AppAccent, Modifier.size(44.dp))
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(name, color = AppOnSurface, fontWeight = FontWeight.Medium)
                                    Text(if (id == group.ownerId) "Administrador" else "Integrante", style = MaterialTheme.typography.bodySmall, color = AppOnSurface.copy(alpha = 0.7f))
                                }
                                Text("${pointsText(entry?.totalScore ?: 0)} pts", color = AppAccent)
                                if (isOwner && id != group.ownerId) {
                                    var memberMenuExpanded by remember(group.id, id) { mutableStateOf(false) }
                                    Box {
                                        IconButton(onClick = { memberMenuExpanded = true }, enabled = actionsEnabled) {
                                            Icon(Icons.Default.MoreVert, contentDescription = "Opções de $name", tint = AppOnSurface)
                                        }
                                        DropdownMenu(expanded = memberMenuExpanded, onDismissRequest = { memberMenuExpanded = false }) {
                                            DropdownMenuItem(text = { Text("Remover integrante", color = MaterialTheme.colorScheme.error) }, onClick = {
                                                memberMenuExpanded = false
                                                onRemove(id, name)
                                            })
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (profileError) {
                        item { Text("Não foi possível consultar os perfis dos integrantes.", style = MaterialTheme.typography.bodySmall, color = AppOnSurface.copy(alpha = 0.72f)) }
                    }
                }
            } else {
                item { Text("Entre no grupo com um código de convite para acessar os participantes e compartilhar o convite.", color = AppOnSurface) }
            }
        }
    }
}

@Composable
private fun GoalProgress(
    title: String,
    current: Long,
    target: Long,
    currentText: String,
    targetText: String
) {
    val progress = (current.toFloat() / target.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("$title: $currentText / $targetText", color = AppOnSurface, style = MaterialTheme.typography.bodyLarge)
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier.fillMaxWidth(),
            color = AppAccent,
            trackColor = AppSurface
        )
        if (current >= target) {
            Text("Meta batida", color = AppAccent, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

private fun formatMonitoredTime(totalSeconds: Long): String =
    "${totalSeconds / 60} min ${totalSeconds % 60} s"

@Composable
private fun DetailMetric(label: String, value: String, modifier: Modifier) {
    Surface(modifier = modifier, color = AppSurface, shape = MaterialTheme.shapes.medium) {
        Column(Modifier.padding(14.dp)) {
            Text(label, color = AppOnSurface, style = MaterialTheme.typography.bodySmall)
            Text(value, color = AppAccent, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Preview(name = "Progresso das metas do grupo", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GroupGoalProgressPreview() {
    PatoGoTheme {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            GoalProgress("Passos", 6200, 8000, "6.200", "8.000")
            GoalProgress("Tempo monitorado", 1800, 1800, "30 min 0 s", "30 min")
            DetailMetric("Integrantes", "28", Modifier)
        }
    }
}
