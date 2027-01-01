(function(){
  try{
    if(window.__mrNativeHook){ if(window.__mrNativeSync) window.__mrNativeSync(); return; }
    window.__mrNativeHook=1;
  }catch(e){}
  function J(k){ try{ return JSON.parse(localStorage.getItem(k)||'{}')||{}; }catch(e){ return {}; } }
  function sync(){
    try{
      if(!window.MrNative || !window.MrNative.sync) return;
      window.MrNative.sync(JSON.stringify({
        bell: (localStorage.getItem('gadwali_bell_v1')||'0'),
        times: J('gadwali_times_v1'),
        lessons: J('gadwali_v1')
      }));
    }catch(e){}
  }
  window.__mrNativeSync=sync;
  sync();
  try{
    var si=localStorage.setItem;
    localStorage.setItem=function(k,v){ si.call(localStorage,k,v); if(String(k).indexOf('gadwali')===0) setTimeout(sync,80); };
    var ri=localStorage.removeItem;
    localStorage.removeItem=function(k){ ri.call(localStorage,k); if(String(k).indexOf('gadwali')===0) setTimeout(sync,80); };
    var cl=localStorage.clear;
    localStorage.clear=function(){ cl.call(localStorage); setTimeout(sync,80); };
  }catch(e){}
  setTimeout(sync,1200);
  setTimeout(sync,4000);
  setInterval(sync,300000);
})();
