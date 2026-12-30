/* CHAT2_V2 — نظام المحادثة الجديد (سيرفر /api2) — وحدة مستقلة، مش بتلمس أي تبويب تاني */
(function(){
'use strict';
if(window.__CV2)return;
window.__CV2=1;

var BASE='https://morshed-calls.morshed-calls.workers.dev';
var KEY='yk6RXsp2LEFOQIWGG3d5YbaULntWH8kG';
var P_ME='#B49BF0', P_OT='#8FD0EA', RED='#E53935';
var ASSIST='assistant-mahmoud', ASSIST_NAME='المساعد';

/* ---------- تخزين ---------- */
function ls(k,d){try{var v=localStorage.getItem(k);return v==null?d:v;}catch(e){return d;}}
function lss(k,v){try{localStorage.setItem(k,v);}catch(e){}}
var _DEV=null;var DKEY='morshed.deviceId';var NKEY='morshed.name';
function NAT(){try{return window.MorshedNative||null;}catch(e){return null;}}
function DEV(){
  if(_DEV)return _DEV;
  var d='';
  try{d=localStorage.getItem(DKEY)||'';}catch(e){}
  if(!d){try{d=localStorage.getItem('mr_dev')||'';}catch(e){}}
  if(!d)d='d'+Date.now().toString(36)+Math.random().toString(36).slice(2,10);
  /* ثبّته في المفتاح المخصص وفي مفتاح التطبيق عشان الكل يستخدم نفس الهوية */
  try{localStorage.setItem(DKEY,d);localStorage.setItem('mr_dev',d);}catch(e){}
  _DEV=d;return d;
}
function UID(){
  try{
    var ks=Object.keys(localStorage);
    for(var i=0;i<ks.length;i++){
      if(!/^sb-/.test(ks[i]))continue;
      try{
        var v=JSON.parse(localStorage.getItem(ks[i])||'{}');
        var u=(v&&v.user&&v.user.id)||(v&&v.currentSession&&v.currentSession.user&&v.currentSession.user.id)||'';
        if(u)return u;
      }catch(e){}
    }
  }catch(e){}
  return '';
}
function clean(n){n=String(n||'').replace(/\s+/g,' ').trim();if(!n)return '';if(/ERR|exceptionId|undefined|\[object|SecurityError|TypeError/i.test(n))return '';if(n.length>40)n=n.slice(0,40).trim();if(!/[\u0600-\u06FFA-Za-z]/.test(n))return '';return n;}
function MYNAME(){
  try{var n=NAT();if(n&&n.name){var nn=clean(n.name());if(nn){lss(NKEY,nn);return nn;}}}catch(e){}
  try{if(typeof cmMyName==='function'){var an=clean(cmMyName());if(an){lss(NKEY,an);return an;}}}catch(e){}
  var kept=clean(ls(NKEY,''));if(kept&&kept!=='معلم')return kept;
  try{if(typeof cmMyName==='function'){var a=clean(cmMyName());if(a)return a;}}catch(e){}var t=clean((ls('tname','')+' '+ls('tname2','')).replace(/\s+/g,' '));return t||'معلم';}
function esc(s){return String(s==null?'':s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');}

/* ---------- شبكة ---------- */
function get(p,qs){var u=BASE+p+'?k='+encodeURIComponent(KEY)+(qs?'&'+qs:'');return fetch(u,{cache:'no-store'}).then(function(r){if(!r.ok)LASTERR='HTTP '+r.status;return r.ok?r.json():null;}).catch(function(e){LASTERR=(e&&e.message)||'network';return null;});}
function post(p,body){return fetch(BASE+p+'?k='+encodeURIComponent(KEY),{method:'POST',headers:{'content-type':'application/json'},body:JSON.stringify(body)}).then(function(r){if(!r.ok)LASTERR='HTTP '+r.status;return r.ok?r.json():null;}).catch(function(e){LASTERR=(e&&e.message)||'network';return null;});}

/* ---------- حالة ---------- */
var S={mode:null,chats:{},msgs:{},typing:{},seq:+(ls('cv2_seq','0')||0),ws:null,wsOk:false,tries:0,polling:false,pollAbort:0,cur:null,open:false,tickTimer:0,seenTicks:{},conn:'',connErr:'',outbox:[]};
var LASTERR='';

function nowMs(){return Date.now();}
function hhmm(ts){try{var d=new Date(ts);var h=d.getHours(),m=d.getMinutes();return (h<10?'0':'')+h+':'+(m<10?'0':'')+m;}catch(e){return '';}}
function totalUnread(){var n=0;for(var k in S.chats){if(S.chats[k]&&S.chats[k].unread>0)n+=S.chats[k].unread;}return n;}
function chatKey(peer){return String(peer||'');}
function alias(){try{return JSON.parse(ls('cv2_alias','{}'))||{};}catch(e){return {};}}
function setAlias(peer,name){try{if(!peer||!name)return;var a=alias();a[String(peer)]=String(name);lss('cv2_alias',JSON.stringify(a));}catch(e){}}
function aliasOf(peer){var a=alias();return a[String(peer)]||'';}
function looksId(x){var t=String(x||'');return /^[a-z0-9]{8,}$/i.test(t)||/^[0-9a-f]{8}-[0-9a-f]{4}/i.test(t);}
function looksPhone(x){var t=String(x||'').replace(/[\s-]/g,'');return /^\+?\d{8,15}$/.test(t);}
/* اسم العرض: اسم ← رقم تليفون ← «محادثة». ممنوع يظهر ID جهاز */
function dispName(peer,fallback){
  var p=String(peer||'');
  var al=aliasOf(p); if(al&&!looksId(al))return al;
  var c=S.chats[p]; var nm=c&&c.peerName?String(c.peerName):'';
  if(nm&&!looksId(nm))return nm;
  var f=String(fallback||'');
  if(f&&!looksId(f)&&f!==p)return f;
  if(looksPhone(p))return p;
  return 'محادثة';
}
function chatOf(peer){var k=chatKey(peer);if(!S.chats[k])S.chats[k]={peer:k,peerName:k,lastText:'',lastTs:0,lastSeq:0,unread:0,lastFromMe:false};return S.chats[k];}

/* ---------- شارات التبويب ---------- */
function paintTab(){
  try{
    var tabs=document.querySelectorAll('.nh-nv[data-go="msgs"]');
    var n=totalUnread();
    for(var i=0;i<tabs.length;i++){
      var t=tabs[i],b=t.querySelector('.nvb');
      if(!b){b=document.createElement('span');b.className='nvb';t.appendChild(b);}
      if(n>0){b.textContent=n>99?'99+':String(n);b.style.cssText='display:inline-flex;align-items:center;justify-content:center;min-width:18px;height:18px;padding:0 5px;border-radius:9px;background:'+RED+';color:#fff;font-size:11px;font-weight:700;line-height:1;margin-inline-start:4px';}
      else{b.textContent='';b.style.cssText='display:none';}
    }
  }catch(e){}
}

/* ---------- إشعارات FCM ---------- */
function fcmSend(tok){
  tok=String(tok||'');
  if(!tok)return;
  lss('mr_fcm',tok);
  post('/api2/fcm',{device:DEV(),token:tok});
}
function fcmPoll(){
  var n=0;
  var t=setInterval(function(){
    n++;
    var tk='';
    try{if(window.MorshedNative&&window.MorshedNative.fcmToken)tk=String(window.MorshedNative.fcmToken()||'');}catch(e){}
    if(!tk)tk=String(window.__FCM_TOKEN||'');
    if(tk){clearInterval(t);fcmSend(tk);return;}
    if(n>40)clearInterval(t);
  },500);
}
try{window.addEventListener('morshed-fcm-token',function(e){try{if(e&&e.detail)fcmSend(e.detail);}catch(x){}});}catch(e){}

/* ---------- تسجيل الجهاز ---------- */
function register(){
  var nm=MYNAME();
  if(nm&&nm!=='معلم')lss(NKEY,nm);
  var body={device:DEV(),name:nm};var uu=UID();if(uu)body.uid=uu;
  return post('/api2/register',body).then(function(j){
    if(j)setConn('ok','');else setConn('off',LASTERR||'register');
    var tok='';
    try{if(window.MorshedNative&&window.MorshedNative.fcmToken)tok=String(window.MorshedNative.fcmToken()||'');}catch(e){}
    if(!tok)tok=String(window.__FCM_TOKEN||ls('mr_fcm','')||'');
    if(tok)fcmSend(tok);
    return j;
  });
}

/* ---------- WebSocket ---------- */
function wsURL(){return 'wss://morshed-calls.morshed-calls.workers.dev/ws?device='+encodeURIComponent(DEV())+'&k='+encodeURIComponent(KEY);}
function WOK(){return !!(S.wsOk&&S.ws&&S.ws.readyState===1);}
var _lastIn=nowMs();
function markIn(){_lastIn=nowMs();}
function hardReset(){
  try{if(S.ws)S.ws.close();}catch(e){}
  S.wsOk=false;S.ws=null;
  if(!S.polling)startPoll();
}
function wsSend(o){try{if(S.ws&&S.ws.readyState===1){S.ws.send(JSON.stringify(o));return true;}}catch(e){}return false;}

/* ---------- حالة الاتصال الظاهرة + إعادة المحاولة ---------- */
function setConn(st,err){
  if(st==='ok')S.connErr='';
  else if(err!=null&&err!=='')S.connErr=String(err).slice(0,40);
  S.conn=st;
  paintConn();
}
function connHTML(){
  return '<div class="cv2conn off" id="cv2conn"><span class="cd"></span><span class="ct">بجرب أتصل…</span><span class="ce"></span><button class="cr" data-cv2retry="1">جرب تاني</button></div>';
}
function paintConn(){
  var el=document.getElementById('cv2conn');if(!el)return;
  var ok=(S.conn==='ok');
  el.className='cv2conn '+(ok?'ok':'off');
  var ct=el.querySelector('.ct'),ce=el.querySelector('.ce');
  if(ct)ct.textContent=ok?'متصل':(S.conn==='off'?'مش متصل — بجرب تاني…':'بجرب أتصل…');
  if(ce)ce.textContent=ok?'':(S.connErr||'');
}
var _probing=0;
function probe(){
  if(_probing)return;_probing=1;
  get('/api2/health','t='+nowMs()).then(function(j){
    _probing=0;
    if(j){setConn('ok','');flushOutbox();if(!WOK())hardReset();}
    else{setConn('off',LASTERR||'health');}
  });
}

/* ---------- طابور إرسال بيعيد المحاولة لحد ما يوصل ---------- */
function outboxLoad(){try{var a=JSON.parse(ls('cv2_outbox','[]'));return (a&&a.length)?a:[];}catch(e){return [];}}
function outboxSave(){try{lss('cv2_outbox',JSON.stringify((S.outbox||[]).map(function(r){return {mid:r.mid,peer:r.peer,text:r.text};})));}catch(e){}}
function outboxAdd(rec){S.outbox=S.outbox||[];S.outbox.push(rec);outboxSave();}
function outboxDone(mid){S.outbox=(S.outbox||[]).filter(function(r){return r.mid!==mid;});outboxSave();}
function findMsg(mid){
  for(var k in S.msgs){var a=S.msgs[k]||[];for(var i=0;i<a.length;i++){if(a[i]&&a[i].id===mid)return {m:a[i],key:k};}}
  return null;
}
function applySent(rec,j){
  var f=findMsg(rec.mid);if(!f)return;
  var m=f.m,r=(j&&j.ok&&j.results&&j.results[0])||null;
  if(!r)return;
  m.pending=false;
  if(r.seq)m.seq=r.seq;
  m.state=r.live?'delivered':'sent';
  if(j.id)m.id=j.id;
  if(r.seq&&r.seq>S.seq){S.seq=r.seq;lss('cv2_seq',String(S.seq));}
  try{
    var own=r.owner?String(r.owner):'';
    if(own&&own!==String(f.key)){
      var nm0=(S.cur&&String(S.cur.peer)===String(f.key))?S.cur.name:((S.chats[f.key]||{}).peerName||own);
      rekey(f.key,own,nm0);setAlias(own,nm0);
    }
  }catch(e){}
  try{render();}catch(e){}
  setTimeout(function(){try{if(S.cur)refreshTicks(S.cur.peer);}catch(e){}},900);
}
function flushOutbox(){
  var arr=S.outbox||[];if(!arr.length)return;
  for(var i=0;i<arr.length;i++){
    (function(rec){
      if(rec.busy)return;rec.busy=1;
      post('/api2/send',{from:DEV(),to:rec.peer,text:rec.text,msgId:rec.mid}).then(function(j){
        rec.busy=0;
        if(j&&j.ok){setConn('ok','');outboxDone(rec.mid);applySent(rec,j);}
        else{setConn('off',LASTERR||'send');}
      });
    })(arr[i]);
  }
}
function connect(){
  if(S.ws&&(S.ws.readyState===0||S.ws.readyState===1))return;
  var w;
  try{w=new WebSocket(wsURL());}catch(e){S.wsFail=(S.wsFail||0)+1;setConn('off','ws unsupported');startPoll();return;}
  S.ws=w;
  var opened=false;
  var t=setTimeout(function(){if(!opened){try{w.close();}catch(e){}startPoll();}},5000);
  w.onopen=function(){opened=true;clearTimeout(t);S.wsOk=true;S.tries=0;stopPoll();setConn('ok','');wsSend({op:'hello',since:S.seq});flushOutbox();};
  w.onmessage=function(ev){
    markIn();
    var d=null;try{d=JSON.parse(ev.data);}catch(e){return;}
    if(!d||!d.op)return;
    if(d.op==='ready')return;
    if(d.op==='hello'){onHello(d);return;}
    if(d.op==='msg'){if(d.message)onMsg(d.message);return;}
    if(d.op==='tick'){onTick(d);return;}
    if(d.op==='typing'){onTyping(d.from,d.name,d.on);return;}
    if(d.op==='error')return;
  };
  w.onclose=function(ev){S.wsOk=false;S.ws=null;clearTimeout(t);S.tries++;if(!S.outbox||!S.outbox.length)setConn('off','ws '+(ev&&ev.code?ev.code:'closed'));if(S.tries>2)startPoll();setTimeout(connect,Math.min(15000,1000*Math.pow(2,Math.min(S.tries,4))));};
  w.onerror=function(){S.wsOk=false;setConn('off',LASTERR||'ws error');try{w.close();}catch(e){}if(!S.polling)startPoll();};
}

/* ---------- long-poll احتياطي ---------- */
function startPoll(){
  if(S.polling)return;S.polling=true;
  var gen=++S.pollAbort;
  (function loop(){
    if(!S.polling||gen!==S.pollAbort)return;
    get('/api2/pull','device='+encodeURIComponent(DEV())+'&since='+S.seq+'&wait=25000').then(function(j){
      if(!S.polling||gen!==S.pollAbort)return;
      if(j){
        markIn();setConn('ok','');flushOutbox();
        (j.messages||[]).forEach(onMsg);
        if(typeof j.seq==='number'&&j.seq>S.seq){S.seq=j.seq;lss('cv2_seq',String(S.seq));}
        (j.typing||[]).forEach(function(t){onTyping(t.peer,t.name,true);});
      }
      else setConn('off',LASTERR||'pull');
      setTimeout(loop,j?300:2000);
    });
  })();
}
function stopPoll(){S.polling=false;S.pollAbort++;}

/* ---------- استقبال ---------- */
function onHello(d){
  (d.messages||[]).forEach(onMsg);
  if(typeof d.seq==='number'&&d.seq>S.seq){S.seq=d.seq;lss('cv2_seq',String(S.seq));}
  (d.typing||[]).forEach(function(t){onTyping(t.peer,t.name,true);});
  refreshChats();
}
function onMsg(m){
  if(!m||!m.id)return;
  var from=String(m.from||'');
  if(from===DEV())return;                 /* صدى جهازي */
  var peer=from;
  var c=chatOf(peer);
  if(m.fromName&&!looksId(m.fromName))c.peerName=String(m.fromName);
  if(S.cur&&String(S.cur.peer)===peer&&c.peerName&&c.peerName!==peer&&(!S.cur.name||S.cur.name===peer||looksId(S.cur.name)))S.cur.name=c.peerName;
  if(typeof m.seq==='number'&&m.seq>S.seq){S.seq=m.seq;lss('cv2_seq',String(S.seq));}
  var arr=S.msgs[peer]||(S.msgs[peer]=[]);
  var found=false;
  for(var i=0;i<arr.length;i++){if(arr[i].id===m.id){found=true;break;}}
  if(!found){
    arr.push({id:m.id,seq:m.seq||0,from:from,text:String(m.text||''),ts:m.ts||nowMs(),state:m.state||'sent',mine:false});
    arr.sort(function(a,b){return (a.ts||0)-(b.ts||0);});
    c.lastText=String(m.text||'');c.lastTs=m.ts||nowMs();c.lastSeq=m.seq||c.lastSeq;c.lastFromMe=false;
    var viewing=S.open&&S.cur&&(String(S.cur.peer)===peer);
    ack(peer,m.seq||0);
    if(viewing){markRead(peer,m.seq||0);c.unread=0;}
    else{c.unread=(c.unread||0)+1;}
    paintTab();
    if(S.open&&viewing)render();
    else if(S.open)render();
    else paintTab();
    beep();
  }
}
function onTick(d){
  var peer=String(d.peer||''),st=String(d.state||'');
  var arr=S.msgs[peer]||[];
  for(var i=0;i<arr.length;i++){
    if(arr[i].mine&&arr[i].seq===d.seq){arr[i].state=st;}
  }
  if(S.open&&S.cur&&String(S.cur.peer)===peer)render();
}
function onTyping(from,name,on){
  var peer=String(from||'');
  if(!peer)return;
  if(name)chatOf(peer).peerName=String(name);
  S.typing[peer]=on?(nowMs()+6000):0;
  if(S.open&&S.cur&&String(S.cur.peer)===peer)render();
  else if(S.open)render();
}
function beep(){try{if(navigator.vibrate)navigator.vibrate(12);}catch(e){}}

function ack(peer,seq){
  if(!seq)return;
  /* HTTP دايماً: لو السوكيت بقى ميت من غير ما يقفل، الرسالة بتضيع */
  post('/api2/ack',{device:DEV(),peer:peer,seq:seq});
  if(WOK())wsSend({op:'ack',peer:peer,seq:seq});
}
function markRead(peer,seq){
  if(!seq)return;
  post('/api2/read',{device:DEV(),peer:peer,seq:seq});
  if(WOK())wsSend({op:'read',peer:peer,seq:seq});
}

/* ---------- قوائم ---------- */
function refreshChats(){
  return get('/api2/chats','device='+encodeURIComponent(DEV())).then(function(j){
    if(!j||!j.chats)return;
    j.chats.forEach(function(c){
      var k=chatKey(c.peer),o=chatOf(k);
      var nm=c.peerName||'';
      var al=aliasOf(k);
      if(al)nm=al;else if(!nm||looksId(nm))nm=o.peerName||nm;
      o.peerName=nm||o.peerName;
      if(S.cur&&String(S.cur.peer)===k&&nm&&nm!==k)S.cur.name=nm;
      o.lastText=c.lastText||'';o.lastTs=c.lastTs||0;o.lastSeq=c.lastSeq||0;
      o.unread=c.unread||0;o.lastFromMe=!!c.lastFromMe;
    });
    (j.typing||[]).forEach(function(t){S.typing[String(t.peer)]=nowMs()+6000;});
    try{lss('cv2_chats',JSON.stringify(j.chats));}catch(e){}
    paintTab();
    if(S.open&&!S.cur)render();
  });
}
function loadHistory(peer){
  return get('/api2/history','device='+encodeURIComponent(DEV())+'&peer='+encodeURIComponent(peer)+'&limit=50').then(function(j){
    if(!j||!j.messages)return;
    var arr=[];
    j.messages.forEach(function(m){
      var mine=String(m.from)===DEV();
      arr.push({id:m.id,seq:m.seq||0,from:String(m.from),text:String(m.text||''),ts:m.ts||0,state:m.state||'sent',mine:mine});
    });
    arr.sort(function(a,b){return (a.ts||0)-(b.ts||0);});
    S.msgs[peer]=arr;
    var last=arr[arr.length-1];
    if(last&&!last.mine)markRead(peer,last.seq);
    var c=chatOf(peer);c.unread=0;
    paintTab();
    return refreshTicks(peer);
  });
}
function refreshTicks(peer){
  return get('/api2/status','device='+encodeURIComponent(DEV())+'&peer='+encodeURIComponent(peer)).then(function(j){
    if(!j)return;
    var arr=S.msgs[peer]||[],maxRead=0;
    (j.items||[]).forEach(function(it){
      for(var i=0;i<arr.length;i++){if(arr[i].mine&&(arr[i].id===it.id||(it.seq&&arr[i].seq===it.seq))){arr[i].state=it.state;if(it.seq)arr[i].seq=it.seq;}}
      if(it.state==='read'&&it.seq>maxRead)maxRead=it.seq;
    });
    if(maxRead)for(var q=0;q<arr.length;q++){if(arr[q].mine&&arr[q].seq&&arr[q].seq<=maxRead)arr[q].state='read';}
    (j.typing||[]).forEach(function(t){S.typing[String(t.peer)]=nowMs()+6000;});
    if(S.open&&S.cur&&String(S.cur.peer)===String(peer))render();
  });
}

/* ---------- إرسال ---------- */
function sendText(text){
  text=String(text||'').replace(/\s+$/,'');
  if(!text||!S.cur)return;
  var peer=S.cur.peer;
  var mid='m'+nowMs().toString(36)+Math.random().toString(36).slice(2,6);
  var arr=S.msgs[peer]||(S.msgs[peer]=[]);
  var msg={id:mid,seq:0,from:DEV(),text:text,ts:nowMs(),state:'sent',mine:true,pending:true};
  arr.push(msg);
  var c=chatOf(peer);c.lastText=text;c.lastTs=msg.ts;c.lastFromMe=true;
  render();
  typingStop();
  /* الرسالة بتتحفظ في طابور وبتتبعت HTTP فورًا؛ لو الشبكة وقعت بتفضل في الطابور وبتعيد لوحدها */
  outboxAdd({mid:mid,peer:peer,text:text});
  if(WOK())wsSend({op:'send',to:peer,text:text,msgId:mid});
  flushOutbox();
}

/* ---------- توحيد مفتاح المحادثة مع معرّف الجهاز ---------- */
function rekey(oldK,newK,name){
  if(!oldK||!newK||oldK===newK)return;
  var a=S.msgs[oldK]||[],b=S.msgs[newK]||[];
  var seen={};b.forEach(function(m){seen[m.id]=1;});
  a.forEach(function(m){if(!seen[m.id])b.push(m);});
  b.sort(function(x,y){return (x.ts||0)-(y.ts||0);});
  S.msgs[newK]=b;delete S.msgs[oldK];
  var co=S.chats[oldK],cn=chatOf(newK);
  if(co){cn.peerName=name||co.peerName||cn.peerName;cn.lastText=co.lastText||cn.lastText;cn.lastTs=Math.max(co.lastTs||0,cn.lastTs||0);cn.lastFromMe=co.lastFromMe;cn.unread=co.unread||0;delete S.chats[oldK];}
  if(S.cur&&String(S.cur.peer)===String(oldK)){S.cur.peer=newK;if(name)S.cur.name=name;}
}

/* ---------- «يكتب…» ---------- */
var tyTimer=0,tyOn=false,tyOff=0;
function typingStart(){
  if(!S.cur)return;
  var peer=S.cur.peer;
  clearTimeout(tyTimer);
  tyTimer=setTimeout(function(){
    if(!tyOn){tyOn=true;if(WOK())wsSend({op:'typing',to:peer,on:true});else post('/api2/typing',{from:DEV(),to:peer,on:true});}
    clearTimeout(tyOff);
    tyOff=setTimeout(typingStop,2500);
  },350);
}
function typingStop(){
  clearTimeout(tyTimer);clearTimeout(tyOff);
  if(!tyOn)return;
  tyOn=false;
  var peer=S.cur&&S.cur.peer;
  if(!peer)return;
  if(WOK())wsSend({op:'typing',to:peer,on:false});else post('/api2/typing',{from:DEV(),to:peer,on:false});
}

/* ---------- الرسم ---------- */
var CSS=[
'#cv2{position:fixed;top:0;left:0;right:0;bottom:0;z-index:99999;background:#F7FAFF;display:flex;flex-direction:column;font-family:Tajawal,"Segoe UI",Tahoma,sans-serif;color:#2A2028;overflow:hidden;height:100vh;height:100dvh;max-height:100dvh}',
'#cv2 .cv2hd{display:flex;align-items:center;gap:10px;padding:12px 14px;background:#fff;border-bottom:1px solid #E9EFF5;flex:0 0 auto}',
'#cv2 .cv2hd .bk{width:34px;height:34px;border:0;background:transparent;display:grid;place-items:center;cursor:pointer;border-radius:10px}',
'#cv2 .cv2hd .tt{font-size:17px;font-weight:700;line-height:1.2;white-space:nowrap}',
'#cv2 .cv2hd .sb{font-size:12px;color:#7C8A93;margin-top:2px;min-height:15px}',
'#cv2 .cv2hd .sp{flex:1}',
'#cv2 .cv2hd .add{width:34px;height:34px;border-radius:10px;border:1.5px solid '+P_ME+';background:#fff;color:'+P_ME+';font-size:20px;font-weight:700;line-height:1;cursor:pointer}',
'#cv2 .cv2body{flex:1;overflow-y:auto;-webkit-overflow-scrolling:touch;padding:0 12px 16px}',
'#cv2 .cv2fade{position:sticky;top:0;height:28px;margin:0 -12px;flex:none;pointer-events:none;z-index:3;background:linear-gradient(#fff 58%,rgba(255,255,255,0))}',
'#cv2 .cv2row{display:flex;align-items:center;gap:10px;width:100%;background:#fff;border:0;border-bottom:1px solid #EEF3F7;padding:12px 14px;cursor:pointer;text-align:start;font-family:inherit}',
'#cv2 .cv2row .av{width:40px;height:40px;border-radius:12px;background:#F1F5FA;display:grid;place-items:center;font-weight:700;color:#5B6B73;flex:0 0 auto}',
'#cv2 .cv2row .tx{flex:1;min-width:0}',
'#cv2 .cv2row .nm{font-size:15px;font-weight:700;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}',
'#cv2 .cv2row .ms{font-size:12.5px;color:#7C8A93;margin-top:3px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}',
'#cv2 .cv2row .rt{display:flex;flex-direction:column;align-items:flex-end;gap:5px;flex:0 0 auto}',
'#cv2 .cv2row .tm{font-size:11px;color:#9AA0A6}',
'#cv2 .cv2row .bd{min-width:19px;height:19px;padding:0 5px;border-radius:10px;background:'+RED+';color:#fff;font-size:11.5px;font-weight:700;display:inline-flex;align-items:center;justify-content:center}',
'#cv2 .cv2empty{padding:40px 20px;text-align:center;color:#7C8A93;font-size:14px}',
'#cv2 .cvl{display:flex;flex-direction:column;padding:6px 0 4px}',
'#cv2 .cb{width:fit-content;max-width:75%;padding:9px 12px 8px;font-size:14.5px;line-height:1.45;margin:6px 0;background:#fff;border-radius:10px;word-break:break-word;white-space:pre-wrap}',
'#cv2 .cb.me{align-self:flex-end;border:2px solid '+P_ME+';box-shadow:inset 0 0 0 2px #fff,inset 0 0 0 3.4px '+P_ME+'}',
'#cv2 .cb.them{align-self:flex-start;border:2px solid '+P_OT+';box-shadow:inset 0 0 0 2px #fff,inset 0 0 0 3.4px '+P_OT+'}',
'#cv2 .cb .bt{display:flex;align-items:center;gap:4px;margin-top:3px;font-size:11px;color:#9AA0A6;justify-content:flex-end}',
'#cv2 .cb.me .bt{justify-content:flex-end}',
'#cv2 .tk{width:20px;height:11px;fill:none;stroke:#9AA0A6;stroke-width:2.2;stroke-linecap:round;stroke-linejoin:round}',
'#cv2 .tk.rd{stroke:'+RED+'}',
'#cv2 .cv2typ{font-size:12.5px;color:#7C8A93;padding:2px 4px 8px;display:flex;align-items:center;gap:6px}',
'#cv2 .cv2typ i{width:6px;height:6px;border-radius:50%;background:'+P_OT+';display:inline-block;animation:cv2b 1s infinite}',
'#cv2 .cv2typ i:nth-child(2){animation-delay:.15s}#cv2 .cv2typ i:nth-child(3){animation-delay:.3s}',
'@keyframes cv2b{0%,80%,100%{opacity:.25;transform:translateY(0)}40%{opacity:1;transform:translateY(-2px)}}',
'#cv2 .cv2cmp{flex:0 0 auto;display:flex;align-items:center;gap:8px;padding:9px 10px calc(9px + env(safe-area-inset-bottom));background:#F7FAFF;border-top:1px solid #E9EFF5}',
'#cv2 .cv2cmp .fld{flex:1;min-width:0;height:44px;border:2px solid '+P_ME+';border-radius:12px;background:#fff;padding:0 14px;font-family:inherit;font-size:15px;color:#2A2028;outline:none}',
'#cv2 .cv2cmp .ic{width:42px;height:42px;flex:0 0 auto;border:2px solid '+P_ME+';border-radius:12px;background:#fff;display:grid;place-items:center;cursor:pointer;padding:0}',
'#cv2 .cv2cmp .fld{height:42px}',
'#cv2 .cv2cmp .snd[disabled]{opacity:.4}',
'#cv2 .cv2cmp .snd:not([disabled]){box-shadow:0 2px 8px rgba(180,155,240,.35)}',
'#cv2 .cv2sheet{position:absolute;inset:0;background:rgba(20,30,40,.35);display:flex;align-items:flex-end;z-index:5}',
'#cv2 .cv2sheet .in{background:#fff;width:100%;border-radius:16px 16px 0 0;padding:16px 14px calc(16px + env(safe-area-inset-bottom))}',
'#cv2 .cv2sheet h3{margin:0 0 10px;font-size:15px}',
'#cv2 .cv2sheet input{width:100%;height:44px;border:2px solid '+P_ME+';border-radius:12px;padding:0 12px;font-family:inherit;font-size:15px;outline:none;margin-bottom:8px}',
'#cv2 .cv2sheet button.go{width:100%;height:44px;border:0;border-radius:12px;background:'+P_ME+';color:#fff;font-family:inherit;font-size:15px;font-weight:700;cursor:pointer}',
'#cv2 .cv2conn{display:flex;align-items:center;gap:7px;padding:6px 12px;font-size:12px;line-height:1.5;background:#FFF6E5;color:#8A5A00;border-bottom:1px solid #F2E2C4;flex:none}',
'#cv2 .cv2conn.ok{background:#EFFBF2;color:#1B6B3A;border-bottom-color:#D8EFDF}',
'#cv2 .cv2conn .cd{width:7px;height:7px;border-radius:50%;background:currentColor;flex:none}',
'#cv2 .cv2conn .ct{flex:none}',
'#cv2 .cv2conn .ce{opacity:.72;font-size:11px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;max-width:34%;direction:ltr}',
'#cv2 .cv2conn .cr{margin-inline-start:auto;flex:none;font:inherit;font-size:12px;padding:4px 10px;border-radius:8px;border:1px solid currentColor;background:#fff;color:inherit}',
'#cv2 .cv2toast{position:absolute;left:50%;bottom:90px;transform:translateX(-50%);background:rgba(30,40,50,.92);color:#fff;font-size:13px;padding:9px 14px;border-radius:20px;z-index:9;max-width:80%;text-align:center}'
].join('');

function injectCSS(){if(document.getElementById('cv2css'))return;var s=document.createElement('style');s.id='cv2css';s.textContent=CSS;(document.head||document.documentElement).appendChild(s);}

function tk(state){
  var two=(state==='delivered'||state==='read');
  var cls=(state==='read')?'tk rd':'tk';
  if(two){
    return '<svg class="'+cls+'" viewBox="0 0 26 12"><path d="M1 6.2l3.6 3.6L11.6 2.4"/><path d="M9.4 9.8L16.2 2.4"/></svg>';
  }
  return '<svg class="'+cls+'" viewBox="0 0 26 12"><path d="M1 6.2l3.6 3.6L11.6 2.4"/></svg>';
}

/* المساعد جاهز دايمًا في القايمة — مش محتاج يكتب أي حاجة في + */
function ensureAssistant(){
  var c=S.chats[ASSIST];
  if(!c){c=S.chats[ASSIST]={peer:ASSIST,peerName:ASSIST_NAME,lastText:'',lastTs:0,lastSeq:0,unread:0,lastFromMe:false};}
  if(!c.peerName||looksId(c.peerName))c.peerName=ASSIST_NAME;
  setAlias(ASSIST,ASSIST_NAME);
}
function viewList(){
  ensureAssistant();
  var keys=Object.keys(S.chats).filter(function(k){return k!==ASSIST&&S.chats[k]&&(S.chats[k].lastTs||S.chats[k].unread);});
  keys.sort(function(a,b){return (S.chats[b].lastTs||0)-(S.chats[a].lastTs||0);});
  keys.unshift(ASSIST);
  var h='<div class="cv2hd"><button class="bk" data-cv2back="1" aria-label="رجوع"><svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="#2A2028" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M15 5l-7 7 7 7"/></svg></button><div><div class="tt">المراسلة</div><div class="sb">'+(keys.length?keys.length+' محادثة':'')+'</div></div><div class="sp"></div><button class="add" data-cv2new="1" aria-label="محادثة جديدة">+</button></div>'+connHTML()+'<div class="cv2body">';
  /* صف المساعد موجود دايمًا، فمفيش حالة «مفيش محادثات» */
  keys.forEach(function(k){
    var c=S.chats[k];
    var un=c.unread||0;
    var dnm=dispName(k,c.peerName);
    var ini=esc(String(dnm||'?').replace(/^(أ\.|م\.|الأستاذ)\s*/,'').charAt(0));
    var pv=c.lastText||(k===ASSIST?'مساعدك الشخصي — اسأل أي حاجة':'');
    h+='<button class="cv2row" data-cv2open="'+encodeURIComponent(k)+'"><span class="av">'+ini+'</span><span class="tx"><div class="nm">'+esc(dnm)+'</div><div class="ms">'+esc((c.lastFromMe?'أنت: ':'')+pv)+'</div></span><span class="rt"><span class="tm">'+esc(c.lastTs?hhmm(c.lastTs):'')+'</span>'+(un>0?'<span class="bd">'+(un>99?'99+':un)+'</span>':'')+'</span></button>';
  });
  h+='</div>';
  return h;
}

function bubblesHTML(){
  var peer=S.cur.peer;
  var arr=S.msgs[peer]||[];
  var isTyping=(S.typing[peer]||0)>nowMs();
  var h='<div class="cvl"><div class="cv2fade"></div>';
  arr.forEach(function(m){
    h+='<div class="cb '+(m.mine?'me':'them')+'">'+esc(m.text)+'<div class="bt"><span>'+esc(hhmm(m.ts))+'</span>'+(m.mine?tk(m.state):'')+'</div></div>';
  });
  if(isTyping)h+='<div class="cv2typ"><i></i><i></i><i></i> يكتب…</div>';
  return h+'</div>';
}
function threadHeader(){
  var peer=S.cur.peer,name=dispName(peer,S.cur.name);
  var isTyping=(S.typing[peer]||0)>nowMs();
  return '<div class="cv2hd"><button class="bk" data-cv2back="1" aria-label="رجوع"><svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="#2A2028" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M15 5l-7 7 7 7"/></svg></button><div><div class="tt" id="cv2tt">'+esc(name)+'</div><div class="sb" id="cv2sb">'+(isTyping?'يكتب…':'')+'</div></div><div class="sp"></div></div>';
}
function composerHTML(){
  return '<div class="cv2cmp"><input class="fld" id="cv2in" type="text" placeholder="اكتب رسالتك…" maxlength="2000" autocomplete="off" enterkeyhint="send"><button class="ic" data-cv2att="pin" aria-label="مرفق"><svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="'+P_ME+'" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M21 11.5l-8.4 8.4a5 5 0 0 1-7.1-7.1l8.5-8.5a3.4 3.4 0 0 1 4.8 4.8l-8.5 8.5a1.8 1.8 0 0 1-2.5-2.5l7.8-7.8"/></svg></button><button class="ic" data-cv2att="media" aria-label="صورة أو فيديو"><svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="'+P_ME+'" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="5" width="18" height="14" rx="3"/><circle cx="8.5" cy="10" r="1.4"/><path d="M21 16l-4.5-4.5L9 19"/></svg></button><button class="ic snd" id="cv2snd" data-cv2send="1" disabled aria-label="إرسال"><svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="'+P_ME+'" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12h15"/><path d="M13 6l6 6-6 6"/></svg></button></div>';
}
function viewThread(){return threadHeader()+connHTML()+'<div class="cv2body" id="cv2body">'+bubblesHTML()+'</div>'+composerHTML();}
/* أي رسالة تحت الهيدر تبان كاملة: نزحلق لحد ما أول فقاعة ظاهرة تبقى كاملة */
function snapTop(){
  try{
    var b=document.getElementById('cv2body');if(!b)return;
    var bb=b.getBoundingClientRect(),top=bb.top,bot=bb.bottom;
    var cbs=b.querySelectorAll('.cb');if(!cbs.length)return;
    var first=null;
    for(var i=0;i<cbs.length;i++){
      var r=cbs[i].getBoundingClientRect();
      if(r.bottom>top+2){first=r;break;}
    }
    if(!first||first.top>=top-1)return;
    var before=b.scrollTop;
    b.scrollTop+=(first.top-top);
    var last=cbs[cbs.length-1].getBoundingClientRect();
    /* لو الزحلقة دي بتقص آخر رسالة، ارجع زي ما كنت */
    if(last.bottom>bot+1)b.scrollTop=before;
  }catch(e){}
}
function paintThread(){
  var b=document.getElementById('cv2body');
  if(!b)return;
  var atBottom=(b.scrollHeight-b.scrollTop-b.clientHeight)<60;
  b.innerHTML=bubblesHTML();
  if(atBottom){b.scrollTop=b.scrollHeight;snapTop();}
  var tt=document.getElementById('cv2tt');if(tt&&S.cur)tt.textContent=dispName(S.cur.peer,S.cur.name);
  var sb=document.getElementById('cv2sb');if(sb)sb.textContent=((S.typing[S.cur.peer]||0)>nowMs())?'يكتب…':'';
  var snd=document.getElementById('cv2snd'),inp=document.getElementById('cv2in');
  if(snd&&inp)snd.disabled=!String(inp.value||'').trim();
}

function render(){
  var root=document.getElementById('cv2');
  if(!root)return;
  var body=document.getElementById('cv2body');
  var atBottom=true,st=0;
  if(body){atBottom=(body.scrollHeight-body.scrollTop-body.clientHeight)<40;st=body.scrollTop;}
  var val=(document.getElementById('cv2in')||{}).value||'';
  var focus=false;try{focus=document.activeElement&&document.activeElement.id==='cv2in';}catch(e){}
  var mounted=S.mode;
  if(S.cur&&mounted==='thread'&&document.getElementById('cv2body')){
    paintThread();
  }else{
    root.innerHTML=S.cur?viewThread():viewList();
    S.mode=S.cur?'thread':'list';
    if(S.cur){
      var b2=document.getElementById('cv2body');
      if(b2){b2.scrollTop=b2.scrollHeight;snapTop();}
      var inp=document.getElementById('cv2in');
      if(inp){if(val)inp.value=val;var snd=document.getElementById('cv2snd');if(snd)snd.disabled=!String(inp.value||'').trim();}
    }
  }
  paintTab();
  paintConn();
}

function toast(msg){
  var root=document.getElementById('cv2');if(!root)return;
  var old=root.querySelector('.cv2toast');if(old)old.remove();
  var d=document.createElement('div');d.className='cv2toast';d.textContent=msg;root.appendChild(d);
  setTimeout(function(){try{d.remove();}catch(e){}},2200);
}

/* ---------- فتح/غلق ---------- */
function ensureRoot(){
  var r=document.getElementById('cv2');
  if(!r){r=document.createElement('div');r.id='cv2';(document.documentElement||document.body).appendChild(r);}
  return r;
}
function lockScroll(on){
  try{
    var h=document.documentElement,b=document.body;
    if(on){S._sv=window.scrollY||0;h.style.overflow='hidden';b.style.overflow='hidden';try{window.scrollTo(0,0);}catch(e){}
      var de=document.documentElement,bo=document.body;
      if(getComputedStyle(bo).transform!=='none'||getComputedStyle(de).transform!=='none'){S._tr=1;}
    }
    else{h.style.overflow='';b.style.overflow='';try{window.scrollTo(0,S._sv||0);}catch(e){}}
  }catch(e){}
}
function openList(){
  injectCSS();ensureRoot();lockScroll(true);S.open=true;S.cur=null;S.mode=null;render();
  refreshChats();
  try{history.pushState({cv2:1},'');}catch(e){}
}
function startTicks(){
  clearInterval(S.tickTimer);
  S.tickTimer=setInterval(function(){try{if(S.open&&S.cur)refreshTicks(S.cur.peer);}catch(e){}},2000);
}
function openThread(peer,name){
  injectCSS();ensureRoot();lockScroll(true);S.open=true;S.cur={peer:peer,name:name||peer};S.mode=null;render();
  loadHistory(peer).then(function(){render();});
  startTicks();
  try{history.pushState({cv2:1},'');}catch(e){}
}
function close(){
  var r=document.getElementById('cv2');
  if(r)r.remove();
  S.open=false;S.cur=null;S.mode=null;clearInterval(S.tickTimer);lockScroll(false);
  try{if(typeof render==='function')render();}catch(e){}
}

/* ---------- أحداث ---------- */
document.addEventListener('click',function(e){
  var t=e.target;
  if(!t||!t.closest)return;
  var entry=t.closest('[data-go="msgs"]');
  if(entry&&!t.closest('#cv2')){
    e.preventDefault();e.stopPropagation();
    openList();
    return;
  }
},true);

document.addEventListener('click',function(e){
  var t=e.target;if(!t||!t.closest)return;
  if(!t.closest('#cv2'))return;
  var b=t.closest('[data-cv2back]');
  if(b){
    if(S.cur){S.cur=null;clearInterval(S.tickTimer);render();refreshChats();}
    else close();
    return;
  }
  var o=t.closest('[data-cv2open]');
  if(o){openThread(decodeURIComponent(o.getAttribute('data-cv2open')||''),null);return;}
  var nw=t.closest('[data-cv2new]');
  if(nw){newChatSheet();return;}
  var sd=t.closest('[data-cv2send]');
  if(sd){
    var inp=document.getElementById('cv2in');
    if(inp){var v=inp.value;inp.value='';sd.disabled=true;sendText(v);try{inp.focus();}catch(e){}}
    return;
  }
  var rt=t.closest('[data-cv2retry]');
  if(rt){
    S.conn='';S.connErr='';paintConn();
    try{register();}catch(e){}
    try{hardReset();}catch(e){}
    probe();flushOutbox();
    return;
  }
  var at=t.closest('[data-cv2att]');
  if(at){toast('المرفقات هتتفعل في الخطوة الجاية');return;}
});

document.addEventListener('input',function(e){
  var t=e.target;
  if(t&&t.id==='cv2in'){
    typingStart();
    var snd=document.getElementById('cv2snd');
    if(snd)snd.disabled=!String(t.value||'').trim();
  }
},true);

document.addEventListener('keydown',function(e){
  var t=e.target;
  if(t&&t.id==='cv2in'&&(e.key==='Enter'||e.keyCode===13)){
    e.preventDefault();
    var v=t.value;t.value='';
    sendText(v);
  }
},true);

window.addEventListener('popstate',function(){
  if(!S.open)return;
  if(S.cur){S.cur=null;clearInterval(S.tickTimer);render();refreshChats();try{history.pushState({cv2:1},'');}catch(e){}}
  else{close();}
});

function newChatSheet(){
  var root=document.getElementById('cv2');if(!root)return;
  var old=root.querySelector('.cv2sheet');if(old)old.remove();
  var d=document.createElement('div');d.className='cv2sheet';
  d.innerHTML='<div class="in"><h3>محادثة جديدة</h3><input id="cv2newto" type="text" placeholder="الاسم أو @المعرّف" autocomplete="off"><input id="cv2newtxt" type="text" placeholder="اكتب أول رسالة…" autocomplete="off"><button class="go" data-cv2send="1">ابدأ المحادثة</button></div>';
  root.appendChild(d);
  d.addEventListener('click',function(e){
    if(e.target===d){d.remove();return;}
    var g=e.target.closest('[data-cv2send]');
    if(!g)return;
    var to=String((document.getElementById('cv2newto')||{}).value||'').trim();
    var tx=String((document.getElementById('cv2newtxt')||{}).value||'').trim();
    if(!to){toast('اكتب الاسم');return;}
    if(/مساعد|assistant/i.test(to)){to=ASSIST;setAlias(ASSIST,ASSIST_NAME);}
    d.remove();
    S.cur={peer:to,name:to};
    if(!looksId(to))setAlias(to,to);
    render();
    startTicks();
    loadHistory(to).then(function(){
      sendText(tx||'السلام عليكم');
      setTimeout(function(){refreshChats();},1200);
    });
  });
}

/* ---------- تشغيل ---------- */
function restoreChats(){
  try{
    var a=JSON.parse(ls('cv2_chats','[]')||'[]');
    if(!Array.isArray(a))return;
    a.forEach(function(c){
      if(!c||!c.peer)return;
      var o=chatOf(c.peer);
      o.peerName=c.peerName||o.peerName;o.lastText=c.lastText||'';o.lastTs=c.lastTs||0;
      o.lastSeq=c.lastSeq||0;o.unread=c.unread||0;o.lastFromMe=!!c.lastFromMe;
    });
  }catch(e){}
}
function boot(){
  injectCSS();
  restoreChats();
  S.outbox=outboxLoad();
  try{connect();}catch(e){}
  register().then(function(){connect();refreshChats();});
  ensureAssistant();
  setInterval(function(){try{register();}catch(e){}},20000);
  setInterval(function(){try{paintTab();}catch(e){}},3000);
  setInterval(function(){try{if(S.open)refreshChats();}catch(e){}},6000);
  setInterval(function(){try{if(!WOK()&&!S.polling)startPoll();}catch(e){}},8000);
  setInterval(function(){try{if((S.outbox||[]).length)flushOutbox();}catch(e){}},5000);
  setInterval(function(){try{if(!WOK()||S.conn!=='ok')probe();}catch(e){}},10000);
  setTimeout(function(){try{probe();}catch(e){}},1500);
  setInterval(function(){
    try{
      if(WOK())wsSend({op:'ping'});
      if(nowMs()-_lastIn>90000)hardReset();
    }catch(e){}
  },30000);
  document.addEventListener('visibilitychange',function(){
    try{
      if(document.hidden)return;
      if(!WOK())hardReset();
      probe();flushOutbox();
      if(S.open)refreshChats();
      if(S.open&&S.cur)refreshTicks(S.cur.peer);
    }catch(e){}
  });
  window.addEventListener('online',function(){try{setConn('','');probe();flushOutbox();if(!WOK())hardReset();}catch(e){}});
  window.addEventListener('offline',function(){try{S.wsOk=false;}catch(e){}});
  if(!WOK())setTimeout(function(){if(!WOK())startPoll();},6000);
  fcmPoll();
}
if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',boot);else boot();
window.__CV2API={open:openList,openThread:openThread,close:close,send:sendText,state:S,re:register,name:MYNAME,refresh:refreshChats};
})();
