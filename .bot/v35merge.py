import subprocess, sys, os, re

def run(cmd, check=True):
    print('+', cmd, flush=True)
    p = subprocess.run(cmd, shell=True, text=True, capture_output=True)
    print(p.stdout, flush=True)
    if p.stderr:
        print(p.stderr, flush=True)
    if check and p.returncode != 0:
        sys.exit(p.returncode)
    return p

run('git config user.name "github-actions"')
run('git config user.email "github-actions@users.noreply.github.com"')
run('git fetch origin build/v31-polish build/v31-life-refinement')
base = '210c11f88f437c574399378d6837a3a752c7a6e3'
p = run('git merge --no-ff --no-commit origin/build/v31-polish', check=False)
print('Merge exit:', p.returncode, flush=True)
conf = run('git diff --name-only --diff-filter=U', check=False).stdout.strip().splitlines()
os.makedirs('.bot/hunks', exist_ok=True)
summary = []
for f in conf:
    lines = open(f, encoding='utf-8', errors='replace').read().splitlines()
    i = 0
    n = 0
    while i < len(lines):
        if lines[i].startswith('<<<<<<< '):
            n += 1
            start = i
            j = i + 1
            while j < len(lines) and not lines[j].startswith('>>>>>>> '):
                j += 1
            block = lines[start:j+1]
            etag = os.path.basename(f).replace('.java', '')
            out = '.bot/hunks/%s__%02d.txt' % (etag, n)
            # include 18 lines of context before and after
            lo = max(0, start - 18)
            hi = min(len(lines), j + 19)
            open(out, 'w', encoding='utf-8').write('FILE: %s (lines %d-%d)\n' % (f, lo + 1, hi) + '\n'.join(lines[lo:hi]) + '\n')
            summary.append('%s hunk %d: lines %d-%d, %d lines, %d bytes' % (etag, n, start + 1, j + 1, len(block), len('\n'.join(block))))
            i = j + 1
        else:
            i += 1
summary.append('total hunks: %d' % len(summary))
open('.bot/hunks/00-summary.txt', 'w').write('\n'.join(summary) + '\n')
run('git add -A')
run('git commit -m "WIP: merge build/v31-polish into V35 (conflicts + hunks)"')
run('git push origin HEAD:refs/heads/build/v35-merge-wip --force')
print('WIP with hunks pushed.', flush=True)
