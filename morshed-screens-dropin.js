/* =====================================================================
   مرشد المعلم — حزمة drop-in لشاشتي «الأداءات اليومية» و«التقييم الأسبوعي»
   ---------------------------------------------------------------------
   الاستخدام: حط السطر ده قبل </body> في index.html (بعد كل السكربتات):
       <script src="morshed-screens-dropin.js"></script>

   الملف بيشتغل لوحده على النسخة الحالية من التطبيق من غير أي تعديل في index.html:
   1) يضيف CSS السويتش والهيدر المضغوط (<style id="aswcss">).
   2) يعدّل الهيدر: يضيف كلاس pfhead لشاشة الأداءات + سطر «الأسبوع الأول» الأبيض جوه الهيدر.
   3) يستبدل صف العنوان الأسود بالسويتش النصي (كتاب / مسجد) + زرار «إجابة …» تحته على الشمال.
   4) السويتش شغال: «تربية دينية» بتظهر كارت «مفيش أداءات/تقييم في المادة دي لسه».
   ===================================================================== */
(function(){
 if(window.__mrAsw) return; window.__mrAsw=1;
 var CSS = '.wk1.aswrow{display:flex;flex-direction:column;align-items:stretch;gap:14px;padding:0 58px;min-height:0;margin-top:-8px}\n.asw{display:flex;width:100%;align-items:flex-end;justify-content:center;gap:91px;background:none;border:0;padding:0;height:auto}\n.asw button{display:flex;align-items:center;gap:6px;flex:0 0 auto;border:0;background:none;color:#8A949C;font-family:\'TajawalApp\',\'Tajawal\',system-ui,sans-serif;font-size:18px;font-weight:800;cursor:pointer;padding:2px 2px 7px;transition:color .25s;-webkit-tap-highlight-color:transparent}\n.asw button span{position:relative;display:inline-block;padding-bottom:6px}\n.asw button.on{color:#0E5E58}\n.asw button.on span::after{content:"";position:absolute;right:0;left:0;bottom:0;height:3px;border-radius:4px;background:#E3A64A}\n.asw button svg{flex:0 0 auto}\n.aswrow .wk1r{position:static;flex:0 0 auto;align-self:flex-end;font-size:12px;font-weight:700;color:#2D6BD6;text-decoration:underline;text-underline-offset:3px;background:none;border:0;padding:0;font-family:inherit;cursor:pointer;-webkit-tap-highlight-color:transparent;white-space:nowrap}';
 CSS += "\n.hfix{padding:14px 16px 12px}\nhtml body .shead.pvhead{padding-bottom:22px!important}\nhtml body .shead.pvhead .hero{padding-bottom:76px!important;padding-top:6px!important}\nhtml body .shead.pvhead .htitle{margin-top:-84px!important}\nhtml body .shead.pvhead.pfhead .hero{padding-bottom:104px!important}\nhtml body .shead.pvhead.pfhead .htitle{margin-top:-102px!important}\n";
 var st=document.createElement('style'); st.id='aswcss'; st.textContent=CSS; document.head.appendChild(st);
 var BOOK = '<svg class="asi" viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><path d="M2 5.5C4.5 4 7.5 3.8 12 5c4.5-1.2 7.5-1 10 .5v13c-2.5-1.5-5.5-1.7-10-.5-4.5-1.2-7.5-1-10 .5z"/><path d="M12 5v13"/></svg>';
 var MOSQ = '<svg class="asi" viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"><path d="M4 21h16"/><path d="M8 21v-7c0-2.6 1.8-4.3 4.5-6 2.7 1.7 4.5 3.4 4.5 6v7"/><path d="M4.5 21v-9.5h3"/><path d="M4.5 11.5c0-1 .7-1.7 1.5-2.2.8.5 1.5 1.2 1.5 2.2"/><path d="M11.2 21v-3a1.3 1.3 0 0 1 2.6 0v3"/></svg>';
 function T(a,e){ try{ return (window.mrT? window.mrT(a,e): a); }catch(_){ return a; } }

 function bind(sw, box){
  if(sw.__mrB) return; sw.__mrB=1;
  sw.addEventListener('click', function(e){
   var b=e.target&&e.target.closest? e.target.closest('button[data-as]'):null; if(!b) return;
   e.preventDefault();
   var bs=sw.querySelectorAll('button[data-as]');
   for(var i=0;i<bs.length;i++){ bs[i].classList.toggle('on', bs[i]===b); }
   var din=b.getAttribute('data-as')==='din';
   if(!box) return;
   if(din){
    if(!box.__mrOrig) box.__mrOrig=box.innerHTML;
    var msg = box.id==='pvWrapA' ? T('مفيش تقييم في المادة دي لسه','No assessment for this subject yet') : T('مفيش أداءات في المادة دي لسه','No drills for this subject yet');
    var meta= T('هنضيفه أول ما يجهز','We will add it once it is ready');
    box.innerHTML='<div class="card" style="flex-direction:column;justify-content:center;text-align:center;gap:8px;min-height:130px;cursor:default"><div class="name" style="justify-content:center">'+msg+'</div><div class="meta" style="justify-content:center">'+meta+'</div></div>';
   } else if(box.__mrOrig){
    box.innerHTML=box.__mrOrig; box.__mrOrig='';
   }
  });
 }

 function patch(){
  var v=document.getElementById('view'); if(!v) return;
  var sh=v.querySelector('.shead.pvhead'); if(!sh) return;
  var isPerf=!!v.querySelector('#pvWrap'); var isAss=!!v.querySelector('#pvWrapA');
  if(!isPerf&&!isAss) return;
  if(isPerf) sh.classList.add('pfhead');
  var sub=sh.querySelector('.htitle .sub');
  if(sub && !sub.querySelector('.mrwk')){
   var sp=document.createElement('span'); sp.className='mrwk'; sp.style.cssText='display:block;margin-top:17px;font-size:11px;color:#fff';
   sp.textContent=T('الأسبوع الأول','Week 1'); sub.appendChild(sp);
  }
  var wk=v.querySelector('.wk1'); if(!wk || wk.classList.contains('aswrow')) return;
  var oldBtn=wk.querySelector('.wk1r');
  var label=oldBtn? oldBtn.textContent : (isPerf? T('إجابة الأداءات','Solve the drills') : T('إجابة التقييم','Solve the test'));
  var fn=isPerf? 'perfSolve()' : 'assessToggle()';
  wk.className='wk1 aswrow';
  wk.innerHTML='<div class="asw" id="'+(isPerf?'aswP':'asw')+'">'+
   '<button type="button" class="on" data-as="ar">'+BOOK+'<span>'+T('لغة عربية','Arabic')+'</span></button>'+
   '<button type="button" data-as="din">'+MOSQ+'<span>'+T('تربية دينية','Religion')+'</span></button></div>'+
   '<button type="button" class="wk1r" onclick="'+fn+'">'+label+'</button>';
  bind(wk.querySelector('.asw'), v.querySelector(isPerf? '#pvWrap':'#pvWrapA'));
 }

 patch();
 var tries=0, iv=setInterval(function(){ patch(); if(++tries>60) clearInterval(iv); }, 200);
 window.addEventListener('load', patch);
})();
