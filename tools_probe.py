import re
def ctx(path,pat,pre=150,post=280,maxhits=8):
    s=open(path,encoding='utf-8',errors='replace').read()
    for k,m in enumerate(re.finditer(pat,s)):
        if k>=maxhits: break
        line=s.count('\n',0,m.start())+1
        print('--- '+path.split('/')[-1]+' L'+str(line))
        print(s[max(0,m.start()-pre):m.end()+post].replace('\n','\\n'))
MA='app/src/main/java/com/deepthought/g4/MainActivity.java'
ctx(MA,r'dialogue\.draw',260,420,4)
ctx(MA,r'sound\.level',240,300,2)
T='tests/com/deepthought/g4/V26CompanionRegression.java'
ctx(T,r'SoundPattern|haptic|vibrate|CompanionFeedback|SoundAwareness|DialogueBubble',120,220,25)
