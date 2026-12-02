package br.edu.utfpr.patogo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.edu.utfpr.patogo.ui.components.AppCard
import br.edu.utfpr.patogo.ui.components.SectionHeader
import br.edu.utfpr.patogo.ui.theme.AppOnSurface
import br.edu.utfpr.patogo.ui.theme.AppPrimary
import br.edu.utfpr.patogo.ui.theme.AppSecondary
import br.edu.utfpr.patogo.ui.theme.AppSurfaceHigh
import br.edu.utfpr.patogo.ui.theme.MetricMedium
import br.edu.utfpr.patogo.ui.theme.RankGold

@Composable
fun RankingScreen() {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Ranking individual", style = MaterialTheme.typography.headlineLarge, color = AppOnSurface)
        Text("Pontuações calculadas pela telemetria em tempo real.", style = MaterialTheme.typography.bodyMedium, color = AppOnSurface.copy(alpha = 0.75f))

        AppCard(color = AppSurfaceHigh) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("SUA POSIÇÃO", style = MaterialTheme.typography.labelLarge, color = AppPrimary)
                    Text("Ainda sem pontuação", style = MaterialTheme.typography.titleLarge, color = AppOnSurface)
                }
                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = AppSecondary)
            }
        }

        SectionHeader(title = "Pódio da comunidade", action = "Top 3")
        RankingRow(position = "1º", name = "Camila Rocha", score = "12.450", color = RankGold)
        RankingRow(position = "2º", name = "Lucas Prado", score = "11.890", color = AppOnSurface.copy(alpha = 0.7f))
        RankingRow(position = "3º", name = "Rodrigo M.", score = "10.920", color = AppSecondary)

        SectionHeader(title = "Pelotão principal")
        RankingRow(position = "4", name = "Beatriz Fagundes", score = "10.430")
        RankingRow(position = "5", name = "Thiago Albuquerque", score = "9.910")
        RankingRow(position = "6", name = "Fernanda Souza", score = "9.580")
    }
}

@Composable
private fun RankingRow(position: String, name: String, score: String, color: androidx.compose.ui.graphics.Color = AppOnSurface) {
    AppCard {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(position, style = MaterialTheme.typography.titleLarge, color = color)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium, color = AppOnSurface)
                Text("Ativo hoje", style = MaterialTheme.typography.bodyMedium, color = AppOnSurface.copy(alpha = 0.7f))
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(score, style = MetricMedium, color = if (position == "1º") AppPrimary else AppOnSurface)
                Text("PTS", style = MaterialTheme.typography.labelMedium, color = AppOnSurface.copy(alpha = 0.7f))
            }
        }
    }
}
