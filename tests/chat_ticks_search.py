#!/usr/bin/env python3
"""تيكات التسليم/القراءة + البحث في المحادثة، على اللايف."""
import json, sys, time, urllib.parse, tempfile, shutil
sys.path.insert(0, 'tests')
from chat_live_e2e import Tab, peers_of, RELAY, KEY, SET

LIVE = 'https://morshed-teacher.surge.sh/index.html'
stamp = str(int(time.time()))
firsts = ['ريم','بسام','نيفين','عاطف','سناء','خالد','منال','رائف','داليا','عصمت']
lasts = ['الغزالي','الشيمي','البيلي','القصبي','النجمي','العتال','الرملي','السباعي','الحكيم','الطرابلسي']
existing = set(peers_of())
free = [(f,l) for f in firsts for l in lasts if (f+' '+l) not in existing]
NA, NB = free[0][0]+' '+free[0][1], free[1][0]+' '+free[1][1]
A = Tab(9241, tempfile.mkdtemp(prefix='chrTA')); B = Tab(9242, tempfile.mkdtemp(prefix='chrTB'))

def setup(T, first, last):
    T.go(LIVE+'?guest=1&cb='+stamp)
    for _ in range(40):
        time.sleep(1)
        if T.ev("!!document.getElementById('setup')"): break
    T.ev("document.getElementById('ddspecbtn').click()"); time.sleep(0.5)
    T.ev("[...document.querySelectorAll('#ddspeclist button')].find(function(b){return b.getAttribute('data-s').indexOf('لغة عربية')===0}).click()"); time.sleep(0.5)
    for fid, val in (('tnin', first), ('tnin2', last)):
        for _k in range(4):
            T.ev(SET+"var i=document.getElementById(%s);s.call(i,%s);i.dispatchEvent(new Event('input',{bubbles:true}));" % (json.dumps(fid), json.dumps(val)))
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
    A.go(LIVE+'?guest=1&go=dm&who='+urllib.parse.quote(NB)+'&cb='+stamp); time.sleep(7)
    def send(T, txt):
        T.ev(SET+"var i=document.getElementById('cdmin');s.call(i,%s);i.dispatchEvent(new Event('input',{bubbles:true}));" % json.dumps(txt))
        time.sleep(0.3); T.tap('.dmsend'); time.sleep(0.6)
    send(A, 'الرسالة الأولى فيها كلمة سرقة محددة')
    for i in range(2, 6): send(A, 'رسالة رقم %d' % i)
    time.sleep(3)
    out['A_ticks_before_read'] = {'single': A.ev("document.querySelectorAll('.dmlist .dtk:not(.rdk)').length"),
                                  'double_teal': A.ev("document.querySelectorAll('.dmlist .dtk.rdk').length")}
    A.shot('/downloads/ticks-before-read.png')
    # ب تفتح المحادثة -> قراءة
    B.go(LIVE+'?guest=1&go=dm&who='+urllib.parse.quote(NA)+'&cb='+stamp); time.sleep(8)
    time.sleep(6)
    out['A_ticks_after_read'] = {'single': A.ev("document.querySelectorAll('.dmlist .dtk:not(.rdk)').length"),
                                 'double_teal': A.ev("document.querySelectorAll('.dmlist .dtk.rdk').length")}
    A.shot('/downloads/ticks-after-read.png')
    # بند 6: بحث في المحادثة عن كلمة من أول رسالة
    B.ev(SET+"var i=document.getElementById('dmqin');if(i){s.call(i,'سرقة');i.dispatchEvent(new Event('input',{bubbles:true}));}")
    time.sleep(3)
    out['search_count'] = B.ev("(function(){var e=document.getElementById('dmqcount');return e?e.textContent.trim():'NO-EL'})()")
    out['search_bubbles'] = B.ev("document.querySelectorAll('.dmpage .bub').length")
    B.shot('/downloads/search-old-message.png')
    print(json.dumps(out, ensure_ascii=False, indent=2))
finally:
    A.close(); B.close()
