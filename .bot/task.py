import os, re, subprocess, sys

os.makedirs('.bot/inspect', exist_ok=True)

def lines_of(path):
    return open(path, encoding='utf-8', errors='replace').read().splitlines()

def dump(name, path, pat, limit_line=400):
    rx = re.compile(pat)
    out = []
    for i, l in enumerate(lines_of(path)):
        if rx.search(l):
            out.append('%d: %s' % (i + 1, l))
    open('.bot/inspect/' + name, 'w', encoding='utf-8').write('\n'.join(out) + '\n')
    print(name, len(out), flush=True)

AL = 'app/src/main/java/com/deepthought/g4/ArtificialLife.java'
MA = 'app/src/main/java/com/deepthought/g4/MainActivity.java'
FE = 'app/src/main/java/com/deepthought/g4/FaceExpression.java'
VM = 'app/src/main/java/com/deepthought/g4/VirtualMouth.java'

dump('ma_yawn.txt', MA, r'yawn|Yawn|calmLevel|napLevel|softHello|softBye|touchPose|routineLevel|wakeStretch|idleLevel|idleDuration')
dump('al_yawn.txt', AL, r'yawn|Yawn|calmAt|calmUntil|calmLevel|quietCompany|napAt|napUntil|napLevel|idleAt|idleKind|idleLevel|idleDuration|routineAt|routineKind|routineLevel|wakeStretch|softHello|softBye|touchAt|touchPose|QUIET_KIND|QUIET_LINES|CALM_MEMORY|CALM_AFTER|YAWN_LINES|longThought|didFresh|didStamp')
dump('al_affect.txt', AL, r'updateAffect|morningResidue|wished|WEARY|moodVoice|affect=|affect!=|affect==')
dump('ma_blink.txt', MA, r'blink|prewarm|aquarium\.observe')
for w in os.listdir('.github/workflows'):
    src = os.path.join('.github/workflows', w)
    if os.path.isfile(src) and w != 'v35-merge.yml':
        open('.bot/inspect/wf_' + w, 'w', encoding='utf-8').write(open(src, encoding='utf-8').read())
for root, dirs, files in os.walk('tests'):
    out = []
    for f in sorted(files):
        p = os.path.join(root, f)
        out.append('%s (%d lines, %d bytes)' % (p, len(lines_of(p)), os.path.getsize(p)))
    open('.bot/inspect/tests_list.txt', 'w', encoding='utf-8').write('\n'.join(out) + '\n')
for root, dirs, files in os.walk('tools'):
    out = []
    for f in sorted(files):
        if f.endswith('.py'):
            out.append(f)
    open('.bot/inspect/tools_list.txt', 'w', encoding='utf-8').write('\n'.join(out) + '\n')

# copy key test files for reading
for p in ['tests/com/deepthought/g4/FaceExpressionRegression.java', 'tests/com/deepthought/g4/V26CompanionRegression.java', 'tests/com/deepthought/g4/InteractiveRegression.java']:
    if os.path.exists(p):
        open('.bot/inspect/' + os.path.basename(p), 'w', encoding='utf-8').write(open(p, encoding='utf-8').read())

subprocess.run('git config user.name "github-actions" && git config user.email "github-actions@users.noreply.github.com"', shell=True, check=True)
subprocess.run('git add -A', shell=True, check=True)
subprocess.run('git commit -m "[skip ci] V35 inspect"', shell=True, check=True)
subprocess.run('git push origin HEAD:refs/heads/build/v35-scratch --force', shell=True, check=True)
print('inspect pushed', flush=True)
