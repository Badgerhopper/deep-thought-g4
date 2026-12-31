import re
def show(path, pat, ctx=3):
    print('===== ' + path + ' pat=' + pat)
    try:
        lines = open(path, encoding='utf-8').read().splitlines()
    except Exception as e:
        print('ERR', e); return
    hit = [i for i, l in enumerate(lines) if re.search(pat, l)]
    seen = set()
    for i in hit:
        for j in range(max(0, i - ctx), min(len(lines), i + ctx + 1)):
            if j not in seen:
                seen.add(j); print('%d: %s' % (j + 1, lines[j]))
        print('--')
A = 'app/src/main/java/com/deepthought/g4/ArtificialLife.java'
M = 'app/src/main/java/com/deepthought/g4/MainActivity.java'
show(A, 'morningResidue|updateAffect|surfaceMood|affectSince|yawn', 4)
show(M, 'blink|faceExpression|yawn|moodRest', 3)
show(M, 'mouth|shape', 2)
raise SystemExit(1)
