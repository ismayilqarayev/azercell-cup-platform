// Hekayəli məsələlər dörd yerdə yaşayır: seed-data.json (yeni baza), V3 miqrasiyası (mövcud baza), mövzu səhifəsi və solutions/.
// Səhifə serverdəki məsələni BAŞLIĞA görə tapır, ona görə bu nüsxələr bir-birindən ayrılmamalıdır. İcra: node --test tools/*.test.js
'use strict';
const test = require('node:test');
const assert = require('node:assert');
const fs = require('fs');
const path = require('path');

const ROOT = path.resolve(__dirname, '..');
const read = p => fs.readFileSync(path.join(ROOT, p), 'utf-8').replace(/\r\n/g, '\n');
const seed = JSON.parse(read('backend/src/main/resources/seed/seed-data.json')).problems.filter(p => p.tags.includes('hekayə'));
const sql = read('backend/src/main/resources/db/migration/V3__story_problems.sql');
const quote = s => "'" + s.replace(/'/g, "''") + "'";

function pageArray(html, name) {
  const start = html.indexOf('\nconst ' + name + ' = [\n');
  assert.ok(start >= 0, name + ' tapılmadı');
  const open = html.indexOf('[', start);
  return new Function('return ' + html.slice(open, html.indexOf('\n];\n', open) + 2))();
}

test('hər mövzuda 3 hekayəli məsələ var', () => {
  const count = {};
  for (const p of seed) count[p.topicSlug] = (count[p.topicSlug] || 0) + 1;
  assert.strictEqual(Object.keys(count).length, 15);
  assert.ok(Object.values(count).every(n => n === 3), JSON.stringify(count));
});

for (const slug of new Set(seed.map(p => p.topicSlug))) {
  test(slug + ': seed, miqrasiya, səhifə və həll faylı eynidir', () => {
    const html = read('frontend-src/' + slug + '.html');
    const problems = pageArray(html, slug === 'week1' ? 'mainProblems' : 'problems');
    const links = pageArray(html, slug === 'week1' ? 'mainLinks' : 'solutionLinks');
    assert.strictEqual(links.length, problems.length);
    for (const p of seed.filter(x => x.topicSlug === slug)) {
      const i = problems.findIndex(x => x.title === p.title);
      assert.ok(i >= 0, p.title + ' səhifədə yoxdur');
      const page = problems[i];
      assert.deepStrictEqual(page.example, { in: p.exampleInput, out: p.exampleOutput });
      assert.deepStrictEqual(page.tags, p.tags);
      assert.strictEqual(page.solution, p.referenceSolution);
      assert.strictEqual(read(links[i].split('/blob/main/')[1]), p.referenceSolution + '\n');
      for (const field of ['title', 'statement', 'inputSpec', 'outputSpec', 'exampleInput', 'exampleOutput', 'approach', 'referenceSolution']) {
        assert.ok(sql.includes(quote(p[field])), p.title + ': ' + field + ' V3 miqrasiyasında fərqlidir');
      }
    }
  });
}
