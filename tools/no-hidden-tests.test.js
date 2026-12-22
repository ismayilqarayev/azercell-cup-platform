'use strict';
// index.html hamıya (giriş etmədən) göndərilir: yarış şablonlarında gizli test olsa, cavabları hamı görə bilər.
const test = require('node:test');
const assert = require('node:assert');
const fs = require('fs');
const path = require('path');

const ROOT = path.resolve(__dirname, '..');
for (const file of ['index.html', 'backend/src/main/resources/static/index.html']) {
  test(file + ' gizli test ehtiva etmir', () => {
    const html = fs.readFileSync(path.join(ROOT, file), 'utf-8');
    assert.ok(html.includes('CONTEST_PROBLEM_TEMPLATES'), 'şablon massivi tapılmadı — testi yeniləyin');
    assert.doesNotMatch(html, /["']?hidden["']?\s*:\s*true/);
  });
}
