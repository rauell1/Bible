import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import vm from 'node:vm';

test('audio worklet produces bounded 20 ms s16le stereo blocks, clipping and duplicating mono', () => {
  const emitted: { pcm: ArrayBuffer; timestampUs: number }[] = [];
  let Processor: any;
  const sandbox = vm.createContext({
    AudioWorkletProcessor: class { port = { postMessage: (data: any) => emitted.push(data) }; },
    sampleRate: 48000,
    registerProcessor: (_name: string, processor: unknown) => { Processor = processor; },
    ArrayBuffer, DataView, Math,
  });
  vm.runInContext(fs.readFileSync(path.join(__dirname, '../public/pcm-worklet.js'), 'utf8'), sandbox);
  const processor = new Processor();
  const input = new Float32Array(128).fill(0.5);
  input[0] = 2; input[1] = -2;
  for (let block = 0; block < 15; block++) assert.equal(processor.process([[input]]), true);
  assert.equal(emitted.length, 2);
  assert.equal(emitted[0].pcm.byteLength, 3840);
  assert.equal(emitted[0].timestampUs, 0);
  assert.equal(emitted[1].timestampUs, 20_000);
  const view = new DataView(emitted[0].pcm);
  assert.equal(view.getInt16(0, true), 32767);
  assert.equal(view.getInt16(2, true), 32767);
  assert.equal(view.getInt16(4, true), -32768);
  assert.equal(view.getInt16(6, true), -32768);
  assert.equal(view.getInt16(8, true), 16384);
  assert.equal(processor.process([[]]), true);
  assert.equal(emitted.length, 2);
});
