# LanCast

**Your screen, unbound.** Free, open-source screen and system-audio casting from Windows 10/11 x64 to Android TV boxes running Android 5.1–14 (API 22–34).

LanCast connects directly over a private IPv4 LAN or an authorized USB/ADB reverse tunnel. There is no account, relay, subscription, analytics service, or external signaling server. Internet is needed to obtain dependencies/download releases or explicitly check for TV app updates, **not to cast**.

> **Status: implementation ready for CI and hardware validation, not a certified production release.** The Windows renderer and Electron TypeScript compile and protocol tests pass in the development sandbox. Android APK compilation, Windows packaging, and real device interoperability still need CI / real hardware verification. No APK or executable has been built or published from this session. Performance, <60 MB receiver memory, sub-second discovery, 60 FPS and ultra-low latency are targets, not guarantees.
>
> This repository also contains the pre-existing **ScripturePath** Android app at `app/`. Its source and root Gradle project remain separate. Its original documentation is in [docs/SCRIPTUREPATH.md](docs/SCRIPTUREPATH.md). Run LanCast Gradle commands **inside `android-tv-receiver/`**, not at the repository root. ScripturePath releases now use `scripturepath-v*.*.*`; LanCast uses `v*.*.*`.

## Important: protected movies can still be black

No ordinary casting app can promise to capture every piece of desktop content. Netflix, Disney+, Prime Video and similar services may use DRM / protected GPU surfaces, and Windows can exclude protected windows from capture. LanCast **does not bypass DRM, Widevine or HDCP**. Turning browser graphics acceleration off may fix ordinary driver/overlay capture problems, but is **not a reliable fix for protected video**. Use the service’s official TV app or supported HDCP-compliant HDMI hardware for protected films.

## What is implemented

| Feature | Implementation / boundaries |
|---|---|
| Entire display or application window | Electron `desktopCapturer` + explicit source selection. For a browser tab, select its **browser window**; there is no separate Chromium tab chooser. Minimized/protected windows may not capture. |
| System audio / audio-only | Windows system-wide loopback → 48 kHz, 16-bit stereo PCM. Includes other apps’ sounds, not just the selected window. Audio-only still requests a display capture stream, but sends no video. |
| Video | WebCodecs H.264 constrained baseline / Annex B, hardware preferred, software-preferred configuration fallback when unavailable; one keyframe per second of encoded frames. Chromium/driver determines the actual encoder. |
| Quality | 1080p, 720p, 540p; target 30/60 FPS; target 2–15 Mbps VBR; realtime or quality encoder hint. These are targets, not guaranteed output rates. |
| Native receiver | `MediaCodec` → `SurfaceView`, `AudioTrack` PCM; **no WebView, Play Services, Google login or browser engine on TV**. Hardware decoder preferred with native software fallback. |
| LAN discovery | Android NSD `_lancast._tcp` and one UDP beacon/second on port 8988; private IPv4 manual fallback. Discovery timing depends on router/OS/firewall. |
| Pairing | TV displays a random four-digit PIN; five attempts per peer per minute; rotates after authenticated sessions. One sender at a time. |
| TV remote | D-pad-focusable buttons, fit/stretch/force-16:9, mute, disconnect, HUD, Back to show/hide controls. Center opens hidden HUD. Screen stays awake while the activity is visible. |
| Synchronization | Common sender-relative microsecond timestamps; video presentation uses the AudioTrack playback head when audio is running, monotonic clock otherwise. Late video frames are dropped. Hardware-dependent output delay still needs measurement. |
| USB | Optional installed Android Platform Tools; detects authorized devices, `adb reverse`, starts receiver callback connection, APK installation picker, tunnel cleanup. **Not all TV boxes expose USB device/OTG mode.** |
| HDMI | Opens Windows display projection; equivalent to Win + P. HDMI is a direct Windows display connection, not this app’s network transport. |
| Updater | Explicit TV update button queries GitHub Releases, selects ARM/universal asset, checks SHA-256 and package/version, opens the Android installer. Installer enforces signature continuity for upgrades. |
| Distribution | Source-only tree, XML Android branding, universal + ARM split APKs, portable Windows executable + NSIS installer through Actions. No binary wrapper or bundled ADB/FFmpeg. |

### Deliberate scope and security limits

