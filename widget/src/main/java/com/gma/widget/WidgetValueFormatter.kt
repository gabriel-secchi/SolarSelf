package com.gma.widget

import java.util.Locale

/** Partes exibidas no widget: parte inteira, parte decimal (com ponto) e unidade. */
data class FormattedWidgetValue(
    val integerPart: String,
    val decimalPart: String,
    val unit: String
)

/**
 * Formatação dos valores do widget, isolada do RemoteViews para ser testável.
 *
 * Mantém a apresentação anterior (potência abaixo de 1 kW em W, acima em kW;
 * geração do dia em kWh), mas com casas decimais fixas em vez de despejar o
 * Float cru na tela.
 */
object WidgetValueFormatter {

    fun formatPower(powerKw: Float?): FormattedWidgetValue {
        if (powerKw == null) return FormattedWidgetValue("0", ".0", "W")
        return if (powerKw < 1f) {
            FormattedWidgetValue((powerKw * 1000).toInt().toString(), "", "W")
        } else {
            val parts = String.format(Locale.US, "%.2f", powerKw).split(".")
            FormattedWidgetValue(parts[0], ".${parts[1]}", "kW")
        }
    }

    fun formatDayEnergy(dayEnergyKwh: Float?): FormattedWidgetValue {
        if (dayEnergyKwh == null) return FormattedWidgetValue("0", ".0", "kWh")
        val parts = String.format(Locale.US, "%.1f", dayEnergyKwh).split(".")
        return FormattedWidgetValue(parts[0], ".${parts[1]}", "kWh")
    }
}
