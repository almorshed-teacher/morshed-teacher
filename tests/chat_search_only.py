#!/usr/bin/env python3
"""جولة مخصوصة للبحث في الرسايل على اللايف."""
import json, sys, time, urllib.parse, tempfile
sys.path.insert(0, 'tests')
from chat_live_e2e import Tab, peers_of, SET

LIVE = 'https://morshed-teacher.surge.sh/index.html'
stamp = str(int(time.time()))
firsts = ['هدى','رشدي','كوثر','فطين','نجاة','ماهر']
lasts = ['الطحلاوي','الشيخ','البدوي','العمودي','الراشدي','السمان']
ex = set(peers_of())
free = [(f, l) for f in firsts for l in lasts if (f + ' ' + l) not in ex]
NA, NB = free[0][0] + ' ' + free[0][1], free[1][0] + ' ' + free[1][1]
A = Tab(9241, tempfile.mkdtemp(prefix='chrQA')); B = Tab(9242, tempfile.mkdtemp(prefix='chrQB'))

def setup(T, first, last):
    T.go(LIVE + '?guest=1&cb=' + stamp)
    for _ in range(40):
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

out = {}
try:
    setup(A, *NA.split(' ')); setup(B, *NB.split(' '))
    for _ in range(20):
        n = peers_of()
        if NA in n and NB in n: break
        time.sleep(1.5)
    out['gate'] = (NA in n and NB in n)
    A.go(LIVE + '?guest=1&go=dm&who=' + urllib.parse.quote(NB) + '&cb=' + stamp); time.sleep(7)
    def send(T, txt):
        T.ev(SET + "var i=document.getElementById('cdmin');s.call(i,%s);i.dispatchEvent(new Event('input',{bubbles:true}));" % json.dumps(txt))
        time.sleep(0.3); T.tap('.dmsend'); time.sleep(0.8)
    send(A, 'الرسالة الأولى فيها كلمة السرقة المحددة')
    for i in range(2, 6): send(A, 'رسالة رقم %d' % i)
    time.sleep(4)
    out['A_thread_len'] = A.ev("(function(){var o=JSON.parse(localStorage.getItem('mr_dm')||'{}');return ((o[%s])||[]).length})()" % json.dumps(NB))
    # افتح صفحة الرسايل وابحث
    A.go(LIVE + '?guest=1&go=msgs&cb=' + stamp); time.sleep(9)
    out['msglist'] = A.ev("document.querySelectorAll('.msglist').length")
    out['msgrow'] = A.ev("document.querySelectorAll('.msgrow').length")
    out['dmqin'] = A.ev("!!document.getElementById('dmqin')")
    A.ev(SET + "var i=document.getElementById('dmqin');s.call(i,'السرقة');i.dispatchEvent(new Event('input',{bubbles:true}));")
    time.sleep(8)
    out['value'] = A.ev("(document.getElementById('dmqin')||{}).value")
    out['srvrow'] = A.ev("document.querySelectorAll('.msglist .srvrow').length")
    out['srvrow_all'] = A.ev("document.querySelectorAll('.srvrow').length")
    out['row_text'] = A.ev("(function(){var r=document.querySelector('.srvrow');return r?r.textContent.slice(0,80):'NONE'})()")
    out['errors'] = A.ev("JSON.stringify(window.__errs||[])")
    A.shot('/downloads/search-live-round.png')
    print(json.dumps(out, ensure_ascii=False, indent=2))
finally:
    A.close(); B.close()
