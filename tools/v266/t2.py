P='tests/com/deepthought/g4/V26CompanionRegression.java'
def run():
 s=open(P,encoding='utf-8').read()
 s=s.replace('0f,false,0,70','0f,false,false,70')
 open(P,'w',encoding='utf-8').write(s)
