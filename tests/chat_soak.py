#!/usr/bin/env python3
"""محادثة حقيقية مستمرة: رسالة كل ~12 ثانية في الاتجاهين، مع قياس الثبات والترتيب والتيكات."""
import json, sys, time, urllib.parse, tempfile
sys.path.insert(0, 'tests')
from chat_live_e2e import Tab, peers_of, SET

LIVE = sys.argv[1] if len(sys.argv) > 1 else 'https://morshed-teacher.surge.sh/index.html'
DUR = int(sys.argv[2]) if len(sys.argv) > 2 else 300
stamp = str(int(time.time()))
firsts = ['هالة','مراد','سنية','توفيق','نجلاء','رشاد']
lasts = ['الفوال','الشامي','القرم','البربري','العسال','الحلبي']
ex = set(peers_of())
free = [(f, l) for f in firsts for l in lasts if (f + ' ' + l) not in ex]
NA, NB = free[0][0] + ' ' + free[0][1], free[1][0] + ' ' + free[1][1]
A = Tab(9241, tempfile.mkdtemp(prefix='chrKSA')); B = Tab(9242, tempfile.mkdtemp(prefix='chrKSB'))
rep = {'live': LIVE, 'duration': DUR, 'names': [NA, NB]}

def setup(T, first, last, dev_id):
    # نبدأ الـlocalStorage بالقيم الجاهزة قبل تحميل الصفحة: مفيش شاشة إعداد ولا انتظار
    try:
        T.send('Page.addScriptToEvaluateOnNewDocument', source=(
            "try{localStorage.setItem('mr_dev','%s');localStorage.setItem('tname','%s');localStorage.setItem('tname2','%s');"
            "localStorage.setItem('mr_uid','uid-%s');}catch(e){}" % (dev_id, first, last, dev_id)))
    except Exception:
        pass
    T.go(LIVE + '?guest=1&cb=' + stamp)
    for _ in range(5):
        time.sleep(1)
        if T.ev("!!document.getElementById('setup')"): break
    T.ev("document.getElementById('ddspecbtn').click()"); time.sleep(0.5)
    T.ev("[...document.querySelectorAll('#ddspeclist button')].find(function(b){return b.getAttribute('data-s').indexOf('لغة عربية')===0}).click()"); time.sleep(0.5)
    for fid, val in (('tnin', first), ('tnin2', last)):
        for _k in range(4):
            T.ev(SET + "var i=document.getElementById(%s);s.call(i,%s);i.dispatchEvent(new Event('input',{bubbles:true}));" % (json.dumps(fid), json.dumps(val)))
            time.sleep(0.4)
            if T.ev("(document.getElementById(%s)||{}).value" % json.dumps(fid)) == val: break
    T.ev("document.getElementById('ddgenbtn').click()"); time.sleep(0.5)
    T.ev("[...document.querySelectorAll('#ddgenlist button')].find(function(b){return b.getAttribute('data-g')==='m'}).click()"); time.sleep(0.5)
    T.ev("document.getElementById('tnok').click()"); time.sleep(4)

