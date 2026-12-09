package br.edu.utfpr.patogo.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import br.edu.utfpr.patogo.ui.screens.AppDestination
import br.edu.utfpr.patogo.ui.theme.AppBackground
import br.edu.utfpr.patogo.ui.theme.AppOnSurface
import br.edu.utfpr.patogo.ui.theme.AppAccent
import br.edu.utfpr.patogo.ui.theme.AppSurface
import br.edu.utfpr.patogo.ui.theme.AppSurfaceHigh
import br.edu.utfpr.patogo.ui.theme.PatoGoTheme

@Composable
fun AppTopBar(
    title: String,
    section: String,
    profilePhotoUrl: String? = null,
    showProfileAction: Boolean = true,
    onProfileClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppBackground)
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AppSurfaceHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = null,
                tint = AppAccent,
                modifier = Modifier.size(23.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = AppOnSurface
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = section.uppercase(),
                    color = AppAccent,
                    fontSize = 10.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(AppAccent)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "ONLINE / CONECTADO",
                    style = MaterialTheme.typography.labelMedium,
                    color = AppOnSurface.copy(alpha = 0.8f)
                )
            }
        }

        if (showProfileAction) IconButton(onClick = onProfileClick) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(AppSurfaceHigh),
                contentAlignment = Alignment.Center
            ) {
                if (!profilePhotoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = profilePhotoUrl,
                        contentDescription = "Foto do perfil",
                        modifier = Modifier.size(38.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Perfil",
                        tint = AppOnSurface
                    )
                }
            }
        }
    }
}

@Composable
fun AppBottomBar(
    selectedDestination: AppDestination,
    onDestinationSelected: (AppDestination) -> Unit
) {
    val items = listOf(
        Triple(AppDestination.MONITORING, "Monitorar", Icons.Outlined.FavoriteBorder),
        Triple(AppDestination.RANKING, "Ranking", Icons.Default.Leaderboard),
        Triple(AppDestination.GROUPS, "Grupos", Icons.Default.Group)
    )

    NavigationBar(
        containerColor = AppSurface,
        contentColor = AppOnSurface
    ) {
        items.forEach { (destination, label, icon) ->
            NavigationBarItem(
                selected = selectedDestination == destination,
                onClick = { onDestinationSelected(destination) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AppAccent,
                    selectedTextColor = AppAccent,
                    indicatorColor = AppSurfaceHigh,
                    unselectedIconColor = AppOnSurface.copy(alpha = 0.7f),
                    unselectedTextColor = AppOnSurface.copy(alpha = 0.7f)
                )
            )
        }
    }
}

@Composable
fun AppNavigationRail(
    selectedDestination: AppDestination,
    onDestinationSelected: (AppDestination) -> Unit
) {
    val items = listOf(
        Triple(AppDestination.MONITORING, "Monitorar", Icons.Outlined.FavoriteBorder),
        Triple(AppDestination.RANKING, "Ranking", Icons.Default.Leaderboard),
        Triple(AppDestination.GROUPS, "Grupos", Icons.Default.Group)
    )

    NavigationRail(
        containerColor = AppSurface,
        contentColor = AppOnSurface
    ) {
        items.forEach { (destination, label, icon) ->
            NavigationRailItem(
                selected = selectedDestination == destination,
                onClick = { onDestinationSelected(destination) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) },
                alwaysShowLabel = true,
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = AppAccent,
                    selectedTextColor = AppAccent,
                    indicatorColor = AppSurfaceHigh,
                    unselectedIconColor = AppOnSurface.copy(alpha = 0.7f),
                    unselectedTextColor = AppOnSurface.copy(alpha = 0.7f)
                )
            )
        }
    }
}

@Preview(name = "Cabeçalho", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppTopBarPreview() {
    PatoGoTheme {
        Surface(color = AppBackground) {
            AppTopBar(title = "PatoGo", section = "RANKING", showProfileAction = true)
        }
    }
}

@Preview(name = "Navegação inferior", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppBottomBarPreview() {
    PatoGoTheme {
        AppBottomBar(selectedDestination = AppDestination.RANKING, onDestinationSelected = {})
    }
}

@Preview(name = "Navegação lateral", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppNavigationRailPreview() {
    PatoGoTheme {
        AppNavigationRail(selectedDestination = AppDestination.GROUPS, onDestinationSelected = {})
    }
}
