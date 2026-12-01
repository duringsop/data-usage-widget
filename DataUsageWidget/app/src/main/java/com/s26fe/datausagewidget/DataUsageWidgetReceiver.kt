package com.s26fe.datausagewidget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

class DataUsageWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DataUsageWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetScheduleManager.schedule(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WidgetScheduleManager.cancel(context)
    }
}
