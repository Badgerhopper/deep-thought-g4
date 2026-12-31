import pathlib, subprocess
root=pathlib.Path('.').resolve()
subprocess.run(['git','rm','-r','-q','--ignore-unmatch','.bot/inspect','.bot/hunks','.bot/v35merge.py','.bot/done_v2'],cwd=root)
for name in ['a1.py','a1b.py','a1c.py','a1d.py','a2.py','a3.py','a3b.py','a3c.py','apply_all.py','c1.py','d1.py','d2.py','fix1.py','h1.py','hm1.py','lib.py','m1.py','m1b.py','m2.py','m2b.py','t1.py','t2.py','t3.py','v1.py']:
    f=root/'.bot'/name
    if f.exists(): f.unlink()
(root/'.bot/task.py').write_text("print('V35 cleanup complete')\n",encoding='utf-8')
subprocess.run(['git','config','user.email','actions@github.com'],cwd=root,check=True)
subprocess.run(['git','config','user.name','github-actions'],cwd=root,check=True)
subprocess.run(['git','add','-A'],cwd=root,check=True)
subprocess.run(['git','commit','-m','V35: remove temporary build scripts and inspection files'],cwd=root,check=True)
subprocess.run(['git','push','origin','HEAD:build/v35-consolidated'],cwd=root,check=True)
