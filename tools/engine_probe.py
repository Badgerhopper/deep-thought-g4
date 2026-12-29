import re
from pathlib import Path
base=Path('app/src/main/java/com/deepthought/g4')
rep=Path('tools/rep'); rep.mkdir(parents=True, exist_ok=True)
w=(base/'WorldArt.java').read_text()
m=re.search(r'void back\(',w)
assert m
(rep/'back.txt').write_text('back start %d\n'%m.start()+w[m.start():m.start()+3900])
lengths=[]
for name in ('back','front','glass','playArt','drawFish'):
    mm=re.search(r'void '+name+r'\(',w)
    lengths.append(f'{name}@{mm.start() if mm else -1}')
(rep/'back.txt').write_text((rep/'back.txt').read_text()+'\n'+' '.join(lengths))
