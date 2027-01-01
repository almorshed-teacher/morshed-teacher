/* build marker — cache name for this deploy */
var SWCACHE = 'morshed-teacher-v1234';
var BOOKCACHE = 'morshed-book-v1';
var CDN_SB = 'https://cdn.jsdelivr.net/npm/@supabase/supabase-js@2/dist/umd/supabase.js';

/* هيكل التطبيق اللي بيتخزن أول مرة عشان الفتحة الباردة تشتغل أوفلاين */
var SHELL = [
  'index.html',
  'account.html',
  'gadwali.html',
  'manifest2.json',
  CDN_SB,
  'fonts/tajawal-300.woff2',
  'fonts/tajawal-500.woff2',
  'fonts/tajawal-700.woff2',
  'fonts/baloo-bhaijaan-2.woff2',
  'icons/app-icon-192-v8.png',
  'icons/app-icon-512-v8.png',
  'icons/apple-touch-icon-180-v8.png',
  'icons/avatar-default.svg',
  'icons/nav-msg.png',
  'icons/nav-profile.png',
  'icons/startup',
  'splash/splash_flat.mp4'
];

function docKey(u){
  try{ var x = new URL(u); return x.origin + x.pathname; }catch(e){ return u; }
}
function bookDirOf(u){
  try{ var m = /\/books\/([^\/]+)\//.exec(new URL(u).pathname); return m ? m[1] : null; }catch(e){ return null; }
}

/* التخزين المسبق بيبدأ بعد ما الصفحة تحمّل وتفضى، عشان مايزاحمش أول رسم على نت ضعيف */
async function precache(){
  try{
    var c = await caches.open(SWCACHE);
    for(var i=0;i<SHELL.length;i++){
      var u = SHELL[i];
      try{
        var have = await c.match(u, {ignoreVary:true});
        if(have) continue;
        var isCdn = (u === CDN_SB);
        var r = await fetch(u, isCdn ? {mode:'no-cors'} : {cache:'no-cache'});
        if(r && (r.ok || r.type === 'opaque')) await c.put(u, r.clone());
      }catch(e1){}
    }
  }catch(err){}
}

self.addEventListener('install', function(e){
  e.waitUntil((async function(){
    try{ await self.skipWaiting(); }catch(err2){}
  })());
});

self.addEventListener('message', function(e){
  var d = e.data || {};
  if(d.type === 'precache'){ e.waitUntil(precache()); }
});

self.addEventListener('activate', function(e){
  e.waitUntil((async function(){
    try{
      var keys = await caches.keys();
      await Promise.all(keys.map(function(k){ return (k === SWCACHE || k === BOOKCACHE) ? null : caches.delete(k); }));
    }catch(err){}
    try{ await self.clients.claim(); }catch(err){}
    try{
      var cs = await self.clients.matchAll({type:'window', includeUncontrolled:true});
      for(var i=0;i<cs.length;i++){
        try{ cs[i].postMessage({type:'sw-activated', v:SWCACHE}); }catch(err2){}
        try{ (function(cl){ setTimeout(function(){ try{ cl.navigate(cl.url); }catch(e2){} }, 900); })(cs[i]); }catch(err3){}
      }
    }catch(err4){}
  })());
});

/* كتاب واحد بس في الكاش: أول ما يفتح كتاب تاني، صفحات الكتاب القديم تتمسح */
async function bookCache(dir){
  var c = await caches.open(BOOKCACHE);
  var keys = await c.keys();
  var dirs = {};
  for(var i=0;i<keys.length;i++){ var d = bookDirOf(keys[i].url); if(d) dirs[d] = 1; }
  var names = Object.keys(dirs);
  if(names.length && (names.length > 1 || names[0] !== dir)){
    for(var j=0;j<keys.length;j++){ try{ await c.delete(keys[j]); }catch(e){} }
  }
  return c;
}

self.addEventListener('fetch', function(e){
  var req = e.request;
  if(!req || req.method !== 'GET') return;
  var url;
  try{ url = new URL(req.url); }catch(err){ return; }
  if(url.origin !== self.location.origin){
    /* مكتبة سوبابيز من CDN: تتخزن مرة واحدة وتتخدم من الكاش (بتشتغل أوفلاين) */
    if(req.url === CDN_SB){
      e.respondWith((async function(){
        try{
          var c = await caches.open(SWCACHE);
          var hit = await c.match(CDN_SB);
          if(hit) return hit;
          var res = await fetch(req);
          if(res && (res.ok || res.type === 'opaque')){ try{ await c.put(CDN_SB, res.clone()); }catch(e1){} }
          return res;
        }catch(e2){ return fetch(req); }
      })());
    }
    return;
  }
  if(url.pathname.slice(-6) === '/sw.js') return;

  var isDoc = req.mode === 'navigate' || req.destination === 'document' || /\.html?$/i.test(url.pathname) || url.pathname === '/' || url.pathname.slice(-1) === '/';

  /* ١) الصفحات: شبكة أولًا (مع إعادة تحقق ETag عادية = ٣٠٤ لو مفيش تغيير) والكاش احتياطي */
  if(isDoc){
    e.respondWith((async function(){
      var key = docKey(req.url);
      /* أوفلاين: قدّم من الكاش فورًا بدل ما نستنى شبكة فاشلة */
      try{
        if(self.navigator && self.navigator.onLine === false){
          var cOff = await caches.open(SWCACHE);
          var hitOff = await cOff.match(key, {ignoreVary:true, ignoreSearch:true});
          if(hitOff) return hitOff;
        }
      }catch(eOff){}
      try{
        var fresh = await fetch(req);
        if(fresh && fresh.ok){ try{ var c0 = await caches.open(SWCACHE); c0.put(key, fresh.clone()); }catch(err4){} }
        return fresh;
      }catch(err5){
        try{ var c1 = await caches.open(SWCACHE); var hit = await c1.match(key, {ignoreVary:true, ignoreSearch:true}); if(hit) return hit; }catch(err6){}
        throw err5;
      }
    })());
    return;
  }

  /* ٢) ملفات الكتب: كاش الكتاب الحالي بس */
  var dir = bookDirOf(req.url);
  if(dir){
    e.respondWith((async function(){
      try{
        var c = await bookCache(dir);
        var hit = await c.match(req.url, {ignoreVary:true});
        if(hit) return hit;
        var res = await fetch(req);
        if(res && res.ok){ try{ await c.put(req.url, res.clone()); }catch(e2){} }
        return res;
      }catch(e3){
        return fetch(req);
      }
    })());
    return;
  }

  /* ٣) الملفات الثابتة: الكاش أولًا */
  e.respondWith((async function(){
    try{
      var c = await caches.open(SWCACHE);
      var hit = await c.match(req, {ignoreVary:true});
      if(hit) return hit;
      var res = await fetch(req);
      if(res && res.ok){ try{ c.put(req, res.clone()); }catch(e4){} }
      return res;
    }catch(e5){
      return fetch(req);
    }
  })());
});

self.addEventListener('push', function(e){
  var d = {};
  try{ d = e.data ? e.data.json() : {}; }catch(err){ try{ d = {body:e.data.text()}; }catch(e2){} }
  var title = d.title || 'مرشد المعلم';
  var body  = d.body  || 'رسالة جديدة';
  var url   = d.url   || 'index.html';
  e.waitUntil((async function(){
    try{
      await self.registration.showNotification(title, {
        body: body, icon: 'icons/app-icon-192-v8.png', badge: 'icons/app-icon-192-v8.png', tag: d.tag || 'dm', renotify: true, data: { url: url }, vibrate: [80,40,80]
      });
    }catch(err){}
    try{
      var all = await clients.matchAll({type:'window', includeUncontrolled:true});
      for(var i=0;i<all.length;i++){ try{ all[i].postMessage({type:'push-received', title:title, body:body, url:url}); }catch(e2){} }
    }catch(err2){}
  })());
});

self.addEventListener('notificationclick', function(e){
  e.notification.close();
  var url = (e.notification.data && e.notification.data.url) || 'index.html';
  e.waitUntil((async function(){
    var all = await clients.matchAll({type:'window', includeUncontrolled:true});
    for(var i=0;i<all.length;i++){
      var c = all[i];
      try{ if(c.url.indexOf(location.origin)===0){ await c.focus(); try{ c.postMessage({type:'open-dm', url:url}); }catch(err){} return; } }catch(err){}
    }
    await clients.openWindow(url);
  })());
});
