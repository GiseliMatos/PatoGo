package br.edu.utfpr.patogo.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import br.edu.utfpr.patogo.ui.theme.AppAccent
import br.edu.utfpr.patogo.ui.theme.AppBackground
import br.edu.utfpr.patogo.ui.theme.PatoGoTheme

@Composable
fun UserAvatar(
    name: String,
    photoUrl: String?,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val initials = name.split(' ')
        .filter { it.isNotBlank() }
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.17f)),
        contentAlignment = Alignment.Center
    ) {
        Text(initials, color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        if (!photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = photoUrl,
                contentDescription = "Foto de perfil de $name",
                modifier = Modifier.fillMaxSize().clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Preview(name = "Avatar sem foto", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun UserAvatarPreview() {
    PatoGoTheme {
        Box(modifier = Modifier.background(AppBackground).fillMaxSize(), contentAlignment = Alignment.Center) {
            UserAvatar(
                name = "Mariana Silva",
                photoUrl = null,
                accent = AppAccent,
                modifier = Modifier.size(72.dp)
            )
        }
    }
}
