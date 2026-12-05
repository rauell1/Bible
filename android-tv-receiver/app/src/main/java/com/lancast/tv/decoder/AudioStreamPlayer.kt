package com.lancast.tv.decoder

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build

/** PCM s16le stereo, 48 kHz. No optional codec assumptions on old TV firmware. */
class AudioStreamPlayer : AutoCloseable {
    private var track: AudioTrack? = null
    private var firstPts = -1L
    private var wraps = 0L
    private var lastHead = 0L
    var muted = false
        @Synchronized set(value) { field = value; track?.setVolume(if (value) 0f else 1f) }
    @Synchronized fun start() {
        close()
        val minimum = AudioTrack.getMinBufferSize(48000, AudioFormat.CHANNEL_OUT_STEREO, AudioFormat.ENCODING_PCM_16BIT)
        require(minimum > 0) { "48 kHz stereo audio unsupported" }
        val bytes = maxOf(minimum, 48000 * 4 / 10)
        track = if (Build.VERSION.SDK_INT >= 23) {
            AudioTrack.Builder().setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE).build())
                .setAudioFormat(AudioFormat.Builder().setSampleRate(48000).setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT).build())
                .setBufferSizeInBytes(bytes).setTransferMode(AudioTrack.MODE_STREAM).build()
        } else {
            @Suppress("DEPRECATION")
            AudioTrack(AudioManager.STREAM_MUSIC, 48000, AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT, bytes, AudioTrack.MODE_STREAM)
        }
        check(track?.state == AudioTrack.STATE_INITIALIZED) { "Audio output unavailable" }
        track?.setVolume(if (muted) 0f else 1f); track?.play()
    }
    @Synchronized fun write(data: ByteArray, pts: Long) {
        require(data.size % 4 == 0 && data.size <= 192_000) { "Invalid PCM frame" }
        val output = track ?: return
        if (firstPts < 0) firstPts = pts
        var offset = 0
        while (offset < data.size) {
            val count = output.write(data, offset, data.size - offset)
            check(count > 0) { "Audio device write failed" }; offset += count
        }
    }
    @Synchronized fun positionUs(): Long? {
        val output = track ?: return null
        if (firstPts < 0) return null
        val head = output.playbackHeadPosition.toLong() and 0xffffffffL
        if (head < lastHead) wraps++
        lastHead = head
        return firstPts + ((wraps shl 32) + head) * 1_000_000 / 48000
    }
    @Synchronized override fun close() {
        track?.let { runCatching { it.pause(); it.flush() }; it.release() }; track = null; firstPts = -1; wraps = 0; lastHead = 0
    }
}
