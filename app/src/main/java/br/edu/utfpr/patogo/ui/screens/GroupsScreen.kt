package br.edu.utfpr.patogo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.utfpr.patogo.ui.components.AppCard
import br.edu.utfpr.patogo.ui.components.PrimaryActionButton
import br.edu.utfpr.patogo.ui.components.SectionHeader
import br.edu.utfpr.patogo.ui.theme.AppOnSurface
import br.edu.utfpr.patogo.ui.theme.AppPrimary
import br.edu.utfpr.patogo.ui.theme.AppSurfaceHigh
import br.edu.utfpr.patogo.ui.theme.MetricMedium

@Composable
fun GroupsScreen() {
    var selectedFilter by remember { mutableStateOf("Todos") }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Classificação por grupos", style = MaterialTheme.typography.headlineLarge, color = AppOnSurface)
        Text("Conquiste o pódio somando energia com sua equipe.", style = MaterialTheme.typography.bodyLarge, color = AppOnSurface.copy(alpha = 0.75f))

        PrimaryActionButton(text = "Criar novo grupo", onClick = {})
        OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.GroupAdd, contentDescription = null)
            Text("Entrar com código", modifier = Modifier.padding(start = 8.dp))
        }

        Text("FILTRAR POR CATEGORIA", style = MaterialTheme.typography.labelLarge, color = AppOnSurface.copy(alpha = 0.75f))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Todos", "Empresas", "Academias").forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter) }
                )
            }
        }

        AppCard(color = AppSurfaceHigh) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Group, contentDescription = null, tint = AppPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Seu grupo", style = MaterialTheme.typography.labelLarge, color = AppPrimary)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Time Runners SP", style = MaterialTheme.typography.headlineSmall, color = AppOnSurface)
            Text("3º lugar na categoria Geral", style = MaterialTheme.typography.bodyMedium, color = AppPrimary)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("MÉDIA DO GRUPO", style = MaterialTheme.typography.labelMedium, color = AppOnSurface.copy(alpha = 0.72f))
                    Text("8.920", style = MetricMedium, color = AppOnSurface)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("MEMBROS ATIVOS", style = MaterialTheme.typography.labelMedium, color = AppOnSurface.copy(alpha = 0.72f))
                    Text("28", style = MetricMedium, color = AppOnSurface)
                }
            }
        }

        SectionHeader(title = "Top equipes", action = "Top 5 geral")
        TeamRow(position = "1º", name = "SESC Movimento", score = "9.450")
        TeamRow(position = "2º", name = "Tech Runners", score = "9.410")
        TeamRow(position = "3º", name = "Time Runners SP", score = "8.920")
    }
}

@Composable
private fun TeamRow(position: String, name: String, score: String) {
    AppCard {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(position, style = MaterialTheme.typography.titleLarge, color = AppOnSurface)
            Spacer(modifier = Modifier.width(12.dp))
            Text(name, style = MaterialTheme.typography.titleMedium, color = AppOnSurface, modifier = Modifier.weight(1f))
            Text(score, style = MetricMedium, color = if (position == "3º") AppPrimary else AppOnSurface)
        }
    }
}
