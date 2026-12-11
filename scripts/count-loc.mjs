import fs from 'node:fs';
import path from 'node:path';

const ROOT = process.cwd();
const EXCLUDE_DIRS = new Set(['node_modules', 'target', 'dist', '.git', '.idea', 'coverage']);
const INCLUDE_EXT = new Set(['.java', '.js', '.jsx', '.css', '.html', '.sql', '.yml', '.yaml', '.xml', '.md', '.json', '.mjs']);

let totalFiles = 0;
let totalLines = 0;
let nonEmptyLines = 0;
const byArea = {};

function walk(dir) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    if (EXCLUDE_DIRS.has(entry.name)) continue;
    if (entry.name === 'package-lock.json') continue;
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      walk(full);
    } else if (INCLUDE_EXT.has(path.extname(entry.name).toLowerCase())) {
      const content = fs.readFileSync(full, 'utf8');
      const lines = content.split(/\r?\n/);
      const nonEmpty = lines.filter((l) => l.trim().length > 0).length;
      const rel = path.relative(ROOT, full);
      const area = rel.includes(path.sep) ? rel.split(path.sep)[0] : 'root';
      totalFiles += 1;
      totalLines += lines.length;
      nonEmptyLines += nonEmpty;
      byArea[area] = (byArea[area] || 0) + nonEmpty;
    }
  }
}

walk(ROOT);
console.log(JSON.stringify({ totalFiles, totalLines, nonEmptyLines, byArea }, null, 2));
