/* build marker — cache name for this deploy */
var SWCACHE = 'morshed-teacher-v1213';
/* مرشد المعلم — service worker (no-cache + web push) */
self.addEventListener('install', function(e){ self.skipWaiting(); });
self.addEventListener('activate', function(e){
  e.waitUntil((async function(){
    try{ var keys = await caches.keys(); await Promise.all(keys.map(function(k){ return caches.delete(k); })); }catch(err){}
    try{ await self.clients.claim(); }catch(err){}
  })());
});
self.addEventListener('fetch', function(){});
self.addEventListener('push', function(e){
  var d = {};
  try{ d = e.data ? e.data.json() : {}; }catch(err){ try{ d = {body:e.data.text()}; }catch(e2){} }
  var title = d.title || 'مرشد المعلم';
  var body  = d.body  || 'رسالة جديدة';
  var url   = d.url   || 'index.html?go=msgs';
  e.waitUntil((async function(){
    try{
      await self.registration.showNotification(title, {
        body: body, icon: 'icon-192.png', badge: 'icon-192.png', tag: d.tag || 'dm', renotify: true, data: { url: url }, vibrate: [80,40,80]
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
  var url = (e.notification.data && e.notification.data.url) || 'index.html?go=msgs';
  e.waitUntil((async function(){
    var all = await clients.matchAll({type:'window', includeUncontrolled:true});
    for(var i=0;i<all.length;i++){
      var c = all[i];
      try{ if(c.url.indexOf(location.origin)===0){ await c.focus(); try{ c.postMessage({type:'open-dm', url:url}); }catch(err){} return; } }catch(err){}
    }
    await clients.openWindow(url);
  })());
});
