from pathlib import Path
import re
out=Path('tools/engine_report.txt')
base=Path('app/src/main/java/com/deepthought/g4')
ai=(base/'ArtificialLife.java').read_text().splitlines()
main=(base/'MainActivity.java').read_text().splitlines()
parts=[]
parts.append(f'AI lines={len(ai)} Main lines={len(main)}')
files=[]
for p in sorted(base.glob('*.java')):
    t=p.read_text()
    h=[]
    if 'onDrawFrame' in t: h.append('onDrawFrame')
    if 'glDrawArrays' in t: h.append('glDrawArrays')
    if 'GLSurfaceView' in t: h.append('GLSurfaceView')
    if 'Aquarium' in t or 'aquarium' in t: h.append('aquarium')
    if 'Movie' in t or 'MediaPlayer' in t: h.append('player')
    if h: files.append(p.name+':'+','.join(h))
parts.append('FILES '+' | '.join(files))
parts.append('=== MAIN RENDER HITS ===')
for i,l in enumerate(main):
    if re.search(r'onDrawFrame|SurfaceView|Renderer|GLES20|glDraw|drawTank|drawAquarium|aquarium\.draw|aquariumOptics|tankDraw', l):
        parts.append(f'{i+1}: {l[:300]}')
report='\n'.join(parts)
report+='\n=== AI 478-535 ===\n'+'\n'.join(f'{i+1}: {ai[i]}' for i in range(477,min(535,len(ai))))
out.write_text(report[:7800])
