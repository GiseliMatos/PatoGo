package br.edu.utfpr.patogo.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.animateContentSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import br.edu.utfpr.patogo.ui.theme.PatoGoTheme
import br.edu.utfpr.patogo.ui.theme.AppBackground
import br.edu.utfpr.patogo.ui.theme.AppOnSurface
import br.edu.utfpr.patogo.ui.theme.AppAccent
import br.edu.utfpr.patogo.ui.theme.AppAccentOn
import br.edu.utfpr.patogo.ui.theme.AppSurface
import br.edu.utfpr.patogo.ui.theme.AppSurfaceHigh

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    color: Color = AppSurface,
    contentPadding: androidx.compose.ui.unit.Dp = 18.dp,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = color
    ) {
        Column(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

@Composable
fun PrimaryActionButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.animateContentSize().fillMaxWidth(),
        enabled = enabled,
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AppAccent,
            contentColor = AppAccentOn
        )
    ) {
        AnimatedContent(
            targetState = text,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "primary_action_label"
        ) { label ->
            Text(text = label, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun MetricCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    valueStyle: TextStyle = MaterialTheme.typography.headlineMedium,
    contentPadding: androidx.compose.ui.unit.Dp = 18.dp
) {
    AppCard(modifier = modifier, color = AppSurfaceHigh, contentPadding = contentPadding) {
        Box(
            modifier = Modifier.fillMaxWidth().height(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = value,
                style = valueStyle,
                color = AppOnSurface,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center
            )
        }
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = AppOnSurface.copy(alpha = 0.72f),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    action: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge, color = AppOnSurface)
        if (action != null) {
            Text(text = action, style = MaterialTheme.typography.labelLarge, color = AppAccent)
        }
    }
}

@Preview(name = "AppCard", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AppCardPreview() {
    PatoGoTheme {
        Surface(color = AppBackground) {
            AppCard(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Resumo da atividade", color = AppOnSurface)
                Text("Seus dados aparecem neste card.", color = AppOnSurface)
            }
        }
    }
}

@Preview(name = "Ação principal", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PrimaryActionButtonPreview() {
    PatoGoTheme {
        Surface(color = AppBackground, modifier = Modifier.padding(16.dp)) {
            PrimaryActionButton(text = "Iniciar monitoramento", onClick = {})
        }
    }
}

@Preview(name = "Métrica", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MetricCardPreview() {
    PatoGoTheme {
        Surface(color = AppBackground, modifier = Modifier.padding(16.dp)) {
            MetricCard(value = "1.250", label = "Passos", modifier = Modifier.fillMaxWidth())
        }
    }
}

@Preview(name = "Cabeçalho de seção", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SectionHeaderPreview() {
    PatoGoTheme {
        Surface(color = AppBackground, modifier = Modifier.padding(16.dp)) {
            SectionHeader(title = "Minha atividade", action = "Ver tudo")
        }
    }
}
