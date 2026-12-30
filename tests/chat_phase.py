#!/usr/bin/env python3
"""جولة قصيرة من محادثة مستمرة (توصل ١٠٠ ثانية) — الحالة محفوظة في بروفايلين ثابتين."""
import json, sys, time, urllib.parse
sys.path.insert(0, 'tests')
from chat_live_e2e import Tab, peers_of, SET

LIVE = 'https://morshed-teacher.surge.sh/index.html'
PHASE = int(sys.argv[1]) if len(sys.argv) > 1 else 1
RUN = sys.argv[2] if len(sys.argv) > 2 else 'r1'
PAIRS = {'r1': ('مراد القرم','مراد البربري'), 'r2': ('ناهد الشرقاوي','نبيل الشرقاوي'),
         'r3': ('سماح العدل','سامر العدل'), 'r4': ('رأفت الجزار','رضوى الجزار')}
NA, NB = PAIRS.get(RUN, PAIRS['r1'])
DEVA, DEVB = 'catchA' + RUN, 'catchB' + RUN
PROFA, PROFB = '/tmp/profA' + RUN, '/tmp/profB' + RUN

def open_tab(port, prof, dev, first, last):
    T = Tab(port, prof)
    try:
        T.send('Page.addScriptToEvaluateOnNewDocument', source=(
            "try{localStorage.setItem('mr_dev','%s');localStorage.setItem('tname','%s');localStorage.setItem('tname2','%s');"
            "localStorage.setItem('mr_uid','uid-%s');}catch(e){}" % (dev, first, last, dev)))
    except Exception:
        pass
    return T

A = open_tab(9241, PROFA, DEVA, NA.split(' ')[0], NA.split(' ')[1])
B = open_tab(9242, PROFB, DEVB, NB.split(' ')[0], NB.split(' ')[1])
out = {'phase': PHASE}
try:
    A.go(LIVE + '?guest=1&cb=%d' % time.time()); time.sleep(4)
    B.go(LIVE + '?guest=1&cb=%d' % time.time()); time.sleep(4)
    for _ in range(8):
        n = peers_of()
        if NA in n and NB in n: break
        time.sleep(1)
    out['gate'] = (NA in n and NB in n)
    A.go(LIVE + '?guest=1&go=dm&who=' + urllib.parse.quote(NB) + '&cb=%d' % time.time()); time.sleep(5)
    B.go(LIVE + '?guest=1&go=dm&who=' + urllib.parse.quote(NA) + '&cb=%d' % time.time()); time.sleep(5)
    out['A_dm'] = A.ev("!!document.querySelector('.dmpage')")
    out['B_dm'] = B.ev("!!document.querySelector('.dmpage')")

    def send(T, txt):
        T.ev(SET + "var i=document.getElementById('cdmin');s.call(i,%s);i.dispatchEvent(new Event('input',{bubbles:true}));" % json.dumps(txt))
        time.sleep(0.3); T.tap('.dmsend')

    t0 = time.time(); n0 = (PHASE - 1) * 7
    for k in range(7):
        n = n0 + k + 1
        who = 'A' if n % 2 else 'B'
        sender, recv = (A, B) if who == 'A' else (B, A)
        if k == 2:
            labs = []
            for _i in range(3):
                sender.ev(SET + "var i=document.getElementById('cdmin');s.call(i,'بكتب '+Date.now());i.dispatchEvent(new Event('input',{bubbles:true}));")
                time.sleep(1.1)
                labs.append(recv.ev("(function(){var e=document.querySelector('.dmnm .typinglbl');return e?e.textContent:'NONE'})()"))
            out['typing_while'] = labs
            sender.ev(SET + "var i=document.getElementById('cdmin');s.call(i,'');i.dispatchEvent(new Event('input',{bubbles:true}));")
        send(sender, 'رسالة %d من %s' % (n, who))
        time.sleep(8)
    time.sleep(4)
    out['elapsed'] = round(time.time() - t0, 1)
    def arr(T, peer):
        return json.loads(T.ev("JSON.stringify((JSON.parse(localStorage.getItem('mr_dm')||'{}')[%s]||[]).map(function(m){return {f:m.f,x:m.x,ts:m.ts,rd:m.rd}}))" % json.dumps(peer)))
    a = arr(A, NB); b = arr(B, NA)
    out['A_n'] = len(a); out['B_n'] = len(b)
    out['A_unique'] = len(set(x['x'] for x in a)); out['B_unique'] = len(set(x['x'] for x in b))
    out['A_ordered'] = all(a[i]['ts'] <= a[i+1]['ts'] for i in range(len(a)-1))
    out['B_ordered'] = all(b[i]['ts'] <= b[i+1]['ts'] for i in range(len(b)-1))
    out['A_teal'] = A.ev("document.querySelectorAll('.dmlist .dtk.rdk').length")
    out['A_grey'] = A.ev("document.querySelectorAll('.dmlist .dtk:not(.rdk)').length")
    def sides(T):
        return T.ev("(function(){var o=[];document.querySelectorAll('.dmpage .bub').forEach(function(b){var r=b.getBoundingClientRect();o.push((b.className.indexOf('me')>=0?'me':'them')+':'+((r.left+r.width/2)>window.innerWidth/2?'right':'left'))});return JSON.stringify(o.slice(-3))})()")
    out['sides_A'] = sides(A); out['sides_B'] = sides(B)
    A.shot('/downloads/phase-A.png'); B.shot('/downloads/phase-B.png')
finally:
    print(json.dumps(out, ensure_ascii=False))
    # إغلاق مهذّب عشان الـlocalStorage يتكتب على القرص قبل قفل المتصفح
    for T in (A, B):
        try:
            T.send('Page.close')
        except Exception:
            pass
    time.sleep(3)
    A.close(); B.close()