- **Use only a trusted private network. The TCP stream and PIN exchange are not encrypted.** The PIN gates casual access; it is not TLS, mutual authentication, or protection from an on-LAN eavesdropper / impersonated receiver. Do not expose 8989 to the internet or port-forward it. Discovery is unauthenticated. See [SECURITY.md](SECURITY.md).
- This version uses direct TCP, not WebRTC, UDP media, MJPEG or a WebSocket server. TCP avoids fragmented H.264 recovery logic on old boxes, but retransmissions can add delay. Queues are bounded and overloaded senders stop with a lower-bitrate suggestion rather than buffering indefinitely.
- Audio is PCM only (about **1.536 Mbps extra**, in addition to video). No Opus/AAC decoder dependency is required.
- There is no FFmpeg/libx264 bundle, vendor-specific NVENC/QSV/AMF selector, strict CBR setting, or adaptive bitrate controller. Encoder preference is negotiated through Chromium. DRM capture is never guaranteed.
- Bluetooth video and Bluetooth discovery are not implemented. Wi-Fi/Ethernet/USB are the supported paths. USB reduces Wi-Fi contention; **it is not zero latency**.
- No camera, microphone, storage, location or Bluetooth permissions are requested on the TV. Network interface addresses are shown rather than collecting location-protected Wi-Fi SSIDs.
- Receiver memory, 1080p60 decoding and compatibility depend on the firmware and SoC, not the TV brand name. Start at 720p30 on older Vitron/Vidtron boxes. Compose, codec buffers and GPU allocation may exceed 60 MB.
- Measured sender FPS/throughput and receiver decoded FPS/throughput are shown. End-to-end latency is **not measured or fabricated**. Bitrate statistics are payload throughput, not total link overhead.

## Repository layout

```text
.github/workflows/
  build-android-tv.yml       # JDK 17 + Gradle 8.7, test/lint/APKs
  build-windows.yml          # Windows x64 portable + NSIS
  release.yml                # signed Android + Windows + SHA256SUMS
  ci.yml                     # existing ScripturePath CI
  scripturepath-release.yml  # isolated legacy release workflow
android-tv-receiver/          # independent Kotlin + Compose project
windows-sender/               # Electron + React + TypeScript
  electron/                  # trusted capture/IPC/discovery/USB/transport
  src/                       # sandboxed renderer and controls
  public/pcm-worklet.js       # bounded 20 ms PCM packets
  tests/                     # cross-platform protocol tests
  package-lock.json          # reproducible npm dependency resolution
docs/PROTOCOL.md              # wire protocol and session state machine
docs/TESTING.md               # validation and hardware acceptance checklist
LICENSE.LanCast               # MIT license for the new LanCast suite
```

## Install on an Android TV / Vitron / Vidtron box

1. Obtain **`LanCast-TV-universal.apk`** from this repository’s **LanCast** GitHub Release. The universal APK is the safest choice if the firmware architecture is unknown. `LanCast-TV-armeabi-v7a.apk` is for 32-bit ARM Android; `LanCast-TV-arm64-v8a.apk` is for 64-bit ARM Android. A 64-bit SoC can run a 32-bit OS: check the OS ABI, not just the CPU label.
2. Verify the download against `SHA256SUMS.txt` when possible. On Windows: `Get-FileHash .\LanCast-TV-universal.apk -Algorithm SHA256`.
3. Copy the APK to a USB flash drive, open it using the TV’s file manager, and confirm installation. Alternatively use your TV browser/Downloader to open the repository’s release download URL. Internet access is only needed for the download.
4. Android 5.1–7: enable **Settings → Security → Unknown sources**. Android 8+: allow **Install unknown apps** for the file manager/downloader you use. Turn this permission off again afterward if desired.
5. Open **LanCast** from the TV launcher. A regular AOSP launcher is also supported, even without Leanback / Play Services. The TV displays its LAN IP and PIN.
6. If an old vendor launcher cannot render vector Leanback banners, launch from Settings → Apps or its normal app drawer. Actual OEM launcher rendering must be checked on-device.

### Optional: install through Windows + USB

1. Install Android **SDK Platform Tools** on Windows separately, then add `adb` to PATH or click **USB cable → Locate ADB** in LanCast. ADB is not redistributed here.
2. Enable TV developer options (typically tap Build number seven times), then USB debugging.
3. Connect a supported **USB data/device/OTG** port and approve the debugging prompt on the TV. Many TV USB-A sockets are **host-only**; no app can make these work as a USB device. Do not use unsafe USB-A-to-A power cables.
4. In LanCast, choose **USB cable → Scan USB**, select the authorized device, then **Install receiver APK on TV** and select the downloaded APK.
5. Disconnect/reconnect the mode after installation if the receiver was not previously installed.

