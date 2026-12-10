package com.p5.socialstats

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.view.WindowInsets
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/**
 * Abre a página (assets/index.html) dentro de um WebView.
 * A página grava/lê os dados pela ponte "AndroidBridge" para que o widget enxergue os mesmos pontos.
 */
class MainActivity : Activity() {

    private lateinit var web: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        @Suppress("DEPRECATION")
        run {
            window.statusBarColor = Color.parseColor("#0D0D0D")
            window.navigationBarColor = Color.parseColor("#0D0D0D")
        }

        val root = FrameLayout(this)
        root.setBackgroundColor(Color.parseColor("#0D0D0D"))
        // Evita que o conteúdo fique embaixo das barras do sistema / teclado (Android 15+ é "edge-to-edge")
        root.setOnApplyWindowInsetsListener { v, insets ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val i = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime())
                v.setPadding(i.left, i.top, i.right, i.bottom)
            }
            insets
        }

        web = WebView(this)
        web.setBackgroundColor(Color.parseColor("#0D0D0D"))
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.mediaPlaybackRequiresUserGesture = false
        web.settings.setGeolocationEnabled(true)
        web.webChromeClient = object : android.webkit.WebChromeClient() {
            override fun onGeolocationPermissionsShowPrompt(
                origin: String?,
                callback: android.webkit.GeolocationPermissions.Callback?
            ) {
                callback?.invoke(origin, true, false)
            }
        }
        web.addJavascriptInterface(Bridge(this), "AndroidBridge")
        web.webViewClient = WebViewClient()
        root.addView(
            web,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )
        setContentView(root)

        checkAndRequestInitialPermissions()

        web.loadUrl("file:///android_asset/index.html")
    }

    private fun checkAndRequestInitialPermissions() {
        val permsToRequest = mutableListOf<String>()

        // Permissão de Localização (GPS)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION)
            permsToRequest.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }

        // Permissão de Notificações (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            permsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        if (permsToRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, permsToRequest.toTypedArray(), PERMISSIONS_REQUEST_CODE)
        }
    }

    companion object {
        private const val PERMISSIONS_REQUEST_CODE = 9001
    }

    override fun onResume() {
        super.onResume()
        // Se você somou pontos pelo widget, a página recarrega os dados ao voltar para o app
        if (::web.isInitialized) {
            web.evaluateJavascript("window.p5Reload && window.p5Reload();", null)
        }
    }

    override fun onPause() {
        super.onPause()
        StatsWidget.refresh(applicationContext)
    }

    class Bridge(private val ctx: Context, private val activity: Activity? = null) {
        constructor(act: Activity) : this(act.applicationContext, act)

        @JavascriptInterface
        fun load(): String = Store.raw(ctx)

        @JavascriptInterface
        fun save(json: String) {
            Store.write(ctx, json)
            StatsWidget.refresh(ctx)
        }

        // ---- Lembretes do calendário (notificações) ----

        /** Recebe do JavaScript a lista de lembretes e agenda os alarmes. */
        @JavascriptInterface
        fun scheduleReminders(json: String) {
            ReminderScheduler.schedule(ctx, json)
        }

        /** "granted" se o app pode mostrar notificações, senão "denied". */
        @JavascriptInterface
        fun notifStatus(): String {
            val enabled = NotificationManagerCompat.from(ctx).areNotificationsEnabled()
            if (Build.VERSION.SDK_INT >= 33) {
                val perm = ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED
                return if (perm && enabled) "granted" else "denied"
            }
            return if (enabled) "granted" else "denied"
        }

        /** Pede a permissão de notificações (Android 13+) ou abre os ajustes de notificação do app. */
        @JavascriptInterface
        fun requestNotifPermission() {
            val act = activity ?: return
            act.runOnUiThread {
                if (Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(act, Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED
                ) {
                    ActivityCompat.requestPermissions(act, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7001)
                } else if (!NotificationManagerCompat.from(act).areNotificationsEnabled()) {
                    // notificações desligadas nos ajustes: abre a tela do app
                    val i = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    i.putExtra(Settings.EXTRA_APP_PACKAGE, act.packageName)
                    act.startActivity(i)
                }
            }
        }
    }
}
