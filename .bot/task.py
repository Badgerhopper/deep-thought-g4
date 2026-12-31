import os, re
A = 'app/src/main/java/com/deepthought/g4/ArtificialLife.java'
M = 'app/src/main/java/com/deepthought/g4/MainActivity.java'
def lines(p):
    return open(p, encoding='utf-8').read().splitlines()
def region(p, a, b):
    print('===== REGION ' + p + ' ' + str(a) + '-' + str(b))
    ls = lines(p)
    for i in range(a - 1, min(b, len(ls))):
        print('%d: %s' % (i + 1, ls[i]))
region(A, 1238, 1252)
region(M, 266, 290)
print('===== M tail')
region(M, 291, 300)
print('===== M blink lines')
for i, l in enumerate(lines(M)):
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
            if any(k in txt for k in ('WEARY', 'morningResidue', 'moodVoice', 'longThought', 'faceExpression.update', 'blink')):
                print('--- ' + p)
                for i, l in enumerate(txt.splitlines()):
                    if any(k in l for k in ('WEARY', 'morningResidue', 'moodVoice', 'longThought', 'faceExpression.update', 'blink')):
                        print('%d: %s' % (i + 1, l[:220]))
raise SystemExit(1)
