# Jalanje Maps (v2.7 — Precision WebGL GPS, Kalman Filter & Compass Cone)

A real **Google Maps-style** navigator covering **all of Malaysia** (real 3D buildings & POIs across KL, Penang, Johor Bahru, Ipoh, Melaka, Sabah, Sarawak, Kuantan, Cameron Highlands, Langkawi, and Terengganu) with an **Apple Liquid Glass iOS UI**, **detached floating navbar**, **original J-Route Compass Star pure-SVG logo**, **zero emojis**, **native Android Fused/GNSS satellite GPS bridge**, **pure WebGL dot with live compass cone**, **2D Kalman filter with outlier rejection**, **live `±m` accuracy diagnostics + Satelit 2D roof check**, **Malay voice turn-by-turn navigation**, and the **Jalanje 4.5+ unscripted adventure roulette**.

- **Live iOS / Web App (PWA):** https://lollllz.github.io/jalanje-maps/ *(Safari → Share → Add to Home Screen)*
- **Android APK (`v2.7.0`):** Download from [Releases](https://github.com/lollllz/jalanje-maps/releases)

## What's New in v2.7

- **Pure WebGL MapLibre GPS Dot & Pulse:** Replaces the DOM marker with ground-aligned WebGL `circle` layers (`gps-dot-pulse`, `gps-dot-ring`, `gps-dot-core`) rendered above routes and buildings to eliminate tilt/zoom marker drift.
- **Live Compass Heading Cone:** Adds a smooth circular-averaged heading beam (`gps-cone-src`) driven by GPS course when moving or device compass (`deviceorientationabsolute` / iOS `webkitCompassHeading`) when stationary.
- **2D Kalman Filter & Multipath Outlier Rejection:** Smooths position continuously with velocity-aware prediction, hard-resets from coarse to precise fixes, rejects single-fix spikes via 2-fix confirmation, and prevents duplicate Android WebView fixes from fighting native GNSS.
- **Android Fused GNSS Bridge & Diagnostics:** Prioritizes Android 12+ `FUSED_PROVIDER` and `GPS_PROVIDER` over stale or coarse network fixes, shows filtered vs. raw `±m` accuracy inside **Ketepatan GPS**, and bumps the PWA cache to `jalanje-maps-v9`.

## What's New in v2.6

- **Always Starts from User GPS:** Directions (`Arah`), multi-stop `Jalanje`, and turn-by-turn navigation (`Mula`) now resolve live GPS before routing and never silently fall back to hardcoded KL Sentral.
- **Auto-Refresh & Live Native GPS Nav:** Automatically recalculates open directions once fresh GPS locks (or improves meaningfully), supports `Android Native GPS` during active navigation, and adds a clickable blue-dot reset button (`#btn-dir-use-gps`) beside the origin field.
- **Clear No-GPS Guard:** If GPS is unavailable or blocked with no saved fix, navigation prompts you to enable GPS or enter a start location instead of routing from KL Sentral.

## What's New in v2.5

- **3D Ground-Aligned GPS Dot & Translucent Buildings:** Aligns the pulsing blue GPS dot flat onto the map plane (`pitchAlignment: 'map'`) and lowers 3D building extrusion opacity so tilted views never push the dot visually beside a building.
- **Stationary Indoor Smoothing:** Inverse-variance (`1 / acc²`) weighted averaging cuts indoor 4G/GPS jitter while snapping immediately when you move.
- **Clickable `±m` Accuracy Diagnostics:** Tap the accuracy pill to inspect source (`Android Native GPS` / `iPhone Safari GPS`), coordinates, one-tap copy, **Tala Semula**, and **Satelit 2D** top-down roof verification.
- **Reliable iPhone Auto-Update & Version Badge:** Service worker (`jalanje-maps-v7`) bypasses stale HTTP caches on reload, checks updates on resume, and displays `v2.5.0` + **Semak Kemaskini** in Settings.

## What's New in v2.1

- **Zero Emojis — 100% Crisp Inline SVGs:** Every category pin, chip, travel mode, control, modal icon, star rating, and toast now uses unified Apple SF-Symbols-style inline SVG icons.
- **Official Google Maps Platform Dual-Engine Mode:**
  - Open **Settings** (sliders icon inside the search bar) or **Layers → Sambung Google Maps** and paste your own Google Maps Platform API key.
  - Unlocks official **Google Maps** tiles (Standard, Satellite/Hybrid, Dark, Terrain), **Live Traffic** layer, **tap-any-Google-POI** place cards with **real Google Photos**, live `Buka / Tutup` status, phone/website links, **Google Street View**, **Google Places Autocomplete**, **Google DirectionsService** with traffic-aware ETA, and **Google-powered Jalanje 4.5+ Roulette**.
  - Key is stored **only on your device** (`localStorage`). If no key is set (or if auth fails), the app runs seamlessly in **Free Mode** (**MapLibre GL JS 3D OpenFreeMap + Esri Satellite + OSRM + ArcGIS**).
- **Setting Up a Google Maps API Key:**
  1. Open [Google Cloud Credentials](https://console.cloud.google.com/google/maps-apis/credentials).
  2. Enable **Maps JavaScript API**, **Places API**, and **Directions API**.
  3. Create an API key (restrict it to `https://lollllz.github.io/*` for safety) and paste it into Jalanje Maps Settings.
  - Google Maps Platform includes a generous monthly free usage tier on billed projects.

## Core Features

- **Malay Voice Turn-by-Turn Navigation:** Native Android `TextToSpeech` (`ms-MY` with `id-ID` fallback) + iOS Safari `speechSynthesis`, with **Santai KL** and **Standard BM** personas, Web Audio chimes, and live subtitles.
- **Jalanje 4.5+ Roulette:** Picks 1 random **4.5+** (or **4.7+**) spot per selected category (live from Google Places when connected, or 32 verified KL/Selangor spots in Free Mode), with **Mod Misteri (Unscripted)** and real multi-stop routing.
- **CSV / JSON Importer:** Tap **Simpan → + Import** to load exported CSV/JSON files matching the `omkarcloud/google-maps-scraper` (`fields.md`) schema straight into the map and Jalanje pool.
