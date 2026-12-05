package com.lancast.tv.server

import java.io.DataInputStream
import java.io.DataOutputStream

object WireProtocol {
    const val MAX_PAYLOAD = 2 * 1024 * 1024
    data class Packet(val type: Int, val timestampUs: Long, val data: ByteArray)
    fun read(input: DataInputStream): Packet {
        require(input.readUnsignedShort() == 0x4c43) { "Not a LanCast stream" }
        require(input.readUnsignedByte() == 1) { "Unsupported protocol version" }
        val type = input.readUnsignedByte()
        val length = input.readInt()
        val timestamp = input.readLong()
        require(type in 1..5 && length in 0..MAX_PAYLOAD && timestamp >= 0) { "Invalid packet" }
        return Packet(type, timestamp, ByteArray(length).also { input.readFully(it) })
    }
    fun write(output: DataOutputStream, type: Int, text: String) {
        val data = text.toByteArray(Charsets.UTF_8)
        output.writeShort(0x4c43); output.writeByte(1); output.writeByte(type)
        output.writeInt(data.size); output.writeLong(0); output.write(data); output.flush()
    }
}
