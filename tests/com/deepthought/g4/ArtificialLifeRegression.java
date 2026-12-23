package com.deepthought.g4;
import java.util.*;
public class ArtificialLifeRegression {
 static int checks;static void check(boolean b,String why){checks++;if(!b)throw new AssertionError(why);}
 static ArtificialLife fresh(){return new ArtificialLife(new LifeEngine(0,new Random(7),""),0);}
 static void tick(ArtificialLife a,long n,boolean owner,boolean busy,boolean feeding,float pressure){a.update(n,true,owner,owner,false,busy,feeding,true,pressure,false,false,70);a.pose(new EyeAct(),n,33,!busy,owner);}
 public static void main(String[] args){
  ArtificialLife a=fresh();long t=0,wall=1766400000000L;
  // Identical starting conditions, divergent experiences: quiet and intrusive work environments.
  ArtificialLife b=fresh();
  for(int i=0;i<200;i++){t+=500;tick(a,t,true,false,false,0);tick(b,t,true,false,false,.95f);if(i%20==0)b.signal(ArtificialLife.NOISE,t);}
  check(b.frustration>a.frustration+.45f,"noise produces durable divergence");
  check(b.goal==ArtificialLife.WITHDRAW,"intrusion produces desire for space rather than a clip");
  check(a.goal!=ArtificialLife.WITHDRAW,"quiet companion not arbitrarily irritated");
  float f=b.frustration;for(int i=0;i<160;i++){t+=500;tick(b,t,true,false,false,0);}
  check(b.frustration<f,"irritation decays in quiet");
  a.fatigue=.95f;a.interest=.02f;a.play=.02f;a.goalAge=30000;tick(a,t+1000,true,false,false,0);
  check(a.goal==ArtificialLife.REST,"fatigue causes rest");
  float tired=a.fatigue;for(int i=0;i<40;i++){t+=500;tick(a,t+1000,true,false,false,0);}check(a.fatigue<tired,"rest replenishes energy");
  a.signal(ArtificialLife.WAVE,t+1000);check(a.lastNotice==t+1000&&a.lastContact==t+1000,"wave acknowledged");
  a.goal=ArtificialLife.CREATE;a.goalAge=15000;a.issued=false;a.fatigue=.1f;a.frustration=0;a.eligible=a.eligibleCare=true;
  check(a.request(t+1000,wall,false,false,true)==0,"projects disabled by default");a.optionalHobbies=true;int project=a.request(t+2200,wall,false,false,true);check(project==23||project==27,"optional quiet hobbies only");
  a.beginAction(project,t+1000,wall);a.observeAction(t+2000,true);a.signal(ArtificialLife.WAVE,t+2500);
  tick(a,t+3000,true,true,true,0);check(a.action==project&&a.goal==ArtificialLife.CREATE,"wave and meal obligation do not cancel active project");
  check(a.request(t+3000,wall,true,true,true)==0,"one action at a time");
  a.life.put("completed",1);a.observeAction(t+3500,false);check(a.action==0&&a.issued,"completion settles project goal");
  check(a.request(t+4000,wall,false,true,false)==ArtificialLife.FEED,"meal obligation has priority even when casual visits disabled");
  a.beginAction(ArtificialLife.FEED,t+4000,wall);a.observeAction(t+5000,true);a.life.put("aquarium.feedCount",1);a.life.put("aquarium.lastFeed",wall);a.observeAction(t+20000,false);check(a.action==0,"real meal completion");
  a.signal(ArtificialLife.POKE,t+21000);a.save();ArtificialLife reloaded=new ArtificialLife(new LifeEngine(0,new Random(7),a.life.save()),0);
  check(Math.abs(reloaded.frustration-a.frustration)<.002f&&reloaded.lastProject==project,"memory survives restart");
  for(int i=0;i<1000;i++)a.record("bounded "+i);check(a.life.memory.getProperty("alive24.log"+((a.life.num("alive24.logCount",0)-1)%12)).equals("bounded 999"),"bounded decision journal");
  int slots=0;for(Object k:a.life.memory.keySet())if(k.toString().matches("alive24.log[0-9]+"))slots++;check(slots==12,"fixed memory allocation");
  // Full virtual workday: activity output must be driven by goals, not a repeating sequence.
  ArtificialLife sim=fresh();Set<Integer> goals=new HashSet<>();Set<Integer> projects=new HashSet<>();int starts=0,quiet=0;
  long ends=0;int active=0;long ms=0;
  for(int i=0;i<9*3600;i++){
   ms+=1000;boolean owner=i%600<420;float pressure=i%1800>1650?.85f:0;
   if(active!=0&&ms>=ends){sim.life.put("completed",sim.life.num("completed",0)+1);sim.observeAction(ms,false);active=0;}
   if(i%623==0)sim.signal(ArtificialLife.WAVE,ms);
   tick(sim,ms,owner,active!=0,false,pressure);goals.add(sim.goal);
   if(active==0){int id=sim.request(ms,wall+ms,false,false,true);if(id!=0){if(id<1000)sim.life.beginBehavior(id,wall+ms);sim.beginAction(id,ms,wall+ms);active=id;ends=ms+24000;sim.observeAction(ms,true);starts++;projects.add(id);}else quiet++;}
   EyeAct eye=new EyeAct();sim.pose(eye,ms,1000,active==0,owner);
   check(sim.depth>=.13f&&sim.depth<=1.2f&&eye.left>=.05f&&eye.left<=1.2f&&eye.right>=.05f&&eye.right<=1.2f,"bounded procedural motion");
   check(sim.fatigue>=0&&sim.fatigue<=1&&sim.frustration>=0&&sim.frustration<=1,"bounded drives");
  }
  System.out.println("Simulated goals "+goals+"; actions "+starts+"; projects "+projects+"; quiet seconds "+quiet);
  check(goals.size()>=5,"substantial goal diversity");check(starts>=2&&starts<30,"aquarium and truly rare surprises without constant performances");check(!projects.contains(19)&&!projects.contains(20)&&!projects.contains(23)&&!projects.contains(27)&&!projects.contains(128),"no autonomous hobbies by default");check(quiet>22000,"presence dominates skits");
  sim.nightRest();check(sim.fatigue<.2f&&sim.action==0,"overnight recovery");
  System.out.println("PASS artificial life "+checks+" checks");
 }
}
