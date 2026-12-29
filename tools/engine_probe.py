import re
from pathlib import Path
base=Path('app/src/main/java/com/deepthought/g4')
rep=Path('tools/rep'); rep.mkdir(parents=True, exist_ok=True)
s=(base/'EyeSurface.java').read_text()
eye='size %d news %d\n'%(len(s),s.count('new '))+re.sub(r'\s+',' ',s)[:3000]
(rep/'eye.txt').write_text(eye)
w=(base/'WorldArt.java').read_text()
m=re.search(r'void front\(',w)
assert m
front='front start %d\n'%m.start()+w[m.start():m.start()+3300]
(rep/'front.txt').write_text(front)
