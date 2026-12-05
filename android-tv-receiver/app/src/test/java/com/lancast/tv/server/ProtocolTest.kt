package com.lancast.tv.server

import org.junit.Assert.*
import org.junit.Test
import java.io.*

class ProtocolTest {
    @Test fun roundtrip() {
        val bytes = ByteArrayOutputStream()
        WireProtocol.write(DataOutputStream(bytes), 1, "hello")
        val frame = WireProtocol.read(DataInputStream(ByteArrayInputStream(bytes.toByteArray())))
        assertEquals(1, frame.type); assertEquals("hello", String(frame.data)); assertEquals(0L, frame.timestampUs)
    }
    @Test(expected = IllegalArgumentException::class) fun rejectsOversizedPayload() {
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).apply { writeShort(0x4c43); writeByte(1); writeByte(3); writeInt(Int.MAX_VALUE); writeLong(0) }
        WireProtocol.read(DataInputStream(ByteArrayInputStream(bytes.toByteArray())))
    }
    @Test fun throttlesAndRotates() {
        val manager = PairingPinManager()
        repeat(5) { assertFalse(manager.verify("peer", "wrong", 0)) }
        assertFalse(manager.verify("peer", manager.pin, 100))
        assertTrue(manager.verify("peer", manager.pin, 60_001))
        manager.rotate(); assertTrue(manager.pin.matches(Regex("[0-9]{4}")))
    }
}
