package uk.conectiva.adasgps.feature.home

import android.content.Context

/**
 * Mensagens de status exibidas pela tela inicial. O ViewModel emite o tipo da mensagem
 * (não o texto) para que a tradução seja resolvida na UI, no idioma escolhido pelo usuário.
 */
sealed interface HomeMessage {
    data object DestinationUnavailable : HomeMessage
    data object NoLocation : HomeMessage
    data class RouteFailed(val detail: String) : HomeMessage
    data object VoiceUnavailable : HomeMessage
    data object Arrived : HomeMessage
    data class SearchFailed(val detail: String?) : HomeMessage
}

internal fun HomeMessage.resolve(context: Context): String = when (this) {
    HomeMessage.DestinationUnavailable -> context.getString(R.string.home_msg_destination_failed)
    HomeMessage.NoLocation -> context.getString(R.string.home_msg_no_location)
    is HomeMessage.RouteFailed -> context.getString(R.string.home_msg_route_failed, detail)
    HomeMessage.VoiceUnavailable -> context.getString(R.string.home_msg_voice_unavailable)
    HomeMessage.Arrived -> context.getString(R.string.home_msg_arrived)
    is HomeMessage.SearchFailed -> detail ?: context.getString(R.string.home_msg_search_error)
}
