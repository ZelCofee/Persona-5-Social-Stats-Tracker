package com.p5.socialstats

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews

/**
 * Widget "P5 Estrela": só a estrela de stats e as etiquetas em volta dela (como no app), sem fundo.
 * Tocar numa etiqueta abre o painel de pontos; tocar no meio da estrela abre o app.
 */
class StatsWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            appWidgetManager.updateAppWidget(id, build(context, id))
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        appWidgetManager.updateAppWidget(appWidgetId, build(context, appWidgetId))
    }

    companion object {
        /** Atualiza o widget da estrela e também o widget de missões. */
        fun refresh(ctx: Context) {
            val mgr = AppWidgetManager.getInstance(ctx)
            val ids = mgr.getAppWidgetIds(ComponentName(ctx, StatsWidget::class.java))
            for (id in ids) {
                mgr.updateAppWidget(id, build(ctx, id))
            }
            MissionsWidget.refresh(ctx)
        }

        /** Tamanho (em pixels) em que a imagem do widget deve ser desenhada, conforme o tamanho que você deu a ele. */
        private fun widgetPixelSize(ctx: Context, id: Int): Pair<Int, Int> {
            val density = ctx.resources.displayMetrics.density
            val o = AppWidgetManager.getInstance(ctx).getAppWidgetOptions(id)
            var wDp = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
            var hDp = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0)
            if (wDp <= 0) wDp = 280
            if (hDp <= 0) hDp = 300
            var w = (wDp * density).toInt()
            var h = (hDp * density).toInt()
            val maxPixels = 760 * 760
            if (w * h > maxPixels) {
                val s = Math.sqrt(maxPixels.toDouble() / (w.toDouble() * h.toDouble()))
                w = (w * s).toInt()
                h = (h * s).toInt()
            }
            return Pair(maxOf(w, 240), maxOf(h, 240))
        }

        fun build(ctx: Context, widgetId: Int): RemoteViews {
            val state = Store.state(ctx)
            val rv = RemoteViews(ctx.packageName, Res.layout(ctx, "p5_widget_stats"))
            val size = widgetPixelSize(ctx, widgetId)
            rv.setImageViewBitmap(Res.id(ctx, "p5_star"), StarRenderer.render(ctx, state, size.first, size.second))

            val flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT

            // Meio da estrela: abre o app
            val openApp = Intent(ctx, MainActivity::class.java)
            rv.setOnClickPendingIntent(
                Res.id(ctx, "p5_cell_center"),
                PendingIntent.getActivity(ctx, 0, openApp, flags)
            )

            // Etiquetas: abrem o painel de pontos daquele atributo
            for (i in Store.ORDER.indices) {
                val k = Store.ORDER[i]
                val quick = Intent(ctx, QuickAddActivity::class.java)
                quick.putExtra(QuickAddActivity.EXTRA_STAT, k)
                quick.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                rv.setOnClickPendingIntent(
                    Res.id(ctx, "p5_cell_" + k),
                    PendingIntent.getActivity(ctx, 300 + i, quick, flags)
                )
            }
            return rv
        }
    }
}
