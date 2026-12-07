package com.gma.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/**
 * Provider do widget.
 *
 * Ele não busca dados nem observa LiveData: um BroadcastReceiver retorna na
 * hora e o processo pode ser morto antes de qualquer resposta de rede, que
 * era o comportamento que parou de funcionar em aparelhos atuais. Aqui só
 * redesenhamos a partir do último valor salvo e pedimos a atualização ao
 * WorkManager (ver [WidgetRefreshScheduler] e [WidgetUpdateWorker]).
 *
 * O receiver continua `exported=false` no manifest, como no template do
 * Android Studio: as atualizações do sistema chegam pelo AppWidgetService e
 * o clique no botão chega pelo PendingIntent criado pelo próprio app.
 */
class SolarSelfWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        WidgetRefreshScheduler.schedulePeriodic(context)
        WidgetRenderer.renderCached(context)
        WidgetRefreshScheduler.enqueueRefresh(context, manual = false)
    }

    override fun onEnabled(context: Context) {
        // Primeiro widget colocado na tela.
        WidgetRefreshScheduler.schedulePeriodic(context)
        WidgetRenderer.renderCached(context)
        WidgetRefreshScheduler.enqueueRefresh(context, manual = false)
    }

    override fun onDisabled(context: Context) {
        // Último widget removido: não faz sentido continuar buscando dados.
        WidgetRefreshScheduler.cancelPeriodic(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        // super despacha APPWIDGET_UPDATE/ENABLED/DISABLED para os métodos acima.
        super.onReceive(context, intent)
        if (intent.action == WidgetRenderer.ACTION_CLICK_UPDATE_DATA) {
            if (isOnline(context)) {
                // Mostra o loading mantendo os valores atuais e força a busca.
                WidgetRenderer.renderCached(context, isLoading = true)
            } else {
                // Sem rede o trabalho espera a conexão voltar; não deixar o
                // spinner travado escondendo o botão até lá.
                WidgetStateStore.saveError(context)
                WidgetRenderer.renderCached(context)
            }
            WidgetRefreshScheduler.enqueueRefresh(context, manual = true)
        }
    }

    private fun isOnline(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    companion object {
        /** Redesenha todos os widgets com o último valor salvo. */
        fun updateWidget(context: Context) {
            WidgetRenderer.renderCached(context)
        }
    }
}
