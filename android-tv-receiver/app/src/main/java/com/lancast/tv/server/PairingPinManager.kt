package com.lancast.tv.server

import java.security.MessageDigest
import java.security.SecureRandom

class PairingPinManager {
    @Volatile var pin: String = generate()
        private set
    private val attempts = mutableMapOf<String, Pair<Int, Long>>()
    private fun generate() = (SecureRandom().nextInt(9000) + 1000).toString()
    @Synchronized fun verify(peer: String, candidate: String, now: Long = System.currentTimeMillis()): Boolean {
        val prior = attempts[peer]?.takeIf { now - it.second < 60_000 } ?: (0 to now)
        if (prior.first >= 5) return false
        val valid = MessageDigest.isEqual(pin.toByteArray(), candidate.toByteArray())
        if (attempts.size > 256) attempts.clear()
        if (valid) attempts.remove(peer) else attempts[peer] = prior.first + 1 to prior.second
        return valid
    }
    @Synchronized fun rotate() { pin = generate() }
}
