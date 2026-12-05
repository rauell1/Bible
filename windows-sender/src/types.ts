export interface Device { id: string; name: string; host: string; port: number; via: string; lastSeen: number }
export interface Source { id: string; name: string; thumbnail: string; kind: 'screen' | 'window' }
export interface Settings { resolution: 1080 | 720 | 540; fps: 30 | 60; bitrate: number; lowLatency: boolean; audio: boolean; audioOnly: boolean }
export interface StreamConfig { video: boolean; audio: boolean; width: number; height: number; sampleRate: number; channels: number }
export interface Bridge {
  sources(): Promise<Source[]>;
  scan(): Promise<void>;
  connect(options: { host: string; pin: string; sourceId: string; usbSerial?: string }): Promise<void>;
  configure(config: StreamConfig): Promise<void>;
  send(type: number, data: Uint8Array, timestampUs: number): Promise<void>;
  disconnect(): Promise<void>;
  usbDevices(): Promise<string[]>;
  chooseAdb(): Promise<string>;
  installApk(serial: string): Promise<string>;
  project(): Promise<void>;
  onDevices(callback: (devices: Device[]) => void): () => void;
  onStatus(callback: (message: string) => void): () => void;
}
declare global { interface Window { lancast?: Bridge } }
