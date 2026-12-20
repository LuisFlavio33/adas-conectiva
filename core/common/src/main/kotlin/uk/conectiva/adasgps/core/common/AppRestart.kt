package uk.conectiva.adasgps.core.common

import android.content.Context
import android.content.Intent
import android.os.Process

/**
 * Reinicia o app (novo processo). Necessário, por exemplo, para o CameraX enxergar uma câmera
 * USB plugada depois de iniciar: a lista de câmeras dele só é montada na criação do processo.
 */
object AppRestart {

    /** Intent que reabre o app do zero (nova tarefa, limpando a anterior); null se não houver launcher. */
    fun restartIntent(context: Context): Intent? {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
        return Intent.makeRestartActivityTask(launch.component)
    }

    /** Abre o app de novo e encerra o processo atual (só o do próprio app). */
    fun restart(context: Context) {
        val intent = restartIntent(context) ?: return
        context.startActivity(intent)
        Process.killProcess(Process.myPid())
    }
}
