from pathlib import Path
import re
base=Path('app/src/main/java/com/deepthought/g4')
rep=Path('tools/rep'); rep.mkdir(parents=True, exist_ok=True)
ai=(base/'ArtificialLife.java').read_text().splitlines()
main=(base/'MainActivity.java').read_text().splitlines()
def put(name,s):
    (rep/name).write_text(s[:3600]+('\n...[cut]' if len(s)>3600 else ''))
put('idx_ai.txt','\n'.join(f'{i+1}: [{len(ai[i])}] {ai[i][:150]}' for i in range(595,780) if i<len(ai)))
res=[]
for i in range(199,len(main)):
    res.append(f'{i+1}: [{len(main[i])}] {main[i][:170]}')
put('idx_main.txt','\n'.join(res))
