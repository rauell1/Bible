import { useEffect, useRef, useState } from 'react';
import { Cast, ArrowUpRight, ShieldCheck, Monitor, Cable, BookOpen, SlidersHorizontal, Github, ArrowRight, ChevronRight, X, Wifi, Square, Check, LoaderCircle } from 'lucide-react';
import DeviceScanner from './components/DeviceScanner';
import SourcePicker from './components/SourcePicker';
import StreamSettings from './components/StreamSettings';
import DrmTroubleshooter from './components/DrmTroubleshooter';
import { CaptureEncoder, type StreamStats } from '../electron/encoder';
import type { Device, Settings, Source } from './types';
const bridge = window.lancast;
const demo = !bridge;
const defaults: Settings = { resolution: 720, fps: 30, bitrate: 6, audio: true, audioOnly: false, lowLatency: true };
function savedSettings(): Settings {
  try {
    const value = JSON.parse(localStorage.getItem('lancast-settings') || 'null');
    if (value && [540, 720, 1080].includes(value.resolution) && [30, 60].includes(value.fps) && Number.isInteger(value.bitrate) && value.bitrate >= 2 && value.bitrate <= 15) return { ...defaults, ...value };
  } catch { /* Storage is optional. */ }
  return defaults;
}
export default function App() {
  const [devices, setDevices] = useState<Device[]>(demo ? [{ id: 'preview-tv', name: 'Living room TV', host: '192.168.1.45', port: 8989, via: 'Preview only', lastSeen: 0 }] : []);
  const [sources, setSources] = useState<Source[]>(demo ? [{ id: 'demo-screen', name: 'Main display', thumbnail: '', kind: 'screen' }] : []);
  const [host, setHost] = useState(demo ? '192.168.1.45' : '');
  const [source, setSource] = useState(demo ? 'demo-screen' : '');
  const [settings, setSettings] = useState(savedSettings);
  const [pin, setPin] = useState('');
  const [usb, setUsb] = useState<string[]>([]);
  const [serial, setSerial] = useState('');
  const [phase, setPhase] = useState<'idle' | 'connecting' | 'casting'>('idle');
  const [notice, setNotice] = useState('');
  const [guide, setGuide] = useState(false);
  const [nav, setNav] = useState('cast');
  const [stats, setStats] = useState<StreamStats | null>(null);
  const capture = useRef<CaptureEncoder | null>(null);
  const generation = useRef(0);
  const busy = phase !== 'idle';
  const errorMessage = (error: unknown) => error instanceof Error ? error.message.replace(/^Error invoking remote method '[^']+': Error: /, '') : String(error);
  const refreshSources = async () => {
    if (!bridge) { setNotice('Source previews are illustrative. Open the Windows app to capture real displays and windows.'); return; }
    try { const list = await bridge.sources(); setSources(list); setSource(previous => list.some(item => item.id === previous) ? previous : list[0]?.id || ''); } catch (error) { setNotice(errorMessage(error)); }
  };
  const disconnect = async () => {
    generation.current++; capture.current?.stop(); capture.current = null;
    await bridge?.disconnect(); setPhase('idle'); setStats(null);
  };
  useEffect(() => {
    if (!bridge) return;
    void refreshSources();
    const unDevices = bridge.onDevices(setDevices);
    const unStatus = bridge.onStatus(message => {
      setNotice(message);
      if (/disconnect|too slow|congested/i.test(message)) { capture.current?.stop(); capture.current = null; setPhase('idle'); setStats(null); generation.current++; }
    });
    void bridge.scan();
    return () => { unDevices(); unStatus(); capture.current?.stop(); void bridge.disconnect(); };
  }, []);
  useEffect(() => { try { localStorage.setItem('lancast-settings', JSON.stringify(settings)); } catch { /* Optional persistence. */ } }, [settings]);
  const scanUsb = async () => {
    if (!bridge) { setNotice('USB / ADB is available in the Windows desktop app.'); return; }
    try { const list = await bridge.usbDevices(); setUsb(list); setSerial(list[0] || ''); if (!list.length) setNotice('No authorized USB device. Enable debugging, connect a data cable, and accept the TV authorization prompt.'); }
    catch (error) { setNotice(`Install Android Platform Tools and choose Locate ADB. ${errorMessage(error)}`); }
  };
  const start = async () => {
    if (!bridge) { setNotice('This is an interactive browser preview. Build or download the Windows app to start a real local casting session.'); return; }
    if (busy) { await disconnect(); return; }
    if (!host && !serial) { setNotice('Select a TV or enter its local IP address.'); return; }
    if (!source) { setNotice('Select a screen or application window.'); return; }
    if (!/^\d{4}$/.test(pin)) { setNotice('Enter the four-digit pairing PIN shown on your TV.'); return; }
    const attempt = ++generation.current;
    setPhase('connecting'); setNotice('');
    try {
      await bridge.connect({ host, pin, sourceId: source, usbSerial: serial || undefined });
      if (attempt !== generation.current) return;
      const encoder = new CaptureEncoder(bridge, error => { setNotice(errorMessage(error)); void disconnect(); });
      capture.current = encoder;
      await encoder.start(settings, setStats);
      if (attempt !== generation.current) { encoder.stop(); return; }
      setPhase('casting');
    } catch (error) { if (attempt === generation.current) { setNotice(errorMessage(error)); await disconnect(); } }
  };
  const navigate = (id: string) => {
    setNav(id);
    if (id === 'guide') setGuide(true);
    else document.querySelector(id === 'connections' ? '.devices-panel' : id === 'settings' ? '.settings-panel' : '.page-title')?.scrollIntoView({ behavior: 'smooth', block: 'center' });
  };
  return <div className="app-shell">
    <aside className="sidebar"><div className="brand"><span className="brand-mark"><Cast size={25} strokeWidth={2.1}/></span><span>LanCast<span className="brand-period">.</span></span></div><div className="workspace-label">YOUR WORKSPACE</div><nav>{[{ id: 'cast', label: 'Cast screen', Icon: Monitor }, { id: 'connections', label: 'Connections', Icon: Cable }, { id: 'guide', label: 'Quick guide', Icon: BookOpen }].map(({ id, label, Icon }) => <button key={id} className={nav === id ? 'active' : ''} onClick={() => navigate(id)}><Icon size={18}/>{label}{id === 'cast' && <span className="nav-dot"/>}</button>)}<div className="nav-divider"/><button className={nav === 'settings' ? 'active' : ''} onClick={() => navigate('settings')}><SlidersHorizontal size={18}/>Preferences</button></nav>
      <div className="sidebar-bottom"><div className="local-card"><ShieldCheck size={23}/><strong>Yours. And only yours.</strong><p>No cloud. No accounts.<br/>Just your devices, connected.</p><span>100% LOCAL <i/></span></div><div className="open-source"><Github size={15}/><span>Free & open source</span><span className="version">v1.0.0</span></div></div>
    </aside>
    <main><header className="topbar"><span>Workspace <ChevronRight size={13}/> <b>Cast screen</b></span><div><span className="secure-status"><span className="pulse"/>{busy ? 'SESSION ACTIVE' : 'PRIVATE LAN ONLY'}</span><span className="header-divider"/><button className="icon-button" aria-label="Quick setup guide" onClick={() => setGuide(true)}><BookOpen size={17}/></button></div></header>
      <div className="page-content"><div className="page-title"><div><div className="eyebrow"><span className="short-line"/> SMALL SCREEN. BIG POSSIBILITIES.</div><h1>Your screen, <span>unbound.</span></h1><p>From your laptop to your living room. No strings. No servers.</p></div><div className="ready-badge"><span className="pulse"/>{phase === 'casting' ? 'You’re on the big screen' : 'Ready to connect'}</div></div>
        {demo && <div className="preview-notice"><Monitor size={14}/><span>Interactive browser preview · sample TV and display. Real casting requires the Windows desktop app.</span><button onClick={() => setGuide(true)}>Setup guide <ArrowUpRight size={12}/></button></div>}
        {notice && <div className="notice" role="status"><span>{notice}</span><button className="icon-button" aria-label="Dismiss message" onClick={() => setNotice('')}><X size={16}/></button></div>}
        <div className="dashboard-grid"><div className="left-column"><DeviceScanner devices={devices} selected={host} select={value => { setHost(value); setSerial(''); }} refresh={() => { if (bridge) void bridge.scan(); else setNotice('Preview mode: open the Windows app to discover real TVs on your network.'); }} usb={usb} serial={serial} selectSerial={setSerial} scanUsb={() => void scanUsb()} chooseAdb={() => { if (bridge) void bridge.chooseAdb().then(value => setNotice(`ADB selected: ${value}`)).catch(error => setNotice(errorMessage(error))); else setNotice('Install Android Platform Tools on Windows, then select adb.exe in the desktop app.'); }} installApk={() => { if (bridge) void bridge.installApk(serial).then(setNotice).catch(error => setNotice(errorMessage(error))); }} busy={busy}/><DrmTroubleshooter/></div>
          <div className="right-column"><SourcePicker sources={sources} selected={source} select={setSource} audioOnly={settings.audioOnly} setAudioOnly={value => setSettings({ ...settings, audioOnly: value })} audio={settings.audio} setAudio={value => setSettings({ ...settings, audio: value })} refresh={() => void refreshSources()} disabled={busy}/><StreamSettings settings={settings} change={setSettings} disabled={busy}/></div>
        </div>
        <section className={`cast-bar ${phase === 'casting' ? 'is-casting' : ''}`}><span className="cast-bar-icon"><Cast size={24}/></span><div className="cast-summary"><strong>{phase === 'casting' ? 'Live on your TV' : phase === 'connecting' ? 'Making the connection…' : 'Your next big-screen moment'}</strong><span>{stats ? `${stats.fps} FPS · ${stats.mbps.toFixed(1)} Mbps · ${stats.encoder} · ${stats.dropped} frames skipped` : `${serial ? 'USB cable' : devices.find(d => d.host === host)?.name || host || 'Select a TV'} · ${settings.audioOnly ? 'System audio' : `${settings.resolution}p / ${settings.fps} FPS`} · ${settings.audio || settings.audioOnly ? 'Audio on' : 'Audio off'}`}</span></div>{!busy && <div className="pin-field"><label htmlFor="pairing-pin">TV PAIRING PIN</label><input id="pairing-pin" value={pin} onChange={event => setPin(event.target.value.replace(/\D/g, '').slice(0, 4))} placeholder="0 0 0 0" inputMode="numeric" autoComplete="off" maxLength={4}/></div>}<button className={`primary ${busy ? 'stop-button' : ''}`} onClick={() => void start()}>{phase === 'connecting' ? <LoaderCircle size={17} className="spin"/> : busy ? <Square size={15}/> : <Cast size={18}/>} {phase === 'connecting' ? 'Cancel' : busy ? 'Stop casting' : 'Start casting'}{!busy && <ArrowRight size={16}/>}</button></section>
        <footer><span><ShieldCheck size={13}/> End-to-end local. Nothing stored. Nothing uploaded.</span><button onClick={() => { if (bridge) void bridge.project().catch(error => setNotice(errorMessage(error))); else setNotice('On Windows, connect an HDMI cable and press Win + P to duplicate or extend your display.'); }}><Cable size={14}/> Prefer HDMI? <span>Win + P</span><ArrowUpRight size={12}/></button></footer>
      </div>
    </main>
    {guide && <div className="modal-backdrop" onClick={() => setGuide(false)}><section className="modal guide-modal" role="dialog" aria-modal="true" aria-labelledby="guide-title" onClick={event => event.stopPropagation()}><button className="icon-button close-modal" onClick={() => setGuide(false)} aria-label="Close guide" autoFocus><X size={20}/></button><Cast className="lime" size={32}/><span className="eyebrow">THREE STEPS. ZERO CLOUD.</span><h2 id="guide-title">Meet your bigger screen.</h2><ol className="setup-steps"><li><span>1</span><div><h3>Install LanCast on your TV</h3><p>Download the universal Android APK from this repository’s GitHub Releases. Install from a USB flash drive or the USB APK installer. Android 5.1 or newer is required.</p></div></li><li><span>2</span><div><h3>Get on the same network</h3><p>Open the receiver. Select your TV here, or enter the IP address shown on it. Guest networks and AP isolation can block casting. Use a trusted network: PIN pairing does not encrypt the media stream.</p></div></li><li><span>3</span><div><h3>Pick it. Pair it. Cast it.</h3><p>Select a screen or window, type the TV’s four-digit PIN, and start casting. Try 720p / 30 FPS / 6 Mbps first.</p></div></li></ol><div className="tip"><Wifi size={20}/><p><b>No Wi-Fi? Go wired.</b>Use USB / ADB with a supported data port and USB debugging, or connect an HDMI cable and press Win + P. Bluetooth video is not supported.</p></div><button className="primary" onClick={() => setGuide(false)}><Check size={17}/> Let’s connect</button></section></div>}
  </div>;
}
