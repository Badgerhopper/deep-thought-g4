package com.deepthought.g4;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Random;

public class V26CompanionRegression {
 static int checks;
 static void check(boolean ok,String m){checks++;if(!ok)throw new AssertionError(m);}
 static LifeEngine life(){return new LifeEngine(0,new Random(1),"");}
 static long wall(int year,int month,int day,int hour,int minute){Calendar c=Calendar.getInstance();c.clear();c.set(year,month,day,hour,minute,0);return c.getTimeInMillis();}

 static void dialogue(){
  int n=0;
  int[] minutes={7*60+10,8*60+32,9*60+5,12*60+2,15*60+3,16*60+5,20*60};
  for(int mood=0;mood<=4;mood++)for(int minute:minutes){
   LifeEngine l=life();
   long w=wall(2026,Calendar.DECEMBER,21,minute/60,minute%60);
   DialogueComposer.Line line=DialogueComposer.compose(l,new Random(100+mood*31+minute),w,minute,Calendar.MONDAY,mood==3?3:mood==4?4:2,mood,.6f,.5f);
   if(line!=null){check(line.text.length()<=72,"remark stays readable: "+line.text);check(line.text.indexOf('\n')<0,"single line remark");n++;}
  }
  check(n>=25,"contextual remarks composed across moods and times ("+n+")");
 }

 static void workdayRhythm(){
  int workdays=0,coffeeLines=0,coffeeDays=0,routineDays=0;
  for(int offset=0;offset<60;offset++){
   Calendar c=Calendar.getInstance();c.clear();c.set(2026,Calendar.NOVEMBER,2,8,32,0);c.add(Calendar.DAY_OF_YEAR,offset);
   int dow=c.get(Calendar.DAY_OF_WEEK);if(dow<Calendar.MONDAY||dow>Calendar.FRIDAY)continue;
   workdays++;boolean routine=false,coffeeDay=false;Random rng=new Random(offset*911L+7);
   for(int seed=0;seed<8;seed++){
    DialogueComposer.Line line=DialogueComposer.compose(life(),rng,c.getTimeInMillis(),8*60+32,dow,2,2,.6f,.4f);
    if(line!=null){String low=line.text.toLowerCase();if(low.contains("coffee")||low.contains("eight")){coffeeLines++;coffeeDay=true;}if(line.category==DialogueComposer.ROUTINE)routine=true;}
   }
   if(routine)routineDays++;if(coffeeDay)coffeeDays++;
  }
  check(workdays>=40,"enough workdays sampled");
  check(coffeeDays>0&&coffeeDays<workdays,"coffee window appears on some days, not all ("+coffeeDays+"/"+workdays+", lines "+coffeeLines+")");
  check(routineDays>0&&routineDays<workdays,"routine remarks vary across workdays ("+routineDays+"/"+workdays+")");
  int lunchDays=0;
  for(int offset=0;offset<30;offset++){
   Calendar c=Calendar.getInstance();c.clear();c.set(2026,Calendar.NOVEMBER,2,12,5,0);c.add(Calendar.DAY_OF_YEAR,offset);
   int dow=c.get(Calendar.DAY_OF_WEEK);if(dow<Calendar.MONDAY||dow>Calendar.FRIDAY)continue;
   boolean lunchDay=false;Random rng=new Random(offset*577L+13);
   for(int seed=0;seed<8;seed++){
    DialogueComposer.Line line=DialogueComposer.compose(life(),rng,c.getTimeInMillis(),12*60+5,dow,2,2,.6f,.4f);
    if(line!=null){String low=line.text.toLowerCase();if(low.contains("lunch")||low.contains("noon")||low.contains("midday"))lunchDay=true;}
   }
   if(lunchDay)lunchDays++;
  }
  check(lunchDays>0,"lunch window can be noticed ("+lunchDays+" days)");
 }

 static void repetition(){
  LifeEngine l=life();List<String> recent=new ArrayList<>();String previous=null;int made=0;
  for(int i=0;i<40;i++){
   long w=wall(2026,Calendar.DECEMBER,21,12,5)+i*8*60000L;
   DialogueComposer.Line line=DialogueComposer.compose(l,new Random(7+i),w,12*60+5,Calendar.MONDAY,1,1,.7f,.8f);
   if(line==null)continue;
   check(!line.text.equals(previous),"no immediate repeated remark");
   check(!recent.contains(line.text),"no repeated remark inside recent history");
   recent.add(line.text);if(recent.size()>8)recent.remove(0);
   previous=line.text;made++;
  }
  check(made>=20,"remarks keep coming in the repetition test ("+made+")");
  check(previous!=null,"remarks produced in repetition test");
  LifeEngine saved=new LifeEngine(0,new Random(2),l.save());
  long w=wall(2026,Calendar.DECEMBER,21,12,5)+41*8*60000L;
  DialogueComposer.Line after=DialogueComposer.compose(saved,new Random(99),w,12*60+5,Calendar.MONDAY,1,1,.7f,.8f);
  check(after!=null&&!after.text.equals(previous),"recent wording survives restart");
  check(saved.num("v26.lines",0)>0,"composer uses persistent shared memory");
 }

