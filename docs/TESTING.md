# LanCast validation and acceptance checklist

## Actually executed in the development sandbox

- `ELECTRON_SKIP_BINARY_DOWNLOAD=1 npm install --ignore-scripts` to resolve the
  lockfile without pulling/committing runtime binaries. CI uses normal `npm ci`.
- `npm --prefix windows-sender run build`: **passes**, strict renderer + Electron
  TypeScript checks, Vite production bundle, main/preload compilation.
- `npm --prefix windows-sender test`: **8 tests pass**, protocol framing, every
  two-part TCP fragmentation boundary, coalescing, malformed headers, size and
  timestamp bounds, private IPv4-only destination policy, PCM worklet block size /
  clipping / mono duplication, and server-rendered dashboard preview/accessibility
  disclosure smoke test.
- `npm --prefix windows-sender audit --omit=dev --audit-level=high`: **0 vulnerabilities**
  at implementation time (dependency advisories can change). The full development
  dependency audit has no high/critical findings after a Node 22-compatible tar
  override; 11 moderate transitive electron-builder glob/minimatch advisories
  remain and require upstream-compatible packaging-tool updates.
- Android XML parses, all workflow YAML parses, source inventory contains no
  binary assets/installers/keystores, and `git diff --check` passes.
- Live Vite dashboard preview on port 5173, bound to 0.0.0.0 and allowing the
  Arena preview host. Browser-only mode labels all sample data explicitly.

**Not executed here:** Android Gradle/lint/JVM tests (no installed JDK, Gradle or
Android SDK; Google Maven/SDK endpoints are not available in this sandbox),
Electron runtime/Windows desktop capture, Windows `.exe` packaging, Actions runs,
real Android decoding, on-device updater, USB tunnel, performance/memory/latency
measurements, or a full browser automation run. No release has been published.
The Actions workflows are the reproducible place to compile installers; their
presence alone is not evidence that they have completed successfully.

## Developer checks

```sh
npm --prefix windows-sender ci
npm --prefix windows-sender run build
npm --prefix windows-sender test
cd android-tv-receiver
gradle testDebugUnitTest lintRelease assembleRelease --no-daemon
```

Also run `git diff --check` and check no binary artifacts, private keys or
keystores are included. Build output, node_modules, APKs and executables must
remain ignored. No binary icon/wrapper file belongs in the source tree.

## Hardware acceptance matrix (pending; do not mark as passed without testing)

| Environment | Install/launch | H.264 | PCM/sync | D-pad | USB | Updater |
|---|---|---|---|---|---|---|
| API 22, 32-bit ARM, 1 GB AOSP | pending | pending | pending | pending | if device-mode supported | pending |
| API 25/28, 32-bit Vitron/Vidtron | pending | pending | pending | pending | if supported | pending |
| API 29, ARM64 TV | pending | pending | pending | pending | if supported | pending |
| API 34, ARM64 Android TV | pending | pending | pending | pending | if supported | pending |
| Windows 10 x64, Intel iGPU | pending | pending | pending | n/a | pending | n/a |
| Windows 11 x64, AMD / NVIDIA | pending | pending | pending | n/a | pending | n/a |

### Receiver and transport

1. Install universal and correct ABI split separately. Verify API 22 installation,
   normal AOSP launcher and Leanback visibility, landscape scaling, vector icons.
2. Confirm IP and four-digit PIN. Verify D-pad access to updater and all session
   buttons without touch. Center shows hidden HUD; Back toggles HUD. Check Fit,
   Stretch, forced 16:9, mute/unmute and disconnect.
3. Pair with wrong PIN five times. Confirm correct PIN is also throttled for that
   peer until the one-minute window expires. Unpaired client receives no media
   processing; a second connection cannot replace an active sender.
4. Idle an unpaired TCP socket for ten seconds: it closes. Stream a static screen
   for a minute: heartbeat prevents accidental disconnect.
5. Play non-protected local video plus a clap/lip-sync test for 30 minutes. Test
   540p30 → 720p30 → 1080p30/60 as hardware permits. Record frame loss, temperature,
   CPU, Java/native/GPU memory (`adb shell dumpsys meminfo com.lancast.tv`).
6. Simulate congestion, unplug/reconnect network, close sender, press TV disconnect,
   kill receiver, and reconnect. Confirm no indefinite backlog, stale capture,
   audio playback after stop, or leaked codecs/sockets after repeated sessions.
7. Send oversized/invalid packets after a valid PIN. Confirm graceful disconnect,
   no app crash, no unbounded allocations. Test delta frame loss/decoder overload
   recovers at a subsequent IDR; report firmware-specific codec failures.
8. Compare audio on/off sync. Test output over TV speakers first, then external
   HDMI/Bluetooth sinks. Measure delay with a camera/test clock, never infer
   end-to-end delay from ping or hardcode a latency readout.

### Windows UX and capture

1. Install portable and NSIS on clean Windows 10/11 x64. Verify SmartScreen/unsigned
   documentation, user-level installation and uninstallation, tray open/stop/quit.
2. Capture each monitor, a non-minimized window, a browser window and audio-only.
   Refresh sources when windows change. Select window mode with no windows and
   confirm the UI does not silently capture the previously selected monitor.
3. Confirm system-wide audio disclosure. Test no-audio capture, unsupported audio
   errors, and capture permission cancellation. No microphone should be requested.
4. Change quality while idle, stop before changes, test rapid start/cancel/stop,
   and disconnect from TV. Confirm capture indicators disappear and tracks stop.
5. Verify interactive browser preview cannot start a fake session and sample
   devices are always labeled. Ensure private settings persist but PINs do not.
6. Test on real hardware encoders and software-only configurations. Verify the
   software preference is available; record actual Chromium/driver encoder rather
   than labeling every “prefer-hardware” request as hardware-confirmed.
7. Test the DRM helper: distinguish ordinary overlay problems from protected
   capture exclusions. No guaranteed Netflix/Disney+ compatibility claim.

### LAN / USB / updates / release

1. Test mDNS and UDP separately, multiple NICs, Ethernet, 2.4/5 GHz, blocked multicast,
   manual IP, AP isolation (must fail clearly), firewall denial and no internet.
2. USB: approved device, unauthorized/offline device, multiple devices, missing ADB,
   host-only port, rejected authorization, cable unplug and port-in-use. Confirm
   correct reverse direction and tunnel removal on normal stop/quit. Abrupt OS
   termination may require manual `adb reverse --remove tcp:8989` cleanup.
3. Verify old/same/new update version, missing checksum, corrupted APK, wrong
   package/signature, denied unknown-source permission, offline/TLS failure,
   installer cancellation. Same signing certificate must be retained for upgrades.
4. Configure private signing secrets and run build workflows first. Tag an approved
   commit, verify both reusable builds succeed and release contains exactly the
   three correctly signed APKs, two executables and valid SHA256SUMS.txt. Check
   `apksigner verify --verbose` and `aapt dump badging` on every APK (minSdk 22,
   targetSdk 34, expected package/version). Check no legacy-app artifact was mixed in.
5. Confirm missing release signing secrets **fail** rather than publishing a
   debug-signed update, and manual dispatch rejects a tag from a different commit.
