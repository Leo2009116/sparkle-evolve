package com.leo2009116.sparkleevolve;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * Minimal fullscreen WebView shell with hot update.
 *
 * On boot it loads the remote game from the hardcoded GitHub Pages
 * origin with cache-busting, so a web push updates the game without
 * reinstalling the APK. If the remote load errors, returns an HTTP
 * error, or does not finish within the timeout, it falls back to the
 * bundled asset copy so the game still works offline.
 *
 * The page itself polls version.json and reloads once when a newer
 * version is deployed while the app is open (no banner).
 */
public class MainActivity extends Activity {
    private static final String REMOTE_URL =
            "https://leo2009116.github.io/sparkle-evolve/";
    private static final String FALLBACK_URL =
            "file:///android_asset/index.html";
    private static final long REMOTE_TIMEOUT_MS = 8000;

    private WebView webView;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean remoteFinished = false;
    private boolean fallbackLoaded = false;

    private final Runnable remoteTimeout = new Runnable() {
        @Override
        public void run() {
            if (!remoteFinished) loadFallback();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        hideSystemUi();

        webView = new WebView(this);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        // Hot update: never serve a stale cached build at boot.
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        webView.clearCache(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                if (!fallbackLoaded && url != null
                        && url.startsWith(REMOTE_URL)) {
                    remoteFinished = true;
                    handler.removeCallbacks(remoteTimeout);
                }
            }

            @Override
            public void onReceivedError(WebView view,
                    WebResourceRequest request, WebResourceError error) {
                if (request != null && request.isForMainFrame()) {
                    loadFallback();
                }
            }

            @Override
            public void onReceivedHttpError(WebView view,
                    WebResourceRequest request,
                    WebResourceResponse errorResponse) {
                if (request != null && request.isForMainFrame()
                        && errorResponse != null
                        && errorResponse.getStatusCode() >= 400) {
                    loadFallback();
                }
            }
        });
        setContentView(webView);

        handler.postDelayed(remoteTimeout, REMOTE_TIMEOUT_MS);
        webView.loadUrl(REMOTE_URL + "?ts=" + System.currentTimeMillis());
    }

    private void loadFallback() {
        if (fallbackLoaded || webView == null) return;
        fallbackLoaded = true;
        handler.removeCallbacks(remoteTimeout);
        webView.stopLoading();
        webView.loadUrl(FALLBACK_URL);
    }

    private void hideSystemUi() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemUi();
    }

    @Override
    public void onBackPressed() {
        // Single-screen game: back does nothing (avoid accidental exit).
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(remoteTimeout);
        if (webView != null) webView.destroy();
        super.onDestroy();
    }
}
