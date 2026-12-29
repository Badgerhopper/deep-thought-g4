from pathlib import Path
base=Path('app/src/main/java/com/deepthought/g4')
rep=Path('tools/rep'); rep.mkdir(parents=True, exist_ok=True)
l=(base/'MainActivity.java').read_text().splitlines()
out=[]
for n in range(257,269):
    if n<=len(l):
        out.append(f'=== {n} len={len(l[n-1])} ===\n'+l[n-1][:620])
(rep/'main_258.txt').write_text('\n'.join(out)[:6900])
