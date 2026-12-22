package com.jalanje.maps;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.webkit.GeolocationPermissions;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.util.Locale;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    private static final int REQ_LOCATION = 1001;
    private WebView webView;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private String ttsStatus = "Menyediakan enjin TTS Android...";

    @SuppressLint({"SetJavaScriptEnabled", "JavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            }, REQ_LOCATION);
        }

        tts = new TextToSpeech(this, this);

        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setGeolocationEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback) {
                callback.invoke(origin, true, false);
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String scheme = uri.getScheme();
                if ("file".equals(scheme) || "about".equals(scheme)) {
                    return false;
                }
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (Exception ignored) {}
                return true;
            }
        });

        webView.addJavascriptInterface(new AndroidTTSBridge(), "AndroidTTS");

        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            Locale msMy = new Locale("ms", "MY");
            int res = tts.setLanguage(msMy);
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                Locale idId = new Locale("id", "ID");
                int idRes = tts.setLanguage(idId);
                if (idRes == TextToSpeech.LANG_MISSING_DATA || idRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Locale def = Locale.getDefault();
                    tts.setLanguage(def);
                    ttsStatus = "Android Native TTS (" + def.toLanguageTag() + ")";
                } else {
                    ttsStatus = "Android Native TTS (id-ID)";
                }
            } else {
                ttsStatus = "Android Native TTS (ms-MY)";
            }
            ttsReady = true;
        } else {
            ttsReady = false;
            ttsStatus = "TTS Android tidak tersedia (sari kata aktif)";
        }
    }

    private class AndroidTTSBridge {
        @JavascriptInterface
        public void speak(String text, float rate, float pitch) {
            runOnUiThread(() -> {
                if (tts != null && ttsReady && text != null && !text.isEmpty()) {
                    tts.setSpeechRate(Math.max(0.5f, Math.min(2.0f, rate)));
                    tts.setPitch(Math.max(0.5f, Math.min(1.8f, pitch)));
                    tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jalanje_" + System.currentTimeMillis());
                }
            });
        }

        @JavascriptInterface
        public void stop() {
            runOnUiThread(() -> {
                if (tts != null) tts.stop();
            });
        }

        @JavascriptInterface
        public String getStatus() {
            return ttsStatus;
        }

        @JavascriptInterface
        public boolean isReady() {
            return ttsReady;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCATION && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (webView != null) {
                webView.post(() -> webView.evaluateJavascript("window.onAndroidLocationPermissionGranted && window.onAndroidLocationPermissionGranted()", null));
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null) {
            webView.evaluateJavascript(
                "(function(){ return window.handleAndroidBack ? window.handleAndroidBack() : 'exit'; })()",
                value -> {
                    if (value == null || !value.contains("handled")) {
                        MainActivity.super.onBackPressed();
                    }
                }
            );
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        if (webView != null) webView.destroy();
        super.onDestroy();
    }
}
