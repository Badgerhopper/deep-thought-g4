import os
p = 'tests/com/deepthought/g4/V26CompanionRegression.java'
ls = open(p, encoding='utf-8').read().splitlines()
for i in range(562, 588):
    print('%d: %s' % (i + 1, ls[i]))
print('===== all tests affect')
for root, dirs, files in os.walk('tests/com'):
    for f in files:
        if not f.endswith('.java'):
            continue
        q = os.path.join(root, f)
        txt = open(q, encoding='utf-8').read()
        hits = [(i + 1, l) for i, l in enumerate(txt.splitlines()) if '.affect' in l or 'surfaceMood' in l or 'moodRest' in l or 'WEARY' in l]
        if hits:
            print('--- ' + q)
            for n, l in hits:
                print('%d: %s' % (n, l[:240]))
raise SystemExit(1)
