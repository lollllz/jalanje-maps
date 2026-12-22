# Jalanje Maps 🗺️🎲 (v2.0 — Real 3D Maps & Apple Glass UI)

A **real Google Maps-powered alternative** enhanced with an **Apple Liquid Glass iOS UI**, **Malay voice turn-by-turn navigation**, and the **Jalanje! 4.5★+ unscripted adventure roulette**.

- **Live iOS / Web App (PWA):** https://lollllz.github.io/jalanje-maps/ *(Safari → Share → Add to Home Screen)*
- **Android APK (`v2.0.0`):** Download from [Releases](https://github.com/lollllz/jalanje-maps/releases)

## ✨ What's New in v2.0

- **Real 3D Vector Maps (`MapLibre GL JS 4.7.1`)**:
  - **Standard 3D** (`OpenFreeMap Liberty`) with real extruded 3D Kuala Lumpur buildings (`KLCC`, `KL Sentral`, `Brickfields`, `Bukit Bintang`, etc.)
  - **Satelit** (`Esri World Imagery` aerial photography + place labels)
  - **Malam** (`OpenFreeMap Dark` night driving mode)
  - **Rupa Bumi** (`OpenTopoMap` topographic contours)
  - Smooth `2D / 3D` tilt toggle, compass reset, pinch-zoom-rotate, and long-press pin drop with real reverse geocoding.
- **Real Live Search & Nearby Discovery**:
  - Instant search for real Malaysian places, malls, cafes, streets, and landmarks via **ArcGIS World Geocoder** (plus 32 verified KL/Selangor 4.5★+ spots).
  - Live category chips (`Kafe`, `Petrol`) query real nearby places around the map center.
- **Real Turn-by-Turn Road Routing (`OSRM`)**:
  - Real road geometry, alternate routes (`Laluan 1` / `Laluan 2`), multi-stop itineraries, live ETA clock, and real maneuvers translated to **Bahasa Melayu** (**Santai KL** & **Standard BM**).
  - Supports **GPS Sebenar** (real GPS tracking) and **Simulasi** (`1x`/`2x`/`4x` speed) with 3D tilted follow camera.
- **Apple Liquid Glass UI**:
  - Translucent frosted glass floating search bar, category chips, control pills, bottom tab dock (`Teroka`, `Jalanje!`, `Arah`, `Simpan`), and rounded bottom sheets respecting iPhone Dynamic Island & Home Indicator safe areas.
  - External handoff buttons to **Apple Maps**, **Google Maps**, and **Waze**.
- **Jalanje! 4.5★+ Roulette + Omkar CSV/JSON Import**:
  - Picks 1 random **4.5★+** (or **4.7★+ Elite**) spot from every selected category, chains them with real OSRM routing, and supports **Mod Misteri (Unscripted)**.
  - Includes a built-in **+ Import CSV/JSON** button in **Simpan** compatible with `omkarcloud/google-maps-scraper` (Omkar Cloud Google Maps Extractor) export fields (`NAME`, `RATING`, `REVIEWS`, `MAIN_CATEGORY`, `ADDRESS`, `COORDINATES`, `WORKDAY_TIMING`, `DESCRIPTION`).
