#!/usr/bin/env python3
"""اختبار شامل للشات على النسخة اللايف: جهازين، إعداد، بوابة تسجيل، إرسال، وصول، تيكات، فشل.
التشغيل:  python3 tests/chat_live_e2e.py [--live URL]
بيكتب تقرير JSON في /downloads/chat-e2e-report.json وسكرين شوت لكل خطوة.
"""
import json, os, subprocess, sys, time, urllib.parse, tempfile, shutil
import requests
from websocket import create_connection

LIVE = 'https://morshed-teacher.surge.sh/index.html'
RELAY = 'https://morshed-calls.morshed-calls.workers.dev'
KEY = 'yk6RXsp2LEFOQIWGG3d5YbaULntWH8kG'
for a in sys.argv[1:]:
    if a.startswith('--live='): LIVE = a.split('=', 1)[1]

SET = "var s=Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value').set;"


class Tab:
    def __init__(self, port, prof, width=390, height=844):
        self.port = port
        self.proc = subprocess.Popen([
            'google-chrome', '--headless=new', '--remote-debugging-port=%d' % port,
            '--user-data-dir=%s' % prof, '--no-first-run', '--no-default-browser-check',
            '--use-fake-ui-for-media-stream', '--use-fake-device-for-media-stream', 'about:blank'],
            stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, start_new_session=True)
        for _ in range(40):
            try:
                requests.get('http://127.0.0.1:%d/json/version' % port, timeout=1)
                break
            except Exception:
                time.sleep(0.5)
        t = requests.put('http://127.0.0.1:%d/json/new?about:blank' % port, timeout=10).json()
        self.tab = t
        self.ws = create_connection(t['webSocketDebuggerUrl'], timeout=90)
        self.i = 0
        self.send('Page.enable'); self.send('Runtime.enable')
        self.send('Emulation.setDeviceMetricsOverride', width=width, height=height,
                  deviceScaleFactor=2, mobile=True)

    def send(self, method, **params):
        self.i += 1
        self.ws.send(json.dumps({'id': self.i, 'method': method, 'params': params}))
        while True:
            m = json.loads(self.ws.recv())
            if m.get('id') == self.i:
                return m.get('result', {})

    def ev(self, js):
        r = self.send('Runtime.evaluate', expression=js, returnByValue=True, awaitPromise=False)
        return (r.get('result') or {}).get('value')

    def go(self, url):
        self.send('Page.navigate', url=url)

    def tap(self, sel):
        return self.ev("(function(){var e=document.querySelector(%s);if(!e)return 'NO';e.click();return 'OK'})()" % json.dumps(sel))

    def shot(self, path):
        try:
            self.send('Page.bringToFront')
            time.sleep(0.4)
        except Exception:
            pass
        r = self.send('Page.captureScreenshot', format='png')
        import base64
        open(path, 'wb').write(base64.b64decode(r['data']))
        return path

    def close(self):
        try:
            self.proc.kill()
        except Exception:
            pass


def peers_of(device='probe-gate'):
    try:
        return [p.get('name') for p in requests.get(
            RELAY + '/api/peers?k=' + KEY + '&device=' + device, timeout=20).json().get('peers', [])]
    except Exception:
        return []


