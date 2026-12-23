package com.jalanje.maps;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import android.view.WindowManager;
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
    private LocationManager locationManager;
    private Location bestLocation;
    private boolean gpsActive = false;

    private final LocationListener nativeLocationListener = new LocationListener() {
        @Override
        public void onLocationChanged(Location loc) {
            if (loc == null || getAgeMs(loc) > 15_000L) return;
            if (isBetterLocation(loc, bestLocation)) {
                bestLocation = loc;
                dispatchNativeLocation(loc);
            }
        }
        @Override public void onStatusChanged(String provider, int status, Bundle extras) {}
        @Override public void onProviderEnabled(String provider) {}
        @Override public void onProviderDisabled(String provider) {}
    };

    private long getAgeMs(Location loc) {
        if (loc == null) return Long.MAX_VALUE;
        long elapsedNanos = loc.getElapsedRealtimeNanos();
        if (elapsedNanos != 0L) {
            return (SystemClock.elapsedRealtimeNanos() - elapsedNanos) / 1_000_000L;
        }
        return System.currentTimeMillis() - loc.getTime();
    }

    private boolean isHighQualityProvider(String provider) {
        return LocationManager.GPS_PROVIDER.equals(provider)
            || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && LocationManager.FUSED_PROVIDER.equals(provider));
    }

    private boolean isBetterLocation(Location candidate, Location current) {
        if (current == null) return true;
        long candElapsed = candidate.getElapsedRealtimeNanos();
        long currElapsed = current.getElapsedRealtimeNanos();
        long timeDeltaMs;
        if (candElapsed != 0L && currElapsed != 0L) {
            timeDeltaMs = (candElapsed - currElapsed) / 1_000_000L;
        } else {
            timeDeltaMs = candidate.getTime() - current.getTime();
        }
        if (timeDeltaMs < -10_000L) return false;

        boolean candHQ = isHighQualityProvider(candidate.getProvider());
        boolean currHQ = isHighQualityProvider(current.getProvider());
        float candAcc = candidate.hasAccuracy() ? candidate.getAccuracy() : 999f;
        float currAcc = current.hasAccuracy() ? current.getAccuracy() : 999f;

        if (!candHQ && currHQ && timeDeltaMs < 30_000L && currAcc <= 25f && candAcc > 35f) {
            return false;
        }
        if (candHQ && candAcc <= 50f && timeDeltaMs >= 0L) {
            return true;
        }
        if (timeDeltaMs > 20_000L) return true;

        float accDelta = candAcc - currAcc;
        boolean sameProvider = candidate.getProvider() != null && candidate.getProvider().equals(current.getProvider());
        return accDelta < 0 || (timeDeltaMs > 0 && sameProvider && accDelta <= 25f);
    }

    private void dispatchNativeLocation(Location loc) {
        if (webView == null || loc == null) return;
        final double lat = loc.getLatitude();
        final double lng = loc.getLongitude();
        final float acc = loc.hasAccuracy() ? loc.getAccuracy() : 999f;
        final float bearing = loc.hasBearing() ? loc.getBearing() : -1f;
        final float speed = loc.hasSpeed() ? loc.getSpeed() : -1f;
        final long ts = loc.getTime();
        final String provider = loc.getProvider();
        final String providerTag;
        if (LocationManager.GPS_PROVIDER.equals(provider)) {
            providerTag = "gps";
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && LocationManager.FUSED_PROVIDER.equals(provider)) {
            providerTag = "fused";
        } else {
            providerTag = "network";
        }
        final String js = String.format(
            Locale.US,
            "window.onNativeGpsFix && window.onNativeGpsFix(%.7f,%.7f,%.1f,%.1f,%.2f,%d,'%s');",
            lat, lng, acc, bearing, speed, ts, providerTag
        );
        webView.post(() -> webView.evaluateJavascript(js, null));
    }

    @SuppressLint("MissingPermission")
    private void startNativeGps() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        if (locationManager == null) {
            locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        }
        if (locationManager == null) return;
        stopNativeGps();
        gpsActive = true;

        // Seed with highest-quality fresh last-known location (<= 60s)
        Location lastFused = null, lastGps = null, lastNet = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try { lastFused = locationManager.getLastKnownLocation(LocationManager.FUSED_PROVIDER); } catch (Exception ignored) {}
        }
        try { lastGps = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER); } catch (Exception ignored) {}
        try { lastNet = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER); } catch (Exception ignored) {}
        if (bestLocation != null && getAgeMs(bestLocation) > 60_000L) {
            bestLocation = null;
        }
        Location[] seeds = { lastFused, lastGps, lastNet };
        for (Location seed : seeds) {
            if (seed != null && getAgeMs(seed) <= 60_000L && isBetterLocation(seed, bestLocation)) {
                bestLocation = seed;
            }
        }
        if (bestLocation != null) dispatchNativeLocation(bestLocation);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                if (locationManager.isProviderEnabled(LocationManager.FUSED_PROVIDER)) {
                    locationManager.requestLocationUpdates(LocationManager.FUSED_PROVIDER, 500L, 0f, nativeLocationListener, Looper.getMainLooper());
                }
            } catch (Exception ignored) {}
        }
        try {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 500L, 0f, nativeLocationListener, Looper.getMainLooper());
            }
        } catch (Exception ignored) {}
        try {
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 2000L, 0f, nativeLocationListener, Looper.getMainLooper());
            }
        } catch (Exception ignored) {}
    }

    private void stopNativeGps() {
        if (locationManager != null && gpsActive) {
            try { locationManager.removeUpdates(nativeLocationListener); } catch (Exception ignored) {}
            gpsActive = false;
        }
    }

    @SuppressLint({"SetJavaScriptEnabled", "JavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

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
        webView.addJavascriptInterface(new AndroidGPSBridge(), "AndroidGPS");

        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");

        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            }, REQ_LOCATION);
        } else {
            startNativeGps();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            startNativeGps();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopNativeGps();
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

    private class AndroidGPSBridge {
        @JavascriptInterface
        public void requestHighAccuracy() {
            runOnUiThread(() -> {
                if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    }, REQ_LOCATION);
                } else {
                    startNativeGps();
                    if (bestLocation != null) dispatchNativeLocation(bestLocation);
                }
            });
        }

        @JavascriptInterface
        public boolean hasPermission() {
            return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        }

        @JavascriptInterface
        public void setKeepScreenOn(boolean keepOn) {
            runOnUiThread(() -> {
                if (keepOn) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            });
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
            startNativeGps();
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
        stopNativeGps();
        if (tts != null) { tts.stop(); tts.shutdown(); }
        if (webView != null) webView.destroy();
        super.onDestroy();
    }
}
