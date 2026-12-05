package com.lancast.tv.ui

import android.view.Surface
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

@Composable fun CastSurfaceScreen(
    video: Boolean, aspect: Float, stats: String, muted: Boolean,
    attach: (Surface?) -> Unit, mute: () -> Unit, disconnect: () -> Unit
) {
    var hud by remember { mutableStateOf(true) }
    var mode by remember { mutableStateOf(0) }
    val surfaceFocus = remember { FocusRequester() }
    val controlsFocus = remember { FocusRequester() }
    LaunchedEffect(hud) { if (hud) controlsFocus.requestFocus() else surfaceFocus.requestFocus() }
    Box(Modifier.fillMaxSize().background(Color.Black).focusRequester(surfaceFocus).onPreviewKeyEvent {
        if (it.type == KeyEventType.KeyUp && (it.key == Key.DirectionCenter || it.key == Key.Enter) && !hud) {
            hud = true; true
        } else if (it.type == KeyEventType.KeyUp && it.key == Key.Back) { hud = !hud; true } else false
    }.focusable()) {
        if (video) {
            val surfaceModifier = when (mode) {
                1 -> Modifier.fillMaxSize()
                2 -> Modifier.aspectRatio(16f / 9f)
                else -> Modifier.aspectRatio(aspect.coerceIn(0.5f, 4f))
            }
            AndroidView(factory = { context -> SurfaceView(context).apply {
                holder.addCallback(object : SurfaceHolder.Callback {
                    override fun surfaceCreated(holder: SurfaceHolder) { attach(holder.surface) }
                    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) { attach(holder.surface) }
                    override fun surfaceDestroyed(holder: SurfaceHolder) { attach(null) }
                })
            } }, modifier = surfaceModifier.align(Alignment.Center))
        } else Text("♫  Audio casting", color = Color.White, modifier = Modifier.align(Alignment.Center))
        if (hud) Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color(0xDD111215)).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            Text(stats, color = Color.White)
            Button(onClick = mute, modifier = Modifier.focusRequester(controlsFocus)) { Text(if (muted) "Unmute" else "Mute") }
            Button(onClick = { mode = (mode + 1) % 3 }) { Text(listOf("Fit", "Stretch", "Force 16:9")[mode]) }
            Button(onClick = { hud = false }) { Text("Hide controls") }
            Button(onClick = disconnect) { Text("Disconnect") }
        }
    }
}
