# 🛒 ShoppingApp

[![Platform: Android](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![License: MITNC-1.0](https://img.shields.io/badge/License-MITNC--1.0-red.svg)](https://github.com/the-shop/mitnc/blob/main/LICENSE)

An **offline-first** shopping list / order tracking app for Android built with **Kotlin + Jetpack Compose (Material 3)**.

**Try it quickly:** 📦 prebuilt APKs are published in **GitHub Releases** (when available) → **[Releases](../../releases)**

🇺🇸 English (this page) • 🇹🇷 **[Türkçe README](README.tr.md)**

---

<a name="toc"></a>
## 🧭 Table of contents

- [📸 Screenshots](#screenshots)
- [📦 Download APK (prebuilt)](#download-apk)
- [🚀 Getting started (build & run)](#getting-started)
- [✨ Features](#features)
- [🧠 Offline-first & link previews](#offline-first)
- [🧱 Architecture (high level)](#architecture)
- [🗂️ Project structure](#project-structure)
- [🧰 Tech stack](#tech-stack)
- [✅ Requirements](#requirements)
- [🤝 Contributing](#contributing)
- [🗺️ Roadmap](#roadmap)
- [🧾 License](#license)
- [🔒 Privacy](#privacy)

---

<a name="screenshots"></a>
## 📸 Screenshots (Dark Theme)

| General view | Enlarged view |
|---|---|
| ![General view (dark mode)](docs/images/general%20view%20dark%20mode.jpeg) | ![Enlarged view (dark mode)](docs/images/enlarged%20view%20dark%20mode.jpeg) |

---

<a name="download-apk"></a>
## 📦 Download APK (prebuilt)

Don’t want to build locally? No problem.

- Prebuilt APKs are provided via **GitHub Releases** (when available): **[Releases](../../releases)**
- If you can’t find an APK there, it means a release hasn’t been published yet (or it was removed).

Maintainers: see **[`docs/RELEASING.md`](docs/RELEASING.md)** for automated signed releases.

---

<a name="getting-started"></a>
## 🚀 Getting started (build & run)

> Tip: If you only want to install the app, use the prebuilt APK in **[Releases](../../releases)**.

### Option A — Android Studio (recommended)
1. Open the project root folder in Android Studio.
2. Let Gradle sync complete.
3. Select an emulator or a physical device.
4. Press **Run**.

### Option B — Scripted build (PowerShell)
This repo includes a helper script:

- `scripts/check-assembleDebug.ps1`

It validates the build and may install/run on a connected device depending on the script behavior.

---

<a name="features"></a>
## ✨ Features

- 🧾 **Orders**: add/edit/delete, pending/received tracking, priorities (High/Medium/Low)
- 🗂️ **Categories**: main categories (with optional detail) + sub-categories
  - Built-in: `FOOD`, `DRINK`, `TOOL`, `PERSONAL`, `OTHER`
  - Custom sub-categories: name + icon + color
  - Disable/restore built-ins, assign colors
- 🔎 **Search & filters**: text search, status filter, category filter, sub-category filter
- 🧩 **View modes**: Card / Compact / Grid
- 🎨 **Appearance**: Light / Dark / System theme
- 🌍 **Languages**: Turkish / English (in-app localization)
- 🔠 **Scaling**: follow system or set custom UI & text scale factors

---

<a name="offline-first"></a>
## 🧠 Offline-first & link previews

Core functionality is **fully offline**: data is stored on-device.

Networking is only used for an optional best-effort feature:
- If a user adds a product link, the app tries to fetch an **Open Graph preview image**.
- If there’s no internet (or parsing fails), the app continues to work normally.

### OG preview extraction priority
1. `og:image`
2. `twitter:image`
3. `link[rel=image_src]`
4. JSON-LD (`application/ld+json`) fields like `image` / `url`

---

<a name="architecture"></a>
## 🧱 Architecture (high level)

- Single-Activity design (`MainActivity`) + Jetpack Compose
- Three main screens inside a horizontal pager:
  - Categories (`CategoryMenuScreen`)
  - Orders (`OrderScreen`)
  - Settings (`SettingsScreen`)
- State flows from repositories to Compose state (DataStore-backed)
- Screens receive state from above and report changes via callbacks

Back behavior:
- From left/right pages: back returns to the center page
- From the center page: “press back twice to exit”

---

<a name="project-structure"></a>
## 🗂️ Project structure

- `app/` — Android application module
- `app/src/main/java/.../ui/` — Compose screens and reusable components
- `app/src/main/java/.../data/` — DataStore repositories + JSON persistence
- `app/src/main/java/.../model/` — Domain models and fixed IDs
- `app/src/main/java/.../localization/` — In-app localization contract + languages
- `scripts/check-assembleDebug.ps1` — helper script for build/install/run

---

<a name="tech-stack"></a>
## 🧰 Tech stack

- Kotlin
- Jetpack Compose + Material 3
- AndroidX DataStore Preferences (JSON storage)
- Coil (Compose)
- Jsoup
- Gradle (Kotlin DSL)

---

<a name="requirements"></a>
## ✅ Requirements

- Android **API 26+** (Android 8.0)
- JVM target: **11**
- Recommended: latest Android Studio + Android SDK

---

<a name="contributing"></a>
## 🤝 Contributing

Contributions are welcome.

- Keep it simple (KISS), avoid unnecessary layers (YAGNI)
- Prefer loose coupling / high cohesion between UI, data, and models

### Development check
After changes, run the repository check script to ensure the project builds.

---

<a name="roadmap"></a>
## 🗺️ Roadmap

- Add photos to orders (camera/gallery)
- Reminders / notifications
- Optional cloud sync
- More automated tests (UI tests, repository tests)

---

<a name="license"></a>
## 🧾 License

Licensed under the **MIT License**. See **[`LICENSE`](LICENSE)**.

---

<a name="privacy"></a>
## 🔒 Privacy

- Core data is stored locally on the device.
- Network access is only used when the user provides a product link and the app tries to fetch a preview image.
