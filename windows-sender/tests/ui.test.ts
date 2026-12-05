import test from 'node:test';
import assert from 'node:assert/strict';
import { createElement } from 'react';
import { renderToStaticMarkup } from 'react-dom/server';

test('dashboard renders with explicit preview disclosure and accessible controls outside Electron', async () => {
  Object.defineProperty(globalThis, 'window', { value: {}, configurable: true });
  const { default: App } = await import('../src/App');
  const html = renderToStaticMarkup(createElement(App));
  for (const text of ['Your screen,', 'unbound.', 'Interactive browser preview', 'Real casting requires the Windows desktop app.', 'Start casting', 'pairing-pin', 'Share system audio', 'Low-latency mode', 'Getting a black screen?']) assert.ok(html.includes(text), `Missing ${text}`);
  assert.ok(html.includes('Preview only'));
  assert.ok(html.includes('role="switch"'));
  assert.ok(!html.includes('https://fonts.'));
});
