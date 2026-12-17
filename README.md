<p align="center">
  <img src="assets/banner.png" alt="MergenStore — Material 3 Expressive Official Showcase & APK Store" width="100%" />
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.3.20-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203%20Expressive-7478F8?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose Material 3 Expressive" />
  <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-456900?style=for-the-badge&logo=android&logoColor=CCFE82" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Source-@d0r4nn%20GitHub-181717?style=for-the-badge&logo=github&logoColor=white" alt="Source d0r4nn GitHub" />
  <img src="https://img.shields.io/badge/Trackers-Zero-10B981?style=for-the-badge&logo=shield&logoColor=white" alt="Zero Trackers" />
</p>

<p align="center">
  The official <strong>Material 3 Expressive</strong> Android app store and project showcase for <strong>@d0r4nn</strong>.<br />
  Transparent, fluid, zero trackers — powered directly by GitHub Releases.
</p>

<p align="center">
  <a href="#-vision--4-tab-architecture">✨ Features</a> &nbsp;·&nbsp;
  <a href="#-app-preview">📱 Preview</a> &nbsp;·&nbsp;
  <a href="#-material-3-expressive--theme-system">🎨 Design System</a> &nbsp;·&nbsp;
  <a href="#-smart-update--install-engine">⚡ Updates & Installer</a> &nbsp;·&nbsp;
  <a href="#-tech-stack--architecture">🏗️ Architecture</a> &nbsp;·&nbsp;
  <a href="#-building">🛠️ Building</a>
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/m3-divider-dark.svg" />
    <img src="assets/m3-divider-light.svg" alt="" width="100%" />
  </picture>
</p>

## ✨ Vision & 4-Tab Architecture

**MergenStore** connects directly to the **`d0r4nn`** GitHub account with zero intermediary servers or analytics. It acts as both a dedicated Android APK storefront and a full showcase of every project built by `@d0r4nn`.

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>🛍️ Store (APK-Only Home)</h3>
      <p>The home screen surfaces exclusively projects that ship downloadable <code>.apk</code> release assets. Features hero pager cards, screenshot lanes, latest releases, and shaped category cards.</p>
    </td>
    <td width="50%" valign="top">
      <h3>🪟 Vitrin (Full Project Showcase)</h3>
      <p>Showcases every repository under <code>@d0r4nn</code> across <strong>Android</strong>, <strong>Desktop</strong>, and <strong>Module / Patch</strong> platforms with screenshots, star counts, and release notes.</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>📦 My Apps (Tracking & Updates)</h3>
      <p>Automatically detects installed Mergen apps on your device, compares installed versions against GitHub releases, shows live update badges, and supports one-tap <em>"Update All"</em>.</p>
    </td>
    <td width="50%" valign="top">
      <h3>🎨 Settings (Orion Themes & Motion)</h3>
      <p>Customize 6 tonal palettes, 5 surface modes (System, Light, Dark, Dusk, OLED), Android 12+ Material You, pre-release visibility, smooth animations, and APK cache.</p>
    </td>
  </tr>
</table>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/m3-divider-dark.svg" />
    <img src="assets/m3-divider-light.svg" alt="" width="100%" />
  </picture>
</p>

## 📱 App Preview

<p align="center">
  <img src="assets/screenshots/showcase-overview.png" alt="MergenStore Store, Showcase, and App Detail screens" width="100%" />
</p>

<table align="center">
  <tr>
    <td width="110" align="center" valign="middle">
      <img src="assets/icon.png" alt="MergenStore Logo" width="88" />
    </td>
    <td valign="middle">
      <strong>Folded-Prism Identity & Developer Badge</strong><br />
      The top-left header features <code>@d0r4nn</code>'s GitHub avatar inside a <code>MaterialShapes.Cookie9Sided</code> frame. Tapping it opens a developer profile sheet with repository, star, and total download stats.
    </td>
  </tr>
</table>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/m3-divider-dark.svg" />
    <img src="assets/m3-divider-light.svg" alt="" width="100%" />
  </picture>
</p>

## 🎨 Material 3 Expressive & Theme System

<p align="center">
  <img src="assets/screenshots/themes-showcase.png" alt="MergenStore Material 3 Expressive Design System" width="100%" />
</p>

- **6 Custom Tonal Palettes:** `Mergen` (Indigo + Acid-Lime), `Ocean`, `Forest`, `Rose`, `Cyber`, and `Mono`.
- **5 Surface Modes:** `System`, `Light`, `Dark`, soft-contrast `Dusk`, and pure black `OLED`.
- **Material You:** Dynamic wallpaper-derived colors on Android 12+.
- **Expressive Physics & Fluidity:** Built on `MotionScheme.expressive()` with press-squash feedback (`springClick`), staggered card reveals (`reveal`), directional tab transitions, an auto-hiding floating pill dock, and pulsing loading skeletons (`StoreSkeleton`).
- **Wavy Progress & Geometric Shapes:** `LinearWavyProgressIndicator`, `CircularWavyProgressIndicator`, and `MaterialShapes` polygons (`Cookie9Sided`, `Cookie12Sided`, `Sunny`, `Clover4Leaf`, `Flower`, `Gem`).

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/m3-divider-dark.svg" />
    <img src="assets/m3-divider-light.svg" alt="" width="100%" />
  </picture>
