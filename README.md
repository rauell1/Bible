# ScripturePath

[![Android CI](https://github.com/rauell1/Bible/actions/workflows/ci.yml/badge.svg)](https://github.com/rauell1/Bible/actions/workflows/ci.yml)
[![Latest Release](https://img.shields.io/github/v/release/rauell1/Bible?label=Download%20APK&color=2ea44f)](https://github.com/rauell1/Bible/releases/latest)
[![Android API](https://img.shields.io/badge/Android-7.0%2B%20(API%2024%20to%2035)-3DDC84?logo=android&logoColor=white)](https://github.com/rauell1/Bible/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

**ScripturePath** is an offline-capable Android Bible & Character Story companion built with **Kotlin, Jetpack Compose (Material 3), Room Database, and WorkManager**.

It bridges **unedited, authentic Bible chapters (Genesis to Revelation)** with **elaborate, faithful, easy-to-read character stories** written clearly so anyone, including a Grade 2 learner, can understand every Bible person's complete journey, with daily reading goals, a live reading timer, milestones, and an in-app **GitHub Releases Auto-Updater**.

---

## About

Many people want to reconnect with both the Old and New Testament, but jumping straight into traditional verse phrasing can feel hard to follow. **ScripturePath** solves this by pairing:
- **Elaborate, Flowing Character Stories**: Every major figure from Genesis to Revelation told accurately and thoroughly in clear, everyday language with a **Life Lesson** and **Think About It** reflection prompt.
- **Unedited Bible Chapters (All 66 Books)**: Searchable Genesis-to-Revelation book selector, instant chapter grid picker, on-demand chapter refresh/update, and automatic Room offline caching (World English Bible via `bible-api.com`).
- **Daily Reading Habits**: Set your daily minute target, watch your live reading timer count up as you read, keep your consecutive-day streak alive, and receive a customizable daily reminder.

---

## Install on Your Android Phone

### Option 1: Direct Download from GitHub Releases (Recommended)
1. On your Android phone, open the [**Latest Release**](https://github.com/rauell1/Bible/releases/latest) page.
2. Under **Assets**, tap **`ScripturePath-vX.Y.Z-universal.apk`** to download it (works on all Android 7.0+ phones, foldables, and tablets).
3. Open the downloaded `.apk` file from your notifications or **Files** app.
4. If Android asks, tap **Settings** -> enable **"Allow from this source"**, then go back and tap **Install**.
5. Launch **ScripturePath** from your home screen!

> **Keeping Up to Date:** ScripturePath checks GitHub Releases automatically on launch, and you can also open **ScripturePath -> Milestones -> Check for Updates** anytime to download and install the latest APK directly inside the app.

### Option 2: Install via USB (ADB)
If you have [Android Platform Tools (`adb`)](https://developer.android.com/tools/releases/platform-tools) on your computer:
1. On your Android phone, enable **Developer Options** (*Settings -> About phone -> tap Build number 7 times*) and turn on **USB debugging**.
2. Connect your phone to your computer with a USB cable and approve the RSA debugging prompt on the phone.
3. Download the latest `ScripturePath-vX.Y.Z-universal.apk` from [GitHub Releases](https://github.com/rauell1/Bible/releases/latest) and run:
   ```bash
   adb devices
   adb install -r ScripturePath-v1.2.0-universal.apk
   ```

---

## Key Features

1. **Dual-Mode Active-Learning Reader (Simple Story <-> Unedited Bible)**
   - **Simple Story Tab**: Deep 4-part, Biblically faithful life biographies for 40 Bible figures from Genesis to Revelation (600 to 885 words each), with **clickable related scripture chips**, a shareable **Life Lesson**, **Key Memory Verse** with **Tap-to-Hide Practice Mode**, a saved **Personal Reflection Journal**, a **3-question interactive quiz** (120 questions total), clickable **Connected People** links, **Next Hero** flow, and **offline chunked Read-Aloud (Text-to-Speech)**.
   - **Unedited Bible Tab**: Reads the authentic, unedited chapter (World English Bible), supports one-tap chapter refresh/update, one-tap verse sharing, and automatic Room offline caching with bookmark toggle feedback.
2. **Genesis to Revelation Character Timeline (`Heroes`) & Era Mastery**
   - **40 major Bible figures** in chronological order, from **Adam & Eve**, **Cain & Abel**, **Noah**, **Abraham**, **Sarah**, **Joseph**, **Moses**, **Rahab**, **Ruth**, **Hannah**, **David**, **Esther**, **Nehemiah**, and **Daniel** to **John the Baptist**, **Mary**, **Jesus**, **Zacchaeus**, **Peter**, **Stephen**, **Paul**, **Barnabas**, **Timothy**, and **John**.
   - Searchable and filterable by Old Testament, New Testament, or Unread, plus **Bible Era Mastery** progress bars across all eras in Milestones.
3. **Full 66-Book Unedited Bible Browser (`Bible`)**
   - Searchable bottom-sheet picker for all 66 books (39 Old Testament, 27 New Testament) from Genesis to Revelation, instant **Chapter Grid Picker** to jump to any chapter in one tap, **Refresh/Update Chapter** button, offline Read-Aloud audio, verse sharing, and verse bookmarking.
4. **Daily Reading Goals, Daily Recall, True Streaks & Offline Pack (`Today` & `Milestones`)**
   - Set a daily reading target (5 to 60 minutes), track progress with a live reading timer pill, answer a **Do You Remember?** spaced-repetition card on `Today`, build true consecutive-day streaks, review your **My Reflection Journal**, and unlock mastery badges.
   - Customize text size, reading theme (**Warm Parchment Light**, **Deep Midnight Dark**, or **System**), **custom daily reminder time** (with Android 13+ notification permission flow), and **one-tap Offline Bible Pack** download.
   - Adaptive UI with a bottom navigation bar on phones and a `NavigationRail` plus centered reading column on tablets, foldables, and landscape screens.
5. **In-App GitHub Releases Auto-Updater & About Section**
   - Automatically checks `rauell1/Bible` GitHub Releases on launch (and on demand), shows download progress, guides unknown-source permission on Android 8+, and installs the signed universal APK via `FileProvider`.

---

## Tech Stack

- **Language:** Kotlin 2.0.21 (JVM 17)
- **UI:** Jetpack Compose BOM + Material 3 + WindowSizeClass + Navigation Compose
- **Local Storage:** Room Database (`characters`, `chapter_cache`, `reading_sessions`, `bookmarks`) + DataStore Preferences
- **Networking:** OkHttp + Kotlinx Serialization (`bible-api.com` & GitHub Releases API)
- **Background Work:** WorkManager (`DailyReminderWorker`)
- **Compatibility:** `minSdk = 24` (Android 7.0+) to `targetSdk = 35`, signed Universal APK + `arm64-v8a` / `armeabi-v7a` splits

---

## Publishing Future Releases on GitHub

Future updates automatically appear and become downloadable under [**GitHub Releases**](https://github.com/rauell1/Bible/releases) in **three** ways:

### Method A: Automatic on Every App Push to `main` (Default)
Whenever changes under `app/` or `gradle/` are pushed or merged to `main`, `.github/workflows/release.yml` automatically bumps the patch version (`v1.2.0` -> `v1.2.1` -> `v1.2.2`), builds signed APKs, and publishes a new **Latest** GitHub Release. (Include `[skip release]` in a commit message to skip a release.)

### Method B: Push an Explicit Version Tag (Minor / Major Releases)
```bash
git tag v1.3.0
git push origin v1.3.0
```

### Method C: Trigger Manually from GitHub
1. Open the **Actions** tab -> **Release APK** -> **Run workflow**.
2. Optionally enter a custom SemVer tag (or leave blank to auto-bump the patch version) and click **Run workflow**.

The workflow (`.github/workflows/release.yml`) automatically:
1. Computes `versionName` and an incrementing `versionCode` from the tag.
2. Signs the Release APKs using the repository's configured keystore secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) so existing users can upgrade in-place without uninstalling.
3. Packages **`ScripturePath-<tag>-universal.apk`**, **`arm64-v8a`**, **`armeabi-v7a`**, and **`SHA256SUMS.txt`**.
4. Publishes a new GitHub Release marked as **Latest** so both GitHub visitors and the app's automatic startup update check (plus **Milestones -> Check for Updates**) detect and download it immediately.

---

## Building Locally

Requires **JDK 17**, **Android SDK (API 35)**, and **Gradle 8.10.2**:

```bash
# Run Unit Tests
gradle testDebugUnitTest

# Build Debug APK
gradle assembleDebug

# Build Release APK (signed with release keystore if env vars are set, otherwise debug key)
gradle assembleRelease -PversionName=1.2.0 -PversionCode=10200
```

CI runs automatically on every push and pull request to `main` via `.github/workflows/ci.yml` (`testDebugUnitTest`, `assembleDebug`, and `lintDebug`).

---

## License

This project is licensed under the **MIT License**. See [LICENSE](LICENSE) for full details.
Scripture quotations fetched by the app use public-domain translations (World English Bible, Bible in Basic English, and King James Version).
