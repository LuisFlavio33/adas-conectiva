package uk.conectiva.adasgps.core.common

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/**
 * Aplica o idioma do app (per-app locale). Em API 33+ delega ao sistema; em API < 33 depende de
 * a Activity ser um AppCompatActivity e do `AppLocalesMetadataHolderService` no manifest.
 */
object AppLocales {

    /**
     * @param languageTags tags BCP-47 separadas por vírgula; string vazia = seguir o idioma do sistema.
     * Não faz nada quando o idioma já é o aplicado (evita recriar a Activity à toa).
     */
    fun apply(languageTags: String) {
        runCatching {
            val current = AppCompatDelegate.getApplicationLocales().toLanguageTags()
            if (current != languageTags) {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(languageTags))
            }
        }
    }
}
