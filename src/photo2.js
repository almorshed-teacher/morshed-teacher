/* PHOTO2 — تغيير الصورة الشخصية + شاشة قص (سحب + تكبير) + حفظ 512×512 */
(function(){
'use strict';
if(window.__PH2)return;
window.__PH2=1;

var KEY='tphoto';
var SIZE=512;

function getPhoto(){try{return localStorage.getItem(KEY)||'';}catch(e){return '';}}
function setPhoto(u){try{localStorage.setItem(KEY,u);}catch(e){toast('الصورة كبيرة على التخزين');return;}apply();}
function clearPhoto(){try{localStorage.removeItem(KEY);}catch(e){}apply();}

function toast(m){
  try{
    var d=document.createElement('div');
    d.textContent=m;
    d.style.cssText='position:fixed;left:50%;bottom:40px;transform:translateX(-50%);background:rgba(20,30,40,.92);color:#fff;font-size:13px;padding:9px 16px;border-radius:20px;z-index:2147483000;font-family:Tajawal,system-ui,sans-serif;max-width:80%;text-align:center';
    document.body.appendChild(d);
    setTimeout(function(){try{d.remove();}catch(e){}},2200);
  }catch(e){}
}

/* تطبيق الصورة في كل مكان */
function apply(){
  var u=getPhoto();
  var def='icons/avatar-default.svg';
  try{
    var ws=document.querySelectorAll('.phw img');
    for(var i=0;i<ws.length;i++){
      var im=ws[i];
      im.src=u||def;
      if(u)im.classList.remove('defph');else im.classList.add('defph');
      try{
        im.style.setProperty('border','1px solid rgba(255,255,255,.30)','important');
        im.style.setProperty('background','transparent','important');
        im.style.setProperty('box-shadow','none','important');
      }catch(e){}
    }
    var pws=document.querySelectorAll('.phw');
    for(var q=0;q<pws.length;q++){if(u)pws[q].classList.add('hasphoto');else pws[q].classList.remove('hasphoto');}
  }catch(e){}
  try{
    var bs=document.querySelectorAll('.brand img');
    for(var j=0;j<bs.length;j++){bs[j].src=u||def;if(u)bs[j].classList.remove('defph');else bs[j].classList.add('defph');}
  }catch(e){}
  try{if(typeof paint==='function')paint();}catch(e){}
  try{if(window.__paintPhoto)window.__paintPhoto();}catch(e){}
}

/* ---------- شاشة القص ---------- */
var CROP=null;

function openCrop(file){
  if(!file)return;
  var fr=new FileReader();
  fr.onload=function(){
    var im=new Image();
    im.onload=function(){buildCrop(im);};
    im.onerror=function(){toast('مش عارف أقرا الصورة دي');};
    im.src=fr.result;
  };
  fr.readAsDataURL(file);
}

function buildCrop(im){
  closeCrop();
  var wrap=document.createElement('div');
  wrap.id='ph2crop';
  wrap.style.cssText='position:fixed;inset:0;z-index:2147483001;background:#0B1116;display:flex;flex-direction:column;font-family:Tajawal,system-ui,sans-serif;touch-action:none;overscroll-behavior:contain';
  wrap.innerHTML=''+
    '<div style="flex:0 0 auto;display:flex;align-items:center;justify-content:space-between;padding:14px 16px;color:#fff">'+
      '<button id="ph2cancel" style="background:none;border:0;color:#fff;font:inherit;font-size:15px;padding:8px 6px">إلغاء</button>'+
      '<div style="font-size:15px;font-weight:700">تظبيط الصورة</div>'+
      '<button id="ph2ok" style="background:#2FB3A6;border:0;color:#fff;font:inherit;font-size:15px;font-weight:700;padding:8px 18px;border-radius:10px">تم</button>'+
    '</div>'+
    '<div id="ph2stage" style="position:relative;flex:1;display:flex;align-items:center;justify-content:center;overflow:hidden">'+
      '<div style="position:absolute;inset:0;background:rgba(4,8,12,.62);pointer-events:none"></div>'+
      '<div id="ph2box" style="position:relative;z-index:1;overflow:hidden;background:#000;border-radius:10px;touch-action:none">'+
        '<img id="ph2img" alt="" draggable="false" style="position:absolute;left:0;top:0;transform-origin:0 0;will-change:transform;user-select:none;-webkit-user-drag:none">'+
        '<div style="position:absolute;inset:0;pointer-events:none;border:1.5px solid rgba(255,255,255,.85);border-radius:10px"></div>'+
        '<div style="position:absolute;inset:0;pointer-events:none;background:'+
          'linear-gradient(#fff,#fff) left 33.33%/100% 1px no-repeat,'+
          'linear-gradient(#fff,#fff) left 66.66%/100% 1px no-repeat,'+
          'linear-gradient(#fff,#fff) top 33.33%/1px 100% no-repeat,'+
          'linear-gradient(#fff,#fff) top 66.66%/1px 100% no-repeat;opacity:.35"></div>'+
      '</div>'+
    '</div>'+
    '<div style="flex:0 0 auto;color:#9FB0BC;font-size:12.5px;text-align:center;padding:6px 16px calc(18px + env(safe-area-inset-bottom))">حرّك الصورة بإيدك، وقرّب بصباعين عشان تظبط القص</div>';
  document.body.appendChild(wrap);

  var stage=wrap.querySelector('#ph2stage');
  var box=wrap.querySelector('#ph2box');
  var img=wrap.querySelector('#ph2img');
  img.src=im.src;

  var side=Math.min(stage.clientWidth-32,stage.clientHeight-24);
  if(!(side>80))side=Math.min(window.innerWidth-32,320);
  side=Math.round(side);
  box.style.width=side+'px';box.style.height=side+'px';

  var nat={w:im.naturalWidth||im.width,h:im.naturalHeight||im.height};
  var st={zoom:1,tx:0,ty:0,base:side/Math.min(nat.w,nat.h)};
  CROP={wrap:wrap,im:im,nat:nat,st:st,side:side};

  function draw(){
    var s=st.base*st.zoom;
    var w=nat.w*s,h=nat.h*s;
    /* حدود التحريك: الصورة تغطي المربع دايمًا */
    var minX=side-w,maxX=0,minY=side-h,maxY=0;
    if(st.tx<minX)st.tx=minX; if(st.tx>maxX)st.tx=maxX;
    if(st.ty<minY)st.ty=minY; if(st.ty>maxY)st.ty=maxY;
    img.style.width=Math.round(w)+'px';
    img.style.height=Math.round(h)+'px';
    img.style.transform='translate3d('+Math.round(st.tx)+'px,'+Math.round(st.ty)+'px,0)';
  }
  img.onload=function(){draw();};
  draw();
  setTimeout(draw,60);

  var pts={};
  function ptCount(){return Object.keys(pts).length;}
  function centerOf(){
    var ks=Object.keys(pts),x=0,y=0;
    for(var i=0;i<ks.length;i++){x+=pts[ks[i]].x;y+=pts[ks[i]].y;}
    return {x:x/ks.length,y:y/ks.length};
  }
  function dist(){
    var ks=Object.keys(pts);
    if(ks.length<2)return 0;
    var a=pts[ks[0]],b=pts[ks[1]];
    return Math.hypot(a.x-b.x,a.y-b.y);
  }
  var start=null;

  function onDown(e){
    wrap.addEventListener('pointermove',onMove);
    pts[e.pointerId]={x:e.clientX,y:e.clientY};
    try{wrap.setPointerCapture(e.pointerId);}catch(err){}
    start={tx:st.tx,ty:st.ty,zoom:st.zoom,d:dist(),c:centerOf()};
    e.preventDefault();
  }
  function onMove(e){
    if(!pts[e.pointerId])return;
    pts[e.pointerId]={x:e.clientX,y:e.clientY};
    if(!start)return;
    if(ptCount()>=2){
      var d=dist();
      if(start.d>0&&d>0){
        var z=start.zoom*(d/start.d);
        st.zoom=Math.max(1,Math.min(6,z));
      }
      var c=centerOf();
      st.tx=start.tx+(c.x-start.c.x);
      st.ty=start.ty+(c.y-start.c.y);
    }else{
      st.tx=start.tx+(e.clientX-start.c.x);
      st.ty=start.ty+(e.clientY-start.c.y);
    }
    draw();
    e.preventDefault();
  }
  function onUp(e){
    delete pts[e.pointerId];
    if(ptCount()===0){start=null;wrap.removeEventListener('pointermove',onMove);}
    else{start={tx:st.tx,ty:st.ty,zoom:st.zoom,d:dist(),c:centerOf()};}
  }
  wrap.addEventListener('pointerdown',onDown,{passive:false});
  wrap.addEventListener('pointerup',onUp);
  wrap.addEventListener('pointercancel',onUp);

  /* عجلة الماوس للتكبير (للاختبار على الديسكتوب) */
  wrap.addEventListener('wheel',function(e){
    if(!CROP)return;
    var z=st.zoom*(e.deltaY<0?1.08:0.926);
    st.zoom=Math.max(1,Math.min(6,z));
    draw();e.preventDefault();
  },{passive:false});

  wrap.querySelector('#ph2cancel').onclick=closeCrop;
  wrap.querySelector('#ph2ok').onclick=commitCrop;
}

function closeCrop(){
  try{if(CROP&&CROP.wrap&&CROP.wrap.parentNode)CROP.wrap.parentNode.removeChild(CROP.wrap);}catch(e){}
  CROP=null;
}

function commitCrop(){
  if(!CROP)return;
  var c=CROP,st=c.st,nat=c.nat,side=c.side;
  var s=st.base*st.zoom;
  /* مركز المربع في إحداثيات الصورة */
  var cx=(side/2-st.tx)/s, cy=(side/2-st.ty)/s;
  var sq=side/s;
  var cv=document.createElement('canvas');
  cv.width=SIZE;cv.height=SIZE;
  var g=cv.getContext('2d');
  g.fillStyle='#ffffff';g.fillRect(0,0,SIZE,SIZE);
  try{
    g.imageSmoothingQuality='high';
    g.drawImage(c.im,Math.round(cx-sq/2),Math.round(cy-sq/2),Math.round(sq),Math.round(sq),0,0,SIZE,SIZE);
  }catch(e){}
  var out='';
  try{out=cv.toDataURL('image/jpeg',0.85);}catch(e){}
  if(!out){toast('مش عارف أحفظ الصورة');return;}
  setPhoto(out);
  closeCrop();
  toast('تم تغيير الصورة');
}

/* ---------- اختيار الملف ---------- */
function pick(){
  var f=document.createElement('input');
  f.type='file';f.accept='image/*';f.style.cssText='position:fixed;left:-9999px;top:0';
  document.body.appendChild(f);
  f.onchange=function(){
    var file=f.files&&f.files[0];
    try{f.remove();}catch(e){}
    if(file)openCrop(file);
  };
  f.click();
}

window.__pickHeaderPhoto=pick;
window.__pickPhoto=pick;
window.__openPhotoSheet=openSheet;
window.__removePhoto=clearPhoto;
window.__applyPhoto=apply;

/* نافذة صغيرة: تغيير / حذف */
var SHEET=null;
function closeSheet(){
  try{if(SHEET&&SHEET.parentNode)SHEET.parentNode.removeChild(SHEET);}catch(e){}
  SHEET=null;
}
function openSheet(){
  closeSheet();
  var has=!!getPhoto();
  var d=document.createElement('div');
  d.id='ph2sheet';
  d.style.cssText='position:fixed;inset:0;z-index:2147483000;background:rgba(12,24,26,.42);display:flex;align-items:flex-end;font-family:Tajawal,system-ui,sans-serif';
  d.innerHTML=''+
    '<div style="width:100%;background:#fff;border-radius:20px 20px 0 0;padding:10px 14px calc(14px + env(safe-area-inset-bottom));box-shadow:0 -10px 30px rgba(0,40,36,.18)">'+
      '<div style="width:44px;height:4px;border-radius:2px;background:#E2ECEA;margin:2px auto 12px"></div>'+
      '<div style="font-size:15px;font-weight:700;color:#173E3A;text-align:center;margin-bottom:10px">الصورة الشخصية</div>'+
      '<button data-ph2="pick" style="width:100%;display:flex;align-items:center;gap:10px;background:#F1FAF8;border:1.4px solid #CBEDE7;color:#0F8B82;font:inherit;font-size:15px;font-weight:700;padding:14px 14px;border-radius:14px;margin-bottom:8px">'+
        '<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="#0F8B82" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 8.5A2.5 2.5 0 0 1 6.5 6h1.4l1.2-1.8h5.8L16.1 6h1.4A2.5 2.5 0 0 1 20 8.5v8A2.5 2.5 0 0 1 17.5 19h-11A2.5 2.5 0 0 1 4 16.5z"/><circle cx="12" cy="12.4" r="3.1"/></svg>'+
        '<span>تغيير</span></button>'+
      (has?'<button data-ph2="rm" style="width:100%;display:flex;align-items:center;gap:10px;background:#FFF4F4;border:1.4px solid #F6D9D9;color:#D3392F;font:inherit;font-size:15px;font-weight:700;padding:14px 14px;border-radius:14px;margin-bottom:8px">'+
        '<svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="#D3392F" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M5 7h14"/><path d="M9 7V4.8h6V7"/><path d="M7 7l1 13h8l1-13"/></svg>'+
        '<span>حذف</span></button>':'')+
      '<button data-ph2="cancel" style="width:100%;background:#fff;border:1.4px solid #E7F1EF;color:#5D7A77;font:inherit;font-size:15px;font-weight:700;padding:13px;border-radius:14px">إلغاء</button>'+
    '</div>';
  document.body.appendChild(d);
  SHEET=d;
  d.addEventListener('click',function(e){
    if(e.target===d){closeSheet();return;}
    var b=e.target.closest?e.target.closest('[data-ph2]'):null;
    if(!b)return;
    var v=b.getAttribute('data-ph2');
    if(v==='cancel'){closeSheet();return;}
    if(v==='pick'){closeSheet();pick();return;}
    if(v==='rm'){if(b.hasAttribute('disabled'))return;clearPhoto();closeSheet();toast('اتشالت — رجعت الصورة الافتراضية');return;}
  });
}

/* أي دوسة على الصورة الشخصية تفتح النافذة */
document.addEventListener('click',function(e){
  var t=e.target;
  if(!t||!t.closest)return;
  var w=t.closest('[data-editphoto],.phw');
  if(!w)return;
  e.preventDefault();e.stopPropagation();
  openSheet();
},true);

/* أزرار «تغيير الصورة الشخصية» و«إزالة الصورة» */
document.addEventListener('click',function(e){
  var t=e.target;
  if(!t||!t.closest)return;
  var b=t.closest('[data-photo]');
  if(!b)return;
  e.preventDefault();e.stopPropagation();
  var v=b.getAttribute('data-photo');
  if(v==='pick')pick();
  else if(v==='rm'){clearPhoto();toast('رجعت الصورة الافتراضية');}
},true);

function ensureCSS(){
  try{
    if(document.getElementById('ph2css'))return;
    var st=document.createElement('style');st.id='ph2css';
    st.textContent='.phw .phfile{pointer-events:none!important;display:none!important}'+
      '.phw img{cursor:pointer}'+
      '.phw{position:relative!important;z-index:120!important}'+
      '.top .back.off,.hero .back.off{pointer-events:none!important}'+
      '.phplus{pointer-events:none!important}'+
      /* إطار الصورة: أرفع وأخف */
      'html body .phw img,.phw img{border:1px solid rgba(255,255,255,.30)!important;background:transparent!important;box-shadow:none!important}'+
      /* علامة + تختفي لما فيه صورة مخصصة */
      '.phw.hasphoto .phplus{display:none!important}';
    (document.head||document.documentElement).appendChild(st);
  }catch(e){}
}
function boot(){ensureCSS();apply();setTimeout(apply,300);setTimeout(apply,1200);}
if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',boot);else boot();
window.addEventListener('load',function(){apply();});
})();
