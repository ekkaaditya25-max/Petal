"""Render the shipped text as a self-contained, mobile-friendly HTML file."""
from base64 import b64encode
from html import escape
from pathlib import Path
from legal import ASSETS, ROOT, sync

sync(True)
icon = b64encode((ROOT / 'docs/images/icon.png').read_bytes()).decode('ascii')
docs = [
    ('privacy', 'Privacy policy', 'privacy.txt'),
    ('terms', 'Terms of use', 'terms.txt'),
    ('data', 'Data safety', 'data.txt'),
    ('licence', 'Petal licence', 'petal.txt'),
    ('notices', 'Third-party notices', 'notices.txt'),
    ('shizuku', 'Shizuku API · MIT', '../licenses/Shizuku.txt'),
    ('inter', 'Inter · SIL OFL', 'inter.txt'),
    ('noto', 'Noto Sans SC · SIL OFL', 'noto.txt')
]
nav = ''.join(f'<a href="#{key}">{escape(title)}</a>' for key, title, _ in docs)
page = """<!doctype html>
<html lang="en"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<meta name="description" content="Read the privacy policy, terms and software licences for Petal 2.4.">
<meta property="og:title" content="Petal · Privacy, terms and licences">
<meta property="og:description" content="What stays on your device, your choices, and the licences for Petal.">
<meta name="referrer" content="no-referrer">
<title>Petal 2.4 · Privacy and licences</title>
<link rel="icon" href="data:image/png;base64,ICON">
<style>
:root{color-scheme:light;background:#faf8f5;color:#2b2030;font:17px/1.65 system-ui,sans-serif}
body{margin:0 auto;max-width:740px;padding:clamp(20px,6vw,62px) 22px;overflow-wrap:anywhere}
header{font-weight:750;font-size:1.2rem;color:#562f5d}
h1,h2{font-family:Georgia,serif;letter-spacing:-.03em;line-height:1.12;font-weight:500}
h1{font-size:clamp(2.5rem,7vw,4.5rem);margin:.5em 0 .3em}
h2{font-size:2.2rem;margin:.2em 0 .8em}
h3{font-size:1.22rem;margin:1.6em 0 .4em}
p{margin:.65em 0 1em}
nav{margin:1.6em 0 2.2em;display:flex;flex-wrap:wrap;gap:8px}
a{color:#622b66;text-underline-offset:4px}
nav a{background:#f0e6ef;border-radius:20px;padding:8px 14px;text-decoration:none;font-size:.88rem;font-weight:600}
a:focus-visible,a:hover{background:#efd4d2;outline:2px solid #673957}
section{padding:2.3rem 0;border-top:1px solid #dcd1dc}
pre{white-space:pre-wrap;font:inherit;overflow-wrap:anywhere}
small{color:#68566c}
@media print{nav,section>a{display:none}section{break-before:page}body{font-size:10pt}h3{break-after:avoid}}
</style></head><body>
<header id="top">Petal &nbsp;·&nbsp; 2.4 preview</header>
<h1>Privacy, terms &amp; licences</h1>
<small>Android &nbsp;·&nbsp; Effective 14 December 2026</small>
<nav aria-label="Documents">NAV</nav>
""".replace('ICON', icon).replace('NAV', nav)
for key, title, path in docs:
    page += f'<section id="{key}"><h2>{escape(title)}</h2>'
    raw = (ASSETS / path).read_text(encoding='utf-8')
    if raw.startswith('# '):
        for paragraph in raw.strip().split('\n\n')[1:]:
            item = escape(paragraph)
            page += ('<h3>'+item[3:]+'</h3>') if item.startswith('## ') else '<p>'+item+'</p>'
    else:
        page += '<pre>'+escape(raw)+'</pre>'
    page += '<a href="#top">Back to contents ↑</a></section>\n'
page += """<footer>Public support · <a rel="noreferrer" href="https://github.com/ekkaaditya25-max/Petal/issues">GitHub Issues</a>
<p>Leave personal information out of public reports.</p></footer></body></html>"""
(ROOT/'docs/privacy.html').write_text(page, encoding='utf-8')
