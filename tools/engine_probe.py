from pathlib import Path
import re
out=Path('tools/engine_report.txt')
base=Path('app/src/main/java/com/deepthought/g4')
ai=(base/'ArtificialLife.java').read_text().splitlines()
wa=(base/'WorldArt.java').read_text().splitlines()
parts=[]
parts.append(f'WorldArt lines={len(wa)} chars={sum(len(x) for x in wa)}')
for i,l in enumerate(wa):
    if re.search(r'aquarium|tank|fish|draw|onDraw|Canvas|Surface|Thread|sleep|postInvalidate|invalidate|render', l, re.I):
        parts.append(f'W{i+1}: {l[:230]}')
parts.append('=== AI 30-115 ===')
for i in range(29,min(115,len(ai))):
    parts.append(f'{i+1}: {ai[i]}')
out.write_text('\n'.join(parts))
