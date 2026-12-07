package com.gma.widget

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

/**
 * Agendamento das atualizações do widget via WorkManager.
 *
 * - Automática: trabalho periódico de 1 hora, só com rede. É o WorkManager
 *   (e não um BroadcastReceiver tentando fazer rede antes de o processo ser
 *   morto) quem garante a execução em aparelhos atuais, respeitando Doze e
 *   os limites de bateria da Samsung/One UI.
 * - Manual (botão do widget): trabalho único "expedited", que roda na hora
 *   dentro da cota do sistema e, se a cota acabar, degrada para trabalho
 *   normal em vez de ser descartado.
 */
object WidgetRefreshScheduler {

    // Mesmo nome usado pelo agendamento antigo: com a política UPDATE, o
    // agendamento anterior (5 minutos, que o WorkManager limitava a 15 e cujo
    // worker só redesenhava o widget vazio) é substituído por este.
    private const val PERIODIC_WORK_NAME = "update_widget_work"
    private const val MANUAL_WORK_NAME = "update_widget_work_manual"

    fun schedulePeriodic(context: Context) {
        val request = PeriodicWorkRequestBuilder<WidgetUpdateWorker>(1, TimeUnit.HOURS)
            .setConstraints(networkConstraints())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancelPeriodic(context: Context) {
        WorkManager.getInstance(context.applicationContext)
            .cancelUniqueWork(PERIODIC_WORK_NAME)
    }

    /**
     * @param manual true quando veio do botão do widget (expedited, substitui
     * um pedido automático ainda pendente); false para atualizações pedidas
     * pelo sistema ao (re)desenhar o widget (não cancela um pedido manual).
     */
    fun enqueueRefresh(context: Context, manual: Boolean) {
        val builder = OneTimeWorkRequestBuilder<WidgetUpdateWorker>()
            .setConstraints(networkConstraints())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
            .setInputData(workDataOf(WidgetUpdateWorker.KEY_MANUAL to manual))

        if (manual) {
            builder.setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
        }

        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            MANUAL_WORK_NAME,
            if (manual) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP,
            builder.build()
        )
    }

    private fun networkConstraints(): Constraints =
        Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
}
