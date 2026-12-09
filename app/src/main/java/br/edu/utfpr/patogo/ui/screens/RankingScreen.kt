package br.edu.utfpr.patogo.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.edu.utfpr.patogo.PatoGoApplication
import br.edu.utfpr.patogo.data.model.RankingEntry
import br.edu.utfpr.patogo.data.model.GroupSummary
import br.edu.utfpr.patogo.data.model.RankingFilter
import br.edu.utfpr.patogo.data.model.User
import br.edu.utfpr.patogo.ui.components.AppCard
import br.edu.utfpr.patogo.ui.components.PrimaryActionButton
import br.edu.utfpr.patogo.ui.components.SectionHeader
import br.edu.utfpr.patogo.ui.components.UserAvatar
import br.edu.utfpr.patogo.ui.theme.AppOnSurface
import br.edu.utfpr.patogo.ui.theme.AppAccent
import br.edu.utfpr.patogo.ui.theme.AppAccentOn
import br.edu.utfpr.patogo.ui.theme.AppSecondaryUi
import br.edu.utfpr.patogo.ui.theme.AppSurface
import br.edu.utfpr.patogo.ui.theme.AppSurfaceHigh
import br.edu.utfpr.patogo.ui.theme.RankBronze
import br.edu.utfpr.patogo.ui.theme.RankSilver
import br.edu.utfpr.patogo.ui.theme.PatoGoTheme
import br.edu.utfpr.patogo.ui.viewmodel.RankingViewModel
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.flow.catch

private fun formattedPoints(value: Int): String = NumberFormat.getIntegerInstance(Locale.forLanguageTag("pt-BR")).format(value)

@Composable
fun RankingScreen(
    currentUser: User,
    viewModelStoreOwner: ViewModelStoreOwner,
    myGroups: List<GroupSummary>,
    onAccelerate: () -> Unit
) {
    val app = LocalContext.current.applicationContext as PatoGoApplication
    val rankingViewModel: RankingViewModel = viewModel(
        viewModelStoreOwner = viewModelStoreOwner,
        key = "ranking-${currentUser.id}",
        factory = viewModelFactory {
            initializer { RankingViewModel(app.appContainer.rankingRepository, currentUser.id) }
        }
    )
    val state by rankingViewModel.uiState.collectAsState()
    var selectedGroupId by rememberSaveable { mutableStateOf<String?>(null) }
    var groupMenuExpanded by remember { mutableStateOf(false) }
    val selectedGroup = myGroups.firstOrNull { it.group.id == selectedGroupId } ?: myGroups.firstOrNull()
    val ranking = when (state.filter) {
        RankingFilter.MY_GROUPS -> selectedGroup?.let { group ->
            state.entries.filter { it.userId in group.group.memberIds }.sortedByDescending { it.totalScore }
        }.orEmpty()
        else -> state.entries
    }
    val profileIds = ranking.take(10).map { it.userId }.distinct()
    val profilesFlow = remember(app.appContainer.userProfileRepository, profileIds) {
        app.appContainer.userProfileRepository.observeProfiles(profileIds)
            .catch { emit(emptyMap()) }
    }
    val profiles by profilesFlow.collectAsState(initial = emptyMap())

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Ranking Individual", style = MaterialTheme.typography.headlineMedium, color = AppOnSurface)
        Text(
            "Pontuações acumuladas durante o monitoramento.",
            style = MaterialTheme.typography.bodyMedium,
            color = AppOnSurface.copy(alpha = 0.75f)
        )

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                RankingFilter.GENERAL to "Geral",
                RankingFilter.MY_GROUPS to "Meus grupos",
                RankingFilter.TODAY to "Hoje"
            ).forEach { (filter, label) ->
                val selected = state.filter == filter
                Surface(
                    onClick = { rankingViewModel.changeFilter(filter) },
                    shape = CircleShape,
                    color = if (selected) AppAccent else AppSurfaceHigh
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp),
                        color = if (selected) AppAccentOn else AppOnSurface,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        if (state.filter == RankingFilter.MY_GROUPS) {
            if (selectedGroup == null) {
                Text("Você ainda não participa de nenhum grupo.", color = AppSecondaryUi, fontSize = 12.sp)
            } else {
                Box {
                    Surface(onClick = { groupMenuExpanded = true }, color = AppSurfaceHigh, shape = CircleShape) {
                        Text(
                            "Grupo: ${selectedGroup.group.name}  ▾",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            color = AppOnSurface,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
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
            }
        }

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppAccent)
            }
        } else if (state.errorMessage != null) {
            AppCard(color = AppSurfaceHigh) {
                Text(state.errorMessage ?: "Erro ao carregar ranking", color = AppOnSurface)
            }
        } else {
            CurrentUserCard(
                currentUserName = currentUser.name,
                currentUserPhotoUrl = currentUser.photoUrl,
                position = ranking.indexOfFirst { it.userId == currentUser.id }.takeIf { it >= 0 }?.plus(1),
                entry = ranking.firstOrNull { it.userId == currentUser.id }
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AppAccent)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Pódio da Comunidade", style = MaterialTheme.typography.titleLarge, color = AppOnSurface, modifier = Modifier.weight(1f))
                Text("TOP 3", fontSize = 10.sp, color = AppAccent, fontWeight = FontWeight.Bold)
            }

            if (ranking.isEmpty()) {
                AppCard(color = AppSurface) {
                    Text("Nenhum participante pontuou neste filtro.", color = AppOnSurface)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (ranking.size > 1) {
                        PodiumCard(person = ranking[1], photoUrl = profiles[ranking[1].userId]?.photoUrl, position = 2, medalColor = RankSilver, modifier = Modifier.weight(1f))
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    PodiumCard(person = ranking[0], photoUrl = profiles[ranking[0].userId]?.photoUrl, position = 1, medalColor = AppAccent, modifier = Modifier.weight(1.12f), champion = true)
                    if (ranking.size > 2) {
                        PodiumCard(person = ranking[2], photoUrl = profiles[ranking[2].userId]?.photoUrl, position = 3, medalColor = RankBronze, modifier = Modifier.weight(1f))
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                if (ranking.size > 3) {
                    SectionHeader(title = "Pelotão Principal (4º ao 10º)")
                    ranking.drop(3).take(7).forEachIndexed { index, participant ->
                        RankingParticipantCard(person = participant, photoUrl = profiles[participant.userId]?.photoUrl, position = index + 4)
                    }
                }
                if (ranking.size > 10) {
                    Text("Exibindo os 10 primeiros de ${ranking.size} participantes", color = AppSecondaryUi, fontSize = 12.sp)
                }
            }

            AppCard(color = AppSurfaceHigh) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.TrendingUp, contentDescription = null, tint = AppAccent)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Continue se movimentando!", color = AppOnSurface, fontWeight = FontWeight.Bold)
                        Text("Sua pontuação será atualizada quando novos registros forem enviados.", color = AppOnSurface.copy(alpha = 0.75f), fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                PrimaryActionButton(text = "Acelerar", onClick = onAccelerate)
            }
        }
    }
}

