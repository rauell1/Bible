import { contextBridge, ipcRenderer } from 'electron';
const listen = (channel: string, callback: (data: unknown) => void) => {
  const handler = (_event: Electron.IpcRendererEvent, data: unknown) => callback(data);
  ipcRenderer.on(channel, handler);
  return () => ipcRenderer.removeListener(channel, handler);
};
contextBridge.exposeInMainWorld('lancast', {
  sources: () => ipcRenderer.invoke('sources'),
  scan: () => ipcRenderer.invoke('scan'),
  connect: (options: unknown) => ipcRenderer.invoke('connect', options),
  configure: (options: unknown) => ipcRenderer.invoke('configure', options),
  send: (type: number, data: Uint8Array, timestampUs: number) => ipcRenderer.invoke('frame', type, data, timestampUs),
  disconnect: () => ipcRenderer.invoke('disconnect'),
  usbDevices: () => ipcRenderer.invoke('usb-devices'),
  chooseAdb: () => ipcRenderer.invoke('choose-adb'),
  installApk: (serial: string) => ipcRenderer.invoke('install-apk', serial),
  project: () => ipcRenderer.invoke('project'),
  onDevices: (callback: (data: unknown) => void) => listen('devices', callback),
  onStatus: (callback: (data: unknown) => void) => listen('status', callback),
});
