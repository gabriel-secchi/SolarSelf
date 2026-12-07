package com.gma.widget

import android.content.Context

/**
 * Último estado conhecido do widget.
 *
 * Guardado em SharedPreferences para que uma falha de rede (ou a morte do
 * processo, comum em aparelhos com gerenciamento agressivo de bateria) não
 * apague os valores exibidos: o widget sempre redesenha a partir daqui e só
 * substitui os números quando uma busca nova tem sucesso.
 */
data class WidgetState(
    val power: Float? = null,
    val dayEnergy: Float? = null,
    val lastUpdateMillis: Long = 0L,
    val hasError: Boolean = false
) {
    val hasData: Boolean
        get() = power != null && dayEnergy != null && lastUpdateMillis > 0L
}

object WidgetStateStore {

    private const val PREFS_NAME = "solar_self_widget_state"
    private const val KEY_POWER = "power"
    private const val KEY_DAY_ENERGY = "day_energy"
    private const val KEY_LAST_UPDATE = "last_update_millis"
    private const val KEY_HAS_ERROR = "has_error"

    fun read(context: Context): WidgetState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastUpdate = prefs.getLong(KEY_LAST_UPDATE, 0L)
        if (lastUpdate <= 0L) {
            return WidgetState(hasError = prefs.getBoolean(KEY_HAS_ERROR, false))
        }
        return WidgetState(
            power = prefs.getFloat(KEY_POWER, 0f),
            dayEnergy = prefs.getFloat(KEY_DAY_ENERGY, 0f),
            lastUpdateMillis = lastUpdate,
            hasError = prefs.getBoolean(KEY_HAS_ERROR, false)
        )
    }

    fun saveSuccess(context: Context, power: Float, dayEnergy: Float, nowMillis: Long) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_POWER, power)
            .putFloat(KEY_DAY_ENERGY, dayEnergy)
            .putLong(KEY_LAST_UPDATE, nowMillis)
            .putBoolean(KEY_HAS_ERROR, false)
            .apply()
    }

    /** Marca erro sem apagar o último valor válido nem o horário dele. */
    fun saveError(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_HAS_ERROR, true)
            .apply()
    }

    /** Usado quando o app/widget deixa de estar configurado. */
    fun clear(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}
