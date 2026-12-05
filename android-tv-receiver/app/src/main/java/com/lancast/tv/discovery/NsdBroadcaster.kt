package com.lancast.tv.discovery

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Build
import org.json.JSONObject
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface
import java.util.Collections
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class NsdBroadcaster(context: Context) : AutoCloseable {
    private val nsd = context.getSystemService(Context.NSD_SERVICE) as NsdManager
    private val timer = Executors.newSingleThreadScheduledExecutor()
    private val socket = DatagramSocket().apply { broadcast = true }
    @Volatile private var closed = false
    private var registered = false
    private val listener = object : NsdManager.RegistrationListener {
        override fun onServiceRegistered(info: NsdServiceInfo) {
            registered = true
            if (closed) runCatching { nsd.unregisterService(this) }
        }
        override fun onRegistrationFailed(info: NsdServiceInfo, code: Int) { android.util.Log.w("LanCast", "NSD registration failed: $code; UDP/manual discovery remains available") }
        override fun onServiceUnregistered(info: NsdServiceInfo) { registered = false }
        override fun onUnregistrationFailed(info: NsdServiceInfo, code: Int) { android.util.Log.w("LanCast", "NSD cleanup failed: $code") }
    }
    fun start() {
        runCatching { nsd.registerService(NsdServiceInfo().apply {
            serviceName = "LanCast ${Build.MODEL}"; serviceType = "_lancast._tcp."; port = 8989
        }, NsdManager.PROTOCOL_DNS_SD, listener) }
        timer.scheduleWithFixedDelay({ runCatching {
            val bytes = JSONObject().put("app", "LanCast").put("version", 1)
                .put("name", Build.MODEL).put("port", 8989).toString().toByteArray()
            val destinations = mutableSetOf(InetAddress.getByName("255.255.255.255"))
            Collections.list(NetworkInterface.getNetworkInterfaces()).forEach { network ->
                network.interfaceAddresses.mapNotNullTo(destinations) { it.broadcast }
            }
            destinations.forEach { address -> socket.send(DatagramPacket(bytes, bytes.size, address, 8988)) }
        } }, 0, 1, TimeUnit.SECONDS)
    }
    override fun close() {
        closed = true
        timer.shutdownNow(); socket.close()
        if (registered) runCatching { nsd.unregisterService(listener) }
    }
    companion object {
        fun addresses(): String = runCatching {
            Collections.list(NetworkInterface.getNetworkInterfaces()).flatMap { Collections.list(it.inetAddresses) }
                .filter { it is Inet4Address && !it.isLoopbackAddress && it.isSiteLocalAddress }
                .joinToString(" / ") { it.hostAddress ?: "" }.ifEmpty { "No LAN address" }
        }.getOrDefault("Network unavailable")
    }
}
