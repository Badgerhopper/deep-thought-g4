from pathlib import Path
import re
base=Path('app/src/main/java/com/deepthought/g4')
rep=Path('tools/rep'); rep.mkdir(parents=True, exist_ok=True)
ai=(base/'ArtificialLife.java').read_text().splitlines()
main=(base/'MainActivity.java').read_text().splitlines()
def put(name,s):
    (rep/name).write_text(s[:3600]+('\n...[cut]' if len(s)>3600 else ''))
res=[]
for i,l in enumerate(ai):
    if re.search(r'quirkVoice|temperVoice|SNARK|snark|pickVoice|rememberSaid|contextVoice|callbackVoice|INVITE_LINES|DRY|JOKE|BIT_NAMES|BITS\b|SAID|innerVoice|inviteVoice', l):
        res.append(f'{i+1}: [{len(l)}] {l[:170]}')
put('methods_ai.txt','\n'.join(res))
res=[]
for i in range(244,len(main)):
    if re.search(r'worldArt|aquarium|draw\(|onDraw|Canvas|invalidate|render|framePacer|frame', l):
        res.append(f'{i+1}: [{len(main[i])}] {main[i][:200]}')
put('main3.txt','\n'.join(res))
