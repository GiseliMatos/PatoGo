package br.edu.utfpr.patogo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import br.edu.utfpr.patogo.ui.components.AppCard
import br.edu.utfpr.patogo.ui.components.PrimaryActionButton
import br.edu.utfpr.patogo.ui.theme.AppBackground
import br.edu.utfpr.patogo.ui.theme.AppOnSurface
import br.edu.utfpr.patogo.ui.theme.AppPrimary
import br.edu.utfpr.patogo.ui.theme.AppSurfaceHigh
import br.edu.utfpr.patogo.ui.theme.AppSecondary

@Composable
fun LoginScreen(onLogin: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(AppBackground)
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.padding(top = 12.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = AppSurfaceHigh
        ) {
            Icon(
                imageVector = Icons.Default.Bolt,
                contentDescription = null,
                tint = AppPrimary,
                modifier = Modifier.padding(24.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "PatoGo",
            style = MaterialTheme.typography.displayLarge,
            color = AppOnSurface
        )
        Text(
            text = "Mova-se. Conecte-se. Supere seus limites.",
            style = MaterialTheme.typography.bodyLarge,
            color = AppOnSurface.copy(alpha = 0.78f)
        )

        Spacer(modifier = Modifier.height(28.dp))

        AppCard(color = AppSurfaceHigh) {
            Text(
                text = "DESAFIO ATIVO HOJE",
                style = MaterialTheme.typography.labelLarge,
                color = AppPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "15 minutos de atividade física transformam seu dia.",
                style = MaterialTheme.typography.headlineSmall,
                color = AppOnSurface
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Entre com sua conta para sincronizar sensores, pontuação e ranking.",
                style = MaterialTheme.typography.bodyMedium,
                color = AppOnSurface.copy(alpha = 0.78f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        PrimaryActionButton(text = "Continuar com Google", onClick = onLogin)
        Spacer(modifier = Modifier.height(12.dp))
        SocialButton(text = "Continuar com Apple ID", onClick = onLogin)
        Spacer(modifier = Modifier.height(12.dp))
        SocialButton(text = "Continuar com Facebook", onClick = onLogin)

        Spacer(modifier = Modifier.height(24.dp))
        AppCard(color = AppBackground) {
            Text(
                text = "SENSORES BIOMÉTRICOS",
                style = MaterialTheme.typography.labelLarge,
                color = AppSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Ao entrar, você permite a leitura do acelerômetro e do giroscópio para contabilizar sua pontuação.",
                style = MaterialTheme.typography.bodyMedium,
                color = AppOnSurface.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
private fun SocialButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = AppSurfaceHigh,
            contentColor = AppOnSurface
        ),
        border = null
    ) {
        Icon(Icons.Default.Fingerprint, contentDescription = null)
        Text(text = text, modifier = Modifier.padding(start = 10.dp))
    }
}
