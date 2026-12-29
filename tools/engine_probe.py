from pathlib import Path
import shutil
out=Path('tools/probe')
shutil.rmtree(out, ignore_errors=True)
out.mkdir(parents=True)
def chunks(prefix, text, n=3000):
    for i in range(0, len(text), n):
        (out/f'{prefix}_{i//n:02d}.txt').write_text(text[i:i+n])
base=Path('app/src/main/java/com/deepthought/g4')
for name in ['AquariumFamily','AquariumLife','AquariumOptics','AquariumPlay','AquariumPreview','FreshwaterFish','FramePacer']:
    chunks(name, (base/(name+'.java')).read_text())
for name in ['ArtificialLife','MainActivity']:
    lines=(base/(name+'.java')).read_text().splitlines()
    idx='\n'.join(f'{i+1}: [{len(l)}] {l[:140]}' for i,l in enumerate(lines))
    chunks(name+'_index', idx)
