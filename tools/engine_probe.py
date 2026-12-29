from pathlib import Path
import re
out=Path('tools/engine_report.txt')
base=Path('app/src/main/java/com/deepthought/g4')
def hits(name, pat, w, cap):
    lines=(base/name).read_text().splitlines()
    res=[]
    for i,l in enumerate(lines):
        if re.search(pat,l):
            res.append(f'{i+1}: {l[:w]}')
    s='\n'.join(res)
    return s[:cap]+('\n...[cut]' if len(s)>cap else '')
report='=== AI ===\n'+hits('ArtificialLife.java', r'VOICE|LINES|pickVoice|saidRecently|quirkVoice|contextVoice|callbackVoice|unfinishedVoice|fishVoice|speak|caption', 170, 3800)
report+='\n\n=== MAIN ===\n'+hits('MainActivity.java', r'Aquarium|aquarium|fish|Fish|tank|Tank|onDrawFrame|onSurfaceCreated|onSurfaceChanged', 190, 4200)
out.write_text(report)
