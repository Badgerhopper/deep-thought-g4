src='app/src/main/java/com/deepthought/g4/'
def patch(name,edits):
    fn=src+name
    s=open(fn).read()
    for i,(a,b) in enumerate(edits):
        c=s.count(a)
        if c!=1: raise SystemExit('anchor %s #%d count %d'%(name,i,c))
        s=s.replace(a,b,1)
    open(fn,'w').write(s)
ma=[(r'''companion.mood,known,known,stranger''',r'''companion.mood,known,stranger''')]
patch('MainActivity.java',ma)
old=r''' String longThought(long now){
  if(wallClock<=0||goal!=COMPANY&&goal!=REFLECT)return null;
  long day=life.localDay(wallClock);
  if(day<=life.num("alive31.longDay",-1L))return null;
  int stage=AquariumFamily.stage(life);String did=life.memory.getProperty("alive26.did","");
  if(stage<1&&did.isEmpty())return null;
  StringBuilder b=new StringBuilder("One longer thought today. ");
  if(stage>=1)b.append(AquariumFamily.summary(life)).append(". ");
  if(!did.isEmpty())b.append("Earlier I ").append(did).append(". I stand by it.");
  else if(bond>.55f)b.append("We have known each other long enough that I notice when you are gone.");
  else b.append("The desk is quiet. I am fond of it.");
  life.put("alive31.longDay",day);dirty=true;return b.toString();
 }'''
new=r''' String longThought(long now){
  if(wallClock<=0||goal!=COMPANY&&goal!=REFLECT)return null;
  long day=life.localDay(wallClock);
  if(day<=life.num("alive31.longDay",-1L))return null;
  int stage=AquariumFamily.stage(life);String did=life.memory.getProperty("alive26.did","");
  if(stage<1&&did.isEmpty())return null;
  String line;
  if(!did.isEmpty()){
   line="Long thought: I "+did+".";
   String fam=" Angelfish days: "+life.num("aquarium.family.days",0)+".";
   if(stage>=1&&line.length()+fam.length()<=72)line=line+fam;
  }else line="Long thought: angelfish days "+life.num("aquarium.family.days",0)+" shared with me.";
  if(line.length()>72)line=line.substring(0,71)+".";
  life.put("alive31.longDay",day);dirty=true;return line;
 }'''
patch('ArtificialLife.java',[(old,new)])
import os
os.remove('.bot/task.py')
print('fix ok')
