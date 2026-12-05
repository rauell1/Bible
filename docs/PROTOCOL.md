# LanCast direct TCP protocol v1

This protocol is implemented by `windows-sender/electron/protocol.ts` and Android
`server/WireProtocol.kt`. All integer header fields are **big-endian**. Media is
never JSON/base64 encoded. PCM samples themselves are **little-endian**.

## Connection direction

- LAN: Windows TCP client → TV TCP server, port **8989**, IPv4 private LAN.
- USB: Windows listens at **127.0.0.1:8989**, `adb reverse tcp:8989 tcp:8989`
  maps Android loopback to it, Windows launches the receiver activity with
  `--ez usb true`, Android TCP client → its local tunnel → Windows server.
- Both directions use precisely the same application handshake. Windows always
  sends the first packet. USB still requires the on-screen TV PIN.

## Framing

| Offset | Bytes | Meaning |
|---|---|---|
| 0 | 2 | Magic `4c 43` (`LC`) |
| 2 | 1 | Version `01` |
| 3 | 1 | Type, 1–5 |
| 4 | 4 | Unsigned payload length, maximum 2,097,152 |
| 8 | 8 | Non-negative presentation timestamp in microseconds |
| 16 | length | Payload |

Timestamps are session-relative, not Unix time. Java receiver rejects negative
values; TypeScript sender/reader require safe integer timestamps. A header can
be split across any number of TCP reads and reads may contain several packets.
TCP segmentation is not an encoded-video frame boundary.

### Type 1 — pair / pair result (JSON UTF-8)

Windows → Android, first packet only, ≤1,024 payload bytes:

```json
{"pin":"1234","name":"LanCast Windows"}
```

Android → Windows:

```json
{"accepted":true}
```

False closes the connection. Sender waits for acceptance before configuration
or capture. One pairing occupies the receiver; extra connections are closed.
Five failed PIN attempts per peer per 60 seconds are allowed. Sessions time out
if no complete packet arrives within ten seconds; the sender has a ten-second
pairing timeout. A successful session rotates its PIN on termination.

### Type 2 — configure (JSON UTF-8)

Once per session after acceptance, <4,096 bytes:

```json
{"video":true,"audio":true,"width":1280,"height":720,"sampleRate":48000,"channels":2}
```

Video can be false for audio-only. Audio can be false for silent video. Supported
sender output dimensions are 1920×1080, 1280×720 and 960×540. Receiver bounds
video to 1080p. No implicit mid-session renegotiation; stop and reconnect to
change settings. On reconnect the receiver releases codec/AudioTrack resources.

### Type 3 — video access unit

One encoded H.264 access unit, **Annex B** start codes (not AVCC length prefixes),
constrained baseline codec string `avc1.42e02a` (level 4.2 ceiling), no audio
multiplex. WebCodecs Annex B keyframes carry parameter sets. A keyframe is
requested once per target-FPS count of encoded frames. Under skipped-frame
load this can take longer than one second. Each unit is offered directly to
MediaCodec; decoder input has bounded wait and may drop an overloaded frame.
Recovery then occurs at a later IDR. Hardware H.264 decoding is preferred using
MediaCodecList, with native software fallback if no hardware candidate exists.
If a selected vendor codec fails, the session is stopped with an error rather
than silently claiming hardware success.

Video is letterboxed to the requested canvas dimensions on the sender. TV Fit
preserves those dimensions; Stretch uses the entire TV view; Force 16:9 chooses
a 16:9 view. No frame is saved to disk. Decoder output follows actual AudioTrack
playback-head time when available, otherwise a monotonic video timestamp anchor.
Frames >150 ms late are discarded; future presentation is bounded to 80 ms to
avoid unbounded rendering queues. These thresholds are engineering defaults,
not a measured end-to-end latency guarantee.

### Type 4 — PCM audio

48,000 Hz signed 16-bit **little-endian**, interleaved left/right samples. The
sender emits 960 stereo frames (3,840 bytes) per 20 ms worklet block. Mono inputs
are duplicated. The receiver requires payload sizes divisible by four and no
larger than 192,000 bytes. AudioTrack writes feed the playback head used by video
scheduling. Audio buffering and sink/TV postprocessing can still affect lip-sync.
Audio timestamps share the sender's performance-clock origin with video.

### Type 5 — heartbeat

Empty payload. Windows sends every three seconds after pairing, including on
static screens / silent audio sessions, so a valid idle capture stays alive.
Non-empty heartbeat payloads are rejected. A normal disconnect is TCP close;
there is no unauthenticated remote-control command.

## Discovery

Android advertises `_lancast._tcp.` using platform NSD, port 8989. It also sends
UDP broadcasts once per second to **8988**, using interface subnet broadcast
addresses plus 255.255.255.255:

```json
{"app":"LanCast","version":1,"name":"TV model","port":8989}
```

Windows accepts bounded datagrams from private IPv4 source addresses, limits
the list to 64 devices, and expires inactive beacon entries after 6.5 seconds.
Beacon names are labels, **not identities**. mDNS-only entries stay present while Bonjour retains the service’s TTL; manual
IP remains available when multicast is blocked.
Beacons contain no PIN. Broadcast/multicast may be blocked by routers, hotspots,
firewalls and guest networks. Discovery is not guaranteed to complete in 1 s.

## Backpressure / security

Sender caps outstanding renderer→main requests and pending socket bytes. A
congested session stops instead of replaying a growing backlog. There is no
UDP loss repair, adaptive bitrate, or arbitrary command execution. See
[SECURITY.md](../SECURITY.md): the v1 transport is unencrypted and intended for
trusted private networks only.

Golden frame example: type-3 IDR-like payload `00 00 00 01 65`, PTS 1,000,000:

```text
4c 43 01 03 00 00 00 05 00 00 00 00 00 0f 42 40 00 00 00 01 65
```

Node protocol tests exercise byte order, fragmentation at every split boundary,
coalescing, oversized payloads, bad magic/version/type/timestamps and address
validation. Android JVM tests cover the matching frame reader and PIN throttling.
