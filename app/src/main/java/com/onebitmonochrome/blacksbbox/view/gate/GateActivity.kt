package com.onebitmonochrome.blacksbbox.view.gate

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity
import com.onebitmonochrome.blacksbbox.core.CrashGuard
import com.onebitmonochrome.blacksbbox.view.main.WelcomeActivity

class GateActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    private val unlockCode = "918"

    private var pendingReport: String = ""

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.parseColor("#F6F7F4")
        window.navigationBarColor = Color.parseColor("#FFFFFF")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        }

        webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#F6F7F4"))
            setOverScrollMode(View.OVER_SCROLL_NEVER)
            isLongClickable = false
            setOnLongClickListener { true }
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = true
                allowContentAccess = false
                setSupportZoom(false)
                builtInZoomControls = false
                displayZoomControls = false
                cacheMode = WebSettings.LOAD_NO_CACHE
                mediaPlaybackRequiresUserGesture = true
                textZoom = 100
            }
            addJavascriptInterface(GateBridge(), "AndroidGate")
            webChromeClient = WebChromeClient()
        }

        setContentView(webView)
        pendingReport = CrashGuard.sessionReport(this)
        CrashGuard.stage(this, "gate")
        webView.loadUrl("file:///android_asset/gate/index.html")
    }

    inner class GateBridge {

        @JavascriptInterface
        fun unlock(code: String): Boolean {
            return code.trim() == unlockCode
        }

        @JavascriptInterface
        fun enter() {
            runOnUiThread {
                startActivity(android.content.Intent(this@GateActivity, WelcomeActivity::class.java))
                finish()
            }
        }

        @JavascriptInterface
        fun hasCrash(): Boolean {
            return pendingReport.isNotEmpty()
        }

        @JavascriptInterface
        fun crashInfo(): String {
            return pendingReport
        }

        @JavascriptInterface
        fun clearCrash() {
            CrashGuard.clear(this@GateActivity)
        }
    }

    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        runCatching {
            if (!::webView.isInitialized) {
                return@runCatching
            }
            webView.removeJavascriptInterface("AndroidGate")
            webView.loadUrl("about:blank")
            webView.destroy()
        }
        super.onDestroy()
    }
}
