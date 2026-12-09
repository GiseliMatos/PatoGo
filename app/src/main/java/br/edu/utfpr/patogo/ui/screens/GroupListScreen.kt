package br.edu.utfpr.patogo.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import br.edu.utfpr.patogo.data.model.Group
import br.edu.utfpr.patogo.data.model.GroupSummary
import br.edu.utfpr.patogo.ui.theme.AppOnSurface
import br.edu.utfpr.patogo.ui.theme.PatoGoTheme

@Composable
internal fun GroupPageHeader(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = AppOnSurface)
        }
        Text(title, color = AppOnSurface, style = MaterialTheme.typography.titleLarge)
    }
}

@Preview(name = "Lista de grupos", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GroupListScreenPreview() {
    val groups = listOf(
        GroupSummary(
            group = Group("preview-1", "PatoGo Runners", "RUN123", "preview-user", listOf("preview-user", "user-2")),
            memberCount = 2,
            averageScore = 8920,
            totalScore = 17840
        ),
        GroupSummary(
            group = Group("preview-2", "Equipe Movimento", "MOV456", "user-3", listOf("user-3")),
            memberCount = 1,
            averageScore = 6410,
            totalScore = 6410
        )
    )
    PatoGoTheme {
        GroupListScreen(
            title = "Meus grupos",
            groups = groups,
            allGroups = groups,
            currentUserId = "preview-user",
            onBack = {},
            onOpen = {}
        )
    }
}

@Composable
internal fun GroupListScreen(
    title: String,
    groups: List<GroupSummary>,
    allGroups: List<GroupSummary>,
    currentUserId: String,
    onBack: () -> Unit,
    onOpen: (String) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        GroupPageHeader(title, onBack)
        Text("${groups.size} grupos • Ordenados pela média de pontos", color = AppOnSurface.copy(alpha = 0.72f), style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(12.dp))
        if (groups.isEmpty()) {
            Text("Nenhum grupo disponível.", color = AppOnSurface)
        } else {
            val positions = allGroups.mapIndexed { index, group -> group.group.id to index + 1 }.toMap()
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 72.dp)) {
                items(groups, key = { it.group.id }) { group ->
                    CompactGroupCard(group, positions.getValue(group.group.id), currentUserId in group.group.memberIds) {
                        onOpen(group.group.id)
                    }
                }
            }
        }
    }
}
