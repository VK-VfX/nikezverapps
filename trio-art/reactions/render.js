// Renders every svg in <srcDir> to a 1024 px high transparent PNG in <outDir>. Usage: node render.js <srcDir> <outDir>
const { chromium } = require('playwright'); const fs = require('fs'), path = require('path');
const H = 1024;
(async () => {
  const [src, out] = process.argv.slice(2); fs.mkdirSync(out, { recursive: true });
  const b = await chromium.launch(); const p = await b.newPage();
  for (const f of fs.readdirSync(src).filter(f => f.endsWith('.svg'))) {
    const t = fs.readFileSync(path.join(src, f), 'utf8');
    const vb = t.match(/viewBox="([\d.\s-]+)"/)[1].trim().split(/\s+/).map(Number);
    const W = Math.round(H * vb[2] / vb[3]);
    await p.setViewportSize({ width: W, height: H });
    await p.setContent(`<html><body style="margin:0;background:transparent"><style>svg{width:${W}px;height:${H}px;display:block}</style>${t.replace(/ width="\d+" height="\d+"/, '')}</body></html>`);
    await p.screenshot({ path: path.join(out, f.replace('.svg', '.png')), omitBackground: true, clip: { x: 0, y: 0, width: W, height: H } });
  }
  await b.close();
})();