@Composable
private fun CurrentUserCard(currentUserName: String, currentUserPhotoUrl: String?, position: Int?, entry: RankingEntry?) {
    AppCard(color = AppSurfaceHigh) {
        Text("SUA POSIÇÃO", color = AppAccent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            RankingAvatar(entry?.userName ?: currentUserName, currentUserPhotoUrl, AppSecondaryUi, Modifier.size(48.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(entry?.userName ?: currentUserName, color = AppOnSurface, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(if (position == null) "Sem pontos neste filtro" else "${position}º lugar no ranking", color = AppSecondaryUi, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(formattedPoints(entry?.totalScore ?: 0), color = AppAccent, fontWeight = FontWeight.Bold, fontSize = 23.sp)
                Text("PONTOS", color = AppOnSurface.copy(alpha = 0.7f), fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun PodiumCard(person: RankingEntry, photoUrl: String?, position: Int, medalColor: Color, modifier: Modifier = Modifier, champion: Boolean = false) {
    Surface(
        modifier = modifier.height(if (champion) 216.dp else 195.dp),
        shape = RoundedCornerShape(20.dp),
        color = if (champion) AppSurfaceHigh else AppSurface
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            if (champion) {
                Icon(Icons.Default.EmojiEvents, contentDescription = "Primeiro lugar", tint = AppAccent, modifier = Modifier.size(24.dp))
            } else {
                Text("${position}º", fontWeight = FontWeight.Bold, color = medalColor, fontSize = 15.sp)
            }
            Box(contentAlignment = Alignment.BottomEnd) {
                RankingAvatar(person.userName, photoUrl, medalColor, Modifier.size(if (champion) 62.dp else 52.dp))
                Box(modifier = Modifier.clip(CircleShape).background(medalColor).padding(horizontal = 5.dp, vertical = 2.dp)) {
                    Text("${position}º", color = if (champion) AppAccentOn else Color(0xFF172000), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text(
                text = person.userName,
                color = AppOnSurface,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 2,
                lineHeight = 13.sp,
                overflow = TextOverflow.Ellipsis
            )
            Text(formattedPoints(person.totalScore), fontSize = if (champion) 18.sp else 15.sp, color = if (champion) AppAccent else AppOnSurface, fontWeight = FontWeight.ExtraBold)
            Text("PTS", color = AppOnSurface.copy(alpha = 0.65f), fontSize = 9.sp)
        }
    }
}

@Composable
private fun RankingParticipantCard(person: RankingEntry, photoUrl: String?, position: Int) {
    AppCard(color = AppSurface) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("$position", color = AppOnSurface, fontWeight = FontWeight.Bold, modifier = Modifier.width(22.dp))
            RankingAvatar(person.userName, photoUrl, AppSecondaryUi, Modifier.size(42.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(person.userName, color = AppOnSurface, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
                Text("Pontos acumulados", color = AppSecondaryUi, fontSize = 11.sp, maxLines = 1)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(formattedPoints(person.totalScore), color = AppOnSurface, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                Text("PTS", color = AppOnSurface.copy(alpha = 0.7f), fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun RankingAvatar(name: String, photoUrl: String?, accent: Color, modifier: Modifier = Modifier) {
    UserAvatar(name, photoUrl, accent, modifier)
}

@Preview(name = "Componentes do ranking", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RankingComponentsPreview() {
    val entries = listOf(
        RankingEntry("user-1", "Camila Rocha", 12450, 0L),
        RankingEntry("user-2", "Lucas Prado", 11890, 0L),
        RankingEntry("user-3", "Rodrigo Mota", 10920, 0L),
        RankingEntry("user-4", "Mariana Silva", 9840, 0L)
    )
    PatoGoTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CurrentUserCard("Mariana Silva", null, 4, entries[3])
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                PodiumCard(entries[1], null, 2, RankSilver, Modifier.weight(1f))
                PodiumCard(entries[0], null, 1, AppAccent, Modifier.weight(1.12f), champion = true)
                PodiumCard(entries[2], null, 3, RankBronze, Modifier.weight(1f))
            }
            RankingParticipantCard(entries[3], null, 4)
        }
    }
}
