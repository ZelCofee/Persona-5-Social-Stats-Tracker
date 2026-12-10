package com.p5.socialstats

import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.zelcofee.persona5socialstats.R

/** Fornece as linhas da lista de missões do widget. */
class MissionsService : RemoteViewsService() {

    override fun onGetViewFactory(intent: Intent): RemoteViewsService.RemoteViewsFactory =
        Factory(applicationContext)

    private class Factory(private val ctx: Context) : RemoteViewsService.RemoteViewsFactory {
        private var items: List<Mission> = emptyList()

        override fun onCreate() {}

        override fun onDataSetChanged() {
            items = Store.missionsList(ctx)
        }

        override fun onDestroy() {
            items = emptyList()
        }

        override fun getCount(): Int = items.size

        override fun getViewAt(position: Int): RemoteViews {
            val rv = RemoteViews(ctx.packageName, R.layout.p5_mission_item)
            if (position >= items.size) return rv
            val m = items[position]
            val label = if (m.done) "[ok] " + m.text else m.text
            rv.setTextViewText(R.id.p5_m_text, label)
            rv.setTextColor(R.id.p5_m_text, if (m.done) 0xFF888888.toInt() else 0xFFFFFFFF.toInt())
            rv.setTextViewText(R.id.p5_m_pts, "+" + m.pts)

            val fill = Intent()
            fill.putExtra(MissionsWidget.EXTRA_MISSION, m.id)
            rv.setOnClickFillInIntent(R.id.p5_m_row, fill)
            return rv
        }

        override fun getLoadingView(): RemoteViews? = null

        override fun getViewTypeCount(): Int = 1

        override fun getItemId(position: Int): Long = position.toLong()

        override fun hasStableIds(): Boolean = true
    }
}
