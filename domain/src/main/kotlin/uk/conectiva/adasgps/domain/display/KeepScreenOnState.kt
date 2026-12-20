package uk.conectiva.adasgps.domain.display

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Se o app quer a tela ligada agora (AR ou navegação em curso). Vive no nível do processo: quem
 * decide (o ViewModel da Home) publica aqui e a Activity aplica FLAG_KEEP_SCREEN_ON na janela.
 * Assim abrir Ajustes durante a navegação, o que descarta a HomeScreen, não derruba a flag.
 */
@Singleton
class KeepScreenOnState @Inject constructor() {
    private val _enabled = MutableStateFlow(false)
    val enabled: StateFlow<Boolean> = _enabled.asStateFlow()

    fun set(value: Boolean) {
        _enabled.value = value
    }
}
