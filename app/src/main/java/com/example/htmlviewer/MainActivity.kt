package com.example.htmlviewer

import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.webkit.WebView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    private val picker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) show(uri)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        webView.settings.apply {
            javaScriptEnabled = false          // no scripts: safer, and pages stay static
            blockNetworkLoads = true           // strictly offline
            allowFileAccess = false
            allowContentAccess = false
            builtInZoomControls = true         // pinch to zoom
            displayZoomControls = false
            useWideViewPort = true
            loadWithOverviewMode = true
        }
        setContentView(webView)

        val uri = intent?.data
        if (uri != null) {
            show(uri)
        } else {
            showPlaceholder()
            openPicker()
        }
    }

    private fun showPlaceholder() {
        val html = "<html><body style='font-family:sans-serif;padding:24px'>" +
            "<h2>HTML Viewer</h2>" +
            "<p>Use the menu (three dots, top right) and choose <b>Open file</b> " +
            "to pick a saved .html page.</p></body></html>"
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    private fun openPicker() {
        picker.launch(arrayOf("text/html", "application/xhtml+xml"))
    }

    private fun show(uri: Uri) {
        try {
            val html = contentResolver.openInputStream(uri)
                ?.bufferedReader()?.use { it.readText() }
            if (html == null) {
                Toast.makeText(this, "Could not open that file", Toast.LENGTH_LONG).show()
                return
            }
            webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
        } catch (e: Exception) {
            Toast.makeText(this, "Could not open that file", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menu.add(0, 1, 0, "Open file")
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == 1) {
            openPicker()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
