const puppeteer=require('puppeteer-core');
(async()=>{
const b=await puppeteer.launch({executablePath:'/usr/bin/google-chrome',args:['--no-sandbox','--disable-dev-shm-usage','--disable-gpu']});
const p=await b.newPage();await p.setViewport({width:393,height:873,deviceScaleFactor:2});
await p.goto('http://localhost:8899/mockp.html',{waitUntil:'networkidle2'});
await new Promise(r=>setTimeout(r,1200));
await p.screenshot({path:'/tmp/deploy2/pbox.png'});
const box=await p.evaluate(()=>{const el=[...document.querySelectorAll('.rqh')].find(x=>x.textContent.includes('متابعة'));if(!el)return null;const r=el.getBoundingClientRect();return {top:Math.round(r.top),h:document.body.scrollHeight};});
console.log('box',JSON.stringify(box));
await b.close();
})();
