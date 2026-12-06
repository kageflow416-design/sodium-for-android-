package com.sodium.browser

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.*
import android.widget.*
import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {
    private val bg = Color.rgb(7, 9, 13)
    private val panel = Color.rgb(16, 22, 31)
    private val cyan = Color.rgb(34, 200, 232)
    private val white = Color.rgb(237, 242, 247)
    private lateinit var root: LinearLayout
    private lateinit var tabsBar: LinearLayout
    private lateinit var address: EditText
    private lateinit var webContainer: FrameLayout
    private lateinit var prefs: SharedPreferences
    private val pages = mutableListOf<WebView>()
    private var current = 0
    private val homeUrl = "https://sodium.local/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("sodium", Context.MODE_PRIVATE)
        buildUi()
        addTab(null)
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun buildUi() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(dp(8), dp(8), dp(8), dp(4))
        }

        val brand = TextView(this).apply {
            text = "S O D I U M"
            textSize = 17f
            letterSpacing = .20f
            gravity = Gravity.CENTER
            setTextColor(white)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(7), 0, dp(8))
        }
        root.addView(brand, LinearLayout.LayoutParams(-1, dp(42)))

        tabsBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, dp(6))
        }
        root.addView(tabsBar, LinearLayout.LayoutParams(-1, dp(42)))

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        nav.addView(button("‹") { if (active()?.canGoBack() == true) active()!!.goBack() }, LinearLayout.LayoutParams(dp(40), dp(44)))
        nav.addView(button("›") { if (active()?.canGoForward() == true) active()!!.goForward() }, LinearLayout.LayoutParams(dp(40), dp(44)))
        nav.addView(button("↻") { active()?.reload() }, LinearLayout.LayoutParams(dp(40), dp(44)))
        address = EditText(this).apply {
            singleLine = true
            textSize = 14f
            setTextColor(white)
            setHintTextColor(Color.rgb(130, 145, 158))
            hint = "Search or enter website"
            setPadding(dp(12), 0, dp(8), 0)
            setBackgroundColor(panel)
            imeOptions = EditorInfo.IME_ACTION_GO
            setOnEditorActionListener { _, action, _ ->
                if (action == EditorInfo.IME_ACTION_GO || action == EditorInfo.IME_ACTION_DONE) {
                    navigate(text.toString()); true
                } else false
            }
        }
        nav.addView(address, LinearLayout.LayoutParams(0, dp(42), 1f))
        nav.addView(button("＋") { addTab(null) }, LinearLayout.LayoutParams(dp(42), dp(44)))
        root.addView(nav)

        webContainer = FrameLayout(this)
        root.addView(webContainer, LinearLayout.LayoutParams(-1, 0, 1f))

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(5), 0, dp(3))
        }
        bottom.addView(button("HOME") { loadHome() }, LinearLayout.LayoutParams(0, dp(38), 1f))
        bottom.addView(button("BOOKMARK") { saveBookmark() }, LinearLayout.LayoutParams(0, dp(38), 1f))
        bottom.addView(button("HISTORY") { showHistory() }, LinearLayout.LayoutParams(0, dp(38), 1f))
        bottom.addView(button("MENU") { showMenu() }, LinearLayout.LayoutParams(0, dp(38), 1f))
        root.addView(bottom)
        setContentView(root)
    }

    private fun button(label: String, action: () -> Unit) = TextView(this).apply {
        text = label
        textSize = 12f
        gravity = Gravity.CENTER
        setTextColor(if (label == "＋") cyan else white)
        setTypeface(null, Typeface.BOLD)
        setBackgroundColor(panel)
        setOnClickListener { action() }
    }

    private fun active(): WebView? = pages.getOrNull(current)

    private fun addTab(url: String?) {
        val w = WebView(this)
        w.setBackgroundColor(bg)
        w.settings.javaScriptEnabled = true
        w.settings.domStorageEnabled = true
        w.settings.loadsImagesAutomatically = true
        w.settings.useWideViewPort = true
        w.settings.loadWithOverviewMode = true
        w.settings.javaScriptCanOpenWindowsAutomatically = true
        w.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                return false
            }
            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                if (view === active()) address.setText(url ?: "")
            }
            override fun onPageFinished(view: WebView?, url: String?) {
                if (view === active()) address.setText(url ?: "")
                if (url != null && url.startsWith("http")) addHistory(url)
            }
        }
        pages.add(w)
        current = pages.lastIndex
        webContainer.removeAllViews()
        webContainer.addView(w)
        if (url == null) loadHome() else w.loadUrl(url)
        refreshTabs()
    }

    private fun refreshTabs() {
        tabsBar.removeAllViews()
        pages.forEachIndexed { index, _ ->
            val t = TextView(this).apply {
                text = if (index == current) "● ${index + 1}" else "  ${index + 1}  "
                textSize = 12f
                gravity = Gravity.CENTER
                setTextColor(if (index == current) cyan else white)
                setBackgroundColor(panel)
                setOnClickListener {
                    current = index
                    webContainer.removeAllViews()
                    webContainer.addView(pages[current])
                    address.setText(active()?.url ?: "")
                    refreshTabs()
                }
                setOnLongClickListener {
                    if (pages.size > 1) {
                        pages[index].destroy()
                        pages.removeAt(index)
                        current = (current.coerceAtMost(pages.lastIndex)).coerceAtLeast(0)
                        webContainer.removeAllViews()
                        webContainer.addView(pages[current])
                        refreshTabs()
                    }
                    true
                }
            }
            tabsBar.addView(t, LinearLayout.LayoutParams(0, -1, 1f).apply { setMargins(dp(2), 0, dp(2), 0) })
        }
    }

    private fun loadHome() {
        val html = """
        <!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1">
        <style>
        *{box-sizing:border-box}body{margin:0;padding:28px 16px;background:radial-gradient(ellipse at top,#112431,#07090d 55%);color:#edf2f7;font-family:Arial,sans-serif}
        header{text-align:center;margin:12px 0 25px}h1{letter-spacing:.25em;font-size:32px;margin:12px 0;color:#eafaff}p{color:#8293a1;font-size:11px;letter-spacing:.2em}
        .grid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:12px;margin-top:18px}
        a{color:#edf2f7;text-decoration:none}.tile{min-height:116px;border:1px solid #253441;border-radius:16px;background:linear-gradient(145deg,#141d27,#0d1219);display:flex;flex-direction:column;align-items:center;justify-content:center;gap:10px;font-weight:bold}
        .ico{font-size:30px}.news{display:block;padding:16px;margin:10px 0;background:#111923;border:1px solid #202d38;border-radius:13px}.news b{color:#35c4e2}
        </style></head><body><header><h1>SODIUM</h1><p>A CLEANER WAY TO EXPLORE</p></header>
        <div class="grid">
        <a class="tile" href="https://www.google.com"><span class="ico">🔎</span>Google</a>
        <a class="tile" href="https://www.youtube.com"><span class="ico">▶️</span>YouTube</a>
        <a class="tile" href="https://www.wikipedia.org"><span class="ico">🌐</span>Wikipedia</a>
        <a class="tile" href="https://mail.google.com"><span class="ico">✉️</span>Gmail</a>
        <a class="tile" href="https://github.com"><span class="ico">⌘</span>GitHub</a>
        <a class="tile" href="https://www.reddit.com"><span class="ico">💬</span>Reddit</a>
        <a class="tile" href="https://discord.com"><span class="ico">🎮</span>Discord</a>
        <a class="tile" href="https://maps.google.com"><span class="ico">📍</span>Maps</a></div>
        <h3 style="margin-top:30px;letter-spacing:.2em;font-size:12px;color:#9baab6">NEWS DESK</h3>
        <a class="news" href="https://news.google.com"><b>GLOBAL</b><br>Google News</a>
        <a class="news" href="https://www.bbc.com/news"><b>WORLD</b><br>BBC News</a>
        <a class="news" href="https://www.reuters.com/world"><b>WORLD</b><br>Reuters</a>
        <a class="news" href="https://www.thehindu.com"><b>INDIA</b><br>The Hindu</a>
        <a class="news" href="https://indianexpress.com/section/india"><b>INDIA</b><br>Indian Express</a>
        </body></html>
        """.trimIndent()
        active()?.loadDataWithBaseURL("https://sodium.local/", html, "text/html", "UTF-8", null)
        address.setText("")
    }

    private fun navigate(raw: String) {
        var s = raw.trim()
        if (s.isEmpty()) return
        val target = when {
            s.startsWith("https://") || s.startsWith("http://") -> s
            !s.contains(" ") && s.contains(".") -> "https://$s"
            else -> "https://duckduckgo.com/?q=" + android.net.Uri.encode(s)
        }
        active()?.loadUrl(target)
    }

    private fun saveBookmark() {
        val url = active()?.url ?: return
        if (!url.startsWith("http")) return
        val arr = JSONArray(prefs.getString("bookmarks", "[]"))
        arr.put(JSONObject().put("url", url).put("title", active()?.title ?: url))
        prefs.edit().putString("bookmarks", arr.toString()).apply()
        Toast.makeText(this, "Bookmark saved", Toast.LENGTH_SHORT).show()
    }

    private fun addHistory(url: String) {
        val arr = JSONArray(prefs.getString("history", "[]"))
        if (arr.length() > 0 && arr.optJSONObject(arr.length()-1)?.optString("url") == url) return
        arr.put(JSONObject().put("url", url).put("title", active()?.title ?: url))
        while (arr.length() > 150) arr.remove(0)
        prefs.edit().putString("history", arr.toString()).apply()
    }

    private fun showHistory() {
        val arr = JSONArray(prefs.getString("history", "[]"))
        val items = (0 until arr.length()).map { arr.optJSONObject(arr.length()-1-it)?.optString("url") ?: "" }.filter { it.isNotBlank() }
        showList("SODIUM History", items)
    }

    private fun showList(title: String, items: List<String>) {
        AlertDialogBuilder(this, title, items) { url -> addTab(url) }.show()
    }

    private fun showMenu() {
        val items = arrayOf("Bookmarks", "History", "New tab", "Clear browsing history", "About SODIUM")
        android.app.AlertDialog.Builder(this).setTitle("SODIUM")
            .setItems(items) { _, which ->
                when (which) {
                    0 -> {
                        val a = JSONArray(prefs.getString("bookmarks", "[]"))
                        showList("SODIUM Bookmarks", (0 until a.length()).map { a.optJSONObject(it)?.optString("url") ?: "" }.filter { it.isNotBlank() })
                    }
                    1 -> showHistory()
                    2 -> addTab(null)
                    3 -> { prefs.edit().putString("history", "[]").apply(); Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show() }
                    4 -> android.app.AlertDialog.Builder(this).setMessage("SODIUM Browser for Android\\nEarly development build using Android WebView.").setPositiveButton("OK", null).show()
                }
            }.show()
    }

    override fun onBackPressed() {
        if (active()?.canGoBack() == true) active()!!.goBack() else if (pages.size > 1) {
            active()?.destroy()
            pages.removeAt(current)
            current = (current - 1).coerceAtLeast(0)
            webContainer.removeAllViews()
            webContainer.addView(pages[current])
            refreshTabs()
        } else super.onBackPressed()
    }

    override fun onDestroy() {
        pages.forEach { it.destroy() }
        super.onDestroy()
    }
}

private class AlertDialogBuilder(
    private val context: Context,
    private val title: String,
    private val items: List<String>,
    private val onChoose: (String) -> Unit
) {
    fun show() {
        android.app.AlertDialog.Builder(context).setTitle(title)
            .setItems(items.toTypedArray()) { _, which -> onChoose(items[which]) }
            .setNegativeButton("Close", null).show()
    }
}
