A = 'app/src/main/java/com/deepthought/g4/ArtificialLife.java'
M = 'app/src/main/java/com/deepthought/g4/MainActivity.java'
def lines(p):
    return open(p, encoding='utf-8').read().splitlines()
def region(p, a, b):
    print('===== REGION ' + p + ' ' + str(a) + '-' + str(b))
    ls = lines(p)
    for i in range(a - 1, min(b, len(ls))):
        print('%d: %s' % (i + 1, ls[i]))
region(A, 526, 550)
region(A, 343, 349)
print('===== A pose mood')
ls = lines(A)
for i, l in enumerate(ls):
    if 'WEARY' in l or 'IRRITABLE' in l:
        if 1150 < i < 1300:
            print('%d: %s' % (i + 1, l))
print('===== M blink/face')
ls = lines(M)
for i, l in enumerate(ls):
    if any(k in l for k in ('blink', 'faceExpression', 'moodRest', 'yawn', 'Yawn')):
        print('%d: %s' % (i + 1, l[:240]))
print('===== M mouth draw')
for i, l in enumerate(ls):
    if any(k in l for k in ('SIGH', 'GRIN', 'ROUND', 'FLAT', 'SMIRK', 'mouthOn')):
        print('%d: %s' % (i + 1, l[:240]))
raise SystemExit(1)
