from pathlib import Path
import re
base=Path('app/src/main/java/com/deepthought/g4')
rep=Path('tools/rep'); rep.mkdir(parents=True, exist_ok=True)
ai=(base/'ArtificialLife.java').read_text().splitlines()
main=(base/'MainActivity.java').read_text().splitlines()
def put(name,s):
    (rep/name).write_text(s[:3600]+('\n...[cut]' if len(s)>3600 else ''))
put('q1.txt','\n'.join(f'{i+1}: {ai[i]}' for i in range(803,846)))
put('q2.txt','\n'.join(f'{i+1}: {ai[i]}' for i in range(845,885)))
res=[]
for i,l in enumerate(main):
    if re.search(r'worldArt|Canvas|onDraw|\.back\(|\.front\(|FaceView|Renderer|Surface', l):
        res.append(f'{i+1}: [{len(l)}] {l[:210]}')
put('main_art.txt','\n'.join(res))
res=[]
for p in sorted(base.glob('*.java')):
    t=p.read_text()
    if 'Canvas' in t or 'onDraw' in t:
        res.append(f'{p.name}: canvas={t.count("Canvas")} drawPath={t.count("drawPath")} drawOval={t.count("drawOval")} drawCircle={t.count("drawCircle")} drawRect={t.count("drawRect")}')
put('canvas_files.txt','\n'.join(res))
