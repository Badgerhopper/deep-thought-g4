import pathlib
p=pathlib.Path('app/src/main/java/com/deepthought/g4/MainActivity.java')
s=p.read_text()
old='else if(intentionFree&&director.calmLevel(now)>0){float q=director.calmLevel(now);float breath=(float)Math.sin(now*.00115f);float shut=.74f*q;act.left*=1-shut;act.right*=1-shut;act.scale*=1+.012f*q*breath;act.dy+=.010f*q+.007f*q*breath;}'
new='else if(intentionFree&&director.calmLevel(now)>0){float cq=director.calmLevel(now);float breath=(float)Math.sin(now*.00115f);float shut=.74f*cq;act.left*=1-shut;act.right*=1-shut;act.scale*=1+.012f*cq*breath;act.dy+=.010f*cq+.007f*cq*breath;}'
if s.count(old)!=1: raise SystemExit('count %d' % s.count(old))
p.write_text(s.replace(old,new))
pathlib.Path('.bot/task.py').unlink()
print('fixed')
