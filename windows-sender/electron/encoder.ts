import type { Bridge, Settings } from '../src/types';
export interface StreamStats { fps: number; mbps: number; encoder: string; dropped: number }
export class CaptureEncoder {
  private stream?: MediaStream;
  private encoder?: VideoEncoder;
  private context?: AudioContext;
  private audioNode?: AudioWorkletNode;
  private video?: HTMLVideoElement;
  private stopped = false;
  private interval?: ReturnType<typeof setInterval>;
  private callback = 0;
  private pending = 0;
  private frames = 0;
  private bytes = 0;
  private dropped = 0;
  private onFailure: (error: Error) => void;
  constructor(private bridge: Bridge, onFailure: (error: Error) => void) { this.onFailure = onFailure; }
  private send(type: number, bytes: Uint8Array, pts: number) {
    if (this.stopped) return;
    if (this.pending > 12) { this.fail(new Error('Sender is overloaded. Try 720p at 30 FPS.')); return; }
    this.pending++; this.bytes += bytes.length;
    void this.bridge.send(type, bytes, Math.max(0, Math.round(pts))).catch(error => this.fail(error)).finally(() => this.pending--);
  }
  private fail(error: Error) {
    if (!this.stopped) { this.stop(); this.onFailure(error); }
  }
  async start(settings: Settings, onStats: (stats: StreamStats) => void) {
    const width = settings.resolution === 1080 ? 1920 : settings.resolution === 720 ? 1280 : 960;
    const height = settings.resolution;
    let encoding = 'Audio only';
    try {
      this.stream = await navigator.mediaDevices.getDisplayMedia({ video: { frameRate: settings.fps }, audio: settings.audio || settings.audioOnly });
      if (this.stopped) { this.stream.getTracks().forEach(track => track.stop()); throw new Error('Capture cancelled'); }
      const hasAudio = this.stream.getAudioTracks().length > 0 && (settings.audio || settings.audioOnly);
      if ((settings.audio || settings.audioOnly) && !hasAudio) throw new Error('Windows loopback audio is unavailable. Disable system audio or select a display.');
      await this.bridge.configure({ video: !settings.audioOnly, audio: hasAudio, width, height, sampleRate: 48000, channels: 2 });
      const origin = performance.now();
      this.stream.getVideoTracks()[0]?.addEventListener('ended', () => this.fail(new Error('Screen sharing ended')));
      if (!settings.audioOnly) {
        if (!('VideoEncoder' in window)) throw new Error('This runtime does not support H.264 WebCodecs. Use the Windows desktop build.');
        let chosen: VideoEncoderConfig | undefined;
        for (const acceleration of ['prefer-hardware', 'prefer-software'] as const) {
          const config: VideoEncoderConfig = {
            codec: 'avc1.42e02a', width, height, bitrate: settings.bitrate * 1_000_000, framerate: settings.fps,
            latencyMode: settings.lowLatency ? 'realtime' : 'quality', hardwareAcceleration: acceleration,
            bitrateMode: 'variable', avc: { format: 'annexb' }
          };
          if ((await VideoEncoder.isConfigSupported(config)).supported) { chosen = config; encoding = acceleration === 'prefer-hardware' ? 'H.264 · hardware preferred' : 'H.264 · software preferred'; break; }
        }
        if (!chosen) throw new Error('No compatible H.264 encoder. Update your graphics driver or use a lower resolution.');
        this.encoder = new VideoEncoder({
          output: chunk => { const data = new Uint8Array(chunk.byteLength); chunk.copyTo(data); this.send(3, data, chunk.timestamp); this.frames++; },
          error: error => this.fail(error)
        });
        this.encoder.configure(chosen);
        const element = document.createElement('video'); this.video = element;
        element.muted = true; element.srcObject = this.stream; await element.play();
        const canvas = new OffscreenCanvas(width, height);
        const context = canvas.getContext('2d', { alpha: false });
        if (!context) throw new Error('Cannot initialize capture canvas');
        let encoded = 0; let last = -Infinity;
        const frame = () => {
          if (this.stopped) return;
          const now = performance.now();
          if (now - last >= 1000 / settings.fps - 2) {
            last = now;
            if (this.encoder?.state === 'configured' && this.encoder.encodeQueueSize < 3) {
              context.fillStyle = '#000'; context.fillRect(0, 0, width, height);
              const scale = Math.min(width / element.videoWidth, height / element.videoHeight);
              const w = element.videoWidth * scale, h = element.videoHeight * scale;
              context.drawImage(element, (width - w) / 2, (height - h) / 2, w, h);
              const image = new VideoFrame(canvas, { timestamp: Math.round((now - origin) * 1000) });
              this.encoder.encode(image, { keyFrame: encoded++ % settings.fps === 0 }); image.close();
            } else this.dropped++;
          }
          this.callback = element.requestVideoFrameCallback(frame);
        };
        this.callback = element.requestVideoFrameCallback(frame);
      }
      if (hasAudio) {
        this.context = new AudioContext({ sampleRate: 48000, latencyHint: 'interactive' });
        await this.context.audioWorklet.addModule(new URL('pcm-worklet.js', document.baseURI).href);
        if (this.stopped) throw new Error('Capture cancelled');
        const audioStream = new MediaStream(this.stream.getAudioTracks());
        const source = this.context.createMediaStreamSource(audioStream);
        this.audioNode = new AudioWorkletNode(this.context, 'lancast-pcm', { numberOfInputs: 1, numberOfOutputs: 1, outputChannelCount: [2], channelCount: 2, channelCountMode: 'explicit' });
        const audioOrigin = performance.now() - origin;
        this.audioNode.port.onmessage = event => this.send(4, new Uint8Array(event.data.pcm), audioOrigin * 1000 + event.data.timestampUs);
        source.connect(this.audioNode);
        const silent = this.context.createGain(); silent.gain.value = 0;
        this.audioNode.connect(silent).connect(this.context.destination);
        await this.context.resume();
      }
      this.interval = setInterval(() => {
        onStats({ fps: this.frames, mbps: this.bytes * 8 / 1_000_000, encoder: encoding, dropped: this.dropped });
        this.frames = 0; this.bytes = 0;
      }, 1000);
    } catch (error) { this.stop(); throw error; }
  }
  stop() {
    this.stopped = true;
    clearInterval(this.interval);
    if (this.video) { this.video.cancelVideoFrameCallback(this.callback); this.video.pause(); this.video.srcObject = null; }
    this.stream?.getTracks().forEach(track => track.stop());
    if (this.encoder && this.encoder.state !== 'closed') this.encoder.close();
    this.audioNode?.disconnect();
    if (this.context && this.context.state !== 'closed') void this.context.close();
  }
}
