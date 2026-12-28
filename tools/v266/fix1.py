P='app/src/main/java/com/deepthought/g4/MainActivity.java'
old='if(kind==TouchPlay.HIGH_FIVE&&feedback!=null&&!quiet)feedback.haptic(3);feedback.cue(1,false);'
new='if(feedback!=null&&!quiet)feedback.haptic(kind==TouchPlay.HIGH_FIVE?3:kind==TouchPlay.TICKLE?1:0);feedback.cue(1,false);'
s=open(P,encoding='utf-8').read()
assert s.count(old)==1,s.count(old)
open(P,'w',encoding='utf-8').write(s.replace(old,new))
print('V26.6 final delta applied')
