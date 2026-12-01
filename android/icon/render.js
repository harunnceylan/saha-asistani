const { chromium } = require('/home/claude/.npm-global/lib/node_modules/playwright');
const fs=require('fs');
(async()=>{ const b=await chromium.launch(); const p=await b.newPage({viewport:{width:512,height:512}});
 const svg=fs.readFileSync('icon.svg','utf8');
 await p.setContent('<html><body style="margin:0">'+svg.replace('<svg ','<svg width="512" height="512" ')+'</body></html>');
 await p.screenshot({path:'icon-512.png',clip:{x:0,y:0,width:512,height:512}}); await b.close(); })();