## Install on Windows

- Download **`LanCast-Windows-Portable.exe`** to run without installing, or **`LanCast-Windows-Setup.exe`** for the NSIS per-user installer. Windows 10/11 **x64** is the packaged target.
- Windows builds are unsigned unless maintainers independently configure a code-signing service. SmartScreen may show a warning; verify the source and checksum before choosing to run. A checksum alone is not a publisher signature.
- Allow LanCast through Windows Firewall for **Private networks** if prompted. Discovery receives UDP 8988, mDNS uses UDP 5353. TCP 8989 is outbound for LAN mode; USB mode listens only on Windows loopback 8989.

## Cast over Wi-Fi / Ethernet

1. Put TV and laptop on the same trusted router/LAN (Ethernet works too). Internet can be disconnected.
2. Open the TV receiver and Windows sender. Select the TV in the discovery list.
3. If not found, click **Connect with an IP address**, enter the TV IP **without a port** (e.g. `192.168.1.45`), then Select. IPv6 and public addresses are not supported.
4. Select **Entire screen**, **App window**, or **Audio only**. Refresh sources after opening a new app. For a browser tab, select the browser window containing it.
5. Choose quality, enable/disable system audio, and enter the TV’s four-digit PIN. Click **Start casting**.
6. Use the TV remote to show controls, change aspect mode, mute, or disconnect. Stop from Windows or the tray menu to end capture immediately.

If discovery is blocked but unicast still works, manual IP helps. **Manual IP cannot bypass AP/client isolation.** Disable isolation / avoid guest Wi-Fi or use a suitable wired path. VPNs, multiple NICs, firewalls, and sleeping TVs can also affect discovery. Only one sender session can occupy the receiver, including during pairing; unpaired idle connections time out after ten seconds.

## Cast over USB / ADB

After authorizing the TV and selecting it in the USB tab, enter its displayed PIN and click Start casting. LanCast performs:

```sh
adb devices
adb -s SERIAL reverse tcp:8989 tcp:8989
adb -s SERIAL shell am start -n com.lancast.tv/.MainActivity --ez usb true
# On disconnect:
adb -s SERIAL reverse --remove tcp:8989
```

**Direction matters:** `adb reverse` maps **Android’s `127.0.0.1:8989` to Windows’ loopback listener**. The Android app initiates the TCP connection in USB mode; the Windows app initiates it in LAN mode. Both use the same PIN and wire protocol. Start USB sessions from Windows; launching the receiver alone does not establish a tunnel. A second process using Windows loopback 8989 must be stopped first. Disable USB debugging when no longer needed.

## Quality and black-screen troubleshooting

| Connection / TV | Suggested starting point |
|---|---|
| Old 1 GB TV box / busy 2.4 GHz | 540p or 720p, 30 FPS, 3–6 Mbps |
| Clean 5 GHz / Ethernet | 1080p, 30 FPS, 8–12 Mbps |
| Modern decoder + capable encoder | Try 60 FPS; watch skipped frames and TV temperature |

- PCM adds 1.536 Mbps. Leave bandwidth headroom; raising bitrate beyond a weak link’s capacity makes things worse, not sharper.
- Prefer 5 GHz or Ethernet when available. Keep TV close to the access point. Do not promise “razor-sharp” text at all settings: H.264 chroma subsampling and scaling can soften fine text.
- If the sender stops for congestion or overload, lower FPS/resolution/bitrate, close GPU-heavy applications, or use USB/Ethernet. Settings are locked while casting; stop, adjust and reconnect.
- For **ordinary non-protected** browser video or GPU-driver black screens: Chrome/Brave → Settings → System; Edge → Settings → System and performance; try disabling **Use graphics acceleration when available**, relaunch, and pick the window again. This can hurt performance and does not defeat DRM. The app includes the same guide.
- Keep the source window unminimized. Confirm hardware video playback works with a local, non-protected file first.
- A/V sync uses receiver playback timing; Bluetooth audio sinks and TV post-processing can introduce additional delay. Disable TV motion smoothing, use game mode when appropriate, and test wired TV audio before blaming transport.

## Build from source

### Windows sender

Prerequisites: Node.js 22+, npm, Windows 10/11 x64 for packaging/runtime capture.

```sh
cd windows-sender
npm ci
npm test
npm run build             # strict renderer + Electron checks, then both builds
npm run desktop           # production build + Electron launch
npm run package:win       # release/LanCast-Windows-{Portable,Setup}.exe
```

