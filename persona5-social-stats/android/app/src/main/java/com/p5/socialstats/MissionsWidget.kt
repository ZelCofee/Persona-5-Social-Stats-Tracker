package com.p5.socialstats

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.RemoteViews
import android.widget.Toast
import com.zelcofee.persona5socialstats.R

/** Widget de missões: toque numa missão para completá-la (uma vez por dia), sem abrir o app. */
class MissionsWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            appWidgetManager.updateAppWidget(id, build(context, id))
        }
        appWidgetManager.notifyAppWidgetViewDataChanged(appWidgetIds, R.id.p5_missions_list)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_DONE) {
            val id = intent.getStringExtra(EXTRA_MISSION) ?: return
            val msg = Store.completeMission(context, id)
            Toast.makeText(context, msg ?: "Missão já feita hoje!", Toast.LENGTH_SHORT).show()
            StatsWidget.refresh(context)
        }
    }

    companion object {
        const val ACTION_DONE = "com.p5.socialstats.MISSION_DONE"
        const val EXTRA_MISSION = "mission_id"

        fun refresh(ctx: Context) {
            val mgr = AppWidgetManager.getInstance(ctx)
            val ids = mgr.getAppWidgetIds(ComponentName(ctx, MissionsWidget::class.java))
            if (ids.isEmpty()) return
            for (id in ids) {
                mgr.updateAppWidget(id, build(ctx, id))
            }
            mgr.notifyAppWidgetViewDataChanged(ids, R.id.p5_missions_list)
        }

        fun build(ctx: Context, widgetId: Int): RemoteViews {
            val rv = RemoteViews(ctx.packageName, R.layout.p5_widget_missions)

            val svc = Intent(ctx, MissionsService::class.java)
            svc.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            svc.data = Uri.parse(svc.toUri(Intent.URI_INTENT_SCHEME))
            rv.setRemoteAdapter(R.id.p5_missions_list, svc)
            rv.setEmptyView(R.id.p5_missions_list, R.id.p5_missions_empty)

            val m = Store.missionsToday(Store.state(ctx))
            rv.setTextViewText(R.id.p5_m_title, "MISSÕES DE HOJE  ${m.first}/${m.second}")

            // Modelo do toque nas linhas da lista (precisa ser "mutável" no Android 12+)
            val template = Intent(ctx, MissionsWidget::class.java)
            template.action = ACTION_DONE
            var flags = PendingIntent.FLAG_UPDATE_CURRENT
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) flags = flags or PendingIntent.FLAG_MUTABLE
            rv.setPendingIntentTemplate(R.id.p5_missions_list, PendingIntent.getBroadcast(ctx, 200, template, flags))

            // Tocar no título abre o app
            val open = PendingIntent.getActivity(
                ctx, 1, Intent(ctx, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            rv.setOnClickPendingIntent(R.id.p5_m_title, open)
            return rv
        }
    }
}
