package uk.conectiva.adasgps.domain.preferences

/**
 * Tag BCP-47 efetiva do idioma para serviços externos (Mapbox, TTS): o idioma
 * escolhido pelo usuário, ou [systemTag] quando ele deixou em "sistema".
 */
fun Language.effectiveTag(systemTag: String): String =
    if (this == Language.SYSTEM) systemTag else tag

/**
 * Valor para `AppCompatDelegate.setApplicationLocales`: lista vazia (string vazia)
 * significa "seguir o idioma do sistema".
 */
val Language.applicationLocaleTags: String
    get() = if (this == Language.SYSTEM) "" else tag

private const val FALLBACK_ISO_CODE = "en"

/**
 * Código ISO 639-1 (duas letras minúsculas) de uma tag BCP-47, ex.: "pt-BR" -> "pt".
 * Tags inválidas caem para "en".
 */
fun isoLanguageCode(tag: String): String {
    val primary = tag.substringBefore('-').substringBefore('_').lowercase()
    return if (primary.length == 2 && primary.all { it in 'a'..'z' }) primary else FALLBACK_ISO_CODE
}
