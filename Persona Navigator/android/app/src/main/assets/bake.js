// node bake.js <porta> <saida.json>  — requer servidor estático na raiz vr_work
const { chromium } = require('playwright'); const fs=require('fs');
const [port,outp]=[process.argv[2]||'8767',process.argv[3]||'bake_out.json'];
// Região de câmera permitida no app (mantenha em sincronia com ROOM_LIMITS no index.html)
const ALLOW={ w:1760,h:800,fov:75, x:[-350,0,350], y:[120,380], z:[800,1250,1700], yaw:[-65,-32,0,32,65], pitch:[-35,0,40] };
(async()=>{
  const b=await chromium.launch({args:['--use-angle=swiftshader','--enable-unsafe-swiftshader','--ignore-gpu-blocklist','--enable-webgl']});
  const p=await b.newPage(); p.setDefaultTimeout(0);
  p.on('console',m=>{ if(m.type()==='error') console.log('console:',m.text().slice(0,200)); }); p.on('pageerror',e=>console.log('pageerror',e.message));
  await p.goto(`http://localhost:${port}/tools/bake.html`); await p.waitForFunction('window.__ready===true');
  const t0=Date.now(); const r=await p.evaluate(a=>window.__bake(a),ALLOW);
  console.log(JSON.stringify(r.stats),((Date.now()-t0)/1000).toFixed(1)+'s');
  r.allow=ALLOW; fs.writeFileSync(outp,JSON.stringify(r)); await b.close();
})();
