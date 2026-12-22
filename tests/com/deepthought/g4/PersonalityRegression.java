package com.deepthought.g4;
import java.util.*;
public class PersonalityRegression {
 static int checks;
 static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
 static long wall(int hour,int minute){Calendar c=Calendar.getInstance();c.clear();c.set(2026,Calendar.DECEMBER,21,hour,minute);return c.getTimeInMillis();}
 static LifeEngine life(){return new LifeEngine(0,new Random(1),"");}
 static void personality(){
  LifeEngine l=life();Personality p=new Personality(0,new Random(1));long w=wall(7,25);
  p.refresh(l,0,w,false,true);check(l.num("person.day",-1)==-1,"unseen day cannot advance temperament");
  check(p.refresh(l,0,w,true,true),"new observed day");
  check(p.mood==Personality.SLEEPY||p.mood==Personality.GRUMPY,"early morning drowsy or grumpy");
  long day=l.num("person.day",-1),old=l.num("person.temperament",-1);check(!p.refresh(l,1000,w+1000,true,true),"stable observed day");
  l.put("person.napMinute",435);l.put("person.napDay",-1);
  l=new LifeEngine(0,new Random(1),l.save());p=new Personality(0,new Random(99));p.refresh(l,0,w,true,true);
  check(l.num("person.temperament",-1)==old&&p.napMinute==435,"daily disposition and nap plan restored");
  check(!p.choose(l,100,false,true)&&!p.choose(l,100,true,false),"idle and owner required");
  check(p.choose(l,100,true,true)&&p.sleeping(100),"scheduled morning nap begins");
  check(p.napUntil>=120000&&p.napUntil<=240100,"rest 2–4 minutes");
  EyeAct e=new EyeAct();for(int t=100;t<10000;t+=50){e.update(-1,0,1);p.pose(e,t,50,true);}check(e.left<.2f&&e.right<.15f&&p.napBlend>.9f,"quiet sleepy pose");
  check(!p.loud(l,10000,false),"disabled mic path cannot disturb nap");check(p.loud(l,10000,true)&&p.peekAt==10000,"disturbed nap peeks");
  String remark=p.line;check(p.loud(l,11000,true)&&p.line.equals(remark)&&p.peekAt==10000,"noise debounce");
  e.update(-1,0,1);p.pose(e,12000,50,true);check(e.left>e.right+.15f,"one-eye annoyed peek");
  p.wake(l,13000);check(!p.sleeping(13000)&&p.speaking(13000),"tap or wave wakes with reply");
  p.interrupt();p.refresh(l,14000,w+14000,true,true);check(!p.choose(l,14000,true,true),"no repeat nap that day");
  l=new LifeEngine(0,new Random(2),l.save());p=new Personality(0,new Random(3));p.refresh(l,0,w,true,true);check(!p.choose(l,100,true,true),"no repeated nap after update or restart");
  p.refresh(l,1000,wall(12,0),true,true);check(p.mood!=Personality.SLEEPY&&p.mood!=Personality.GRUMPY,"morning grump ends");
  p.nextComment=0;check(p.choose(l,1000,true,true)&&p.speaking(1000),"prop-free remark");
  check(p.alpha(2000)>.9f&&p.speaking(14999)&&!p.speaking(15000),"14 second reading window");
  check(l.feedback(true,wall(12,0)+1000),"existing feedback can rate new personality style");
  check(!p.choose(l,16000,true,true),"quiet gap after remark");
  p.refresh(l,17000,wall(12,0)+17000,true,false);check(!p.speaking(17000),"no stale text after leaving");
  for(String[] pool:new String[][]{Personality.FRIENDLY,Personality.DRY_LINES,Personality.PLAY_LINES,Personality.MORNING,Personality.NAPS,Personality.NOISE,Personality.WAKE}){
   String key="test"+pool.length+pool[0];Set<String> seen=new HashSet<>();String last="";
   for(int i=0;i<pool.length;i++){last=p.pick(l,pool,key);check(seen.add(last),"no repeated phrase until bag exhausted");}
   Personality restored=new Personality(0,new Random(5));LifeEngine saved=new LifeEngine(0,new Random(2),l.save());check(!restored.pick(saved,pool,key).equals(last),"no immediate repeat across restart");
  }
 }
 static void storage(){
  LifeEngine l=life();long w=wall(10,0);BuddyWorld b=new BuddyWorld(0,new Random(1));LivingStories s=new LivingStories(0,new Random(2));
  l.put("story.towerTouched",1);l.put("story.tower",5);b.start(l,BuddyWorld.TEND,0,w,false);b.cancel();
  s.observe(true,0,0,true);s.observe(true,0,5000,true);s.next=0;
  check(s.choose(l,5000,w+5000,false,true)==0,"canceled tend still consumes shared storage cooldown");
  check(!l.storageReady(w+17*LifeEngine.MIN)&&l.storageReady(w+18*LifeEngine.MIN),"18 min shared gate");
  l=new LifeEngine(0,new Random(1),l.save());check(!l.storageReady(w+1000),"gate survives restart");
  long stored=l.num("home.storageAt",0);s.start(l,LivingStories.PAPER,0,w+1000,true);check(l.num("home.storageAt",0)==stored,"studio preview cannot consume storage budget");
  s.cancel("done");s.start(l,LivingStories.PAPER,0,w+18*LifeEngine.MIN,false);b.next=0;b.lastOwner=1000;
  check(b.choose(l,1000,w+18*LifeEngine.MIN+1000,false,true)!=BuddyWorld.TEND,"story also gates tend");
  // Concurrent day: total visits, including interrupted trips and tending, cannot violate spacing.
  l=life();b=new BuddyWorld(0,new Random(4));s=new LivingStories(0,new Random(5));l.put("story.towerTouched",1);int visits=0;
  for(long t=0;t<8*60*LifeEngine.MIN;t+=1000){b.observe(l,t,true,true,s.active());s.observe(true,0,t,true);long before=l.num("home.storageAt",0);
   if(b.active())b.tick(l,t,w+t,true,false);if(s.active())s.tick(l,t,w+t,true,false);
   if(!b.active()&&!s.active()){int kind=s.choose(l,t,w+t,false,true);if(kind!=0)s.start(l,kind,t,w+t,false);else {kind=b.choose(l,t,w+t,false,true);if(kind!=0)b.start(l,kind,t,w+t,false);}}
   long after=l.num("home.storageAt",0);if(after!=before){visits++;check(before==0||after-before>=18*LifeEngine.MIN,"shared visits spaced all day");}
  }check(visits>=10&&visits<=27,"ongoing but rare excursions "+visits);
 }
 static void captions(){
  // Use desktop real font metrics; Android's own font metrics are used in production.
  java.awt.font.FontRenderContext frc=new java.awt.font.FontRenderContext(null,true,true);
  java.awt.Font font=new java.awt.Font("SansSerif",java.awt.Font.BOLD,12);
  DialogueLayout.Measure m=(line,size)->(float)font.deriveFont(size).getStringBounds(line,frc).getWidth();
  for(int h:new int[]{480,720,1080,1440})for(float aspect:new float[]{1.55f,1.78f})for(float scale:new float[]{.049f,.061f,.073f}){
   float width=h*aspect*.9f-h*.05f;
   for(String[] lines:new String[][]{WorkPlay.LINES,Personality.DRY_LINES,Personality.FRIENDLY,Personality.PLAY_LINES,Personality.MORNING,Personality.NOISE,OfficeLife.THOUGHTS}){
    for(String text:lines){if(text.isEmpty())continue;DialogueLayout dl=DialogueLayout.fit(text,h*scale,width,3,m);
     check(dl.lines.length<=3&&dl.width<=width+.1f,"wrapped to safe width");
     for(String line:dl.lines)check(m.width(line,dl.size)<=width+.1f,"measured actual line fits");
     check(String.join(" ",dl.lines).equals(text),"no truncation");
     check(dl.size>=h*.04f,"all real captions stay substantially readable");
    }
   }
  }
 }
 static void colors(){
  FaceExpression f=new FaceExpression();f.steadyColors=true;
  for(int i=0;i<5000;i+=50)f.update(i,0xff76f5c7,CompanionState.CURIOUS,true,false,0,-1,0,false,false,false,true,true,true);
  check(f.state==FaceExpression.OWNER,"ambient curiosity retains owner color");
  for(int i=5000;i<14000;i+=50)f.update(i,0xff76f5c7,CompanionState.CONTENT,true,false,0,i<9000?90:96,2,false,false,false,true,true,true);
  check(f.accent!=FaceExpression.BASHFUL,"different emotional accent cannot replace first repeatedly");
  for(int i=14000;i<20000;i+=50)f.update(i,0xff76f5c7,CompanionState.CALM,false,false,0,-1,0,false,false,false,true,true,true);
  check(f.ownerLatched,"brief tracking uncertainty does not flash colors");
  f.update(25000,0xff76f5c7,CompanionState.CALM,false,true,0,-1,0,false,false,false,true,true,true);check(!f.ownerLatched,"unfamiliar visitor clears owner immediately");
 }
 public static void main(String[] args){personality();storage();captions();colors();System.out.println("PASS "+checks+" personality, shared storage, text fit, feedback and color stability checks");}
}
