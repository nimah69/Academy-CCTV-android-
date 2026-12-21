package ir.cctvacademy.nativeapp.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import ir.cctvacademy.nativeapp.content.ContainerBlock
import ir.cctvacademy.nativeapp.content.FormCardPrintHtml

/**
 * Prints one source form card through the Android system print service (printer, "Save as PDF", etc.).
 *
 * An off-screen WebView is used only as the platform's print renderer for generated static HTML: scripts, file/content
 * access and network loads are disabled and nothing is shown to the user. The app UI itself stays native Compose.
 */
object FormCardPrinter {
    // The WebView must stay referenced until its print adapter has been handed to PrintManager.
    @SuppressLint("StaticFieldLeak")
    private var pending: WebView? = null

    /** Returns false when printing could not be started (the caller can fall back to sharing the text). */
    fun print(context: Context, card: ContainerBlock, checked: Map<String, Boolean>, counts: Map<String, Int> = emptyMap()): Boolean {
        val activity = context.findActivity() ?: return false
        return runCatching {
            val html = FormCardPrintHtml.build(card, checked, counts)
            val jobName = FormCardPrintHtml.title(card)
            val web = WebView(activity)
            web.settings.apply {
                javaScriptEnabled = false
                allowFileAccess = false
                allowContentAccess = false
                blockNetworkLoads = true
            }
            web.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String?) {
                    runCatching {
                        val manager = activity.getSystemService(Context.PRINT_SERVICE) as PrintManager
                        manager.print(jobName, view.createPrintDocumentAdapter(jobName), null)
                    }
                    if (pending === view) pending = null
                }
            }
            pending = web
            web.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            true
        }.getOrDefault(false)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
