// TENSIO Battery Monitor — Providers de widgets (5 formatos del kit)
//
// Cada provider actualiza su formato con datos reales (TensioWidgets).
// onUpdate también cubre la alta del widget y la actualización
// periódica; las novedades de batería llegan en vivo desde
// BatteryMonitorService.
package com.emjapps.tensio

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context

abstract class BaseWidgetProvider : AppWidgetProvider() {
    abstract val type: TensioWidgets.Type
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        TensioWidgets.update(context, type)
    }
}

class DialWidgetProvider : BaseWidgetProvider() {
    override val type = TensioWidgets.Type.DIAL
}

class VerticalWidgetProvider : BaseWidgetProvider() {
    override val type = TensioWidgets.Type.VERTICAL
}

class LevelWidgetProvider : BaseWidgetProvider() {
    override val type = TensioWidgets.Type.LEVEL
}

class TempWidgetProvider : BaseWidgetProvider() {
    override val type = TensioWidgets.Type.TEMP
}

class ChargingWidgetProvider : BaseWidgetProvider() {
    override val type = TensioWidgets.Type.CHARGING
}

class CapsuleWidgetProvider : BaseWidgetProvider() {
    override val type = TensioWidgets.Type.CAPSULE
}

class CircleWidgetProvider : BaseWidgetProvider() {
    override val type = TensioWidgets.Type.CIRCLE
}

class FluidCapsuleWidgetProvider : BaseWidgetProvider() {
    override val type = TensioWidgets.Type.FLUID_CAPSULE
}

class StatusWidgetProvider : BaseWidgetProvider() {
    override val type = TensioWidgets.Type.STATUS
}

class FluidWidgetProvider : BaseWidgetProvider() {
    override val type = TensioWidgets.Type.FLUID
}
