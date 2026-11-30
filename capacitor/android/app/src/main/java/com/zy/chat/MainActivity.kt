package com.zy.chat

import android.os.Bundle
import android.webkit.WebSettings
import androidx.activity.OnBackPressedCallback
import com.getcapacitor.BridgeActivity
import com.zy.chat.nativebridge.ZYChatNativePlugin

class MainActivity : BridgeActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        registerPlugin(ZYChatNativePlugin::class.java)
        super.onCreate(savedInstanceState)

        bridge?.webView?.settings?.apply {
            // 关键：WebView 默认按设备宽度（useWideViewPort=false），配合 width=device-width
            // 才能让 CSS 的 @media (max-width:40rem) 生效。
            useWideViewPort = false
            loadWithOverviewMode = false
            // 关键：锁定文字缩放为 100%，否则系统字体调大会把 rem 基准放大，
            // 后台管理等内容整体超出屏幕（用户看到的“自适应没生效”）。
            textZoom = 100
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
        }

        // 手势/系统返回键：交给页面内 __zychatNativeBack 用 vue-router 判断能否后退。
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val webView = bridge?.webView
                if (webView == null) {
                    finish()
                    return
                }
                webView.evaluateJavascript(BACK_SCRIPT) { result ->
                    // JS 返回 JSON 字符串，形如 "back" / "exit"
                    val handled = result != null && result.contains("back")
                    if (!handled) finish()
                }
            }
        })
    }

    // 兜底：部分系统/手势路径可能绕过 dispatcher，这里保持同样行为。
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        val webView = bridge?.webView
        if (webView == null) {
            super.onBackPressed()
            return
        }
        webView.evaluateJavascript(BACK_SCRIPT) { result ->
            val handled = result != null && result.contains("back")
            if (!handled) {
                @Suppress("DEPRECATION")
                super.onBackPressed()
            }
        }
    }

    private companion object {
        const val BACK_SCRIPT =
            "(function(){try{" +
                "if(typeof window.__zychatNativeBack==='function'){return window.__zychatNativeBack();}" +
                "}catch(e){}" +
                "return 'exit';})()"
    }
}