try:
    devA = 'soakA' + stamp[-6:]
    devB = 'soakB' + stamp[-6:]
    setup(A, NA.split(' ')[0], NA.split(' ')[1], devA)
    setup(B, NB.split(' ')[0], NB.split(' ')[1], devB)
    for _ in range(20):
        n = peers_of()
        if NA in n and NB in n: break
        time.sleep(1.5)
    rep['gate'] = (NA in n and NB in n)
    print('gate', rep['gate'], NA, NB, flush=True)
    A.go(LIVE + '?guest=1&go=dm&who=' + urllib.parse.quote(NB) + '&cb=' + stamp); time.sleep(7)
    print('A dm open:', A.ev("!!document.querySelector('.dmpage')"), flush=True)
    B.go(LIVE + '?guest=1&go=dm&who=' + urllib.parse.quote(NA) + '&cb=' + stamp); time.sleep(7)
    print('B dm open:', B.ev("!!document.querySelector('.dmpage')"), flush=True)

    def send(T, txt):
        T.ev(SET + "var i=document.getElementById('cdmin');s.call(i,%s);i.dispatchEvent(new Event('input',{bubbles:true}));" % json.dumps(txt))
        time.sleep(0.35)
        T.tap('.dmsend')

    t0 = time.time(); sent = []; n = 0; typing_samples = []
    # أول ٦ رسايل عشان المحادثة تطول، وبعدها نسيب A فوق ونقيس القفز
    while time.time() - t0 < DUR:
        n += 1
        who = 'A' if n % 2 else 'B'
        txt = 'رسالة %d من %s' % (n, who)
        (A if who == 'A' else B).ev("window.__scrollChanges=window.__scrollChanges||[];(function(){var l=document.querySelector('.dmlist');if(l&&!l.__hooked){l.__hooked=1;l.addEventListener('scroll',function(){window.__scrollChanges.push(Math.round(l.scrollTop));});}})()")
        sender = A if who == 'A' else B
        recv = B if who == 'A' else A
        # مؤشر الكتابة: نكتب من غير ما نبعت، وناخد عيّنة من شاشة المستقبل
        if n % 4 == 0:
            lab = []
            for _k in range(3):
                sender.ev(SET + "var i=document.getElementById('cdmin');s.call(i,'بكتب '+Date.now());i.dispatchEvent(new Event('input',{bubbles:true}));")
                time.sleep(1.2)
                lab.append(recv.ev("(function(){var e=document.querySelector('.dmnm .typinglbl');return e?e.textContent:'NONE'})()"))
            typing_samples.append({'n': n, 'labels': lab})
            sender.ev(SET + "var i=document.getElementById('cdmin');s.call(i,'');i.dispatchEvent(new Event('input',{bubbles:true}));")
            time.sleep(6)
            typing_samples.append({'n': n, 'after': recv.ev("(function(){var e=document.querySelector('.dmnm .typinglbl');return e?e.textContent:'NONE'})()")})
        print('send', n, who, flush=True)
        send(sender, txt)
        sent.append({'n': n, 'who': who, 'txt': txt, 'at': round(time.time() - t0, 1)})
        if n == 8:
            A.ev("(function(){var l=document.querySelector('.dmlist');if(l)l.scrollTop=0;})()")
            A.ev("window.__scrollChanges=[]")
        time.sleep(12)
    time.sleep(8)
    aArr = json.loads(A.ev("JSON.stringify((JSON.parse(localStorage.getItem('mr_dm')||'{}')[%s]||[]).map(function(m){return {f:m.f,x:m.x,ts:m.ts,rd:m.rd,sid:!!m.sid}}))" % json.dumps(NB)))
    bArr = json.loads(B.ev("JSON.stringify((JSON.parse(localStorage.getItem('mr_dm')||'{}')[%s]||[]).map(function(m){return {f:m.f,x:m.x,ts:m.ts,rd:m.rd,sid:!!m.sid}}))" % json.dumps(NA)))
    textsA = [m['x'] for m in aArr]; textsB = [m['x'] for m in bArr]
    rep['sent'] = len(sent)
    rep['A_count'] = len(aArr); rep['B_count'] = len(bArr)
    rep['A_unique'] = len(set(textsA)); rep['B_unique'] = len(set(textsB))
    rep['A_ordered'] = all(aArr[i]['ts'] <= aArr[i + 1]['ts'] for i in range(len(aArr) - 1))
    rep['B_ordered'] = all(bArr[i]['ts'] <= bArr[i + 1]['ts'] for i in range(len(bArr) - 1))
    rep['A_missing'] = [s['txt'] for s in sent if s['txt'] not in textsA]
    rep['B_missing'] = [s['txt'] for s in sent if s['txt'] not in textsB]
    rep['A_teal'] = A.ev("document.querySelectorAll('.dmlist .dtk.rdk').length")
    rep['A_grey'] = A.ev("document.querySelectorAll('.dmlist .dtk:not(.rdk)').length")
    rep['B_teal'] = B.ev("document.querySelectorAll('.dmlist .dtk.rdk').length")
    rep['typing_samples'] = typing_samples
    def sides(T):
        return T.ev("(function(){var out=[];document.querySelectorAll('.dmpage .bub').forEach(function(b){var r=b.getBoundingClientRect();out.push((b.className.indexOf('me')>=0?'me':'them')+':'+((r.left+r.width/2)>window.innerWidth/2?'right':'left'))});return JSON.stringify(out.slice(-4))})()")
    rep['sides_A'] = sides(A); rep['sides_B'] = sides(B)
    rep['A_scroll_changes'] = A.ev("(window.__scrollChanges||[]).length")
    rep['A_scroll_values'] = A.ev("JSON.stringify((window.__scrollChanges||[]).slice(0,10))")
    A.shot('/downloads/soak-A.png'); B.shot('/downloads/soak-B.png')
except Exception as _e:
    import traceback; traceback.print_exc()
    rep['error'] = str(_e)
finally:
    open('/downloads/soak-report.json', 'w', encoding='utf-8').write(json.dumps(rep, ensure_ascii=False, indent=2))
    print(json.dumps(rep, ensure_ascii=False)[:1200])
    A.close(); B.close()
