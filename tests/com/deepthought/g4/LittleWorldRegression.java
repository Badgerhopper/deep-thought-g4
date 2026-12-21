package com.deepthought.g4;
import java.util.*;
public class LittleWorldRegression {
 static int checks;
 static void check(boolean yes,String why){checks++;if(!yes)throw new AssertionError(why);}
 static final long WALL=1800000000000L;
 static LifeEngine life(){return new LifeEngine(0,new Random(3),"");}
 static void run(LittleWorld s,LifeEngine l,int id,boolean preview,long wall){s.request(id,preview,0);for(long now=0;now<21000;now+=90)s.tick(l,now,wall+now,true,false);}
 public static void main(String[] args){
  for(int id=111;id<=124;id++){
   LifeEngine l=life();LittleWorld s=new LittleWorld(0,new Random(id));run(s,l,id,true,WALL);
   check(!s.busy()&&s.status.equals("Complete"),"preview completes "+id);check(l.num("world.completed",0)==0&&l.num("world.items",0)==0&&l.num("world.stage",0)==0,"preview cannot progress "+id);
   check(LittleWorld.studioKind(id-111+43)==id,"Studio route "+id);
   s=new LittleWorld(0,new Random(id));s.request(id,false,0);s.tick(l,0,WALL,true,false);s.tick(l,500,WALL+500,true,false);
   EyeAct e=new EyeAct();for(int ms=0;ms<=LittleWorld.duration(id)*1000;ms+=33){s.pose(e,500+ms);float d=s.distance(500+ms);check(Float.isFinite(e.dx)&&Float.isFinite(e.dy)&&Float.isFinite(e.left)&&e.left>0&&e.right>0&&d>0&&d<2,"bounded pose "+id);}
   s.tick(l,600,WALL+600,true,true);check(!s.busy()&&l.num("world.completed",0)==0,"interruption cannot commit "+id);
  }
  LifeEngine l=life();LittleWorld s=new LittleWorld(0,new Random(1));s.request(112,false,0);
  for(int t=0;t<30000;t+=90)s.tick(l,t,WALL+t,false,false);check(s.requested==112&&s.id==0,"waits for visible display");
  s.tick(l,30000,WALL,true,false);s.tick(l,30500,WALL,true,false);s.tick(l,90000,WALL,true,false);check(s.busy()&&s.age(90000)<.3f,"stall doesn't skip scene");
  s.tick(l,100000,WALL,false,false);check(s.age(100000)<.3f,"hidden time frozen");s.cancel("Menu");
  run(s,l,112,false,WALL);check(l.num("world.stage",0)==1,"first project step");run(s,l,112,false,WALL);check(l.num("world.stage",0)==1,"only one step per local day");
  for(int day=1;day<6;day++)run(s,l,112,false,WALL+day*86400000L);check(l.num("world.finished",0)==1&&l.num("world.stage",-1)==0,"six observed work days finish project");
  run(s,l,111,false,WALL);long mask=l.num("world.items",0);check(Long.bitCount(mask)==1,"discovery retained");run(s,l,111,false,WALL);check(l.num("world.items",0)==mask&&l.num("world.finds",0)==1,"no duplicate daily discovery progress");
  LifeEngine restored=new LifeEngine(0,new Random(4),l.save());check(restored.num("world.items",0)==mask&&restored.num("world.finished",0)==1,"project and keepsake survive save");
  s=new LittleWorld(0,new Random(1));s.request(114,false,0);s.tick(l,0,WALL,true,false);s.tick(l,500,WALL,true,false);s.down(.9f,.8f,2500);s.catchEye(false,2500);check(s.outcome==0,"miss isn't a catch");s.catchEye(true,2600);s.up(2700,false);check(s.outcome==1&&s.engaged,"actual eye catch");s.finish(l,WALL);check(l.num("like.114",0)==1,"single completed interaction shapes preference");
  s=new LittleWorld(0,new Random(1));s.request(113,false,0);s.tick(l,0,WALL,true,false);s.tick(l,500,WALL,true,false);s.down(.2f,.5f,2500);s.move(.8f,.5f);s.up(3000,false);check(s.outcome==1,"finger path challenge");
  s=new LittleWorld(0,new Random(2));s.observeOwner(true,0);s.observeOwner(false,500);s.observeOwner(true,3000);check(!s.returnPending,"recognition flicker isn't welcome");s.observeOwner(false,4000);s.observeOwner(true,124000);s.observeOwner(true,128000);check(s.choose(l,128000,WALL,false,true)==122,"debounced welcome after absence");
  s=new LittleWorld(0,new Random(2));s.observeOwner(true,0);s.observeOwner(true,4000);s.next=0;check(s.choose(l,4000,WALL,true,true)==0,"busy suppresses scheduling");l.level=0;check(s.choose(l,4000,WALL,false,true)==0,"activity off respected");l.level=70;
  l.put("world.hour",LittleWorld.hour(WALL));l.put("world.hourCount",6);check(s.choose(l,4000,WALL,false,true)==0,"hourly scene cap");
  l.put("sharedDays",2);check(!s.eligible(l,123,WALL,4000),"rare waits for familiarity");l.put("sharedDays",5);l.put("world.rareDay",4);check(!s.eligible(l,124,WALL,4000),"rare moments spaced in observed days");
  l.put("world.rareDay",1);check(s.eligible(l,124,WALL,4000),"rare can unlock");l.beginBehavior(124,WALL);check(l.feedback(true,WALL+1000),"new scenes accept explicit feedback");
  BeatAwareness b=new BeatAwareness();for(int i=0;i<12;i++){b.sample(i*600,.10,.008,true);b.sample(i*600+200,.005,.008,true);}check(b.ready(6800),"regular cadence detected");check(b.pulse(6800)>=0&&b.pulse(6800)<=1,"bounded pulse");b.sample(11000,.005,.008,true);check(!b.ready(11000),"silence expires cadence");
  b.clear();for(int i=0;i<50;i++)b.sample(i*200,.10,.008,true);check(!b.ready(10000),"steady loud sound is not a beat");b.sample(11000,.1,.008,false);check(!b.ready(11000),"disabled mic and own audio excluded");
  b.sample(12000,Double.NaN,.008,true);check(b.sampled<12000,"invalid sample ignored");
  s=new LittleWorld(0,new Random(1));l=life();run(s,l,121,false,WALL);check(!s.busy()&&l.num("world.completed",0)==1,"conducting ends after silence, with one wind-down");
  // Weeks of seeded autonomous selection: no busy starts, no runaway progress, bounded memory.
  l=life();l.put("sharedDays",12);s=new LittleWorld(0,new Random(7));int selected=0;
  for(int day=0;day<21;day++)for(int minute=0;minute<540;minute++){
   long now=(day*540L+minute)*60000L,wall=WALL+day*86400000L+minute*60000L;s.observeOwner(true,now);int id=s.choose(l,now,wall,false,true);
   if(id!=0){selected++;s.request(id,false,now);for(long frame=now;frame<now+21000;frame+=90)s.tick(l,frame,wall+(frame-now),true,false);}
  }
  check(selected>30&&selected<=1260,"bounded varied autonomous days");check(l.num("world.finished",0)<=3&&l.num("world.finds",0)<=21&&Long.bitCount(l.num("world.items",0))<=8,"bounded long-term state");
  System.out.println("PASS "+checks+" little-world policy and pose checks; previews, persistence, interruptions, owner returns, touch, cadence and 21-day simulation");
 }
}
