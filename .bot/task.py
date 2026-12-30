import subprocess
s=subprocess.check_output(['git','show','origin/bot/v31-b4:.bot/task.py'],text=True)
s=s.replace('restShape=NONE;restAmount=0;restAffect=affect;','restShape=NONE;restAmount=0;')
a='String extra=quirkVoice(now);if(extra!=null)return extra;'
assert s.count(a)==2
s=s.replace(a,'String extra=quirkVoice(now);\nif(extra!=null)return extra;')
b='  faceExpression.update(now,eye,intentionFree?director.surfaceMood():companion.mood,known,'
assert s.count(b)==1
s=s.replace(b,'faceExpression.update(now,eye,intentionFree?director.surfaceMood():companion.mood,')
exec(compile(s,'task','exec'),{'__name__':'__main__'})
