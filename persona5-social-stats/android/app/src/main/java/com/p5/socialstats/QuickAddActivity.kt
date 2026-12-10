package com.p5.socialstats

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient

/**
 * Tela transparente aberta pelos botões do widget. Mostra o MESMO painel de pontos do app
 * (+1 / +2 / +3), com a mesma animação e o mesmo som, por cima da tela inicial, e fecha sozinha.
 */
class QuickAddActivity : Activity() {

    private var web: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val stat = intent.getStringExtra(EXTRA_STAT) ?: "knowledge"
        val view = WebView(this)
        view.setBackgroundColor(Color.TRANSPARENT)
        view.settings.javaScriptEnabled = true
        view.settings.domStorageEnabled = true
        view.settings.mediaPlaybackRequiresUserGesture = false
        view.addJavascriptInterface(QuickBridge(applicationContext, this), "AndroidBridge")
        view.webViewClient = WebViewClient()
        setContentView(view)
        web = view

        view.loadUrl("file:///android_asset/index.html?quick=$stat")
    }

    override fun onDestroy() {
        val view = web
        if (view != null) {
            (view.parent as? ViewGroup)?.removeView(view)
            view.destroy()
        }
        web = null
        super.onDestroy()
    }

    class QuickBridge(private val ctx: Context, private val activity: Activity) {
        @JavascriptInterface
        fun load(): String = Store.raw(ctx)

        @JavascriptInterface
        fun save(json: String) {
            Store.write(ctx, json)
            StatsWidget.refresh(ctx)
        }

        @JavascriptInterface
        fun close() {
            Handler(Looper.getMainLooper()).post { activity.finish() }
        }
    }

    companion object {
        const val EXTRA_STAT = "stat"
    }
}
