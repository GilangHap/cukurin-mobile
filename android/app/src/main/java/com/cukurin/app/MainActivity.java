package com.cukurin.app;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Bundle;
import android.util.Log;
import android.webkit.CookieManager;
import android.webkit.SslErrorHandler;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.getcapacitor.BridgeActivity;
import com.getcapacitor.BridgeWebViewClient;

/**
 * CukurIn MainActivity
 *
 * WebView loads local www/index.html first (no network needed).
 * index.html then redirects to https://cukurin-nu.vercel.app/login.
 * ALL HTTP/HTTPS navigation stays inside WebView — including Google OAuth —
 * so cookies, localStorage, and PKCE code verifiers remain intact.
 */
public class MainActivity extends BridgeActivity {

    private static final String TAG = "CukurIn";

    @Override
    @SuppressLint("SetJavaScriptEnabled")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Disable edge-to-edge: konten tidak masuk ke status bar area
        WindowCompat.setDecorFitsSystemWindows(getWindow(), true);

        // Set status bar dan navigation bar ke hitam
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);

        // Set icon status bar (jam, baterai, sinyal) ke putih
        WindowInsetsControllerCompat controller =
            new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(false);

        WebView webView = bridge.getWebView();
        if (webView != null) {
            // ── WebView Settings ──
            WebSettings settings = webView.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setDatabaseEnabled(true);
            settings.setCacheMode(WebSettings.LOAD_DEFAULT);
            settings.setAllowFileAccess(true);
            settings.setAllowContentAccess(true);
            settings.setLoadWithOverviewMode(true);
            settings.setUseWideViewPort(true);
            settings.setBuiltInZoomControls(false);
            settings.setSupportZoom(false);
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
            settings.setMediaPlaybackRequiresUserGesture(false);
            settings.setUserAgentString(
                "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 "
                + "(KHTML, like Gecko) Chrome/125.0.0.0 Mobile Safari/537.36"
            );

            // Enable cookies (critical for OAuth + Next.js sessions)
            CookieManager cookieManager = CookieManager.getInstance();
            cookieManager.setAcceptCookie(true);
            cookieManager.setAcceptThirdPartyCookies(webView, true);

            // Hardware acceleration
            webView.setLayerType(WebView.LAYER_TYPE_HARDWARE, null);

            // Custom WebViewClient
            webView.setWebViewClient(new CukurInWebViewClient(bridge));

            Log.d(TAG, "WebView configured");
        }
    }

    /**
     * Custom WebViewClient:
     * - ALL http/https stays inside WebView (OAuth, Google login, etc.)
     * - Only non-http schemes (tel:, mailto:, intent:) open externally
     */
    private static class CukurInWebViewClient extends BridgeWebViewClient {

        public CukurInWebViewClient(com.getcapacitor.Bridge bridge) {
            super(bridge);
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            Uri uri = request.getUrl();
            String scheme = uri.getScheme();
            String url = uri.toString();

            Log.d(TAG, "Navigation: " + url);

            // Let ALL http/https URLs load inside WebView
            // This includes: CukurIn pages, Google OAuth, Supabase callbacks, payment gateways
            if (scheme != null && (scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
                return false;
            }

            // Let Capacitor internal schemes pass through
            if (scheme != null && (scheme.equals("capacitor") || scheme.equals("file")
                    || scheme.equals("chrome") || scheme.equals("about")
                    || scheme.equals("blob") || scheme.equals("data"))) {
                return false;
            }

            // Non-http schemes (tel:, mailto:, intent:, etc.) → open externally
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                view.getContext().startActivity(intent);
                Log.d(TAG, "Opened externally: " + url);
            } catch (Exception e) {
                Log.e(TAG, "Failed to open: " + url, e);
            }
            return true;
        }

        @Override
        public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
            Log.w(TAG, "SSL Error code=" + error.getPrimaryError() + " url=" + error.getUrl());
            handler.proceed();
        }

        @Override
        public void onReceivedHttpError(WebView view, WebResourceRequest request,
                                        WebResourceResponse errorResponse) {
            super.onReceivedHttpError(view, request, errorResponse);
            Log.d(TAG, "HTTP " + errorResponse.getStatusCode() + ": " + request.getUrl());
        }

        @Override
        public void onReceivedError(WebView view, int errorCode, String description,
                                    String failingUrl) {
            super.onReceivedError(view, errorCode, description, failingUrl);
            Log.e(TAG, "Error " + errorCode + ": " + description + " url=" + failingUrl);

            // If the main CukurIn page fails, show offline fallback
            if (failingUrl != null && failingUrl.contains("cukurin-nu.vercel.app")) {
                view.loadUrl("file:///android_asset/public/index.html");
            }
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
            Log.d(TAG, "Page started: " + url);
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            Log.d(TAG, "Page finished: " + url);
        }
    }

    @Override
    public void onBackPressed() {
        WebView webView = bridge.getWebView();
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        
        // Flush cookies to disk to persist session
        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.flush();
        
        // Pause WebView to save resources
        WebView webView = bridge.getWebView();
        if (webView != null) {
            webView.onPause();
            webView.pauseTimers();
        }
        
        Log.d(TAG, "onPause: Cookies flushed, WebView paused");
    }

    @Override
    public void onResume() {
        super.onResume();
        
        // Resume WebView
        WebView webView = bridge.getWebView();
        if (webView != null) {
            webView.resumeTimers();
            webView.onResume();
        }
        
        Log.d(TAG, "onResume: WebView resumed");
    }
}
