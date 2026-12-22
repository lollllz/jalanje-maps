# Jalanje Maps (v2.3 — High-Accuracy GPS, Adaptive Dark/Light UI & Bespoke SVG Brand)

A real **Google Maps-style** navigator with an **Apple Liquid Glass iOS UI**, **detached floating navbar**, **original J-Route Compass Star pure-SVG logo**, **zero emojis**, **high-accuracy multi-sample GPS with meter-accurate accuracy ring**, **adaptive map/UI dark & light theme sync**, **Malay voice turn-by-turn navigation**, and the **Jalanje 4.5+ unscripted adventure roulette**.

- **Live iOS / Web App (PWA):** https://lollllz.github.io/jalanje-maps/ *(Safari → Share → Add to Home Screen)*
- **Android APK (`v2.3.0`):** Download from [Releases](https://github.com/lollllz/jalanje-maps/releases)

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
