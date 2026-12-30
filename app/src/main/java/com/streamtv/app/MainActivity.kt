package com.streamtv.app

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.webkit.SafeBrowsingResponse
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.content.Intent
import android.net.Uri

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private var webView: WebView? = null
    private val prefs by lazy { getSharedPreferences("streamtv", Context.MODE_PRIVATE) }
    private val bg = Color.rgb(9, 11, 18)
    private val panel = Color.rgb(22, 26, 39)
    private val accent = Color.rgb(139, 108, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(175, 181, 198)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        enterImmersiveMode()
        val saved = prefs.getString("url", null)
        if (!saved.isNullOrBlank()) showBrowser(saved) else showSetup()
    }

    private fun enterImmersiveMode() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
    }

    private fun baseLayout(): LinearLayout {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(36, 24, 36, 24)
            isFocusable = true
            isFocusableInTouchMode = true
        }
        setContentView(root)
        return root
    }

    private fun showSetup() {
        webView?.destroy()
        webView = null
        val layout = baseLayout()
        layout.gravity = Gravity.CENTER

        val title = TextView(this).apply {
            text = "StreamTV"
            textSize = 38f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Inserisci l'indirizzo del sito da aprire sulla TV"
            textSize = 18f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 26)
        }
        val input = EditText(this).apply {
            setSingleLine(true)
            textSize = 19f
            setTextColor(white)
            setHintTextColor(muted)
            hint = "https://esempio.com"
            setPadding(20, 14, 20, 14)
            setBackgroundColor(panel)
            isFocusable = true
            isFocusableInTouchMode = true
            setSelectAllOnFocus(true)
            setText(prefs.getString("url", "") ?: "")
        }
        val open = makeButton("APRI SITO") {
            val url = normalizeUrl(input.text.toString())
            if (url == null) {
                Toast.makeText(this, "Inserisci un indirizzo http o https valido", Toast.LENGTH_LONG).show()
            } else {
                prefs.edit().putString("url", url).apply()
                val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(input.windowToken, 0)
                showBrowser(url)
            }
        }
        val note = TextView(this).apply {
            text = "Puoi cambiare indirizzo in qualsiasi momento dal menu dell'app."
            textSize = 14f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 0)
        }
        layout.addView(title, matchWrap())
        layout.addView(subtitle, matchWrap())
        layout.addView(input, LinearLayout.LayoutParams(560, 64).apply { gravity = Gravity.CENTER })
        layout.addView(open, LinearLayout.LayoutParams(260, 62).apply {
            gravity = Gravity.CENTER
            topMargin = 20
        })
        layout.addView(note, matchWrap())
        input.requestFocus()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun showBrowser(url: String) {
        webView?.destroy()
        val layout = baseLayout()
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, 12)
        }
        val brand = TextView(this).apply {
            text = "StreamTV"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
        }
        val spacer = View(this)
        val change = makeButton("CAMBIA SITO") { showSetup() }
        val reload = makeButton("RICARICA") { webView?.reload() }
        bar.addView(brand)
        bar.addView(spacer, LinearLayout.LayoutParams(0, 1, 1f))
        bar.addView(reload, LinearLayout.LayoutParams(150, 48).apply { rightMargin = 10 })
        bar.addView(change, LinearLayout.LayoutParams(180, 48))
        layout.addView(bar, matchWrap())

        val browser = WebView(this).apply {
            setBackgroundColor(Color.BLACK)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val scheme = request.url.scheme?.lowercase()
                    return scheme != "https" && scheme != "http"
                }
            }
            isFocusable = true
            isFocusableInTouchMode = true
        }
        webView = browser
        layout.addView(browser, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        browser.loadUrl(url)
        browser.requestFocus()
    }

    private fun normalizeUrl(raw: String): String? {
        var value = raw.trim()
        if (value.isEmpty()) return null
        if (!value.startsWith("https://", true) && !value.startsWith("http://", true)) {
            value = "https://$value"
        }
        val uri = runCatching { Uri.parse(value) }.getOrNull() ?: return null
        if (uri.scheme?.lowercase() !in listOf("https", "http") || uri.host.isNullOrBlank()) return null
        return uri.toString()
    }

    private fun makeButton(label: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 14f
            isAllCaps = false
            setTextColor(white)
            setBackgroundColor(accent)
            isFocusable = true
            isFocusableInTouchMode = true
            setOnClickListener { action() }
        }
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
    )

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            val browser = webView
            if (browser != null && browser.canGoBack()) {
                browser.goBack()
                return true
            }
            if (browser != null) {
                showSetup()
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        webView?.apply {
            stopLoading()
            loadUrl("about:blank")
            removeAllViews()
            destroy()
        }
        webView = null
        super.onDestroy()
    }
}
