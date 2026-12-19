package com.ceidweb

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var urlBar: EditText
    private lateinit var engineSpinner: Spinner
    private lateinit var quickLinksRow: LinearLayout
    private lateinit var quickLinksContainer: HorizontalScrollView

    private val engines = mapOf(
        "Google" to "https://www.google.com/search?q=%s",
        "DuckDuckGo" to "https://duckduckgo.com/?q=%s",
        "Яндекс" to "https://yandex.ru/search/?text=%s"
    )

    private val quickLinks = listOf(
        "YouTube" to "https://www.youtube.com",
        "GitHub" to "https://github.com",
        "Wikipedia" to "https://www.wikipedia.org",
        "VK" to "https://vk.com",
        "Reddit" to "https://www.reddit.com",
        "Habr" to "https://habr.com",
        "StackOverflow" to "https://stackoverflow.com",
        "Telegram" to "https://web.telegram.org"
    )

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        urlBar = findViewById(R.id.urlBar)
        engineSpinner = findViewById(R.id.engineSpinner)
        quickLinksRow = findViewById(R.id.quickLinksRow)
        quickLinksContainer = findViewById(R.id.quickLinksContainer)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.loadWithOverviewMode = true
        webView.settings.useWideViewPort = true
        webView.settings.setSupportZoom(true)

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false
            override fun onPageFinished(view: WebView?, url: String?) {
                urlBar.setText(url)
                updateNavigationButtons()
            }
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, engines.keys.toList())
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        engineSpinner.adapter = adapter

        buildQuickLinks()

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { if (webView.canGoBack()) webView.goBack() }
        findViewById<ImageButton>(R.id.btnForward).setOnClickListener { if (webView.canGoForward()) webView.goForward() }
        findViewById<ImageButton>(R.id.btnReload).setOnClickListener { webView.reload() }
        findViewById<ImageButton>(R.id.btnHome).setOnClickListener { showHome() }

        urlBar.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) { navigate(urlBar.text.toString()); true } else false
        }

        showHome()
    }

    private fun showHome() {
        webView.loadDataWithBaseURL(null, HOME_HTML, "text/html", "UTF-8", null)
        urlBar.setText("")
        quickLinksContainer.visibility = View.VISIBLE
    }

    private fun buildQuickLinks() {
        quickLinksRow.removeAllViews()
        for ((name, url) in quickLinks) {
            val btn = Button(this).apply {
                text = name
                textSize = 12f
                setPadding(24, 16, 24, 16)
                setOnClickListener { navigate(url) }
            }
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { marginEnd = 12 }
            btn.layoutParams = lp
            quickLinksRow.addView(btn)
        }
    }

    private fun navigate(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val url = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) trimmed
            else if (trimmed.contains(".") && !trimmed.contains(" ")) "https://$trimmed"
            else {
                val template = engines[engineSpinner.selectedItem.toString()] ?: engines["Google"]!!
                template.format(trimmed.replace(" ", "+"))
            }
        quickLinksContainer.visibility = View.GONE
        webView.loadUrl(url)
    }

    private fun updateNavigationButtons() {
        findViewById<ImageButton>(R.id.btnBack).isEnabled = webView.canGoBack()
        findViewById<ImageButton>(R.id.btnForward).isEnabled = webView.canGoForward()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    companion object {
        private const val HOME_HTML = """
            <html><head><meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <style>
              body { font-family: sans-serif; text-align:center; padding: 40px 16px; color:#222; }
              h1 { font-size: 36px; margin-bottom: 8px; }
              p { color:#666; }
            </style></head>
            <body>
              <h1>CeidWeb</h1>
              <p>Введите запрос или адрес выше.<br>
              Выберите поисковик справа, или нажмите на быструю вкладку.</p>
            </body></html>
        """.trimIndent()
    }
}
