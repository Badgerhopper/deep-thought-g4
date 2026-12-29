import re
from pathlib import Path
base=Path('app/src/main/java/com/deepthought/g4')
rep=Path('tools/rep'); rep.mkdir(parents=True, exist_ok=True)
f=(base/'FreshwaterFish.java').read_text()
m=re.search(r'void habitat\(',f); assert m
(rep/'ff2.txt').write_text('habitat %d\n'%m.start()+f[m.start():m.start()+3300])
w=(base/'WorldArt.java').read_text()
g=re.search(r'void glass\(',w); assert g
(rep/'glass.txt').write_text('glass len? %d\n'%g.start()+w[g.start():g.start()+1300])