 static void migration(){
  LifeEngine l=life();
  l.put("alive24.goal",5);l.put("alive25.lastPlayStyle",1);l.put("aquarium.feedCount",7);l.put("owner.signature",12345);
  long w=wall(2026,Calendar.DECEMBER,21,8,32);
  Personality p=new Personality(0,new Random(5));p.refresh(l,0,w,true,true);
  check(l.num("alive24.goal",-1)==5&&l.num("alive25.lastPlayStyle",-1)==1&&l.num("aquarium.feedCount",-1)==7&&l.num("owner.signature",-1)==12345,"existing v25 progress preserved");
  p.nextComment=0;check(p.choose(l,1000,true,true),"daily remark works on migrated state");
  LifeEngine restored=new LifeEngine(0,new Random(6),l.save());
  check(restored.num("person.day",-1)==p.day,"daily temperament day persists");
  check(restored.num("alive24.goal",-1)==5&&restored.num("aquarium.feedCount",-1)==7,"shared progress round trips");
 }

 static void cameraAndEyes(){
  CameraRecovery r=new CameraRecovery();
  check(!r.allowed(42f),"thermal shutdown at 42 C is preserved");
  check(!r.allowed(40f),"thermal pause holds while hot");
  check(!r.allowed(39f),"restart hysteresis holds at 39 C");
  check(r.allowed(38.9f),"camera resumes after cooling hysteresis");
  r=new CameraRecovery();
  check(r.tick(1000,43f,true,false,true,true,500,true,false,0)==CameraRecovery.STOP_HOT,"running camera stops when hot");
  check(r.tick(2000,38f,true,false,true,false,-1,false,false,0)==CameraRecovery.OPEN,"cool camera can reopen");
  r.opening(3000);
  check(r.tick(3500,30f,true,false,true,false,-1,false,false,0)==CameraRecovery.WAIT,"open retry respects backoff");
  r.failed(4000);check(r.failures>=1,"failed open is scheduled for retry");

  ScreenPose pose=new ScreenPose();float w=1080,h=480,dt=16,prevVx=0,prevVy=0;
  for(int i=0;i<400;i++){
   pose.solve(w,h,5000f,-5000f,240f,60f,45f,45f,0,10f,dt,true);
   check(pose.cx>=0&&pose.cx<=w&&pose.cy>=0&&pose.cy<=h,"eye center stays on screen");
   check(pose.scale>0&&pose.scale<=1.001f,"eye scale is bounded");
   check(Math.abs(pose.vx-prevVx)<=w*7f*(dt/1000f)+1e-2f,"eye acceleration is limited");
   check(Math.abs(pose.vy-prevVy)<=h*7f*(dt/1000f)+1e-2f,"vertical eye acceleration is limited");
   prevVx=pose.vx;prevVy=pose.vy;
  }
  ScreenPose normal=new ScreenPose();
  for(int i=0;i<3000;i++)normal.solve(w,h,540f,240f,240f,60f,45f,45f,0,(float)Math.sin(i/40f)*12f,dt,false);
  check(normal.limited==0,"normal eye motion within bounds does not hit limits");

  FaceExpression f=new FaceExpression();f.steadyColors=true;
  for(int i=0;i<=60000;i+=50)f.update(i,0xff76f5c7,CompanionState.CALM,true,false,0,-1,0,false,false,false,true,true,true);
  check(f.ownerLatched,"owner recruited on steady visual");
  f.update(61500,0xff76f5c7,CompanionState.CALM,false,false,0,-1,0,false,false,false,true,true,true);
  check(f.ownerLatched,"brief identity uncertainty keeps owner warmth");
  f.update(70500,0xff76f5c7,CompanionState.CALM,false,false,0,-1,0,false,false,false,true,true,true);
  check(!f.ownerLatched,"long absence clears owner latch");
 }

 public static void main(String[] args){
  dialogue();workdayRhythm();repetition();migration();cameraAndEyes();
  System.out.println("PASS "+checks+" V26 companion checks");
 }
}
