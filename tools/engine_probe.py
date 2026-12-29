from pathlib import Path
import re
root=Path('.')
base=root/'app/src/main/java/com/deepthought/g4'
rep=Path('tools/rep'); rep.mkdir(parents=True, exist_ok=True)
main=(base/'MainActivity.java').read_text().splitlines()
(rep/'main_266.txt').write_text(main[265][:1600])
res=[]
for folder in ['tests/com/deepthought/g4','tools']:
    for p in sorted(Path(folder).glob('*')):
        if p.suffix not in ('.java','.py','.sh'): continue
        t=p.read_text(errors='ignore')
        for i,l in enumerate(t.splitlines()):
            if re.search(r'quirkVoice|saidRecently|pickVoice|rememberSaid|SNARK|VOICE_|SAID\b', l):
                res.append(f'{p.name}:{i+1}: {l[:230]}')
(rep/'test_voice.txt').write_text('\n'.join(res)[:3500])
res=[]
for i in range(263,268):
    l=main[i]
    for m in re.finditer('aquarium',l):
        res.append(f'{i+1}@{m.start()}: ...{l[max(0,m.start()-120):m.start()+160]}...')
(rep/'main_aq_refs.txt').write_text('\n'.join(res)[:3500])
