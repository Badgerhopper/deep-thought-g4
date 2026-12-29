from pathlib import Path
import subprocess
p=Path('app/src/main/java/com/deepthought/g4/MainActivity.java')
m=p.read_text()
if not m.rstrip().endswith('\n }\n }\n}'):
    assert '\n void tankFrame(' in m
    start=m.index('\n void tankFrame(')
    end=m.rfind('\n}')
    block=m[start:end].strip('\n')
    m=m[:start]+m[end:]
    anchor=m.rfind('\n }\n}')
    assert anchor>0, repr(m[-40:])
    m=m[:anchor]+'\n'+block+m[anchor:]
old='boolean motion=getPreferences(0).getBoolean("motionPlay",true);float tx=motion?motion.tiltX:0,ty=motion?motion.tiltY:0;'
new='boolean motionOn=getPreferences(0).getBoolean("motionPlay",true);float tx=motionOn?motion.tiltX:0,ty=motionOn?motion.tiltY:0;'
if old in m:
    assert m.count(old)==1
    m=m.replace(old,new)
assert m.rstrip().endswith('\n }\n }\n}')
assert 'boolean motionOn=' in m
p.write_text(m)
subprocess.run(['git','add','app'],check=True)
