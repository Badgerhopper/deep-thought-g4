from pathlib import Path
import re
root=Path('.')
rep=Path('tools/rep'); rep.mkdir(parents=True, exist_ok=True)
(rep/'manifest.txt').write_text((root/'app/src/main/AndroidManifest.xml').read_text())
main=(root/'app/src/main/java/com/deepthought/g4/MainActivity.java').read_text().splitlines()
res=[]
for i,l in enumerate(main):
    for m in re.finditer(r'setLayerType|hardware|Hardware|postInvalidate|framePacer|setWillNotDraw',l):
        res.append(f'{i+1}@{m.start()}: ...{l[max(0,m.start()-100):m.start()+180]}...')
(rep/'main_layer.txt').write_text('\n'.join(res)[:3500])
