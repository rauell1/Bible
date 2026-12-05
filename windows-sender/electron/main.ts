import { app, BrowserWindow, desktopCapturer, dialog, ipcMain, Menu, nativeImage, session, Tray } from 'electron';
import net from 'node:net';
import path from 'node:path';
import { execFile } from 'node:child_process';
import { Discovery } from './discovery';
import { AdbBridge } from './adbBridge';
import { encodePacket, isLocalIPv4, PacketReader } from './protocol';

let window: BrowserWindow;
let discovery: Discovery;
let tray: Tray;
let socket: net.Socket | undefined;
let usbServer: net.Server | undefined;
let selectedSource = '';
let paired = false;
let connecting = false;
let heartbeat: NodeJS.Timeout | undefined;
let adbCleanup: Promise<void> = Promise.resolve();
let cancelPending: (() => void) | undefined;
const adb = new AdbBridge();
const status = (message: string) => { if (window && !window.isDestroyed()) window.webContents.send('status', message); };
function stop() {
  paired = false;
  clearInterval(heartbeat); heartbeat = undefined;
  cancelPending?.(); cancelPending = undefined;
  const current = socket; socket = undefined;
  current?.destroy(); usbServer?.close(); usbServer = undefined;
  adbCleanup = adb.disconnect().catch(e => status(`USB cleanup: ${e.message}`));
}
function pair(connection: net.Socket, pin: string): Promise<void> {
  socket = connection;
  connection.setNoDelay(true);
  return new Promise((resolve, reject) => {
    const reader = new PacketReader();
    let settled = false;
    const finish = (error?: Error) => {
      if (settled) return; settled = true; clearTimeout(timeout); cancelPending = undefined;
      error ? reject(error) : resolve();
    };
    cancelPending = () => finish(new Error('Connection cancelled'));
    const timeout = setTimeout(() => { finish(new Error('TV did not respond. Check PIN, firewall and LAN address.')); connection.destroy(); }, 10_000);
    connection.on('data', chunk => {
      try {
        for (const packet of reader.push(chunk)) {
          if (packet.type !== 1 || paired) throw new Error('Unexpected receiver response');
          if (JSON.parse(packet.data.toString()).accepted !== true) throw new Error('PIN rejected. Five attempts per minute allowed.');
          paired = true;
          heartbeat = setInterval(() => {
            if (socket === connection && paired) connection.write(encodePacket(5, Buffer.alloc(0)));
          }, 3000);
          finish();
        }
      } catch (e) { finish(e as Error); connection.destroy(); }
    });
    connection.on('error', error => { finish(error); if (paired) status(error.message); });
    connection.on('close', () => {
      finish(new Error('Receiver disconnected'));
      if (socket === connection) { clearInterval(heartbeat); heartbeat = undefined; socket = undefined; paired = false; status('Disconnected'); }
    });
    connection.write(encodePacket(1, Buffer.from(JSON.stringify({ pin, name: 'LanCast Windows' }))));
  });
}
async function connect(options: { host: string; pin: string; sourceId: string; usbSerial?: string }) {
  if (connecting) throw new Error('A connection is already in progress');
  if (!options || !/^\d{4}$/.test(options.pin) || typeof options.sourceId !== 'string') throw new Error('Enter the four-digit PIN displayed on your TV');
  if (options.usbSerial !== undefined && (typeof options.usbSerial !== 'string' || options.usbSerial.length > 150)) throw new Error('Invalid USB device');
  if (!options.usbSerial && !isLocalIPv4(options.host)) throw new Error('Enter a private IPv4 LAN address, without a port');
  stop(); connecting = true; selectedSource = options.sourceId;
  try {
    await adbCleanup;
    if (options.usbSerial) {
      const server = net.createServer(); usbServer = server;
      const accepted = new Promise<net.Socket>((resolve, reject) => {
        const timeout = setTimeout(() => reject(new Error('USB timed out. Check the TV app, ADB authorization and data cable.')), 15_000);
        const done = () => { clearTimeout(timeout); cancelPending = undefined; };
        cancelPending = () => { done(); reject(new Error('USB cancelled')); };
        server.once('error', error => { done(); reject(error); });
        server.once('connection', connection => { done(); server.close(); resolve(connection); });
        server.listen(8989, '127.0.0.1', () => {
          adb.connect(options.usbSerial!).catch(error => { done(); reject(error); });
        });
      });
      await pair(await accepted, options.pin);
    } else {
      const connection = net.createConnection({ host: options.host, port: 8989 });
      await pair(connection, options.pin);
    }
  } catch (error) { stop(); throw error; }
  finally { connecting = false; }
}
function registerIpc() {
  const handle = (channel: string, fn: (...args: any[]) => unknown) => ipcMain.handle(channel, (event, ...args) => {
    if (event.sender !== window.webContents || event.senderFrame !== window.webContents.mainFrame) throw new Error('Untrusted IPC origin');
    return fn(...args);
  });
  handle('sources', async () => (await desktopCapturer.getSources({ types: ['screen', 'window'], thumbnailSize: { width: 320, height: 180 } }))
    .map(source => ({ id: source.id, name: source.name, thumbnail: source.thumbnail.toDataURL(), kind: source.id.startsWith('screen:') ? 'screen' : 'window' })));
  handle('scan', () => discovery.refresh());
  handle('connect', connect);
  handle('configure', config => {
    if (!paired || !socket) throw new Error('Pair with a TV first');
    if (!config || typeof config.video !== 'boolean' || typeof config.audio !== 'boolean' || ![1920, 1280, 960].includes(config.width)
      || ![1080, 720, 540].includes(config.height) || config.sampleRate !== 48000 || config.channels !== 2) throw new Error('Invalid stream configuration');
    socket.write(encodePacket(2, Buffer.from(JSON.stringify(config))));
  });
  handle('frame', (type, data, timestampUs) => {
    if (!paired || !socket) throw new Error('Receiver disconnected');
    if (![3, 4].includes(type) || !(data instanceof Uint8Array)) throw new Error('Invalid media frame');
    if (socket.writableLength > 2 * 1024 * 1024) { stop(); status('Network too slow. Lower bitrate or use USB.'); throw new Error('Network congested'); }
    socket.write(encodePacket(type, data, timestampUs));
  });
  handle('disconnect', stop);
  handle('usb-devices', () => adb.devices());
  handle('choose-adb', async () => {
    const result = await dialog.showOpenDialog(window, { title: 'Select Android Platform Tools adb executable', properties: ['openFile'], filters: [{ name: 'ADB executable', extensions: ['exe'] }] });
    if (!result.canceled) adb.path = result.filePaths[0];
    return adb.path;
  });
  handle('install-apk', async (serial: string) => {
    if (typeof serial !== 'string' || serial.length > 150) throw new Error('Invalid device');
    const result = await dialog.showOpenDialog(window, { title: 'Select LanCast TV APK', properties: ['openFile'], filters: [{ name: 'Android package', extensions: ['apk'] }] });
    return result.canceled ? 'Installation cancelled' : adb.install(serial, result.filePaths[0]);
  });
  handle('project', () => {
    if (process.platform !== 'win32') throw new Error('Windows projection is available in the desktop app');
    execFile(path.join(process.env.SystemRoot || 'C:\\Windows', 'System32', 'DisplaySwitch.exe'), [], error => { if (error) status(error.message); });
  });
}
app.whenReady().then(() => {
  window = new BrowserWindow({ width: 1400, height: 940, minWidth: 1024, minHeight: 740, backgroundColor: '#111314', title: 'LanCast',
    autoHideMenuBar: true, webPreferences: { preload: path.join(__dirname, 'preload.js'), contextIsolation: true, nodeIntegration: false, sandbox: true } });
  window.webContents.setWindowOpenHandler(() => ({ action: 'deny' }));
  window.webContents.on('will-navigate', event => event.preventDefault());
  session.defaultSession.setPermissionCheckHandler((_webContents, permission) => permission === 'display-capture');
  session.defaultSession.setPermissionRequestHandler((_webContents, permission, callback) => callback(permission === 'display-capture'));
  session.defaultSession.setDisplayMediaRequestHandler(async (_request, callback) => {
    try {
      const source = (await desktopCapturer.getSources({ types: ['screen', 'window'], thumbnailSize: { width: 0, height: 0 } })).find(item => item.id === selectedSource);
      if (!source || !paired) { callback({}); return; }
      callback({ video: source, audio: _request.audioRequested ? 'loopback' : undefined });
    } catch { callback({}); }
  });
  discovery = new Discovery(devices => { if (!window.isDestroyed()) window.webContents.send('devices', devices); }, status);
  registerIpc();
  const pixels = Buffer.alloc(16 * 16 * 4);
  for (let y = 2; y < 14; y++) for (let x = 2; x < 14; x++) if (y === 2 || y === 13 || x === 2 || x === 13) {
    const i = (y * 16 + x) * 4; pixels[i] = 107; pixels[i + 1] = 243; pixels[i + 2] = 181; pixels[i + 3] = 255;
  }
  tray = new Tray(nativeImage.createFromBitmap(pixels, { width: 16, height: 16 }));
  tray.setToolTip('LanCast — Local screen casting');
  tray.setContextMenu(Menu.buildFromTemplate([{ label: 'Open LanCast', click: () => window.show() }, { label: 'Disconnect', click: stop }, { label: 'Quit', click: () => app.quit() }]));
  window.on('closed', () => { stop(); app.quit(); });
  window.webContents.on('render-process-gone', stop);
  void window.loadFile(path.join(__dirname, '../dist/index.html'));
});
app.on('before-quit', () => { stop(); discovery?.close(); tray?.destroy(); });
app.on('window-all-closed', () => app.quit());
