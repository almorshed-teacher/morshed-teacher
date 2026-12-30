#!/usr/bin/env python3
"""يدمج src/chat2.js في index.html و app1076.html (بايت-بايت متطابقين)."""
import io, os, re, sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, 'src', 'chat2.js')
START = '<!--CHAT2-START-->'
END = '<!--CHAT2-END-->'

def build():
    js = io.open(SRC, encoding='utf-8').read()
    page = io.open(os.path.join(ROOT, 'index.html'), encoding='utf-8').read()
    # شيل أي نسخة قديمة
    page = re.sub(re.escape(START) + r'.*?' + re.escape(END) + r'\s*', '', page, flags=re.S)
    block = START + '\n<script>\n' + js + '\n</script>\n' + END + '\n'
    if not page.endswith('\n'):
        page += '\n'
    out = page + block
    for name in ('index.html', 'app1076.html'):
        io.open(os.path.join(ROOT, name), 'w', encoding='utf-8').write(out)
    # استخراج البلوك للفحص
    io.open('/tmp/chat2_extract.js', 'w', encoding='utf-8').write(js)
    print('injected', len(js), 'bytes ->', len(out))

if __name__ == '__main__':
    build()
