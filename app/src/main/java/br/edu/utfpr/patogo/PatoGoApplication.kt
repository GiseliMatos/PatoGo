package br.edu.utfpr.patogo

import android.app.Application
import br.edu.utfpr.patogo.data.AppContainer

class PatoGoApplication : Application() {
    val appContainer: AppContainer by lazy { AppContainer() }
}
