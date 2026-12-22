package com.jalanje.maps;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.util.Locale;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    private WebView webView;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private String ttsStatus = "Menyediakan enjin TTS Android...";

    @SuppressLint({"SetJavaScriptEnabled", "JavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        tts = new TextToSpeech(this, this);

        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);

        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());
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
                if (tts != null) {
                    tts.stop();
                }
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
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }
}
