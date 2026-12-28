L=open('tests/com/deepthought/g4/V26CompanionRegression.java',encoding='utf-8',errors='replace').read().splitlines()
for i in range(515,min(575,len(L))): print(str(i+1)+': '+L[i][:320])
print('=== grep')
import glob
for f in glob.glob('tests/com/deepthought/g4/*.java'):
    s=open(f,encoding='utf-8',errors='replace').read()
    n=s.count('SoundPattern')
    if n: print(f.split('/')[-1], n)
