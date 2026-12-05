import { useState } from 'react';
import { Monitor, AppWindow, AudioLines, Volume2, Check, RefreshCw } from 'lucide-react';
import type { Source } from '../types';
interface Props { sources: Source[]; selected: string; select: (id: string) => void; audioOnly: boolean; setAudioOnly: (value: boolean) => void; audio: boolean; setAudio: (value: boolean) => void; refresh: () => void; disabled: boolean }
export default function SourcePicker(p: Props) {
  const [kind, setKind] = useState<'screen' | 'window'>('screen');
  return <section className="panel source-panel"><div className="section-heading"><div><span className="eyebrow">02 / YOUR CONTENT</span><h2>What’s going on TV?</h2></div><button className="icon-button" onClick={p.refresh} disabled={p.disabled} aria-label="Refresh sources"><RefreshCw size={16}/></button></div>
    <div className="source-types">{[{ id: 'screen', label: 'Entire screen', Icon: Monitor }, { id: 'window', label: 'App window', Icon: AppWindow }, { id: 'audio', label: 'Audio only', Icon: AudioLines }].map(({ id, label, Icon }) => <button key={id} disabled={p.disabled} className={(id === 'audio' ? p.audioOnly : !p.audioOnly && kind === id) ? 'active' : ''} onClick={() => { p.setAudioOnly(id === 'audio'); const nextKind = id === 'window' ? 'window' : 'screen'; if (id !== 'audio') setKind(nextKind); p.select(p.sources.find(source => source.kind === nextKind)?.id || ''); }}><Icon size={17}/>{label}</button>)}</div>
    <div className="sources">{p.sources.filter(s => s.kind === (p.audioOnly ? 'screen' : kind)).map((source, index) => <button key={source.id} disabled={p.disabled} className={`source-preview ${p.selected === source.id ? 'selected' : ''}`} onClick={() => p.select(source.id)}>
      <div className="preview-image">{source.thumbnail ? <img src={source.thumbnail} alt=""/> : <div className="preview-desktop"><div className="preview-orb"/><div className="preview-window"><div/><span/><span/><span/></div><div className="preview-taskbar"/></div>}
        <span className="source-number">{index + 1}</span>{p.selected === source.id && <span className="source-check"><Check size={12}/></span>}</div>
      <span className="source-caption"><Monitor size={13}/><strong>{source.name}</strong><small>{source.id.startsWith('demo') ? 'Preview' : p.audioOnly ? 'Loopback audio' : 'Ready to share'}</small></span>
    </button>)}{!p.sources.some(s => s.kind === (p.audioOnly ? 'screen' : kind)) && <div className="source-empty">{kind === 'window' ? 'Open a window, then refresh. For a browser tab, select its browser window.' : 'Refresh to find your displays.'}</div>}</div>
    <div className="audio-row"><span className="audio-icon"><Volume2 size={17}/></span><div><strong>Share system audio</strong><small>Let your TV do the talking.</small></div><button type="button" role="switch" aria-label="Share system audio" aria-checked={p.audio || p.audioOnly} className={`toggle ${p.audio || p.audioOnly ? 'on' : ''}`} disabled={p.disabled || p.audioOnly} onClick={() => p.setAudio(!p.audio)}><span/></button></div>
  </section>;
}
