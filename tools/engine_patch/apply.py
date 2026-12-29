from pathlib import Path
base=Path('.')
A=base/'app/src/main/java/com/deepthought/g4/ArtificialLife.java'
L=base/'app/src/main/java/com/deepthought/g4/LifeEngine.java'
W=base/'.github/workflows/life-regression.yml'
S={'al':A.read_text(),'le':L.read_text(),'wf':W.read_text(),'new':''}
def rep(old,new,key='al',n=1):
    c=S[key].count(old)
    assert c==n,('anchor',key,c,n,old[:80])
    S[key]=S[key].replace(old,new)
ns={'rep':rep,'S':S}
for m in sorted((base/'tools/engine_patch').glob('p[0-9]*.py')):
    exec(compile(m.read_text(),str(m),'exec'),ns)
A.write_text(S['al']);L.write_text(S['le']);W.write_text(S['wf'])
T=base/'tests/com/deepthought/g4/PersonalityCoreRegression.java'
if S['new']: T.write_text(S['new'])
print('PATCH_OK',len(S['al']),len(S['le']),len(S['wf']),len(S['new']))
