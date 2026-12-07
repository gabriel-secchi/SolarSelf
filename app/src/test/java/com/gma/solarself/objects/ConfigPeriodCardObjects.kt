package com.gma.solarself.objects

import com.gma.infrastructure.model.ConfigDatePeriodModel
import com.gma.solarself.utils.currentMonth
import com.gma.solarself.utils.currentYear
import java.util.Calendar
import java.util.Date

val calendar = Calendar.getInstance()
fun getInitialDate(): Date {
    calendar.set(2025, Calendar.JULY, 1)
    return calendar.time
}
fun getFinalDate(year: Int = 2025, month: Int = Calendar.JULY): Date {
    calendar.set(year, month, 20)
    return calendar.time
}

val periodConfiguredAutoUpdated = ConfigDatePeriodModel(
    startDate = getInitialDate(),
    endDate = getFinalDate(),
    autoUpdatePeriod = true
)

val largePeriodConfiguredNoUpdated = ConfigDatePeriodModel(
    startDate = getInitialDate(),
    endDate = getFinalDate(month = Calendar.SEPTEMBER),
    autoUpdatePeriod = false
)

fun getYearAndMonth(referenceDate: Date): String {
    return "${referenceDate.currentYear()}-${referenceDate.currentMonth()}"
}