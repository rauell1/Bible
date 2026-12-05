package com.lancast.tv.decoder

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaFormat
import android.os.Build
import android.view.Surface
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class HardwareVideoDecoder(private val audioPositionUs: () -> Long?, private val failure: (String) -> Unit) : AutoCloseable {
    private var codec: MediaCodec? = null
    private var surface: Surface? = null
    private var width = 1280
    private var height = 720
    private var configured = false
    private var basePts = -1L
    private var baseNs = 0L
    @Volatile var frames = 0L
        private set
    private val drain = Executors.newSingleThreadScheduledExecutor()
    init { drain.scheduleWithFixedDelay({
        runCatching { drainOutput() }.onFailure { failure("Decoder: ${it.message}") }
    }, 0, 5, TimeUnit.MILLISECONDS) }
    @Synchronized fun attach(value: Surface?) {
        releaseCodec(); surface = value
        if (value != null && configured) startCodec()
    }
    @Synchronized fun configure(w: Int, h: Int) {
        require(w in 2..1920 && h in 2..1080) { "Resolution exceeds 1080p" }
        releaseCodec(); width = w; height = h; configured = true
        if (surface != null) startCodec()
    }
    private fun startCodec() {
        val candidates = MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.filter {
            !it.isEncoder && it.supportedTypes.any { type -> type.equals("video/avc", true) }
        }
        val preferred = candidates.firstOrNull {
            if (Build.VERSION.SDK_INT >= 29) it.isHardwareAccelerated
            else !it.name.startsWith("OMX.google.") && !it.name.startsWith("c2.android.")
        } ?: candidates.firstOrNull() ?: error("No H.264 decoder on this TV")
        val decoder = MediaCodec.createByCodecName(preferred.name)
        try {
            val format = MediaFormat.createVideoFormat("video/avc", width, height)
            format.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 2 * 1024 * 1024)
            if (Build.VERSION.SDK_INT >= 30 && preferred.getCapabilitiesForType("video/avc")
                    .isFeatureSupported(MediaCodecInfo.CodecCapabilities.FEATURE_LowLatency)) format.setInteger("low-latency", 1)
            decoder.configure(format, surface, null, 0); decoder.start(); codec = decoder
        } catch (e: Exception) { decoder.release(); throw e }
    }
    @Synchronized fun offer(data: ByteArray, pts: Long) {
        val decoder = codec ?: return
        val index = decoder.dequeueInputBuffer(5_000)
        if (index < 0) return
        val buffer = decoder.getInputBuffer(index) ?: error("Missing codec input")
        require(data.size <= buffer.capacity()) { "Video frame too large" }
        buffer.clear(); buffer.put(data)
        decoder.queueInputBuffer(index, 0, data.size, pts, 0)
    }
    @Synchronized private fun drainOutput() {
        val decoder = codec ?: return
        val info = MediaCodec.BufferInfo()
        while (true) {
            val index = decoder.dequeueOutputBuffer(info, 0)
            if (index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) continue
            if (index < 0) break
            if (basePts < 0) { basePts = info.presentationTimeUs; baseNs = System.nanoTime() }
            val now = System.nanoTime()
            val audioPts = audioPositionUs()
            val due = if (audioPts != null) now + (info.presentationTimeUs - audioPts) * 1000
                else baseNs + (info.presentationTimeUs - basePts) * 1000
            // Late frames are dropped instead of accumulating seconds of lag.
            if (now - due > 150_000_000) decoder.releaseOutputBuffer(index, false)
            else { decoder.releaseOutputBuffer(index, maxOf(now, minOf(due, now + 80_000_000))); frames++ }
        }
    }
    private fun releaseCodec() {
        codec?.let { runCatching { it.stop() }; it.release() }; codec = null
        basePts = -1; frames = 0
    }
    @Synchronized fun stop() { configured = false; releaseCodec() }
    @Synchronized override fun close() { drain.shutdownNow(); releaseCodec() }
}
