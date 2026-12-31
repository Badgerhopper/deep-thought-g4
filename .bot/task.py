import os
M = 'app/src/main/java/com/deepthought/g4/MainActivity.java'
ls = open(M, encoding='utf-8').read().splitlines()
print('===== M blink lines')
for i, l in enumerate(ls):
    if 'blink' in l.lower():
        print('%d: %s' % (i + 1, l))
print('===== tests')
for root, dirs, files in os.walk('.'):
    if root.startswith('./.git'):
        continue
    for f in files:
        if f.endswith(('.java', '.py')) and ('test' in root.lower() or 'test' in f.lower() or 'Regression' in f or 'tools' in root):
            p = os.path.join(root, f)
            try:
                txt = open(p, encoding='utf-8').read()
            except Exception:
                continue
            keys = ('WEARY', 'morningResidue', 'moodVoice', 'longThought', 'faceExpression.update', 'blink', 'irritation>', 'firstAwake', 'morning')
            hits = [(i + 1, l) for i, l in enumerate(txt.splitlines()) if any(k in l for k in keys)]
            if hits:
                print('--- ' + p)
                for n, l in hits[:40]:
                    print('%d: %s' % (n, l[:200]))
raise SystemExit(1)
