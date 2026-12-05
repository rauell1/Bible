import dgram from 'node:dgram';
import { Bonjour } from 'bonjour-service';
import { isLocalIPv4 } from './protocol';
export interface Device { id: string; name: string; host: string; port: number; via: string; lastSeen: number }
export class Discovery {
  private closed = false;
  private devices = new Map<string, Device>();
  private udp = dgram.createSocket({ type: 'udp4', reuseAddr: true });
  private bonjour = new Bonjour();
  private browser = this.bonjour.find({ type: 'lancast' });
  private timer: NodeJS.Timeout;
  constructor(private changed: (devices: Device[]) => void, private warning: (message: string) => void) {
    this.udp.on('error', e => warning(`UDP discovery: ${e.message}. Use a manual IP address.`));
    this.udp.on('message', (message, remote) => {
      if (message.length > 2048) return;
      try {
        const info = JSON.parse(message.toString());
        if (info.app === 'LanCast' && info.version === 1 && info.port === 8989) this.add(remote.address, String(info.name).slice(0, 80), 'Wi-Fi');
      } catch { /* Ignore unrelated LAN datagrams. */ }
    });
    this.udp.bind(8988, '0.0.0.0');
    this.browser.on('up', service => {
      if (service.port !== 8989) return;
      service.addresses?.filter(isLocalIPv4).forEach(host => this.add(host, service.name, 'mDNS'));
    });
    this.timer = setInterval(() => {
      // Bonjour maintains TTLs; keep live mDNS entries even when UDP beacons are blocked.
      for (const service of this.browser.services) {
        if (service.port === 8989) service.addresses?.filter(isLocalIPv4).forEach(host => this.add(host, service.name, 'mDNS', false));
      }
      const now = Date.now();
      for (const [key, value] of this.devices) if (now - value.lastSeen > 6500) this.devices.delete(key);
      this.changed([...this.devices.values()]);
    }, 1500);
  }
  private add(host: string, name: string, via: string, notify = true) {
    if (!isLocalIPv4(host)) return;
    if (this.devices.size >= 64 && !this.devices.has(host)) return;
    this.devices.set(host, { id: host, host, name, port: 8989, via, lastSeen: Date.now() });
    if (notify) this.changed([...this.devices.values()]);
  }
  refresh() { this.browser.update(); this.changed([...this.devices.values()]); }
  close() { if (this.closed) return; this.closed = true; clearInterval(this.timer); this.browser.stop(); this.bonjour.destroy(); this.udp.close(); }
}
