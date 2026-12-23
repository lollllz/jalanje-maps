# Jalanje Maps (v2.13 — Dead-Steady GPS Dot, Zero Vibration)

A real **Google Maps-style** navigator covering **all of Malaysia** (real 3D buildings & POIs across KL, Penang, Johor Bahru, Ipoh, Melaka, Sabah, Sarawak, Kuantan, Cameron Highlands, Langkawi, and Terengganu) with an **Apple Liquid Glass iOS UI**, **detached floating navbar**, **original J-Route Compass Star pure-SVG logo**, **zero emojis**, **camera-locked Float64 WebGL dot + accuracy ring + heading cone shader**, **velocity-assisted 2D Kalman filter with stationary anchor lock**, **on-road map matching**, **Google-style predictive velocity driving camera**, **live speedometer**, **auto off-route rerouting**, **Android 12+ Fused GNSS + Wake Lock**, **Malay voice turn-by-turn navigation**, and the **Jalanje 4.5+ unscripted adventure roulette**.

- **Live iOS / Web App (PWA):** https://lollllz.github.io/jalanje-maps/ *(Safari → Share → Add to Home Screen)*
- **Android APK (`v2.13.0`):** Download from [Releases](https://github.com/lollllz/jalanje-maps/releases)

## What's New in v2.13

- **Camera-Locked Rendering (Zero Frame-Beat Vibration):** When camera tracking (`Follow` or `Heading-Up`) is active, the unified WebGL shader locks strictly to `map.getCenter()` so asynchronous `requestAnimationFrame` and MapLibre render callbacks can never phase-slip and vibrate by 1 frame.
- **Stationary Anchor Lock & Hysteresis:** Holds the dot rock-steady against `±1–5 m` parked/indoor GPS bounce until genuine movement is confirmed (2 consecutive fixes past `max(4.5 m, acc * 0.55)` or `>= 1.8 m/s`), ignores random stationary GNSS bearing noise, raises compass dead-band to `2.0°`, and calms the pulsing ring (`2.8 s`, `0.24` opacity).

## What's New in v2.12

- **Fixed Violent Dot Shaking (Float64 Clip-Space Projection):** Moves the WebGL matrix multiply into 64-bit JavaScript before sending relative-to-center clip-space coordinates (`u_centerClip`, `u_dxClip`, `u_dyClip`) to the vertex shader, eliminating the `±4.8 m` (`±16–32 px` at zoom 18–19) IEEE-754 `float32` Mercator quantization shake.
- **Stationary Anti-Shimmer Guards:** Adds a `< 1.0°` magnetometer dead-band with gentler damping and skips redundant `map.jumpTo()` updates when stationary so map labels, buildings, and the blue dot sit dead steady.

## What's New in v2.11

- **Unified Single-Shader WebGL Dot, Heading Cone & Accuracy Ring:** Moves the accuracy circle and heading cone into the exact same GPU `CustomLayerInterface` shader (`gps-dot-core`) as the blue dot so all three share one exact `(lat, lng, bearing, acc)` center with **0.00 px** separation at any speed.
- **Google-Maps Predictive Velocity & On-Rails Route Glide:** Continuously propagates the marker forward at smoothed speed between GPS fixes (along the actual curved route polyline during navigation) with forward-only critically-damped error correction so it never pulses, brakes, or jumps backwards.
- **Fixed Free-Drive Camera Padding:** Resets stale directions bottom padding (`470 px`) when returning to Follow / Heading-Up mode so the blue dot sits cleanly in the lower-third look-ahead driving frame instead of hiding under the category chips.

## What's New in v2.10

- **Zero-Worker WebGL Custom Shader GPS Dot:** Replaces the 60 fps GeoJSON `setData()` worker pipeline and `setPaintProperty()` pulse loop with a single anti-aliased SDF `CustomLayerInterface` (`gps-dot-core`), eliminating frame clipping on Safari iOS/iPadOS and Android WebView.
- **Adaptive Fix-Interval Glide:** Tracks live GPS fix cadence (`emaFixIntervalMs`, `300–1600 ms`) with constant-velocity linear interpolation while driving and gentle capped dead-reckoning (`1.1 s / 20 m`) so the dot never lunges and brakes between 1 Hz fixes.
- **Phase-Locked Camera & Nav Puck:** Synchronizes the dot, navigation puck (with GPU `will-change`/`translateZ` compositing), and exponentially damped driving camera in the same `requestAnimationFrame` tick, removing competing `easeTo()` tweens and teleporting `setLngLat()` jumps while throttling accuracy-ring GeoJSON updates.

## What's New in v2.9

- **Fixed Nav Puck Alignment & Heading Cone:** Immediately synchronizes the navigation puck and forward bearing when switching into `GPS Sebenar`, hides the WebGL blue dot and sideways compass cone during active navigation, and frames the driving camera in the lower third with road look-ahead.
- **No Red Map Flood or False `DI JALAN` on Coarse Wi-Fi GPS:** Replaces the harsh red accuracy fill with a subtle Apple Blue ring (hidden above `300 m`) and blocks road-snapping / auto-rerouting when accuracy is worse than `65 m` (common on Wi-Fi-only iPads).
- **Fixed Heading-Up Toggle (`getActiveHeadingDeg`) & Manual Pin Support:** Fixes the `ReferenceError` when cycling into Heading-Up mode, matches spoken/subtitle turn distances to the banner, and adds **Tanda Lokasi Saya di Peta** inside **Ketepatan GPS** for Wi-Fi-only iPads.

## What's New in v2.8

- **On-Road Precision Map Matching:** Orthogonally snaps moving GPS fixes onto the active route polyline during navigation (with heading & continuity scoring) and onto nearby OpenFreeMap vector roads during free driving (with throttled OSRM `nearest` fallback). Stays **OFF** indoors when stationary so building accuracy stays untouched.
- **60 fps Live Tracking & Velocity-Assisted Kalman:** Smoothly glides the WebGL blue dot and navigation arrow puck between GNSS fixes with capped dead-reckoning along snapped roads, plus derived speed/course when a device omits them.
- **3-State Follow-Me / Heading-Up Camera:** Tap the GPS arrow to cycle **Off → Follow → Heading-Up (Driving)** with speed-adaptive zoom (`15.8–17.5`), auto-cancelling cleanly on manual pan.
- **Live Speedometer & Auto Off-Route Rerouting:** Floating `km/j` pill with `DI JALAN` lock indicator, automatic `GPS Sebenar` switch when driving, 2-fix off-route detection with Malay voice rerouting, and Android/Web **Wake Lock** so the screen stays awake while navigating.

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
