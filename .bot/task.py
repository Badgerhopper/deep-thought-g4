import os
p = 'app/src/main/java/com/deepthought/g4/ArtificialLife.java'
s = open(p, encoding='utf-8').read()
old = 'calmAfterAt=now+3*LifeEngine.MIN+quirk.nextInt(3*LifeEngine.MIN);'
new = 'calmAfterAt=now+3*LifeEngine.MIN+quirk.nextInt((int)(3*LifeEngine.MIN));'
assert s.count(old) == 1, s.count(old)
open(p, 'w', encoding='utf-8', newline='').write(s.replace(old, new))
os.remove('.bot/task.py')
print('FIXED')