def run():
    report = {'live': LIVE, 'steps': [], 'items': {}}

    def step(name, ok, detail=''):
        report['steps'].append({'step': name, 'ok': bool(ok), 'detail': str(detail)[:2000]})
        print(('OK   ' if ok else 'FAIL ') + name + ((' | ' + str(detail)[:2000]) if detail else ''))

    stamp = str(int(time.time()))
    firsts = ['سلوى','منير','عبير','حاتم','رتيبة','صابر','نرجس','فؤاد','لطيفة','مصطفى','سامية','رأفت',
              'إيمان','جلال','هند','أنور','صفاء','مجدي','ناهد','يقظان','تهاني','شريف','عايدة','نبيل']
    lasts = ['النجار','الشاذلي','الشامي','الديب','الفقي','الطناوي','البدري','الشرقاوي','الجندي','الخولي',
             'الزيات','الهواري','الشعراوي','المراغي','الصياد','السعدني','الحديدي','العمري','الراوي','الفرماوي']
    existing = set(peers_of())
    free = [(f, l) for f in firsts for l in lasts if (f + ' ' + l) not in existing]
    if len(free) < 2:
        print('no unused name pair left'); return {'items': {'names': 'fail'}}
    FA, LA = free[0]; FB, LB = free[1]
    NA, NB = FA + ' ' + LA, FB + ' ' + LB
    profA = tempfile.mkdtemp(prefix='chrA'); profB = tempfile.mkdtemp(prefix='chrB')
    A = Tab(9241, profA); B = Tab(9242, profB)
    try:
        def do_setup(T, first, last, tag):
            T.go(LIVE + '?guest=1&cb=' + stamp)
            shown = False
            for _ in range(45):
                time.sleep(1)
                if T.ev("!!document.getElementById('setup')"):
                    shown = True
                    break
            T.shot('/downloads/e2e-%s-setup.png' % tag)
            step('setup screen visible (%s)' % tag, shown)
            if not shown:
                return False
            T.ev("document.getElementById('ddspecbtn').click()"); time.sleep(0.5)
            T.ev("[...document.querySelectorAll('#ddspeclist button')].find(function(b){return b.getAttribute('data-s').indexOf('لغة عربية')===0}).click()")
            time.sleep(0.5)
            def fill(fid, val):
                for _k in range(4):
                    T.ev(SET + "var i=document.getElementById(%s);s.call(i,%s);i.dispatchEvent(new Event('input',{bubbles:true}));i.dispatchEvent(new Event('change',{bubbles:true}));" % (json.dumps(fid), json.dumps(val)))
                    time.sleep(0.5)
                    if (T.ev("(document.getElementById(%s)||{}).value" % json.dumps(fid)) or '') == val:
                        return True
                return False
            fill('tnin', first)
            fill('tnin2', last)
            T.ev("document.getElementById('ddgenbtn').click()"); time.sleep(0.5)
            T.ev("[...document.querySelectorAll('#ddgenlist button')].find(function(b){return b.getAttribute('data-g')==='m'}).click()")
            time.sleep(0.5)
            step('setup fields filled (%s)' % tag,
                 T.ev("document.getElementById('tnin').value") == first and
                 T.ev("document.getElementById('tnin2').value") == last,
                 T.ev("document.getElementById('tnin').value") + '/' + str(T.ev("document.getElementById('tnin2').value")))
            T.ev("document.getElementById('tnok').click()")
            time.sleep(4)
            saved = (T.ev("localStorage.getItem('tname')") or '') + ' ' + (T.ev("localStorage.getItem('tname2')") or '')
            step('name saved (%s)' % tag, (first in saved and last in saved), saved.strip())
            return first in saved and last in saved

        okA = do_setup(A, FA, LA, 'A')
        okB = do_setup(B, FB, LB, 'B')
        if not (okA and okB):
            report['items']['setup'] = 'fail'
            return report

        names = []
        for _ in range(20):
            names = peers_of()
            if NA in names and NB in names:
                break
            time.sleep(1.5)
        gate = (NA in names and NB in names and names.count(NA) == 1 and names.count(NB) == 1)
        step('gate: both registered once', gate, 'A=%d B=%d' % (names.count(NA), names.count(NB)))
        report['items']['gate'] = 'pass' if gate else 'fail'
        if not gate:
            return report

        A.go(LIVE + '?guest=1&go=dm&who=' + urllib.parse.quote(NB) + '&cb=' + stamp); time.sleep(7)
        hA = A.ev("(document.querySelector('.dmnm')||{}).textContent")
        step('dm header A', NB in str(hA), hA)

        def send(T, txt):
            T.ev(SET + "var i=document.getElementById('cdmin');s.call(i,%s);i.dispatchEvent(new Event('input',{bubbles:true}));" % json.dumps(txt))
            time.sleep(0.3)
            T.tap('.dmsend')
            time.sleep(0.4)

        A.ev("window.__posts=[];(function(){var f=window.fetch;window.fetch=function(u,o){return f.apply(window,arguments).then(function(r){try{var cl=r.clone();window.__posts.push(((o&&o.method)||'GET')+' '+String(u).split('?')[0].split('/api/')[1]+' -> '+r.status+(o&&o.body?(' body='+String(o.body).slice(0,120)):''));if(r.status>=400){cl.text().then(function(t){window.__posts.push('RESP '+String(t).slice(0,200));});}}catch(e){}return r;},function(e){try{window.__posts.push('ERR '+String(e&&e.message));}catch(x){}throw e;});};})()")
        long_txt = 'أهلًا منير 👋 ١٢٣٤ (تجربة) [قوس] {قوس} & % $ # @ 😀🚀 "اقتباس" ' + 'نص طويل جدا ' * 8
        t0 = time.time()
        send(A, long_txt)
        arrived = None
        for _ in range(40):
            n = B.ev("(function(){var o=JSON.parse(localStorage.getItem('mr_dm')||'{}');var a=o[%s]||[];return a.filter(function(m){return (m.x||'').indexOf('أهلًا منير')===0}).length})()" % json.dumps(NA))
            if n:
                arrived = time.time() - t0
                break
            time.sleep(0.25)
        step('item10 live arrival < 3s', arrived is not None and arrived < 3, '%.2fs' % arrived if arrived else 'NEVER')
        try:
            devA = A.ev("localStorage.getItem('mr_dev')"); devB = B.ev("localStorage.getItem('mr_dev')")
            ca = requests.get(RELAY + '/api/chats?k=' + KEY + '&device=' + devA, timeout=20).json()
            step('server: sender chat list', bool(ca.get('chats')), json.dumps(ca.get('chats', [])[:1], ensure_ascii=False)[:220])
            step('server: devices', True, 'A=%s B=%s' % (devA, devB))
        except Exception as e:
            step('server probe', False, e)
        report['items']['10_live_arrival'] = 'pass' if (arrived and arrived < 3) else 'fail'

        time.sleep(2)
        copies = B.ev("(function(){var o=JSON.parse(localStorage.getItem('mr_dm')||'{}');var a=o[%s]||[];return a.filter(function(m){return (m.x||'').indexOf('أهلًا منير')===0}).map(function(m){return m.f+(m.rd!=null?(':'+m.rd):'')})})()" % json.dumps(NA))
        exact = B.ev("(function(){var o=JSON.parse(localStorage.getItem('mr_dm')||'{}');var a=o[%s]||[];var t=%s;return a.some(function(m){return m.x===t||m.x===t.replace(/\\s+$/,'')})})()" % (json.dumps(NA), json.dumps(long_txt)))
        step('A thread state', True, A.ev("(function(){var o=JSON.parse(localStorage.getItem('mr_dm')||'{}');var a=o[%s]||[];return JSON.stringify(a.slice(-2).map(function(m){return {f:m.f,x:(m.x||'').slice(0,12),sid:!!m.sid,fail:!!m.fail,pend:!!m.pend}}))})()" % json.dumps(NB)))
        step('A fetch log', True, A.ev("JSON.stringify((window.__posts||[]).slice(-10))"))
        step('A errors', True, A.ev("JSON.stringify(window.__errs||[])")+' | deliver:'+A.ev("JSON.stringify(window.__deliverErr||[])"))
        step('item8 long/emoji exact once', exact and isinstance(copies, list) and len(copies) == 1, copies)
        report['items']['8_long_text'] = 'pass' if (exact and isinstance(copies, list) and len(copies) == 1) else 'fail'

        # بند 9: محادثة مع اسم غير مسجل (مش نفس محادثة ب)
        ghost = 'شخص غير مسجل ' + stamp[-4:]
        A.go(LIVE + '?guest=1&go=dm&who=' + urllib.parse.quote(ghost) + '&cb=' + stamp); time.sleep(6)
        send(A, 'رسالة لشخص مش مسجل')
        time.sleep(9)
        fails = A.ev("document.querySelectorAll('.dmfail').length")
        retry = A.ev("document.querySelectorAll('[data-cmretry]').length")
        step('item9 unregistered shows fail + retry', (fails or 0) >= 1 and (retry or 0) >= 1, 'fail=%s retry=%s' % (fails, retry))
        report['items']['9_unregistered'] = 'pass' if ((fails or 0) >= 1 and (retry or 0) >= 1) else 'fail'

        # بند 9: محادثة مع اسم غير مسجل (مش نفس محادثة ب)
        ghost = 'شخص غير مسجل ' + stamp[-4:]
        A.go(LIVE + '?guest=1&go=dm&who=' + urllib.parse.quote(ghost) + '&cb=' + stamp); time.sleep(6)
        send(A, 'رسالة لشخص مش مسجل')
        time.sleep(9)
        fails = A.ev("document.querySelectorAll('.dmfail').length")
        retry = A.ev("document.querySelectorAll('[data-cmretry]').length")
        step('item9 unregistered shows fail + retry', (fails or 0) >= 1 and (retry or 0) >= 1, 'fail=%s retry=%s' % (fails, retry))
        report['items']['9_unregistered'] = 'pass' if ((fails or 0) >= 1 and (retry or 0) >= 1) else 'fail'

        # تيكات: ب لسه مش فاتح المحادثة -> المفروض رمادي، وبعد ما يفتح -> ملون
        tick_grey = A.ev("document.querySelectorAll('.dmlist .dtk:not(.rdk)').length")
        tick_teal0 = A.ev("document.querySelectorAll('.dmlist .dtk.rdk').length")
        html_grey = A.ev("(function(){var b=document.querySelectorAll('.dmpage .bub.me .btm');return b.length?b[b.length-1].outerHTML.replace(/\\s+/g,' ').slice(0,200):'none'})()")
        step('ticks delivered (grey, unread)', (tick_grey or 0) >= 1 and (tick_teal0 or 0) == 0, 'grey=%s teal=%s' % (tick_grey, tick_teal0))
        A.shot('/downloads/final-ticks-grey.png')
        B.go(LIVE + '?guest=1&go=dm&who=' + urllib.parse.quote(NA) + '&cb=' + stamp); time.sleep(9)
        step('B dm open', NA in str(B.ev("(document.querySelector('.dmnm')||{}).textContent")), B.ev("(document.querySelector('.dmnm')||{}).textContent"))
        time.sleep(6)
        tick_teal = A.ev("document.querySelectorAll('.dmlist .dtk.rdk').length")
        tick_grey2 = A.ev("document.querySelectorAll('.dmlist .dtk:not(.rdk)').length")
        html_teal = A.ev("(function(){var b=document.querySelectorAll('.dmpage .bub.me .btm');return b.length?b[b.length-1].outerHTML.replace(/\\s+/g,' ').slice(0,200):'none'})()")
        step('ticks read (teal)', (tick_teal or 0) >= 1, 'grey=%s teal=%s' % (tick_grey2, tick_teal))
        A.shot('/downloads/final-ticks-teal.png')
        report['items']['ticks'] = 'pass' if ((tick_grey or 0) >= 1 and (tick_teal or 0) >= 1) else 'fail'
        report['tick_html'] = {'grey': html_grey, 'teal': html_teal}

        # بند 6: البحث عن كلمة من أول رسالة (في صفحة الرسايل)
        B.go(LIVE + '?guest=1&go=msgs&cb=' + stamp); time.sleep(7)
        has_box = B.ev("!!document.getElementById('dmqin')")
        B.ev(SET + "var i=document.getElementById('dmqin');if(i){s.call(i,'اقتباس');i.dispatchEvent(new Event('input',{bubbles:true}));}")
        time.sleep(9)
        rows = B.ev("document.querySelectorAll('.msglist .srvrow').length")
        rtxt = B.ev("(function(){var r=document.querySelector('.msglist .srvrow');return r?r.textContent.slice(0,70):'NONE'})()")
        step('item6 search finds old message', bool(has_box) and (rows or 0) >= 1, 'rows=%s | %s' % (rows, rtxt))
        report['items']['6_search'] = 'pass' if (rows or 0) >= 1 else 'fail'
        B.shot('/downloads/final-search.png')
        A.shot('/downloads/e2e-A-final.png'); B.shot('/downloads/e2e-B-final.png')
        return report
    finally:
        A.close(); B.close()
        shutil.rmtree(profA, ignore_errors=True); shutil.rmtree(profB, ignore_errors=True)


if __name__ == '__main__':
    rep = run()
    open('/downloads/chat-e2e-report.json', 'w', encoding='utf-8').write(json.dumps(rep, ensure_ascii=False, indent=2))
    print(json.dumps(rep.get('items', {}), ensure_ascii=False))
