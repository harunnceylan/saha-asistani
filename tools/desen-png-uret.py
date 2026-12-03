# JMO desenlerini (jmoPatternDefs) saydam zeminli PNG'ye çevirip index.html içindeki S3_PAT_PNG haritasına yazar.
# Neden: iPhone Safari, SVG resmi çizilmiş tuvali dışarı aktarmaya izin vermiyor ("The operation is insecure").
# Desenler değişirse bu betiği çalıştır:  python3 tools/desen-png-uret.py
import json, re, pathlib
from playwright.sync_api import sync_playwright
p = pathlib.Path(__file__).resolve().parent.parent / 'index.html'
with sync_playwright() as pw:
    br = pw.chromium.launch(); pg = br.new_page()
    pg.goto(p.as_uri()); pg.wait_for_timeout(500)
    m = pg.evaluate("""async () => {
      const defs = window.__sahaJmoDefs();
      const re = /<pattern id="j-([^"]+)" width="(\\d+)" height="(\\d+)"[^>]*>([\\s\\S]*?)<\\/pattern>/g; let mm; const out = {};
      while ((mm = re.exec(defs))) {
        const k = mm[1], w = +mm[2], h = +mm[3];
        const body = mm[4].replace(/^<rect width="\\d+" height="\\d+" fill="[^"]*"\\/>/, '');
        if (!body) continue;
        const svg = '<svg xmlns="http://www.w3.org/2000/svg" width="' + (w*2) + '" height="' + (h*2) + '" viewBox="0 0 ' + w + ' ' + h + '">' + body + '</svg>';
        const img = new Image(); img.src = 'data:image/svg+xml;charset=utf-8,' + encodeURIComponent(svg);
        await img.decode();
        const c = document.createElement('canvas'); c.width = w*2; c.height = h*2;
        c.getContext('2d').drawImage(img, 0, 0); out[k] = c.toDataURL('image/png');
      }
      return out; }""")
    br.close()
s = p.read_text(encoding='utf-8')
line = '  var S3_PAT_PNG = ' + json.dumps(m, separators=(',', ':')) + ';'
s, n = re.subn(r'^  var S3_PAT_PNG = .*;$', lambda _: line, s, count=1, flags=re.M)
assert n == 1, 'S3_PAT_PNG satırı bulunamadı'
p.write_text(s, encoding='utf-8')
print(len(m), 'desen,', len(line) // 1024, 'KB')
