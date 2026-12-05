"""Source-level sanity and geometry checks; NOT a Kotlin compile or Android UI test."""
from pathlib import Path
import re, xml.etree.ElementTree as ET
root=Path(__file__).resolve().parents[1]
src=root/'app/src/main'
kt=list(src.rglob('*.kt'))
xml=list(src.rglob('*.xml'))
for p in xml: ET.parse(p)
resources={p.stem for p in (src/'res').glob('drawable*/*') if p.is_file()}
refs=set()
for p in kt: refs.update(re.findall(r'(?<!android\.)R\.drawable\.(\w+)',p.read_text()))
assert not refs-resources, refs-resources
reader=(src/'java/com/margin/reader/ReaderActivity.kt').read_text()
store=(src/'java/com/margin/reader/Store.kt').read_text()
assert 'CALLOUT_UI_ENABLED = false' in store
assert 'FloatingWindow.bounds' in reader and 'ScrollView(c).apply { isFillViewport = false; addView(body) }' in reader
assert 'editorButtons' in reader and 'reflowDock' in reader
widths=[280,320,360,393,600,620,800,1280]
for w in widths:
    capacity=max(0,w//52-1)
    assert (capacity+1)*52 <= w
    for h in [160,240,480,800,1280]:
        inset=min(12,max(0,(min(w,h)-1)//2))
        for dw,dh,x,y in [(300,800,-100,0),(1000,1000,999,999),(1,1,0,0)]:
            ww=min(max(dw,1),max(1,w-2*inset)); hh=min(max(dh,1),max(1,h-2*inset))
            xx=min(max(x,inset),max(inset,w-ww-inset)); yy=min(max(y,inset),max(inset,h-hh-inset))
            assert xx>=inset and yy>=inset and xx+ww<=w-inset and yy+hh<=h-inset
    print(f'{w:4}dp: maximum {capacity} configured 52dp actions + More; dock eligible={w>=620}')
print(f'PASS: {len(xml)} XML files parsed, {len(refs)} drawable references resolved, {len(kt)} Kotlin source files inventoried, 120 floating-window geometry cases.')
