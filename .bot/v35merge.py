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
run('git remote set-url origin https://x-access-token:${{ github.token }}@github.com/${{ github.repository }}.git'.replace('${{ github.token }}', 'TOKEN').replace('${{ github.repository }}', 'Badgerhopper/deep-thought-g4'))
print('=== diffstat refinement since base ===')
run('git diff --stat 210c11f88f437c574399378d6837a3a752c7a6e3..origin/build/v31-life-refinement')
print('=== diffstat polish since base ===')
run('git diff --stat 210c11f88f437c574399378d6837a3a752c7a6e3..origin/build/v31-polish')
print('=== merge attempt ===')
p = run('git merge --no-ff --no-commit origin/build/v31-polish', check=False)
print('Merge exit:', p.returncode, flush=True)
run('git status --short')
if p.returncode != 0:
    run('git diff --name-only --diff-filter=U', check=False)
    run('git add -A')
    run('git commit -m "WIP: merge build/v31-polish into V35 (conflicts)"')
    run('git push origin HEAD:refs/heads/build/v35-merge-wip --force')
    print('Conflicts found. WIP branch pushed.', flush=True)
else:
    run('git commit -m "V35: merge Freebuff V32-V34 work into refinement foundation"')
    run('git push origin HEAD:refs/heads/build/v35-consolidated')
    print('Clean merge pushed.', flush=True)
