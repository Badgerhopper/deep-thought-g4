P='app/src/main/java/com/deepthought/g4/MainActivity.java'
old='Microphone permission is needed for sound awareness.",Toast.LENGTH_LONG'
new='Microphone permission is needed for sound awareness.",android.widget.Toast.LENGTH_LONG'
s=open(P,encoding='utf-8').read()
assert s.count(old)==1,s.count(old)
open(P,'w',encoding='utf-8').write(s.replace(old,new))
print('V26.6 Toast fix applied')
