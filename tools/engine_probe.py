from pathlib import Path
base=Path('app/src/main/java/com/deepthought/g4')
rep=Path('tools/rep'); rep.mkdir(parents=True, exist_ok=True)
main=(base/'MainActivity.java').read_text().splitlines()
def put(name,s):
    (rep/name).write_text(s[:3600]+('\n...[cut]' if len(s)>3600 else ''))
res=[]
for p in sorted(base.glob('*.java')):
    t=p.read_text()
    if 'worldArt' in t or 'WorldArt' in t:
        lines=t.splitlines()
        for i,l in enumerate(lines):
            st=0
            while True:
                k=l.find('worldArt',st)
                if k<0: break
                res.append(f'{p.name}:{i+1}: ...{l[max(0,k-160):k+420]}...')
                st=k+8
put('world_calls.txt','\n'.join(res))
res=[]
for i,l in enumerate(main):
    if 240<=i<=270:
        res.append(f'{i+1}: {l[:520]}')
put('main_draw.txt','\n'.join(res))
