'use strict';
// index.html bölmələri ayrıca fayllardan yükləyir. Ünvandakı ?v= faylın hash-idir: yığım unudulsa (və ya fayl əl ilə dəyişsə)
// brauzerlər 30 gün köhnə səhifəni göstərərdi.
const test = require('node:test');
const assert = require('node:assert');
const crypto = require('crypto');
const fs = require('fs');
const path = require('path');

const STATIC = path.resolve(__dirname, '..', 'backend', 'src', 'main', 'resources', 'static');
const ROOT_INDEX = path.resolve(__dirname, '..', 'index.html');
const read = p => fs.readFileSync(p, 'utf-8').replace(/\r\n/g, '\n');

test('hər iframe üçün səhifə faylı var və versiyası məzmununa uyğundur', () => {
  const html = read(path.join(STATIC, 'index.html'));
  const pages = [...html.matchAll(/'(frame-[a-z0-9]+)': '\/pages\/([a-z0-9]+\.html)\?v=([0-9a-f]{12})'/g)];
  assert.equal(pages.length, 20);
  for (const [, frameId, file, version] of pages) {
    assert.ok(html.includes('id="' + frameId + '"'), frameId + ' elementi yoxdur');
    const hash = crypto.createHash('sha256').update(read(path.join(STATIC, 'pages', file))).digest('hex').slice(0, 12);
    assert.equal(version, hash, file + ': node tools/build-index.js işlədin');
  }
});

test('serverdəki index.html kökdəki ilə eynidir və səhifələr onun içinə qayıtmayıb', () => {
  const served = read(path.join(STATIC, 'index.html'));
  assert.ok(served === read(ROOT_INDEX), 'node tools/build-index.js işlədin');
  assert.ok(served.length < 1_000_000, 'index.html yenidən böyüyüb: ' + served.length);
});
