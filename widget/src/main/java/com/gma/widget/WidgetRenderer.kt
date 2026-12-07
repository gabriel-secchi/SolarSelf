package com.gma.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Desenha o widget inteiro a cada atualização.
 *
 * Antes, cada etapa (loading, dados, fim do loading) enviava um RemoteViews
 * novo só com o pedaço que mudava. Como `updateAppWidget` substitui a tela
 * inteira, o passo final apagava os números recém-chegados e voltava para os
 * valores padrão do layout. Aqui toda renderização é completa: valores,
 * horário, estado de loading e os dois cliques (atualizar e abrir o app).
 */
object WidgetRenderer {

    const val ACTION_CLICK_UPDATE_DATA = "com.gma.widget.ACTION_CLICK_UPDATE_DATA"

    private const val REQUEST_CODE_UPDATE = 1
    private const val REQUEST_CODE_OPEN_APP = 2
    private const val HOUR_MASK = "HH:mm"

    fun render(context: Context, state: WidgetState, isLoading: Boolean) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val widgetIds = appWidgetManager.getAppWidgetIds(
            ComponentName(context, SolarSelfWidget::class.java)
        )
        if (widgetIds.isEmpty()) return

        val views = buildRemoteViews(context, state, isLoading)
        widgetIds.forEach { appWidgetId ->
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    fun renderCached(context: Context, isLoading: Boolean = false) {
        render(context, WidgetStateStore.read(context), isLoading)
    }

    private fun buildRemoteViews(
        context: Context,
        state: WidgetState,
        isLoading: Boolean
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.solar_self_widget)

        val dayEnergy = WidgetValueFormatter.formatDayEnergy(state.dayEnergy)
        views.setTextViewText(R.id.day_energy_p1, dayEnergy.integerPart)
        views.setTextViewText(R.id.day_energy_p2, dayEnergy.decimalPart)
        views.setTextViewText(R.id.day_energy_metric, dayEnergy.unit)

        val power = WidgetValueFormatter.formatPower(state.power)
        views.setTextViewText(R.id.power_p1, power.integerPart)
        views.setTextViewText(R.id.power_p2, power.decimalPart)
        views.setViewVisibility(
            R.id.power_p2,
            if (power.decimalPart.isEmpty()) View.GONE else View.VISIBLE
        )
        views.setTextViewText(R.id.power_metric, power.unit)

        views.setTextViewText(R.id.txt_last_update, lastUpdateText(context, state))

        views.setViewVisibility(R.id.loading_icon, if (isLoading) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.btn_update, if (isLoading) View.GONE else View.VISIBLE)

        views.setOnClickPendingIntent(R.id.btn_update, updatePendingIntent(context))
        openAppPendingIntent(context)?.let { pendingIntent ->
            views.setOnClickPendingIntent(R.id.widget, pendingIntent)
        }

        return views
    }

    private fun lastUpdateText(context: Context, state: WidgetState): String {
        if (!state.hasData) return context.getString(R.string.widget_no_update_yet)
        val time = SimpleDateFormat(HOUR_MASK, Locale.getDefault())
            .format(Date(state.lastUpdateMillis))
        return if (state.hasError) {
            context.getString(R.string.widget_last_update_error, time)
        } else {
            time
        }
    }

    private fun updatePendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, SolarSelfWidget::class.java).apply {
            action = ACTION_CLICK_UPDATE_DATA
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_UPDATE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun openAppPendingIntent(context: Context): PendingIntent? {
        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(context.packageName)
            ?: return null
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        return PendingIntent.getActivity(
            context,
            REQUEST_CODE_OPEN_APP,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
