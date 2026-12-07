package com.gma.widget

import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetValueFormatterTest {

    @Test
    fun `potencia abaixo de 1 kW e exibida em W`() {
        val value = WidgetValueFormatter.formatPower(0.456f)
        assertEquals("456", value.integerPart)
        assertEquals("", value.decimalPart)
        assertEquals("W", value.unit)
    }

    @Test
    fun `potencia acima de 1 kW e exibida em kW com duas casas`() {
        val value = WidgetValueFormatter.formatPower(2.5f)
        assertEquals("2", value.integerPart)
        assertEquals(".50", value.decimalPart)
        assertEquals("kW", value.unit)
    }

    @Test
    fun `geracao do dia e exibida em kWh com uma casa`() {
        val value = WidgetValueFormatter.formatDayEnergy(12.34f)
        assertEquals("12", value.integerPart)
        assertEquals(".3", value.decimalPart)
        assertEquals("kWh", value.unit)
    }

    @Test
    fun `valores nulos exibem zero`() {
        assertEquals("0", WidgetValueFormatter.formatPower(null).integerPart)
        assertEquals("0", WidgetValueFormatter.formatDayEnergy(null).integerPart)
    }
}
