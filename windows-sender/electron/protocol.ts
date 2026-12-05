export const MAX_PAYLOAD = 2 * 1024 * 1024;
export function encodePacket(type: number, data: Uint8Array, timestampUs = 0): Buffer {
  if (!Number.isInteger(type) || type < 1 || type > 5 || data.byteLength > MAX_PAYLOAD || !Number.isSafeInteger(timestampUs) || timestampUs < 0) throw new Error('Invalid packet');
  const header = Buffer.alloc(16);
  header.writeUInt16BE(0x4c43); header[2] = 1; header[3] = type;
  header.writeUInt32BE(data.byteLength, 4); header.writeBigUInt64BE(BigInt(timestampUs), 8);
  return Buffer.concat([header, data]);
}
export class PacketReader {
  private buffer: Buffer = Buffer.alloc(0);
  push(chunk: Buffer): { type: number; data: Buffer; timestampUs: number }[] {
    this.buffer = Buffer.concat([this.buffer, chunk]);
    const packets = [];
    while (this.buffer.length >= 16) {
      if (this.buffer.readUInt16BE() !== 0x4c43 || this.buffer[2] !== 1 || this.buffer[3] < 1 || this.buffer[3] > 5) throw new Error('Invalid LanCast header');
      const length = this.buffer.readUInt32BE(4);
      if (length > MAX_PAYLOAD) throw new Error('Packet too large');
      if (this.buffer.length < 16 + length) break;
      const timestampUs = Number(this.buffer.readBigUInt64BE(8));
      if (!Number.isSafeInteger(timestampUs)) throw new Error('Invalid timestamp');
      packets.push({ type: this.buffer[3], data: this.buffer.subarray(16, 16 + length), timestampUs });
      this.buffer = this.buffer.subarray(16 + length);
    }
    if (this.buffer.length > MAX_PAYLOAD + 16) throw new Error('Receive buffer overflow');
    return packets;
  }
}
export function isLocalIPv4(value: string): boolean {
  if (typeof value !== 'string') return false;
  const octets = value.split('.');
  if (octets.length !== 4 || octets.some(x => !/^\d{1,3}$/.test(x) || +x > 255)) return false;
  const [a, b] = octets.map(Number);
  return a === 10 || a === 127 || (a === 192 && b === 168) || (a === 172 && b >= 16 && b <= 31) || (a === 169 && b === 254);
}
