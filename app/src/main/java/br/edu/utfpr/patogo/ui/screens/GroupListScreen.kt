package br.edu.utfpr.patogo.ui.screens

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
import br.edu.utfpr.patogo.data.model.GroupSummary
import br.edu.utfpr.patogo.ui.theme.AppOnSurface

@Composable
internal fun GroupPageHeader(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = AppOnSurface)
        }
        Text(title, color = AppOnSurface, style = MaterialTheme.typography.titleLarge)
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