</p>

## ⚡ Smart Update & Install Engine

- **Semver Version Engine (`StoreLogic.compareVersions`):** Accurately compares release tags including `v` prefixes and prerelease suffixes (`alpha`, `beta`, `rc`) to surface genuine updates.
- **Device ABI Matching (`selectBestApkAsset`):** Inspects `Build.SUPPORTED_ABIS` (`arm64-v8a`, `armeabi-v7a`, `x86_64`) to pick the best APK variant or `universal` build automatically while ignoring non-Android assets.
- **Automatic Media & Icon Discovery:** Scrapes screenshots directly from repository `README.md` files (filtering out badges and `.svg` icons) and probes standard icon paths; includes a fullscreen pinch-to-zoom gallery and Markdown release notes viewer.
- **Real-Time Package Sync (`AppTracker`):** Uses `PackageManager` and a system package `BroadcastReceiver` (`ACTION_PACKAGE_ADDED` / `REPLACED` / `REMOVED`) to update install status immediately.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/m3-divider-dark.svg" />
    <img src="assets/m3-divider-light.svg" alt="" width="100%" />
  </picture>
</p>

## 🏗️ Tech Stack & Architecture

| Layer | Choice |
|---|---|
| **Language & UI** | Kotlin, Jetpack Compose BOM `2026.03.01`, Material 3 Expressive (`material3:1.5.0`) |
| **Shapes & Icons** | `androidx.graphics:graphics-shapes:1.1.0`, Material Icons Extended |
| **Networking & JSON** | OkHttp `5.3.2`, `kotlinx-serialization-json:1.8.1` |
| **Image Loading** | Coil 3 (`coil-compose:3.3.0`, `coil-network-okhttp:3.3.0`) |
| **Local Persistence** | `AtomicFile` JSON settings & catalog cache |
| **Installer** | `FileProvider` + `ApkDownloader` + `PackageManager` (`AppTracker`) |

```text
MergenStore/
├── app/src/main/java/com/mergen/store/
│   ├── MainActivity.kt                  # Edge-to-edge entry point & package broadcast receiver
│   ├── data/
│   │   ├── Models.kt                    # StoreApp, DeveloperProfile, AppRelease, StoreSettings
│   │   ├── GitHubClient.kt              # @d0r4nn GitHub REST & raw content client
│   │   ├── StoreRepository.kt           # Repo, release, icon & screenshot aggregator
│   │   ├── StoreLogic.kt                # Semver, ABI selector, Markdown screenshot parser
│   │   └── LocalStore.kt                # AtomicFile JSON persistence
│   ├── platform/
│   │   ├── ApkDownloader.kt             # Live-progress cached APK downloader
│   │   └── AppTracker.kt                # Installed package tracking, APK inspection & installer
│   └── ui/
│       ├── MainViewModel.kt             # Single source of truth & Store/Vitrin filtering
│       ├── RootScreen.kt                # Floating pill dock & developer profile sheet
│       ├── StoreScreen.kt               # Store (APK-only home)
│       ├── VitrinScreen.kt              # Showcase (all @d0r4nn GitHub projects)
│       ├── AppDetailScreen.kt           # Detail view, version picker, pinch-to-zoom gallery
│       ├── MyAppsScreen.kt              # Installed apps & one-tap updates
│       ├── SettingsScreen.kt            # Theme, palette, motion & cache settings
│       ├── components/OrionComponents.kt
│       └── theme/{Palettes.kt, Theme.kt}
├── assets/                              # Banner, logo, SVG dividers & showcase screenshots
└── catalog.json                         # Optional official metadata overrides
```

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/m3-divider-dark.svg" />
    <img src="assets/m3-divider-light.svg" alt="" width="100%" />
  </picture>
</p>

## 🛠️ Building

Requires Android SDK (`compileSdk = 37`, `minSdk = 26`) and JDK 17+:

```bash
# Run unit tests
./gradlew :app:testDebugUnitTest

# Build debug APK
./gradlew :app:assembleDebug
```

Output APK: `app/build/outputs/apk/debug/app-debug.apk`

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/m3-divider-dark.svg" />
    <img src="assets/m3-divider-light.svg" alt="" width="100%" />
  </picture>
</p>

## 🙏 Inspiration & Author

- UI and Material 3 Expressive interaction language inspired by **[RookieEnough/Orion-Store](https://github.com/RookieEnough/Orion-Store)**.
- Built and published by **[@d0r4nn](https://github.com/d0r4nn)**.
