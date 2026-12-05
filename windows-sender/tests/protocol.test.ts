import test from 'node:test';
import assert from 'node:assert/strict';
import { encodePacket, isLocalIPv4, MAX_PAYLOAD, PacketReader } from '../electron/protocol';
test('wire layout matches Android DataInputStream big endian header', () => {
  const bytes = encodePacket(3, Uint8Array.from([0, 0, 0, 1, 0x65]), 1_000_000);
  assert.equal(bytes.subarray(0, 16).toString('hex'), '4c4301030000000500000000000f4240');
});
test('handles fragmented and coalesced TCP packets', () => {
  const reader = new PacketReader();
  const one = encodePacket(1, Buffer.from('{"accepted":true}'));
  const two = encodePacket(4, Buffer.alloc(3840), 20_000);
  assert.deepEqual(reader.push(one.subarray(0, 5)), []);
  const frames = reader.push(Buffer.concat([one.subarray(5), two]));
  assert.equal(frames.length, 2); assert.equal(frames[0].type, 1); assert.equal(frames[1].timestampUs, 20_000);
});
test('rejects oversized lengths before allocating payload', () => {
  const bytes = encodePacket(3, Buffer.alloc(0)); bytes.writeUInt32BE(MAX_PAYLOAD + 1, 4);
  assert.throws(() => new PacketReader().push(bytes), /too large/);
});
test('rejects magic, versions, packet types and invalid timestamps', () => {
  for (const index of [0, 2, 3]) {
    const bytes = encodePacket(1, Buffer.alloc(0)); bytes[index] = 99;
    assert.throws(() => new PacketReader().push(bytes));
  }
  assert.throws(() => encodePacket(3, Buffer.alloc(0), -1));
  assert.throws(() => encodePacket(3, Buffer.alloc(0), NaN));
  assert.throws(() => encodePacket(8, Buffer.alloc(0)));
});
test('permits private LAN IPv4 but never hostnames, public IPs or shell text', () => {
  ['192.168.1.45', '10.0.0.1', '172.16.2.1', '172.31.0.1', '127.0.0.1', '169.254.1.1'].forEach(host => assert.ok(isLocalIPv4(host)));
  ['8.8.8.8', '192.168.1.256', 'localhost', '172.32.0.1', '192.168.1.5:8989', '1.2.3', '10.0.0.1;calc.exe', 'https://example.com'].forEach(host => assert.ok(!isLocalIPv4(host)));
});
test('every possible two-part fragmentation boundary is accepted', () => {
  const packet = encodePacket(3, Buffer.alloc(100, 0x65), 1234);
  for (let split = 1; split < packet.length; split++) {
    const reader = new PacketReader();
    assert.deepEqual(reader.push(packet.subarray(0, split)), []);
    assert.equal(reader.push(packet.subarray(split))[0].timestampUs, 1234);
  }
});
