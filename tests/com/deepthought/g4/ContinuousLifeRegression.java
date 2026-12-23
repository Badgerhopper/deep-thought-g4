package com.deepthought.g4;
import java.util.*;
public class ContinuousLifeRegression {
 static int checks;
 static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
 static long wall(int day,int hour,int minute){Calendar c=Calendar.getInstance();c.clear();c.set(2026,Calendar.DECEMBER,day,hour,minute);return c.getTimeInMillis();}
 public static void main(String[] args){
  RestRoutine r=new RestRoutine();long start=100000;
  check(!r.update(start,wall(21,15,59),true,true,false),"weekday awake");
  check(!r.update(start+60000,wall(21,16,0),true,false,false),"absence grace");
  check(r.update(start+21*60000,wall(21,16,21),true,false,false),"after work sleep");
  check(r.update(start+10*3600000,wall(22,2,0),true,false,false),"overnight");
  check(!r.update(start+15*3600000,wall(22,6,45),true,false,false),"scheduled wake");
  long n=start+30*3600000;check(r.update(n,wall(22,22,0),true,false,false),"night");
  r.touch(n);check(!r.update(n+1,wall(22,22,0),true,false,false),"touch wakes");
  check(r.update(n+21*60000,wall(22,22,21),true,false,false),"touch grace expires");
  check(!r.update(n+22*60000,wall(22,22,22),true,false,true),"protected activity");
  check(!r.update(n+23*60000,wall(22,22,23),false,false,false),"opt out");
  check(r.update(n+100*3600000,wall(26,9,0),true,false,false),"weekend rest");
  RuntimeHealth h=new RuntimeHealth(0);
  for(int i=0;i<6;i++)h.sample(i*15000,135,15,true);
  check(h.tier==2,"sustained lag reduces background");
  check(h.tracking(40)==300&&h.recognition(40,true,true)==CameraBudget.recognitionInterval(40,true,true),"enrollment unaffected");
  for(int i=6;i<20;i++)h.sample(i*15000,68,15,true);
  check(h.tier==1,"slow recovery one step");
  for(int i=20;i<30;i++)h.sample(i*15000,68,15,true);
  check(h.tier==0,"normal budget returns");
  for(int i=0;i<10000;i++)h.record("row "+i);
  check(h.count==12&&h.recent().split("\n").length==12&&h.recent().endsWith("row 9999"),"bounded diagnostics");
  FramePacer p=new FramePacer();int draws=0;for(int i=0;i<600;i++)if(p.dueFps(Math.round(i*1e9/60),1))draws++;
  check(draws==10&&p.target==1,"sleep frame rate");
  check(p.delayMs(p.renderedAt)>=980,"sleep callback spacing");
  EmotionalLife e=new EmotionalLife(new Random(15));
  for(int i=0;i<10;i++)e.update(i*200,i*200,.10,.008,true,Personality.CALM,true,true);
  check(e.annoyed&&e.mood==EmotionalLife.IRRITATED,"genuine sustained noise");
  check(e.complaintDue(2000),"complaint due");e.complained(2000);check(!e.complaintDue(3000),"comment cooldown");
  float pressure=e.pressure;for(int i=0;i<100;i++)e.update(2000+i,1800,.1,.008,true,Personality.CALM,true,true);
  check(e.pressure<=pressure,"no duplicate sample accumulation");
  for(int i=0;i<300;i++)e.update(3000+i*1000,3000+i*1000,.1,.008,false,Personality.CALM,true,true);
  check(!e.annoyed&&e.pressure==0,"silence or disabled audio settles irritation");
  Set<Integer> moods=new HashSet<Integer>();EyeAct a=new EyeAct();
  for(int i=0;i<1500;i++){long t=400000+i*1000L;e.update(t,t,.005,.008,true,Personality.CALM,true,true);moods.add(e.mood);a.update(-1,0,1);e.pose(a,33,true,true);check(a.left>.5&&a.left<1.2&&a.right>.5&&a.right<1.2,"safe smooth idle pose");}
  check(moods.size()>=4,"different moods across workday");e.rest();check(e.pressure==0&&!e.annoyed,"sleep settles pressure");
  System.out.println("PASS continuous life "+checks+" checks");
 }
}
