import { useState } from 'react';
import { Monitor, Wifi, RefreshCw, Check, ArrowRight, Usb, Plus, Radio } from 'lucide-react';
import type { Device } from '../types';
interface Props {
  devices: Device[]; selected: string; select: (host: string) => void; refresh: () => void;
  usb: string[]; serial: string; selectSerial: (serial: string) => void; scanUsb: () => void;
  chooseAdb: () => void; installApk: () => void; busy: boolean;
}
export default function DeviceScanner(p: Props) {
  const [mode, setMode] = useState<'wifi' | 'usb'>('wifi');
  const [manual, setManual] = useState(false);
  const [ip, setIp] = useState('');
  return <section className="panel devices-panel">
    <div className="section-heading"><div><span className="eyebrow">01 / DESTINATION</span><h2>Find your big screen<span className="lime">.</span></h2></div><button className="icon-button" onClick={p.refresh} disabled={p.busy} title="Refresh devices" aria-label="Refresh devices"><RefreshCw size={17}/></button></div>
    <div className="tabs"><button className={mode === 'wifi' ? 'active' : ''} onClick={() => { setMode('wifi'); p.selectSerial(''); }} disabled={p.busy}><Wifi size={15}/> Wi-Fi / LAN</button><button className={mode === 'usb' ? 'active' : ''} onClick={() => { setMode('usb'); p.select(''); p.scanUsb(); }} disabled={p.busy}><Usb size={15}/> USB cable</button></div>
    {mode === 'wifi' ? <>
      <div className="discovery-label"><span className="pulse"/> LOOKING ON YOUR NETWORK <span>{p.devices.length} found</span></div>
      <div className="device-list">{p.devices.length ? p.devices.map(device => <button disabled={p.busy} key={device.id} className={`device-card ${p.selected === device.host ? 'selected' : ''}`} onClick={() => p.select(device.host)}>
        <span className="device-art"><Monitor size={31} strokeWidth={1.4}/><Wifi size={12} className="mini-wifi"/></span><span className="device-info"><strong>{device.name}</strong><small>{device.host} <span>· {device.via}</span></small></span><span className={p.selected === device.host ? 'selection checked' : 'selection'}>{p.selected === device.host && <Check size={12}/>}</span>
      </button>) : <div className="empty-devices"><Radio size={25}/><strong>Ready when your TV is.</strong><p>Open LanCast on your Android TV.<br/>Keep both devices on the same network.</p></div>}</div>
      <button className="text-button manual-button" onClick={() => setManual(!manual)} disabled={p.busy}><Plus size={14}/> Connect with an IP address <ArrowRight size={14}/></button>
      {manual && <form className="manual-entry" onSubmit={event => { event.preventDefault(); p.select(ip.trim()); }}><label className="sr-only" htmlFor="manual-ip">TV IP address</label><input id="manual-ip" value={ip} onChange={e => setIp(e.target.value)} placeholder="192.168.1.45" disabled={p.busy}/><button className="small-button" disabled={p.busy}>Select</button></form>}
      {p.selected && !p.devices.some(d => d.host === p.selected) && <p className="helper">Manual destination: <b>{p.selected}</b></p>}
    </> : <div className="usb-panel"><Usb size={32}/><h3>A direct line to your TV.</h3><p>Enable USB debugging and authorize this laptop on your TV. Use a supported USB data / OTG port, not a charging-only cable.</p><label htmlFor="usb-device">Authorized device</label><select id="usb-device" value={p.serial} onChange={e => p.selectSerial(e.target.value)} disabled={p.busy}><option value="">Select a USB device</option>{p.usb.map(serial => <option key={serial}>{serial}</option>)}</select><div className="usb-actions"><button className="small-button" onClick={p.scanUsb} disabled={p.busy}>Scan USB</button><button className="text-button" onClick={p.chooseAdb} disabled={p.busy}>Locate ADB</button></div><button className="text-button" onClick={p.installApk} disabled={!p.serial || p.busy}>Install receiver APK on TV <ArrowRight size={14}/></button></div>}
    <div className="network-note"><Wifi size={14}/><span>Local connection. Your screen never leaves your network.</span></div>
  </section>;
}
