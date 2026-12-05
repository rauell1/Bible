package com.lancast.tv.server

import org.json.JSONObject
import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

class CastReceiverServer(
    private val pins: PairingPinManager,
    private val status: (Boolean, String) -> Unit,
    private val configure: (JSONObject) -> Unit,
    private val packet: (WireProtocol.Packet) -> Unit,
    private val ended: () -> Unit
) : AutoCloseable {
    private val workers = Executors.newFixedThreadPool(2)
    private val busy = AtomicBoolean(false)
    @Volatile private var running = true
    @Volatile private var active: Socket? = null
    private val listener = ServerSocket().apply { reuseAddress = true; bind(InetSocketAddress(8989)) }
    fun start() {
        workers.execute {
            while (running) {
                try {
                    val socket = listener.accept()
                    if (!busy.compareAndSet(false, true)) socket.close()
                    else { active = socket; workers.execute { serve(socket) } }
                } catch (e: Exception) { if (running) status(false, e.message ?: "Network error") }
            }
        }
    }
    fun connectUsb() {
        if (!busy.compareAndSet(false, true)) return
        workers.execute {
            try {
                val socket = Socket()
                active = socket
                socket.connect(InetSocketAddress("127.0.0.1", 8989), 5000)
                serve(socket)
            } catch (e: Exception) { active?.close(); active = null; busy.set(false); status(false, "USB: ${e.message}") }
        }
    }
    private fun serve(socket: Socket) {
        var authenticated = false
        var terminalMessage = "Sender disconnected. Waiting for Windows sender…"
        try {
            socket.use {
                it.tcpNoDelay = true; it.soTimeout = 10_000
                val input = DataInputStream(it.getInputStream())
                val output = DataOutputStream(it.getOutputStream())
                val hello = WireProtocol.read(input)
                require(hello.type == 1 && hello.data.size <= 1024) { "Pairing required" }
                val request = JSONObject(String(hello.data, Charsets.UTF_8))
                authenticated = pins.verify(it.inetAddress.hostAddress ?: "usb", request.optString("pin"))
                WireProtocol.write(output, 1, JSONObject().put("accepted", authenticated).toString())
                require(authenticated) { "Incorrect PIN or too many attempts; wait 60 seconds" }
                status(true, "Connected to ${request.optString("name", "Windows")}")
                var configured = false
                while (running) {
                    val frame = WireProtocol.read(input)
                    when (frame.type) {
                        2 -> {
                            require(!configured && frame.data.size < 4096) { "Unexpected stream configuration" }
                            configure(JSONObject(String(frame.data, Charsets.UTF_8))); configured = true
                        }
                        3, 4 -> { require(configured) { "Configure stream first" }; packet(frame) }
                        5 -> require(frame.data.isEmpty()) { "Invalid heartbeat" }
                        else -> error("Unexpected packet")
                    }
                }
            }
        } catch (e: Exception) {
            terminalMessage = e.message ?: "Sender disconnected"
        } finally {
            if (authenticated) { pins.rotate(); ended() }
            active = null; busy.set(false)
            if (running) status(false, terminalMessage)
        }
    }
    fun disconnect() { runCatching { active?.close() } }
    override fun close() {
        running = false; disconnect(); listener.close(); workers.shutdownNow()
    }
}
