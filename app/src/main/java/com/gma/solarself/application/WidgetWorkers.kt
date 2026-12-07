package com.gma.solarself.application

import android.content.Context
import com.gma.widget.WidgetRefreshScheduler

/**
 * Mantido como ponto de entrada chamado pelo SolarSelfApplication; o
 * agendamento em si (periódico de 1 hora, só com rede) fica no módulo widget.
 */
open class WidgetWorkers(
    val context: Context
) {

    open fun scheduleWidgetWorker() {
        WidgetRefreshScheduler.schedulePeriodic(context)
    }
}
