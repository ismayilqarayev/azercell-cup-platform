// Builds the iframe pages (static/pages/*.html) from the editable sources in
// frontend-src/ and writes their versioned URLs into index.html. Run after editing any frontend-src/* file.
// Everything else in index.html (shell markup/auth JS) is left untouched, except
// the generated blocks between the *:BEGIN / *:END markers (see below).
'use strict';
const crypto = require('crypto');
const fs = require('fs');
const path = require('path');

const ROOT = path.resolve(__dirname, '..');
const INDEX_HTML = path.join(ROOT, 'index.html');
const SRC_DIR = path.join(ROOT, 'frontend-src');
const STATIC_COPY = path.join(ROOT, 'backend', 'src', 'main', 'resources', 'static', 'index.html');

const PAGES_DIR = path.join(path.dirname(STATIC_COPY), 'pages');

const FILES = {
  'frame-prep': 'prep.html',
  'frame-week1': 'week1.html',
  'frame-week2': 'week2.html',
  'frame-week3': 'week3.html',
  'frame-week4': 'week4.html',
  'frame-week5': 'week5.html',
  'frame-week7': 'week7.html',
  'frame-week8': 'week8.html',
  'frame-week9': 'week9.html',
  'frame-week10': 'week10.html',
  'frame-week11': 'week11.html',
  'frame-week12': 'week12.html',
  'frame-week13': 'week13.html',
  'frame-week14': 'week14.html',
  'frame-week15': 'week15.html',
  'frame-week16': 'week16.html',
  'frame-algo': 'algo.html',
  'frame-scheme': 'scheme.html',
  'frame-python': 'python.html',
  'frame-dim': 'informatika.html',
};

function readSrc(name) {
  return fs.readFileSync(path.join(SRC_DIR, name), 'utf-8').replace(/\r\n/g, '\n').replace(/\n+$/, '');
}

// Ortaq dizayn qatı (ui-polish.css) və interfeys alətləri (ui-kit.js) HƏR iframe səhifəsinə də,
// index.html qabığına da əlavə olunur. Mənbə səhifələrinə (frontend-src/*.html) toxunulmur.
const polishCss = readSrc('ui-polish.css');
const shellCss = readSrc('ui-shell.css');
const kitJs = readSrc('ui-kit.js');
if (/<\/style/i.test(polishCss + shellCss)) throw new Error('CSS must not contain "</style"');
if (/<\/script/i.test(kitJs)) throw new Error('ui-kit.js must not contain "</script"');

// Python bölməsinin dərsləri frontend-src/python-lessons/*.js fayllarındadır (ad sırası ilə birləşdirilir) və python.html-dəki
// "/* PY_LESSONS */" yerinə yazılır. Hər fayl PY_CHAPTERS.push({...}) çağırır.
const PY_LESSONS_MARKER = '/* PY_LESSONS */';
function readPythonLessons() {
  const dir = path.join(SRC_DIR, 'python-lessons');
  const files = fs.readdirSync(dir).filter(f => f.endsWith('.js')).sort();
  if (!files.length) throw new Error('frontend-src/python-lessons/ içində dərs faylı yoxdur');
  const js = files.map(f => fs.readFileSync(path.join(dir, f), 'utf-8').replace(/\r\n/g, '\n').replace(/\n+$/, '')).join('\n\n');
  if (/<\/script/i.test(js)) throw new Error('python-lessons must not contain "</script" (inlined into a <script> block)');
  console.log('PY_LESSONS <-', files.length, 'files (' + js.length + ' chars)');
  return js;
}
function injectPythonLessons(html) {
  if (!html.includes(PY_LESSONS_MARKER)) throw new Error('python.html-də ' + PY_LESSONS_MARKER + ' yeri tapılmadı');
  return html.replace(PY_LESSONS_MARKER, () => readPythonLessons());
}

