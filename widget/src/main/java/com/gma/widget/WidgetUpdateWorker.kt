package com.gma.widget

import android.app.NotificationChannel
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.gma.infrastructure.useCase.ApiDataAccessUseCase
import com.gma.infrastructure.useCase.UserStationDataUseCase
import com.gma.infrastructure.useCase.WidgetConfigUseCase
import kotlinx.coroutines.CancellationException
import org.koin.java.KoinJavaComponent.get

/**
 * Busca os dados da estação monitorada e redesenha o widget.
 *
 * Antes este worker só chamava `SolarSelfWidget.updateWidget()`, que enviava
 * um RemoteViews novo com os valores padrão do layout — ou seja, a
 * "atualização automática" zerava o widget em vez de buscar dados. A busca de
 * verdade acontecia no BroadcastReceiver, sem `goAsync()`, então em aparelhos
 * atuais o processo podia ser morto antes de a resposta da API chegar.
 *
 * Agora toda a busca acontece aqui, onde o WorkManager mantém o processo vivo
 * pelo tempo necessário. Em caso de falha, o último valor válido continua na
 * tela (com o horário dele) e o trabalho é tentado de novo com backoff.
 */
class WidgetUpdateWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val manual = inputData.getBoolean(KEY_MANUAL, false)
        if (manual) {
            WidgetRenderer.renderCached(applicationContext, isLoading = true)
        }

        return try {
            refresh()
        } catch (ex: CancellationException) {
            throw ex
        } catch (ex: Exception) {
            ex.printStackTrace()
            onFailure()
        }
    }

    private suspend fun refresh(): Result {
        // O agendamento periódico também é criado na abertura do app; sem
        // widget na tela, não gastar rede/bateria buscando dados.
        val widgetIds = AppWidgetManager.getInstance(applicationContext).getAppWidgetIds(
            ComponentName(applicationContext, SolarSelfWidget::class.java)
        )
        if (widgetIds.isEmpty()) return Result.success()

        val apiDataAccessUseCase: ApiDataAccessUseCase = get(ApiDataAccessUseCase::class.java)
        val widgetConfigUseCase: WidgetConfigUseCase = get(WidgetConfigUseCase::class.java)
        val userStationDataUseCase: UserStationDataUseCase =
            get(UserStationDataUseCase::class.java)

        // Além de conferir a configuração, este get() carrega as credenciais
        // salvas na camada de rede (efeito colateral do ApiDataAccessUseCase).
        val apiAccess = apiDataAccessUseCase.get()
        val stationId = widgetConfigUseCase.getConfig()?.monitoredStationId.orEmpty()

        if (apiAccess == null || stationId.isBlank()) {
            // Sem configuração não há o que buscar; repetir não resolve.
            // O próximo ciclo horário (ou o botão) tenta de novo depois que
            // o usuário configurar o app. Não abrir o app automaticamente.
            WidgetStateStore.clear(applicationContext)
            WidgetRenderer.renderCached(applicationContext)
            return Result.success()
        }

        val data = userStationDataUseCase.getDetail(stationId)
            ?: return onFailure()

        WidgetStateStore.saveSuccess(
            context = applicationContext,
            power = data.power,
            dayEnergy = data.dayEnergy,
            nowMillis = System.currentTimeMillis()
        )
        WidgetRenderer.renderCached(applicationContext)
        return Result.success()
    }

    private fun onFailure(): Result {
        WidgetStateStore.saveError(applicationContext)
        WidgetRenderer.renderCached(applicationContext)
        return if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure()
    }

    /**
     * Obrigatório para trabalho "expedited" em aparelhos anteriores ao
     * Android 12, onde ele roda como foreground service. No Android 12+ o
     * expedited usa a cota de jobs do sistema e esta notificação não aparece.
     */
    override suspend fun getForegroundInfo(): ForegroundInfo {
        val notificationManager =
            applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notificationManager.createNotificationChannel(
                NotificationChannel(
                    NOTIFICATION_CHANNEL_ID,
                    applicationContext.getString(R.string.widget_notification_channel),
                    NotificationManager.IMPORTANCE_LOW
                )
            )
        }

        val notification = NotificationCompat.Builder(applicationContext, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_sync)
            .setContentTitle(applicationContext.getString(R.string.widget_updating_title))
            .setOngoing(true)
            .build()

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            ForegroundInfo(NOTIFICATION_ID, notification)
        }
    }

    companion object {
        const val KEY_MANUAL = "manual"
        private const val MAX_ATTEMPTS = 3
        private const val NOTIFICATION_ID = 1001
        private const val NOTIFICATION_CHANNEL_ID = "widget_update"
    }
}
