package com.example.tuguareader

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import java.io.ByteArrayInputStream

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private val targetUrl = "https://tophub.today/n/RrvWqNDe5z"

    // 常见广告域名黑名单
    private val adDomains = listOf(
        "googlesyndication.com",
        "doubleclick.net",
        "googleadservices.com",
        "googletagmanager.com",
        "google-analytics.com",
        "pos.baidu.com",
        "cpro.baidustatic.com",
        "dup.baidustatic.com",
        "hm.baidu.com",
        "cnzz.com",
        "51.la",
        "tanx.com",
        "mmstat.com",
        "adservice.google.com"
    )

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        setContentView(webView)

        val settings: WebSettings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        settings.userAgentString =
            "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"

        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {

            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val url = request?.url?.toString()?.lowercase() ?: ""
                if (adDomains.any { url.contains(it) }) {
                    return WebResourceResponse(
                        "text/plain",
                        "utf-8",
                        ByteArrayInputStream(ByteArray(0))
                    )
                }
                return super.shouldInterceptRequest(view, request)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                injectAdBlockCss(view)
            }
        }

        webView.loadUrl(targetUrl)
    }

    private fun injectAdBlockCss(view: WebView?) {
        val js = """
            (function() {
                var style = document.getElementById('custom-adblock-style');
                if (!style) {
                    style = document.createElement('style');
                    style.id = 'custom-adblock-style';
                    style.innerHTML = `
                        iframe, ins.adsbygoogle, .adsbygoogle,
                        [class*="ad-"], [class*="advert"], [class*="banner"],
                        [id*="google_ads"], [id*="ad_"], .sponsor, .cc-cd-sb {
                            display: none !important;
                            visibility: hidden !important;
                            height: 0 !important;
                            overflow: hidden !important;
                        }
                    `;
                    document.head.appendChild(style);
                }
            })();
        """.trimIndent()
        view?.evaluateJavascript(js, null)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (this::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