function injectIntoPage(html, fileName) {
  const block = '<style id="azcup-ui-polish">\n' + polishCss + '\n</style>\n<script id="azcup-ui-kit">\n' + kitJs + '\n</script>\n';
  if (!/<\/head>/i.test(html)) throw new Error('No </head> found in ' + fileName + ' to inject the UI layer into');
  // Funksiya ilə əvəz: kitin içindəki "$&" kimi ardıcıllıqlar xüsusi mənada işlənməsin
  return html.replace(/<\/head>/i, () => block + '</head>');
}

let indexHtml = fs.readFileSync(INDEX_HTML, 'utf-8');
// Windows-da index.html CRLF ilədir: blokları LF ilə əvəz edib sonda eyni sətir sonunu bərpa edirik
const indexHadCRLF = indexHtml.includes('\r\n');
indexHtml = indexHtml.replace(/\r\n/g, '\n');

fs.mkdirSync(PAGES_DIR, { recursive: true });
for (const old of fs.readdirSync(PAGES_DIR)) {
  if (old.endsWith('.html') && !Object.values(FILES).includes(old)) fs.unlinkSync(path.join(PAGES_DIR, old));
}
const pageUrls = [];
for (const [frameId, fileName] of Object.entries(FILES)) {
  let source = fs.readFileSync(path.join(SRC_DIR, fileName), 'utf-8').replace(/\r\n/g, '\n');
  if (fileName === 'python.html') source = injectPythonLessons(source);
  const html = injectIntoPage(source, fileName);
  fs.writeFileSync(path.join(PAGES_DIR, fileName), html, 'utf-8');
  // ?v= məzmunun hash-idir: səhifə dəyişəndə ünvan da dəyişir, ona görə brauzer faylı uzun müddət saxlaya bilir.
  const version = crypto.createHash('sha256').update(html).digest('hex').slice(0, 12);
  pageUrls.push("  '" + frameId + "': '/pages/" + fileName + '?v=' + version + "',");
  console.log(frameId, '<-', fileName, '(' + html.length + ' chars)');
}

// index.html-də "<open> BEGIN ... <close> END" işarələri arasındakı hissə mənbə fayldan yenidən yazılır.
function replaceBlock(name, content, source) {
  const open = '/* ' + name + ':BEGIN';
  const re = new RegExp('\\/\\* ' + name + ':BEGIN[^\\n]*\\*\\/[\\s\\S]*?\\/\\* ' + name + ':END \\*\\/');
  if (!re.test(indexHtml)) throw new Error('Could not find the ' + name + ':BEGIN/END markers in index.html');
  indexHtml = indexHtml.replace(re, () =>
    open + ' (' + source + '-dən tools/build-index.js ilə yaradılır — burada əl ilə dəyişməyin) */\n'
    + content + '\n/* ' + name + ':END */');
  console.log(name, '<-', source, '(' + content.length + ' chars)');
}

// frontend-src/problem-tools.js (məsələ həlli redaktoru, qaralama, nümunə sınağı)
const toolsJs = readSrc('problem-tools.js');
if (/<\/script/i.test(toolsJs)) {
  throw new Error('problem-tools.js must not contain "</script" (it is inlined into a <script> block)');
}
replaceBlock('PROBLEM_TOOLS', toolsJs, 'problem-tools.js');
replaceBlock('PAGES', 'const IFRAME_PAGES = {\n' + pageUrls.join('\n') + '\n};', 'frontend-src/*.html');
replaceBlock('UI_KIT', kitJs, 'ui-kit.js');
replaceBlock('UI_POLISH', polishCss, 'ui-polish.css');
replaceBlock('UI_SHELL', shellCss, 'ui-shell.css');

if (indexHadCRLF) indexHtml = indexHtml.replace(/\n/g, '\r\n');
fs.writeFileSync(INDEX_HTML, indexHtml, 'utf-8');
console.log('Wrote', INDEX_HTML);

fs.mkdirSync(path.dirname(STATIC_COPY), { recursive: true });
fs.copyFileSync(INDEX_HTML, STATIC_COPY);
console.log('Copied to', STATIC_COPY);
