import os
print('===== tests/com')
for root, dirs, files in os.walk('tests/com'):
    for f in files:
        if not f.endswith('.java'):
            continue
        p = os.path.join(root, f)
        txt = open(p, encoding='utf-8').read()
        keys = ('WEARY', 'IRRITABLE', 'morningResidue', 'updateAffect', 'moodRest', 'faceExpression', 'MOODS', ' morning')
        hits = [(i + 1, l) for i, l in enumerate(txt.splitlines()) if any(k in l for k in keys)]
        if hits:
            print('--- ' + p)
            for n, l in hits[:30]:
                print('%d: %s' % (n, l[:220]))
print('===== face rendering')
print(open('tools/test_face_rendering.py', encoding='utf-8').read())
raise SystemExit(1)
