package com.p5.socialstats

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.RemoteViews
import com.zelcofee.persona5socialstats.R

class P5WidgetMini : P5WidgetBase("mini", 300, 300)
class P5WidgetGrande : P5WidgetBase("grande", 360, 488)

abstract class P5WidgetBase(private val kind: String, private val defaultW: Int, private val defaultH: Int) : AppWidgetProvider() {

    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        updateWidgets(ctx, mgr, ids) {
            pending.finish()
        }
    }

    override fun onAppWidgetOptionsChanged(
        ctx: Context, mgr: AppWidgetManager, appWidgetId: Int, newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(ctx, mgr, appWidgetId, newOptions)
        val pending = goAsync()
        updateWidgets(ctx, mgr, intArrayOf(appWidgetId)) {
            pending.finish()
        }
    }

    private fun updateWidgets(ctx: Context, mgr: AppWidgetManager, ids: IntArray, done: () -> Unit) {
        if (ids.isEmpty()) {
            done()
            return
        }
        var remaining = ids.size

        for (id in ids) {
            val opts = mgr.getAppWidgetOptions(id)
            var wDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
            var hDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0)
            if (wDp <= 0) wDp = defaultW
            if (hDp <= 0) hDp = defaultH

            P5WidgetRenderer.render(ctx, kind, wDp, hDp) { bmp ->
                val rv = RemoteViews(ctx.packageName, R.layout.p5_widget)
                if (bmp != null) {
                    rv.setImageViewBitmap(R.id.img, bmp)
                }
                val open = PendingIntent.getActivity(
                    ctx, 0, Intent(ctx, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                rv.setOnClickPendingIntent(R.id.root, open)
                mgr.updateAppWidget(id, rv)

                remaining--
                if (remaining <= 0) {
                    done()
                }
            }
        }
    }
}

object P5WidgetRenderer {
    private const val SCALE = 2.0f

    @SuppressLint("SetJavaScriptEnabled")
    fun render(ctx: Context, kind: String, wDp: Int, hDp: Int, done: (Bitmap?) -> Unit) {
        Handler(Looper.getMainLooper()).post {
            val px = (wDp * SCALE).toInt()
            val py = (hDp * SCALE).toInt()
            WebView.enableSlowWholeDocumentDraw()
            val wv = WebView(ctx.applicationContext)
            wv.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
            wv.settings.javaScriptEnabled = true
            wv.settings.domStorageEnabled = true
            wv.settings.allowFileAccess = true
            wv.settings.allowContentAccess = true
            wv.settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            wv.addJavascriptInterface(MainActivity.Bridge(ctx.applicationContext), "AndroidBridge")
            wv.setBackgroundColor(0)
            wv.setInitialScale((SCALE * 100).toInt())

            wv.measure(
                View.MeasureSpec.makeMeasureSpec(px, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(py, View.MeasureSpec.EXACTLY)
            )
            wv.layout(0, 0, px, py)

            val t0 = System.currentTimeMillis()
            var finished = false

            fun finish() {
                if (finished) return
                finished = true
                val bmp = try {
                    wv.measure(
                        View.MeasureSpec.makeMeasureSpec(px, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(py, View.MeasureSpec.EXACTLY)
                    )
                    wv.layout(0, 0, px, py)
                    wv.invalidate()
                    Bitmap.createBitmap(px, py, Bitmap.Config.ARGB_8888).also { wv.draw(Canvas(it)) }
                } catch (e: Throwable) {
                    null
                }
                wv.destroy()
                done(bmp)
            }

            fun poll() {
                if (finished) return
                wv.evaluateJavascript("window.p5wReady===true") { r ->
                    val isReady = r == "true" || r == "\"true\""
                    if (isReady || System.currentTimeMillis() - t0 > 8000) {
                        finish()
                    } else {
                        Handler(Looper.getMainLooper()).postDelayed({ poll() }, 200)
                    }
                }
            }

            wv.webViewClient = object : WebViewClient() {
                override fun onPageFinished(v: WebView, url: String) {
                    poll()
                }
            }

            wv.loadUrl("file:///android_asset/index.html#widget=$kind")
        }
    }
}
