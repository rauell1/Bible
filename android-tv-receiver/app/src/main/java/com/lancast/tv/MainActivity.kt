package com.lancast.tv

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import com.lancast.tv.decoder.*
import com.lancast.tv.discovery.NsdBroadcaster
import com.lancast.tv.server.*
import com.lancast.tv.ui.*
import com.lancast.tv.updater.TvGitHubUpdater
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

class MainActivity : ComponentActivity() {
    private val pins = PairingPinManager()
    private lateinit var server: CastReceiverServer
    private lateinit var discovery: NsdBroadcaster
    private lateinit var video: HardwareVideoDecoder
    private val audio = AudioStreamPlayer()
    private lateinit var updater: TvGitHubUpdater
    private val timer = Executors.newSingleThreadScheduledExecutor()
    private var connected by mutableStateOf(false)
    private var hasVideo by mutableStateOf(true)
    private var aspect by mutableStateOf(16f / 9f)
    private var status by mutableStateOf("Waiting for Windows sender…")
    private var update by mutableStateOf("")
    private var stats by mutableStateOf("Connecting…")
    private var pin by mutableStateOf(pins.pin)
    private var ip by mutableStateOf("")
    private var muted by mutableStateOf(false)
    private val received = AtomicLong()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        video = HardwareVideoDecoder({ audio.positionUs() }) { message -> runOnUiThread { status = message }; if (::server.isInitialized) server.disconnect() }
        updater = TvGitHubUpdater(this) { message -> runOnUiThread { update = message } }
        try {
            server = CastReceiverServer(pins, { active, message -> runOnUiThread {
                connected = active; status = message; pin = pins.pin
            } }, { config ->
                val v = config.optBoolean("video", true)
                if (v) video.configure(config.getInt("width"), config.getInt("height"))
                if (config.optBoolean("audio", false)) {
                    require(config.optInt("sampleRate") == 48000 && config.optInt("channels") == 2) { "Unsupported audio format" }
                    audio.start()
                }
                runOnUiThread { hasVideo = v; aspect = config.optInt("width", 1280).toFloat() / config.optInt("height", 720).coerceAtLeast(1) }
            }, { frame ->
                received.addAndGet(frame.data.size.toLong())
                if (frame.type == 3) video.offer(frame.data, frame.timestampUs) else audio.write(frame.data, frame.timestampUs)
            }, { video.stop(); audio.close() })
            server.start()
            discovery = NsdBroadcaster(this).also { it.start() }
        } catch (e: Exception) { status = "Cannot start receiver: ${e.message}" }
        var lastFrames = 0L
        timer.scheduleWithFixedDelay({
            val frames = video.frames; val count = (frames - lastFrames).coerceAtLeast(0); lastFrames = frames
            val mbps = received.getAndSet(0) * 8 / 1_000_000.0
            val addresses = NsdBroadcaster.addresses()
            runOnUiThread { stats = "$count FPS  ·  ${"%.1f".format(mbps)} Mbps"; ip = addresses; pin = pins.pin }
        }, 0, 1, TimeUnit.SECONDS)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                if (connected) CastSurfaceScreen(hasVideo, aspect, stats, muted,
                    { surface -> runCatching { video.attach(surface) }.onFailure { status = it.message ?: "Surface error"; server.disconnect() } },
                    { muted = !muted; audio.muted = muted }, { server.disconnect() })
                else StandbyScreen(ip, pin, status, update) { updater.check() }
            }
        }
        handleUsb(intent)
    }
    private fun handleUsb(intent: Intent?) {
        if (intent?.getBooleanExtra("usb", false) == true && ::server.isInitialized) {
            hasVideo = true; server.connectUsb(); intent.removeExtra("usb")
        }
    }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); handleUsb(intent) }
    override fun onDestroy() {
        timer.shutdownNow()
        if (::server.isInitialized) server.close()
        if (::discovery.isInitialized) discovery.close()
        if (::updater.isInitialized) updater.close()
        video.close(); audio.close(); super.onDestroy()
    }
}
