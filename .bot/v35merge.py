import subprocess, sys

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
report = []
report.append('=== refinement since base ===')
report.append(run('git diff --stat %s..origin/build/v31-life-refinement' % base).stdout)
report.append('=== polish since base ===')
report.append(run('git diff --stat %s..origin/build/v31-polish' % base).stdout)
p = run('git merge --no-ff --no-commit origin/build/v31-polish', check=False)
print('Merge exit:', p.returncode, flush=True)
conf = run('git diff --name-only --diff-filter=U', check=False).stdout.strip().splitlines()
report.append('=== conflicted files (%d) ===' % len(conf))
report.extend(conf)
if p.returncode != 0:
    report.append('=== conflict markers per file ===')
    for f in conf:
        try:
            txt = open(f, encoding='utf-8', errors='replace').read()
            report.append('%s: %d markers' % (f, txt.count('<<<<<<<')))
        except Exception as e:
            report.append('%s: unreadable %s' % (f, e))
    open('.bot/v35-report.md', 'w').write('\n'.join(report) + '\n')
    run('git add -A')
    run('git commit -m "WIP: merge build/v31-polish into V35 (conflicts)"')
    run('git push origin HEAD:refs/heads/build/v35-merge-wip --force')
    print('Conflicts found. WIP branch pushed.', flush=True)
else:
    report.append('=== merged clean ===')
    open('.bot/v35-report.md', 'w').write('\n'.join(report) + '\n')
    run('git add -A')
    run('git commit -m "V35: merge Freebuff V32-V34 work into refinement foundation"')
    run('git push origin HEAD:refs/heads/build/v35-consolidated')
    print('Clean merge pushed.', flush=True)
