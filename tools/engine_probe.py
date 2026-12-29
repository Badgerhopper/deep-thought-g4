import subprocess
from pathlib import Path
base=Path('app/src/main/java/com/deepthought/g4')
main=base/'MainActivity.java'
m=main.read_text()
anchor='Face(){super(MainActivity.this);'
if 'void tankFrame(' in m and m.index('void tankFrame(')<m.index(anchor):
    start=m.index(' void tankFrame(')
    end=m.index(' '+anchor,start)
    method=m[start:end]
    m=m[:start]+m[end:]
    idx=m.rfind('\n}')
    assert idx>0
    m=m[:idx]+'\n'+method.strip('\n')+m[idx:]
    main.write_text(m)
subprocess.run(['git','add','app'],check=True)
rep=Path('tools/rep'); rep.mkdir(parents=True,exist_ok=True)
(rep/'face_test.txt').write_text(Path('tools/test_face_rendering.py').read_text()[:4200])
