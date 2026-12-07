package br.edu.utfpr.patogo.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.edu.utfpr.patogo.data.model.GroupSummary
import br.edu.utfpr.patogo.data.model.RankingEntry
import br.edu.utfpr.patogo.data.model.RankingFilter
import br.edu.utfpr.patogo.data.model.User
import br.edu.utfpr.patogo.data.repository.RankingRepository
import br.edu.utfpr.patogo.data.repository.UserProfileRepository
import br.edu.utfpr.patogo.ui.components.AppCard
import br.edu.utfpr.patogo.ui.theme.AppOnSurface
import br.edu.utfpr.patogo.ui.theme.AppPrimary
import br.edu.utfpr.patogo.ui.theme.AppSurface
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf

@Composable
internal fun GroupDetailsScreen(
    summary: GroupSummary,
    position: Int,
    currentUser: User,
    rankingRepository: RankingRepository,
    userProfileRepository: UserProfileRepository,
    onBack: () -> Unit,
    onNotice: (String) -> Unit
) {
    val group = summary.group
    val isMember = currentUser.id in group.memberIds
    val context = LocalContext.current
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
            userProfileRepository.observeNames(profileIds)
                .catch { profileError = true }
        } else {
            flowOf(emptyMap())
        }
    }
    val profiles = key(profilesFlow) {
        profilesFlow.collectAsState(initial = null as Map<String, String>?).value
    }
    val scores = ranking.orEmpty().associateBy { it.userId }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        GroupPageHeader("Detalhes do grupo", onBack)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(top = 8.dp, bottom = 72.dp)) {
            item {
                Text(group.name, style = MaterialTheme.typography.headlineMedium, color = AppOnSurface)
                Text("${position}º lugar na classificação geral", color = AppPrimary)
                if (isMember) Text(if (group.ownerId == currentUser.id) "Administrador" else "Integrante", color = AppOnSurface)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DetailMetric("Média de pontos", pointsText(summary.averageScore), Modifier.weight(1f))
                    DetailMetric("Integrantes", summary.memberCount.toString(), Modifier.weight(1f))
                }
            }
            item { DetailMetric("Pontuação total", pointsText(summary.totalScore), Modifier.fillMaxWidth()) }
            if (isMember) {
                item {
                    AppCard(color = AppSurface) {
                        Text("Código de convite", color = AppOnSurface)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(group.code, modifier = Modifier.weight(1f), color = AppPrimary, style = MaterialTheme.typography.headlineSmall)
                            TextButton(onClick = {
                                clipboard.setText(AnnotatedString(group.code))
                                onNotice("Código copiado!")
                            }) { Text("Copiar", color = AppPrimary) }
                        }
                        OutlinedButton(onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Participe do grupo ${group.name} no PatoGo! Código: ${group.code}")
                            }
                            context.startActivity(Intent.createChooser(intent, "Compartilhar convite"))
                        }, modifier = Modifier.fillMaxWidth()) { Text("Compartilhar convite", color = AppPrimary) }
                    }
                }
                item { Text("Participantes (${summary.memberCount})", style = MaterialTheme.typography.titleLarge, color = AppOnSurface) }
                if (rankingError) {
                    item { Text("Não foi possível carregar a pontuação dos participantes.", color = AppOnSurface) }
                } else if (ranking == null) {
                    item { CircularProgressIndicator(color = AppPrimary) }
                } else {
                    val members = group.memberIds.sortedByDescending { scores[it]?.totalScore ?: 0 }
                    items(members.size) { index ->
                        val id = members[index]
                        val entry = scores[id]
                        val name = if (id == currentUser.id) {
                            "${currentUser.name} (você)"
                        } else {
                            profiles?.get(id) ?: entry?.userName ?: if (profiles == null && !profileError) {
                                "Carregando nome..."
                            } else {
                                "Nome indisponível"
                            }
                        }
                        AppCard(color = AppSurface) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(name, color = AppOnSurface, fontWeight = FontWeight.Medium)
                                    Text(if (id == group.ownerId) "Administrador" else "Integrante", style = MaterialTheme.typography.bodySmall, color = AppOnSurface.copy(alpha = 0.7f))
                                }
                                Text("${pointsText(entry?.totalScore ?: 0)} pts", color = AppPrimary)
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
private fun DetailMetric(label: String, value: String, modifier: Modifier) {
    Surface(modifier = modifier, color = AppSurface, shape = MaterialTheme.shapes.medium) {
        Column(Modifier.padding(14.dp)) {
            Text(label, color = AppOnSurface, style = MaterialTheme.typography.bodySmall)
            Text(value, color = AppPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}
