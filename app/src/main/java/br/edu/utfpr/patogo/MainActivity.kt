package br.edu.utfpr.patogo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.edu.utfpr.patogo.ui.screens.AppNavigation
import br.edu.utfpr.patogo.ui.theme.PatoGoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PatoGoTheme {
                AppNavigation()
            }
        }
    }
}
