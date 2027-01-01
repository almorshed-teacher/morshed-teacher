/* رصد الدرجات — offline shell (v2: network-first) */
var C='rasd-v66';
var ASSETS=['./rasd.html','./','./rasd.webmanifest','./vendor/pdf.min.mjs','./vendor/pdf.worker.min.mjs','./vendor/xlsx.full.min.js'];
self.addEventListener('install',function(e){
  self.skipWaiting();
  e.waitUntil(caches.open(C).then(function(c){
    return Promise.all(ASSETS.map(function(u){
      return fetch(u,{cache:'reload'}).then(function(r){ if(r&&r.status===200) return c.put(u,r); }).catch(function(){});
    }));
  }));
});
self.addEventListener('activate',function(e){
  e.waitUntil(caches.keys().then(function(ks){
    return Promise.all(ks.map(function(k){ return k===C ? null : caches.delete(k); }));
  }).then(function(){ return self.clients.claim(); }));
});
function isDoc(req){
  if(req.mode==='navigate') return true;
  try{ var p=new URL(req.url).pathname; return /\.html$/.test(p) || /\/$/.test(p); }catch(e){ return false; }
}
self.addEventListener('fetch',function(e){
  var req=e.request;
  if(req.method!=='GET') return;
  if(isDoc(req)){
    /* الصفحة: نجيب من الشبكة الأول، ولو مفيش نت نرجع للكاش */
    e.respondWith(
      fetch(req,{cache:'no-store'}).then(function(res){
        if(res && res.status===200){ var cp=res.clone(); caches.open(C).then(function(c){c.put(req,cp);}); }
        return res;
      }).catch(function(){
        return caches.match(req).then(function(r){ return r || caches.match('./rasd.html'); });
      })
    );
    return;
  }
  e.respondWith(caches.match(req).then(function(r){ return r || fetch(req); }));
});
