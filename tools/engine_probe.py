from pathlib import Path
import re
base=Path('app/src/main/java/com/deepthought/g4')
rep=Path('tools/rep'); rep.mkdir(parents=True, exist_ok=True)
ai=(base/'ArtificialLife.java').read_text().splitlines()
main=(base/'MainActivity.java').read_text().splitlines()
def put(name,s):
    (rep/name).write_text(s[:4500]+('\n...[cut]' if len(s)>4500 else ''))
put('voice1.txt','\n'.join(f'{i+1}: {ai[i]}' for i in range(45,80)))
put('voice2.txt','\n'.join(f'{i+1}: {ai[i]}' for i in range(80,115)))
put('voice3.txt','\n'.join(f'{i+1}: {ai[i]}' for i in range(535,625) if i<len(ai)))
res=[]
for i,l in enumerate(main):
    if re.search(r'worldArt|aquarium\.|tank|WorldArt', l):
        res.append(f'{i+1}: {l[:170]}')
put('main.txt','\n'.join(res))
