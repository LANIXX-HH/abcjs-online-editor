package de.lanixx.abceditor

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.MediaStore
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebResourceRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    private lateinit var web: WebView
    private var pendingPermissionRequest: PermissionRequest? = null
    private var printWeb: WebView? = null  // kept alive while a print job spins up
    private var pageReady = false
    private var pendingAbc: String? = null  // file from "Öffnen mit"/"Teilen", delivered once the page has loaded

    private val micPermLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        val req = pendingPermissionRequest
        pendingPermissionRequest = null
        if (req != null) {
            if (granted) req.grant(req.resources) else req.deny()
        }
    }

    // "Open file" in the editor: Android's document picker (device storage, Downloads, Google Drive, other clouds).
    private var fileCallback: ValueCallback<Array<Uri>>? = null
    private val openDocLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        val cb = fileCallback
        fileCallback = null
        cb?.onReceiveValue(if (uri != null) arrayOf(uri) else null)   // null = cancelled, the page must be told
    }

    // "Save" in the editor: Android's "save as" picker (device storage, Downloads, Google Drive, other clouds)
    private var pendingSaveText: String? = null
    private val createDocLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        val text = pendingSaveText
        pendingSaveText = null
        if (uri == null || text == null) return@registerForActivityResult   // cancelled
        try {
            contentResolver.openOutputStream(uri, "wt")?.use { it.write(text.toByteArray(Charsets.UTF_8)) }
                ?: throw IllegalStateException("kein Zugriff")
            Toast.makeText(this, "Gespeichert", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Speichern fehlgeschlagen: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        web = WebView(this)
        setContentView(web)

        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true                 // localStorage: "Eigene Lieder"
            mediaPlaybackRequiresUserGesture = false // let click-to-play work
            allowFileAccess = true
            allowContentAccess = true
            // Let the page XHR-load the bundled soundfont notes (file:// → file://)
            @Suppress("DEPRECATION")
            allowFileAccessFromFileURLs = true
            @Suppress("DEPRECATION")
            allowUniversalAccessFromFileURLs = true
        }

        // Pass WebView microphone requests through to the Android runtime permission.
        web.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest) {
                val wantsMic = request.resources.any {
                    it == PermissionRequest.RESOURCE_AUDIO_CAPTURE
                }
                if (!wantsMic) { request.deny(); return }
                runOnUiThread {
                    if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.RECORD_AUDIO)
                        == PackageManager.PERMISSION_GRANTED) {
                        request.grant(request.resources)
                    } else {
                        pendingPermissionRequest = request
                        micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
            }

            // <input type="file"> in the page → Android document picker
            override fun onShowFileChooser(
                view: WebView,
                callback: ValueCallback<Array<Uri>>,
                params: FileChooserParams
            ): Boolean {
                fileCallback?.onReceiveValue(null)
                fileCallback = callback
                return try {
                    openDocLauncher.launch(arrayOf("*/*"))   // .abc files have no reliable MIME type
                    true
                } catch (e: Exception) {
                    fileCallback = null
                    callback.onReceiveValue(null)
                    false
                }
            }
        }

        // Web links (GitHub, releases …) open in the phone's browser – the editor and the current song stay.
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val u = request.url
                if (u.scheme == "http" || u.scheme == "https") {
                    try { startActivity(Intent(Intent.ACTION_VIEW, u)) } catch (e: Exception) { }
                    return true
                }
                return false
            }

            override fun onPageFinished(view: WebView, url: String?) {
                if (url?.endsWith("index.html") == true) {
                    pageReady = true
                    pendingAbc?.let { pendingAbc = null; deliverAbc(it) }
                }
            }
        }

        // Export buttons (MIDI / WAV / ABC) produce data: or blob: URLs.
        web.setDownloadListener { url, _, _, mimetype, _ ->
            when {
                url.startsWith("data:") -> saveDataUrl(url, mimetype)
                url.startsWith("blob:") -> {
                    // Fetch the blob in JS, hand the bytes back as base64.
                    val js = """
                        (function(){
                          fetch('$url').then(r=>r.blob()).then(b=>{
                            var fr=new FileReader();
                            fr.onloadend=function(){
                              AndroidExport.save(fr.result, b.type||'$mimetype');
                            };
                            fr.readAsDataURL(b);
                          });
                        })();
                    """.trimIndent()
                    web.evaluateJavascript(js, null)
                }
            }
        }
        web.addJavascriptInterface(ExportBridge(), "AndroidExport")

        web.loadUrl("file:///android_asset/index.html")
        handleOpenIntent(intent)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Don't quit the app (and lose the current song) on Back —
                // go back in history if possible, otherwise send to background.
                if (web.canGoBack()) web.goBack() else moveTaskToBack(true)
            }
        })
    }

    // App already running (singleTask): a new "Öffnen mit" arrives here
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleOpenIntent(intent)
    }

    // "Öffnen mit" (VIEW) or "Teilen" (SEND): read the file as UTF-8 text and load it into the editor
    private fun handleOpenIntent(intent: Intent?) {
        if (intent == null) return
        val text: String? = try {
            when (intent.action) {
                Intent.ACTION_VIEW -> intent.data?.let { readUri(it) }
                Intent.ACTION_SEND -> {
                    @Suppress("DEPRECATION")
                    val uri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
                    if (uri != null) readUri(uri) else intent.getStringExtra(Intent.EXTRA_TEXT)
                }
                else -> null
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Datei konnte nicht gelesen werden: ${e.message}", Toast.LENGTH_LONG).show()
            null
        }
        if (text.isNullOrBlank()) return
        if (!text.contains("K:") && !text.contains("X:")) {
            Toast.makeText(this, "Keine ABC-Noten in der Datei", Toast.LENGTH_LONG).show()
            return
        }
        if (pageReady) deliverAbc(text) else pendingAbc = text
    }

    private fun readUri(uri: Uri): String? =
        contentResolver.openInputStream(uri)?.use { input ->
            val bytes = input.readBytes()
            if (bytes.size > 2_000_000) throw IllegalStateException("Datei zu groß")
            String(bytes, Charsets.UTF_8).removePrefix("\uFEFF")   // drop a UTF-8 BOM
        }

    private fun deliverAbc(text: String) {
        web.evaluateJavascript("loadFileText(" + org.json.JSONObject.quote(text) + ")", null)
    }

    inner class ExportBridge {
        @JavascriptInterface
        fun save(dataUrl: String, mimetype: String) {
            runOnUiThread { saveDataUrl(dataUrl, mimetype) }
        }

        // ABC code → "save as" picker; the user chooses folder, cloud and file name
        @JavascriptInterface
        fun saveAbc(fileName: String, text: String) {
            runOnUiThread {
                pendingSaveText = text
                try { createDocLauncher.launch(fileName) }
                catch (e: Exception) {
                    pendingSaveText = null
                    Toast.makeText(this@MainActivity, "Speichern nicht möglich: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        // Native printing: render the print HTML in an off-screen WebView,
        // then hand it to the Android print service (→ printer or Save as PDF).
        @JavascriptInterface
        fun printScore(html: String, title: String) {
            runOnUiThread {
                val jobName = if (title.isNotBlank()) title else "Noten"
                val pw = WebView(this@MainActivity)
                pw.webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView, url: String?) {
                        // short pause so a chosen text font is loaded before the page is printed.
                        // Not view.postDelayed(): this WebView is never attached to the screen, and Android
                        // holds delayed tasks of a detached view until it is attached → print never started.
                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ startPrint(view, jobName) }, 500)
                    }
                }
                printWeb = pw
                pw.loadDataWithBaseURL("file:///android_asset/", html, "text/html", "UTF-8", null)
            }
        }

        private fun startPrint(view: WebView, jobName: String) {
            val pm = getSystemService(Context.PRINT_SERVICE) as PrintManager
            val adapter = view.createPrintDocumentAdapter(jobName)
            pm.print(
                jobName,
                adapter,
                PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                    .build()
            )
            // printWeb keeps the page alive while the print service reads it; replaced by the next print
        }
    }

    private fun saveDataUrl(dataUrl: String, mimetypeHint: String) {
        try {
            val comma = dataUrl.indexOf(',')
            if (comma < 0) return
            val meta = dataUrl.substring(5, comma) // after "data:"
            val mime = meta.substringBefore(';').ifEmpty { mimetypeHint }
            val bytes = if (meta.contains("base64"))
                Base64.decode(dataUrl.substring(comma + 1), Base64.DEFAULT)
            else
                java.net.URLDecoder.decode(dataUrl.substring(comma + 1), "UTF-8").toByteArray()

            val name = "abc-editor-" + System.currentTimeMillis() + extFor(mime)
            saveBytes(name, mime, bytes)
            Toast.makeText(this, "Gespeichert: $name", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Export fehlgeschlagen: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun extFor(mime: String): String = when {
        mime.contains("mpeg") || mime.contains("mp3") -> ".mp3"
        mime.contains("midi") || mime.contains("mid") -> ".mid"
        mime.contains("wav")  -> ".wav"
        mime.contains("abc")  -> ".abc"
        mime.contains("text") -> ".abc"
        else -> ".dat"
    }

    private fun saveBytes(name: String, mime: String, bytes: ByteArray) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, name)
                put(MediaStore.Downloads.MIME_TYPE, if (mime.isNotEmpty()) mime else "application/octet-stream")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val resolver = contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return
            resolver.openOutputStream(uri)?.use { it.write(bytes) }
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } else {
            val dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: filesDir
            FileOutputStream(File(dir, name)).use { it.write(bytes) }
        }
    }
}
