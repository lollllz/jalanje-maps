# Jalanje Maps 🗺️🎲 (Android APK & iOS PWA)

A Google Maps-inspired interactive map of **Kuala Lumpur** with **Malay voice turn-by-turn navigation** and the **Jalanje 4.5★+ unscripted adventure roulette**. Works **100% offline** with zero external dependencies.

- **iOS / Web Live Demo (Installable PWA):** https://lollllz.github.io/jalanje-maps/ *(Open in Safari → Share → Add to Home Screen)*
- **Android APK:** Download from [Releases](https://github.com/lollllz/jalanje-maps/releases)

## ✨ Features

- **Google Maps-style KL Vector Map**
  - Smooth pan, pinch/wheel zoom, double-click zoom, recenter to `KL Sentral`, and 3 map styles (`Standard`, `Malam`, `Rupa Bumi`).
  - Realistic Kuala Lumpur geography: Sungai Klang & Sungai Gombak, KLCC Park, Tasik Perdana, Tasik Titiwangsa, KL Forest Eco Park, Taman Tugu, LRT/MRT line accents, and 32 named intersections.
  - 32 curated POIs across 6 categories (`Hiburan`, `Makan & Cafe`, `Alam & Taman`, `Seni & Budaya`, `Nightlife`, `Hidden Gems`).
- **Malay Voice Turn-by-Turn Navigation (Native Android TTS)**
  - Uses Android's built-in `TextToSpeech` (`ms-MY`, falling back to `id-ID` or system default) with Web Audio chimes and live Malay subtitles.
  - Two voice personas:
    - **Santai KL**: *"Weh, depan sikit dalam 200 meter, belok kiri masuk Jalan Bukit Bintang."*
    - **Standard BM**: *"Dalam 200 meter, belok kiri ke Jalan Bukit Bintang."*
  - Live route simulation with pause/resume, `1x`/`2x`/`4x` speed, skip-to-next-turn, and travel modes (`Kereta`, `Motor`, `Tren`, `Jalan`).
- **Jalanje! 4.5★+ Adventure Roulette**
  - Pick your categories and let the app randomly select **1 spot rated 4.5★+ (or 4.7★+ Elite) from every selected category**, automatically chained into an optimized multi-stop route.
  - **Roulette Tunggal** mode for a single surprise destination.
  - **Mod Misteri (Unscripted)** hides destination names behind vibe clues until arrival or manual reveal (*Dedah*).
  - Per-stop re-roll (*Pusing Semula*) and one-tap **Jom Jalanje!** straight into Malay voice navigation.

## 📲 Install APK on Android

1. Go to the **Releases** page on this repository and download `jalanje-maps-v1.0.0.apk`.
2. Open the downloaded APK on your Android phone (Android 7.0 / API 24 or higher).
3. If prompted, allow installation from unknown sources for your browser/file manager.
4. Launch **Jalanje Maps** and tap **Uji Suara** inside voice settings to verify Malay TTS on your device.

> **Tip:** For best Malay pronunciation, make sure **Malay (Malaysia)** voice data is downloaded in Android *Settings → System → Languages & input → Text-to-speech output*.

## 🛠️ Build from Source

Requirements:
- JDK 17+
- Gradle 8.8+
- Android SDK with `platforms;android-35` and `build-tools;35.0.0`

```bash
git clone https://github.com/lollllz/jalanje-maps.git
cd jalanje-maps
echo "sdk.dir=$ANDROID_HOME" > local.properties
gradle assembleDebug --no-daemon
```

The compiled APK will be at:
```
app/build/outputs/apk/debug/app-debug.apk
```

## 📁 Project Structure

```
jalanje-maps/
├── app/src/main/
│   ├── AndroidManifest.xml
│   ├── assets/
│   │   ├── index.html          # Full offline map, routing & Jalanje UI
│   │   └── tailwindcss.min.js  # Bundled Tailwind runtime (offline)
│   ├── java/com/jalanje/maps/
│   │   └── MainActivity.java   # WebView + native Android Malay TTS bridge
│   └── res/                    # Adaptive launcher icon & theme
├── .github/workflows/
│   └── build-apk.yml           # Automated APK build on push to main
├── build.gradle
├── settings.gradle
└── gradle.properties
```
