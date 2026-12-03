# ScripturePath

**ScripturePath** is an offline-capable Android Bible & Character Story app built with **Kotlin, Jetpack Compose (Material 3), Room Database, and WorkManager**.

It bridges **unedited, authentic Bible chapters (Genesis to Revelation)** with **ultra-simple, engaging narrative stories** written so clearly that a Grade 2 learner can understand every character's journey—complete with daily reading goals, a live reading timer, milestones, and an in-app **GitHub Releases Auto-Updater**.

---

## Key Features

1. **Dual-Mode Reader (Simple Story ↔ Unedited Bible)**
   - **Simple Story Tab**: Clear, engaging, Grade-2-friendly narrative for key Bible figures from Genesis to Revelation, complete with a **Life Lesson** and **Think About It** reflection prompt.
   - **Unedited Bible Tab**: Reads the authentic, unedited chapter (World English Bible via `bible-api.com`) and automatically caches it in Room for offline reading.
2. **Genesis to Revelation Character Timeline (`Heroes`)**
   - 26 major Bible figures in chronological order—from **Adam & Eve**, **Noah**, **Abraham**, **Joseph**, **Moses**, **Ruth**, **David**, **Esther**, and **Daniel** to **Mary**, **Jesus**, **Peter**, **Paul**, and **John**.
   - Searchable and filterable by Old Testament, New Testament, or Unread.
3. **Full 66-Book Unedited Bible Browser (`Bible`)**
   - Browse any book and chapter from Genesis to Revelation with verse bookmarking and automatic offline caching.
4. **Daily Reading Goals, Live Timer & Milestones (`Today` & `Milestones`)**
   - Set a daily reading target (5–60 minutes), track progress with a live reading timer pill, build daily streaks, and unlock milestones.
   - Customize text size, reading theme (**Warm Parchment Light**, **Deep Midnight Dark**, or **System**), and daily 7:00 PM WorkManager reminders.
5. **In-App GitHub Releases Auto-Updater**
   - Checks the repository's latest GitHub Release, compares SemVer (`tag_name` vs `versionName`), and downloads & installs the universal APK via `FileProvider`.

---

## Tech Stack

- **Language:** Kotlin 2.0.21 (JVM 17)
- **UI:** Jetpack Compose BOM + Material 3 + Navigation Compose
- **Local Storage:** Room Database (`characters`, `chapter_cache`, `reading_sessions`, `bookmarks`) + DataStore Preferences
- **Networking:** OkHttp + Kotlinx Serialization (`bible-api.com` & GitHub Releases API)
- **Background Work:** WorkManager (`DailyReminderWorker`)
- **Compatibility:** `minSdk = 24` (Android 7.0+) to `targetSdk = 35`, Universal APK + `arm64-v8a` / `armeabi-v7a` splits

---

## Building & Releases

### CI (Debug APK)
Every push or pull request to `main` / `master` runs `.github/workflows/ci.yml` using `gradle/actions/setup-gradle@v4` (`gradle-version: '8.10.2'`) to build `assembleDebug` and run `lintDebug`.

### Creating a Release (`v1.0.0`, etc.)
Tagging a commit with `v*.*.*` (e.g., `git tag v1.0.0 && git push origin v1.0.0`) triggers `.github/workflows/release.yml`, which:
1. Builds the Release APKs (Universal, `arm64-v8a`, `armeabi-v7a`) with `GITHUB_OWNER` and `GITHUB_REPO` injected.
2. Generates `SHA256SUMS.txt`.
3. Publishes a GitHub Release with the APK assets attached.
