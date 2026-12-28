import re
def dump(path,pats,b=4,a=20,maxhits=6):
    L=open(path,encoding='utf-8',errors='replace').read().splitlines()
    print('===== '+path+' lines='+str(len(L)))
    hits=0
    for i,l in enumerate(L):
        if any(re.search(p,l) for p in pats):
            hits+=1
            if hits>maxhits: break
            print('--- match '+str(i+1))
            for j in range(max(0,i-b),min(len(L),i+a+1)): print(str(j+1)+': '+L[j][:400])
dump('app/src/main/java/com/deepthought/g4/MainActivity.java',[r'DialogueBubble'],10,35,3)
dump('app/src/main/java/com/deepthought/g4/MainActivity.java',[r'sound\.level'],6,20,2)
keys=['SoundPattern','haptic','DialogueBubble','SoundAwareness','vibrate','baseline']
for f in ['tests/com/deepthought/g4/V26CompanionRegression.java','tests/com/deepthought/g4/InteractiveRegression.java','tests/com/deepthought/g4/FaceExpressionRegression.java']:
    L=open(f,encoding='utf-8',errors='replace').read().splitlines()
    for i,l in enumerate(L):
        if any(t in l for t in keys): print(f+':'+str(i+1)+': '+l.strip()[:300])
