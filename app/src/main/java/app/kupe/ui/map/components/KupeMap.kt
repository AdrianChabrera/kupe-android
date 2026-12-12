package app.kupe.ui.map.components

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.util.Log
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.webkit.WebViewAssetLoader
import app.kupe.BuildConfig
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.Locale

const val DEFAULT_MAP_STYLE = "https://tiles.openfreemap.org/styles/liberty"

private const val TAG = "KupeMap"
private const val MAP_PAGE = "https://appassets.androidplatform.net/assets/kupe-map/index.html"

data class MapMarker(val id: String, val lat: Double, val lng: Double, val upcoming: Boolean = false)

class KupeMapController internal constructor(private val webView: WebView) {
    fun flyTo(lat: Double, lng: Double, zoom: Double) {
        webView.post {
            webView.evaluateJavascript(
                "window.map && window.map.flyTo({center:[$lng,$lat],zoom:$zoom});", null
            )
        }
    }

    fun setLanguage(language: String) {
        webView.post {
            webView.evaluateJavascript(
                "window.applyLanguage && window.applyLanguage(${JSONObject.quote(language)});", null
            )
        }
    }

    fun showDestination(lat: Double, lng: Double, zoom: Double? = null) {
        webView.post {
            webView.evaluateJavascript(
                "window.showDestination && window.showDestination($lat,$lng,${zoom ?: "undefined"});", null
            )
        }
    }

    fun setMarkers(markers: List<MapMarker>) {
        val json = JSONArray().apply {
            markers.forEach {
                put(
                    JSONObject()
                        .put("id", it.id)
                        .put("lat", it.lat)
                        .put("lng", it.lng)
                        .put("upcoming", it.upcoming)
                )
            }
        }
        webView.post {
            webView.evaluateJavascript(
                "window.setVisitedMarkers && window.setVisitedMarkers($json);", null
            )
        }
    }

    fun clearDestination() {
        webView.post {
            webView.evaluateJavascript("window.clearDestination && window.clearDestination();", null)
        }
    }
}

private class MapBridge(
    private val onReady: () -> Unit,
    private val onMarker: (String) -> Unit,
) {
    @JavascriptInterface
    fun onMapReady() = onReady()

    @JavascriptInterface
    fun onMarkerClick(id: String) = onMarker(id)

    @JavascriptInterface
    fun log(msg: String) {
        Log.d(TAG, "js: $msg")
    }
}

private object MapTileLoader {
    private const val HOST = "tiles.openfreemap.org"
    private var client: OkHttpClient? = null

    @Synchronized
    private fun client(ctx: Context): OkHttpClient = client ?: OkHttpClient.Builder()
        .cache(Cache(File(ctx.cacheDir, "map-http"), 250L * 1024 * 1024))
        .addNetworkInterceptor { chain ->
            val response = chain.proceed(chain.request())
            if (chain.request().url.encodedPath.endsWith(".pbf")) {
                response.newBuilder()
                    .removeHeader("Pragma")
                    .header("Cache-Control", "public, max-age=604800")
                    .build()
            } else response
        }
        .build()
        .also { client = it }

    fun load(ctx: Context, request: WebResourceRequest): WebResourceResponse? {
        val url = request.url
        if (request.method != "GET" || url.scheme != "https" || url.host != HOST) return null
        return try {
            val response = client(ctx).newCall(Request.Builder().url(url.toString()).build()).execute()
            val body = response.body
            if (!response.isSuccessful || body == null) {
                response.close()
                return null
            }
            val mime = response.header("Content-Type")?.substringBefore(';') ?: "application/octet-stream"
            WebResourceResponse(
                mime, null, response.code, "OK",
                mapOf("Access-Control-Allow-Origin" to "*"),
                body.byteStream(),
            )
        } catch (e: IOException) {
            null
        }
    }
}

private fun mapUrl(
    styleUrl: String,
    lat: Double,
    lng: Double,
    zoom: Double,
    language: String,
    debug: Boolean,
): String = Uri.parse(MAP_PAGE).buildUpon()
    .appendQueryParameter("style", styleUrl)
    .appendQueryParameter("lat", lat.toString())
    .appendQueryParameter("lng", lng.toString())
    .appendQueryParameter("zoom", zoom.toString())
    .appendQueryParameter("lang", language)
    .appendQueryParameter("debug", if (debug) "1" else "0")
    .build()
    .toString()

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun KupeMap(
    modifier: Modifier = Modifier,
    styleUrl: String = DEFAULT_MAP_STYLE,
    initialLat: Double = 40.4168,
    initialLng: Double = -3.7038,
    initialZoom: Double = 1.0,
    language: String = Locale.getDefault().language,
    debug: Boolean = BuildConfig.DEBUG,
    onMapReady: (KupeMapController) -> Unit = {},
    onMarkerClick: (id: String) -> Unit = {},
) {
    val currentOnMarkerClick by rememberUpdatedState(onMarkerClick)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val webView = remember { arrayOfNulls<WebView>(1) }

    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> webView[0]?.onResume()
                Lifecycle.Event.ON_PAUSE -> webView[0]?.onPause()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            webView[0]?.let {
                it.removeJavascriptInterface("Android")
                it.destroy()
            }
            webView[0] = null
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val assetLoader = WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(ctx))
                .build()

            WebView(ctx).also { wv ->
                webView[0] = wv
                wv.setBackgroundColor(0xFF05070F.toInt())
                wv.settings.javaScriptEnabled = true
                wv.settings.domStorageEnabled = true
                wv.webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: WebView,
                        request: WebResourceRequest,
                    ): WebResourceResponse? =
                        assetLoader.shouldInterceptRequest(request.url)
                            ?: MapTileLoader.load(ctx.applicationContext, request)
                }
                wv.webChromeClient = object : WebChromeClient() {
                    override fun onConsoleMessage(m: ConsoleMessage): Boolean {
                        if (!m.message().startsWith("performance warning")) {
                            Log.d(TAG, "console: ${m.message()}")
                        }
                        return true
                    }
                }
                wv.addJavascriptInterface(
                    MapBridge(
                        onReady = { wv.post { onMapReady(KupeMapController(wv)) } },
                        onMarker = { id -> wv.post { currentOnMarkerClick(id) } },
                    ),
                    "Android"
                )
                wv.loadUrl(mapUrl(styleUrl, initialLat, initialLng, initialZoom, language, debug))
            }
        }
    )
}