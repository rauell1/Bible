/* 20 ms, little-endian signed 16-bit PCM stereo. No recording or persistent buffer. */
class LanCastPcm extends AudioWorkletProcessor {
  constructor() { super(); this.buffer = new ArrayBuffer(960 * 4); this.view = new DataView(this.buffer); this.offset = 0; this.samples = 0; }
  process(inputs) {
    const channels = inputs[0];
    if (!channels || !channels[0]) return true;
    for (let i = 0; i < channels[0].length; i++) {
      for (let c = 0; c < 2; c++) {
        const value = Math.max(-1, Math.min(1, (channels[c] || channels[0])[i]));
        this.view.setInt16(this.offset, Math.round(value * (value < 0 ? 32768 : 32767)), true); this.offset += 2;
      }
      this.samples++;
      if (this.offset === this.buffer.byteLength) {
        this.port.postMessage({ pcm: this.buffer, timestampUs: Math.round((this.samples - 960) / sampleRate * 1000000) }, [this.buffer]);
        this.buffer = new ArrayBuffer(960 * 4); this.view = new DataView(this.buffer); this.offset = 0;
      }
    }
    return true;
  }
}
registerProcessor('lancast-pcm', LanCastPcm);