For UI-only development on any desktop OS:

```sh
npm run dev               # Vite on 0.0.0.0, preview-friendly
```

The browser preview is explicitly illustrative. It shows a sample TV/display, but **does not claim to discover LAN devices or cast**. Actual capture, sockets, ADB and system loopback audio require Electron on Windows. No external fonts or image assets are fetched.

### Android receiver

Prerequisites: JDK 17, installed **Gradle 8.7**, Android SDK Platform 34 + Build Tools 34.0.0. Set `ANDROID_HOME` or local, ignored `local.properties`. There is intentionally **no binary Gradle wrapper**.

```sh
cd android-tv-receiver
sdkmanager 'platforms;android-34' 'build-tools;34.0.0'
gradle testDebugUnitTest lintRelease assembleRelease --no-daemon
# app/build/outputs/apk/release/app-{universal,armeabi-v7a,arm64-v8a}-release.apk
```

Local/CI builds without signing configuration use the machine’s generated debug key. These are installable development artifacts, **not stable update-channel releases**. Set `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` to build with your persistent private release key. Store no key in Git.

Optional Gradle properties: `-PversionName=1.0.1 -PversionCode=1000001 -PreleaseRepo=OWNER/REPO`. Updater defaults to `rauell1/Bible`; CI embeds the current repository automatically. Use a unique, monotonically increasing version code. ABI splits contain the same Kotlin/platform code because no native third-party libraries are bundled; their sizes may be nearly identical.

## GitHub Actions and releases

- `build-android-tv.yml`: JDK 17 + `gradle/actions/setup-gradle@v4` with **8.7**; direct `gradle` invocation; tests, lint, release-variant APKs, universal/ARM artifacts. Development runs can use debug signing.
- `build-windows.yml`: `windows-latest`, Node 22, locked npm install, tests/typechecks, Electron Builder portable + NSIS x64 executables.
- `release.yml`: push an existing stable **`vMAJOR.MINOR.PATCH`** tag, or manually dispatch using a tag identifying the exact selected commit. Reuses both build workflows, verifies five assets, generates `SHA256SUMS.txt`, and publishes one unified GitHub Release **only after both builds succeed**. Android version code is `major*1000000 + minor*1000 + patch` (minor/patch ≤999; major ≤2000). Release tags do not trigger the legacy app’s release job.

Before releasing, maintainers must configure repository Actions secrets:

| Secret | Value |
|---|---|
| `KEYSTORE_BASE64` | Base64 of a private, persistent Android release keystore |
| `KEYSTORE_PASSWORD` | Keystore password |
| `KEY_ALIAS` | Signing-key alias |
| `KEY_PASSWORD` | Signing-key password |

Generate the keystore **outside the checkout** using JDK `keytool`, back it up privately, and enter the values in repository Settings → Secrets and variables → Actions. Never paste credentials into chat or commit them. The release workflow fails closed if secrets are missing; it will not silently publish debug-signed updates. Fork pull requests receive no signing secrets.

Release automation does not create tags on every push and does not publish binaries into Git. The tag itself is the explicit release boundary. No code signing certificate is supplied for Windows.

### TV in-app updater

Choose **Check for TV app update** on the standby screen. Internet is used only for this explicit operation. LanCast scans recent GitHub Releases for its own assets (ignoring ScripturePath-only releases), prefers the device’s ARM ABI with universal fallback, downloads over HTTPS into private cache, verifies `SHA256SUMS.txt`, checks package/version, then opens Android’s installer. Android 8+ may first require “Allow from this source”; return and check again afterward. Upgrades must retain the same application ID and signing key. Android 5.1 vendor trust stores/TLS may be too old for GitHub; in that case download on Windows and sideload the update. Checksums protect integrity, not a compromised release account.

## Validation, contributing and license

See [docs/TESTING.md](docs/TESTING.md) for what has actually been run and the device acceptance matrix, and [docs/PROTOCOL.md](docs/PROTOCOL.md) for transport details. Contributions should include protocol tests and honest measured hardware results; avoid guaranteeing compatibility based only on a vendor brand name.

The new LanCast directories, workflows and documentation are available under [MIT](LICENSE.LanCast). Existing ScripturePath files retain their original licensing status. Third-party dependencies retain their own licenses. No proprietary media, binary icons, codec packages, APKs, executables, or binary wrapper are committed.
