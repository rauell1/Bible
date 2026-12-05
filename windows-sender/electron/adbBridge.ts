import { execFile } from 'node:child_process';
import { promisify } from 'node:util';
const exec = promisify(execFile);
export class AdbBridge {
  path = 'adb';
  private serial?: string;
  private async run(args: string[]) {
    const result = await exec(this.path, args, { windowsHide: true, timeout: 30_000, maxBuffer: 1024 * 1024 });
    return result.stdout.trim();
  }
  async devices() {
    const output = await this.run(['devices']);
    return output.split(/\r?\n/).slice(1).filter(line => /\sdevice$/.test(line)).map(line => line.split(/\s/)[0]);
  }
  async connect(serial: string) {
    if (!(await this.devices()).includes(serial)) throw new Error('USB device not authorized. Accept the debugging prompt on the TV.');
    this.serial = serial;
    await this.run(['-s', serial, 'reverse', 'tcp:8989', 'tcp:8989']);
    await this.run(['-s', serial, 'shell', 'am', 'start', '-n', 'com.lancast.tv/.MainActivity', '--ez', 'usb', 'true']);
  }
  async disconnect() {
    if (!this.serial) return;
    const serial = this.serial; this.serial = undefined;
    await this.run(['-s', serial, 'reverse', '--remove', 'tcp:8989']);
  }
  async install(serial: string, apk: string) {
    if (!(await this.devices()).includes(serial)) throw new Error('Select an authorized USB device');
    return this.run(['-s', serial, 'install', '-r', apk]);
  }
}
