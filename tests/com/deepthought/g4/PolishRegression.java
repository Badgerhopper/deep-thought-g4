package com.deepthought.g4;
import java.util.*;
public class PolishRegression {
 static int checks;static void check(boolean b,String why){checks++;if(!b)throw new AssertionError(why);}
 static LifeEngine life(){return new LifeEngine(0,new Random(5),"");}
 static long wall(int day,int hour,int minute){Calendar c=Calendar.getInstance();c.clear();c.set(2026,Calendar.DECEMBER,day,hour,minute);return c.getTimeInMillis();}
 static int hour(long at){Calendar c=Calendar.getInstance();c.setTimeInMillis(at);return c.get(Calendar.HOUR_OF_DAY);}
 static void gestures(){
  GlassInvitation g=new GlassInvitation();check(g.tap(.3f,.8f,1000,true)==0,"first empty tap waits");check(!g.singleDue(1300),"single delayed for pair");check(g.tap(.32f,.81f,1320,true)==1,"nearby double tap invites");check(!g.pending(),"double consumed once");
  check(g.tap(.3f,.8f,2000,true)==0&&g.tap(.3f,.8f,2300,true)==2,"invitation cooldown");g.cancel();
  check(g.tap(.3f,.8f,40000,false)==2&&!g.pending(),"ineligible eye or occupied tap does not arm");
  g.tap(.3f,.8f,41000,true);g.cancel();check(!g.singleDue(42000),"pet, swipe, menu and cancel clear pending tap");
  g.tap(.3f,.8f,43000,true);check(g.singleDue(43361)&&!g.singleDue(43362),"one single tap delivered once");
  g.tap(.3f,.8f,45000,true);check(g.tap(1.5f,.8f,45200,true)==2,"distant taps not a double");
  g.tap(.3f,.8f,47000,true);check(g.tap(.3f,.8f,47020,true)==2,"contact bounce not a double");
  g.tap(.3f,.8f,80000,true);check(g.tap(.3f,.8f,80360,true)==1,"double-tap upper boundary");
  LittleWorld w=new LittleWorld(0,new Random(1));LifeEngine l=life();
  for(int i=0;i<1000;i++){int id=w.fromGlass(l);check(id==113||id==114||id==117||id==118||id==119||id==120,"requested performance remains short and non-secret");check(id!=w.lastId,"request avoids immediate repeat");w.lastId=id;}
  TouchPlay touch=new TouchPlay();touch.down(.5f,.5f,0);check(touch.up(800,false)==TouchPlay.MENU,"long hold remains menu");touch.down(.5f,.5f,1000);touch.move(.8f,.5f,1,1500);check(touch.up(1700,false)==TouchPlay.PET,"pet still a pet");
 }
 static void performances(){
  for(int id=111;id<=124;id++){LifeEngine l=life();LittleWorld w=new LittleWorld(0,new Random(3));w.request(id,true,0);w.tick(l,0,0,true,false);w.tick(l,500,500,true,false);
   EyeAct e=new EyeAct();w.pose(e,500+LittleWorld.duration(id)*1000);check(Math.abs(e.dx)<.001&&Math.abs(e.dy)<.001&&Math.abs(e.asym)<.001&&Math.abs(e.left-1)<.001&&Math.abs(e.right-1)<.001,"neutral ending "+id);
   check(w.propExit(500+LittleWorld.duration(id)*1000)==0,"props put away "+id);
   for(long t=590;t<23000;t+=90)w.tick(l,t,t,true,false);check(!w.busy(),"scene and unanswered invitation bounded "+id);check(l.num("world.completed",0)==0,"preview still leaves progress alone");
  }
  LittleWorld w=new LittleWorld(0,new Random(1));LifeEngine l=life();w.request(113,false,0);for(long t=0;t<=3900;t+=100)w.tick(l,t,t,true,false);
  check(w.inviting(3900)&&w.age(3900)>=1.9&&w.age(3900)<2.2,"invitation visibly waits for response");w.down(.4f,.7f,4000);w.move(.8f,.7f);w.up(4100,false);check(w.invitationPassed&&w.engaged,"touch accepts invitation");
  for(long t=4100;t<24000;t+=90)w.tick(l,t,t,true,false);check(!w.busy()&&l.num("world.completed",0)==1,"accepted play completes once");
  w=new LittleWorld(0,new Random(2));w.request(122,true,0);w.tick(l,0,0,true,false);w.tick(l,500,500,true,false);check(w.distance(500)<.5&&Math.abs(w.distance(3500)-1)<.001,"welcome approaches from depth");
  check(!w.welcomeHasProject&&!w.welcomeHasItem,"new companion does not invent a project");
  l.put("world.stage",3);w.request(122,true,4000);w.tick(l,4000,4000,true,false);w.tick(l,4500,4500,true,false);check(w.welcomeHasProject&&w.stage==3,"welcome shows actual saved project");
  l.put("world.stage",0);l.put("world.items",8);l.put("world.favorite",3);w.request(122,true,5000);w.tick(l,5000,5000,true,false);w.tick(l,5500,5500,true,false);check(!w.welcomeHasProject&&w.welcomeHasItem,"welcome can show saved keepsake");
 }
 static void feedStatus(){
  TimeZone old=TimeZone.getDefault();TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"));try{
   LifeEngine l=life();AquariumLife a=new AquariumLife(0,new Random(1));long sunday=wall(20,13,0),monday=wall(21,9,0);
   check(a.nextFeeding(l,sunday)==monday,"Sunday points to Monday 9 AM");check(a.feedingStatus(l,sunday,0,false,true,false).contains("Not scheduled"),"weekend not called missed meals");
   check(a.nextFeeding(l,wall(21,8,0))==monday,"upcoming morning meal");
   String status=a.feedingStatus(l,monday,0,false,true,true);check(status.contains("waiting for an idle moment")&&status.contains("Due now"),"busy due meal visible");
   check(a.feedingStatus(l,monday,0,true,true,false).contains("quiet mode"),"quiet wait visible");
   check(a.feedingStatus(l,monday,0,false,false,false).contains("app must be open"),"foreground requirement visible");
   l.put("aquarium.slotDay",SurpriseEngine.day(monday));l.put("aquarium.slotMask",1);l.put("aquarium.feedDay",SurpriseEngine.day(monday));l.put("aquarium.feedCount",1);l.put("aquarium.lastFeed",monday);
   check(a.nextFeeding(l,wall(21,10,0))==wall(21,13,0),"after morning points to 1 PM");check(a.feedingStatus(l,wall(21,10,0),0,false,true,false).contains("9:00 AM: Started"),"actual meal record shown");
   l.put("aquarium.lastFeed",wall(21,12,30));check(a.nextFeeding(l,wall(21,13,0))==wall(21,14,30),"two-hour spacing reflected");check(a.feedingStatus(l,wall(21,13,0),0,false,true,false).contains("safe spacing"),"spacing wait visible");
   l.put("aquarium.lastFeed",wall(21,15,0));check(a.nextFeeding(l,wall(21,15,30))==wall(22,9,0),"no feeding outside work hours");
   l.put("aquarium.slotMask",3);l.put("aquarium.feedCount",2);check(a.nextFeeding(l,wall(21,14,0))==wall(22,9,0),"daily cap points to next workday");
   l.put("aquarium.feedingEnabled",0);check(a.nextFeeding(l,monday)==-1&&a.feedingStatus(l,monday,0,false,true,false).contains("Feeding paused"),"feeding pause");
   l.put("aquarium.feedingEnabled",1);Properties before=new Properties();before.putAll(l.memory);a.nextFeeding(l,monday);a.feedingStatus(l,monday,0,false,true,false);check(l.memory.equals(before),"status never consumes a meal or changes memory");
   a.preview=true;a.started=-1;check(!a.feedingStatus(l,monday,0,false,true,false).contains("Studio preview"),"closed preview not reported as active");
   a.start(l,1000,monday,true,true);check(a.feedingStatus(l,monday,1000,false,true,false).contains("meal records unchanged"),"preview clearly labeled");
   LifeEngine restored=new LifeEngine(0,new Random(1),l.save());check(restored.num("aquarium.slotMask",0)==3,"meal records survive update-compatible save");
  }finally{TimeZone.setDefault(old);}
 }
 public static void main(String[] args){gestures();performances();feedStatus();System.out.println("PASS "+checks+" polish checks: double taps, gesture boundaries, invitation waits, neutral recovery, actual welcome progress, local feeding status and save compatibility");}
}
