S['new']+=r''' static void commitment(){
  ArtificialLife a=core(.5f,.5f,.5f,.5f);a.goal=ArtificialLife.REFLECT;a.goalAge=0;a.fatigue=.3f;a.focus=.6f;a.boredom=.3f;a.frustration=.1f;
  tick(a,1000,true,false);float early=a.utilities[ArtificialLife.REFLECT];
  a.goal=ArtificialLife.REFLECT;a.goalAge=15000;tick(a,16000,true,false);float held=a.utilities[ArtificialLife.REFLECT];
  check(held>early+.03f,"a held aim gets a commitment bonus ("+early+" -> "+held+")");
  LifeEngine ul=life();ArtificialLife u=new ArtificialLife(ul,1000);u.optionalHobbies=true;
  long w=wall(21,11,0);u.beginAction(23,1000,w);u.observeAction(1500,true);u.observeAction(3000,false);
  check(u.unfinishedId==23&&ul.num("alive26.unfinishedId",-1)==23,"interrupted work is remembered as a specific aim");
  u.goal=ArtificialLife.CREATE;u.goalAge=15000;u.issued=false;u.fatigue=.1f;u.frustration=0;u.eligible=true;u.eligibleCare=true;u.optionalHobbies=true;u.nextActionCheck=0;
  int again=u.request(3000+13*LifeEngine.MIN,w+13*LifeEngine.MIN,false,false,true);
  check(again==23,"unfinished work is chosen again after its cooldown: "+again);
  LifeEngine cl=life();ArtificialLife c=new ArtificialLife(cl,0);c.optionalHobbies=true;long cw=wall(21,12,0);
  cl.memory.setProperty("alive26.unfinished","my project");cl.put("alive26.unfinishedAt",1000);cl.put("alive26.unfinishedId",24);c.unfinishedId=24;
  c.beginAction(24,1000,cw);c.observeAction(1500,true);cl.put("completed",1);c.observeAction(2000,false);
  check(c.createDoneAt==2000,"real completion is remembered");
  check(cl.memory.getProperty("alive26.unfinished","").isEmpty()&&cl.num("alive26.unfinishedId",-1)==-1,"completed work leaves the unfinished list");
  ArtificialLife d=core(.5f,.5f,.5f,.5f);d.optionalHobbies=true;
  c.goal=ArtificialLife.CREATE;c.goalAge=15000;c.issued=false;c.fatigue=.2f;c.frustration=0;c.projectUrge=.8f;
  d.goal=ArtificialLife.CREATE;d.goalAge=15000;d.fatigue=.2f;d.frustration=0;d.projectUrge=.8f;
  tick(c,3000,true,false);tick(d,3000,true,false);
  check(d.utilities[ArtificialLife.CREATE]>c.utilities[ArtificialLife.CREATE]+.2f,"a completed project rests before another is chosen");
 }
'''
