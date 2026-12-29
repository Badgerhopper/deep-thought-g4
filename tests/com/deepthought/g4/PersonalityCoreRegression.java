package com.deepthought.g4;
import java.util.*;
public class PersonalityCoreRegression {
 static int checks;
 static void check(boolean ok,String m){checks++;if(!ok)throw new AssertionError(m);}
 static LifeEngine life(){return new LifeEngine(0,new Random(11),"");}
 static long wall(int day,int hour,int min){Calendar c=Calendar.getInstance();c.clear();c.set(2026,Calendar.DECEMBER,day,hour,min,0);return c.getTimeInMillis();}
 static ArtificialLife core(float c,float s,float p,float k){ArtificialLife a=new ArtificialLife(life(),0);a.curiosity=c;a.sociability=s;a.playfulness=p;a.calm=k;a.traitsReady=true;return a;}
 static void tick(ArtificialLife a,long t,boolean owner,boolean busy){a.update(t,true,owner,owner,false,busy,false,true,0f,false,false,70);}
 static void social(ArtificialLife a,long t){a.update(t,true,true,true,false,false,false,true,0f,false,false,70);}
 static void seeded(){
  LifeEngine l=life();ArtificialLife a=new ArtificialLife(l,0);long w=wall(21,10,0);a.clock(w);tick(a,1000,true,false);
  check(a.traitsReady&&a.curiosity>=.40f&&a.curiosity<=.60f&&a.sociability>=.40f&&a.sociability<=.60f&&a.playfulness>=.40f&&a.playfulness<=.60f&&a.calm>=.40f&&a.calm<=.60f,"seeded traits are personal but moderate");
  float c=a.curiosity,s=a.sociability;a.save();
  check(l.num("alive27.traitDay",-1)==SurpriseEngine.day(w),"trait day stored");
  ArtificialLife b=new ArtificialLife(new LifeEngine(0,new Random(4),l.save()),0);
  check(b.traitsReady&&Math.abs(b.curiosity-c)<.002f&&Math.abs(b.sociability-s)<.002f,"traits survive restart");
  ArtificialLife d=new ArtificialLife(life(),0);d.clock(wall(22,10,0));tick(d,1000,true,false);
  check(d.curiosity!=a.curiosity||d.sociability!=a.sociability||d.playfulness!=a.playfulness||d.calm!=a.calm,"a fresh install on another day gets its own character");
 }
 static void appraisal(){
  ArtificialLife calm=core(.5f,.5f,.5f,.8f), tense=core(.5f,.5f,.5f,.2f);
  calm.signal(ArtificialLife.NOISE,1000);tense.signal(ArtificialLife.NOISE,1000);
  check(calm.frustration<tense.frustration-.03f,"calm judgement softens noise");
  check(calm.noise<=tense.noise,"calm judgement lowers noise pressure");
  ArtificialLife close=core(.5f,.8f,.5f,.5f), shy=core(.5f,.2f,.5f,.5f);
  close.signal(ArtificialLife.WAVE,1000);shy.signal(ArtificialLife.WAVE,1000);
  check(close.connection<shy.connection-.04f,"sociable mind welcomes contact more");
  check(close.bond>shy.bond,"friendly contact builds bond more");
  ArtificialLife nosy=core(.8f,.5f,.5f,.5f), bland=core(.2f,.5f,.5f,.5f);
  nosy.signal(ArtificialLife.CUP,1000);bland.signal(ArtificialLife.CUP,1000);
  check(nosy.interest>bland.interest+.02f,"curiosity notices changes more");
  ArtificialLife cur=core(.8f,.5f,.5f,.5f), incur=core(.2f,.5f,.5f,.5f);
  for(ArtificialLife e:new ArtificialLife[]{cur,incur}){e.interest=.5f;e.novelty=.5f;e.fatigue=.1f;e.boredom=.4f;e.goal=ArtificialLife.COMPANY;e.goalAge=30000;}
  social(cur,20000);social(incur,20000);
  check(cur.utilities[ArtificialLife.EXPLORE]>incur.utilities[ArtificialLife.EXPLORE]+.02f,"curiosity weights investigation");
  ArtificialLife fun=core(.5f,.5f,.8f,.5f), flat=core(.5f,.5f,.2f,.5f);
  for(ArtificialLife e:new ArtificialLife[]{fun,flat}){e.play=.7f;e.boredom=.5f;e.goal=ArtificialLife.COMPANY;e.goalAge=30000;e.playAfter=0;e.frustration=.05f;e.fatigue=.2f;}
  social(fun,20000);social(flat,20000);
  check(fun.utilities[ArtificialLife.PLAY]>flat.utilities[ArtificialLife.PLAY]+.05f,"playfulness weights play");
  ArtificialLife out=core(.5f,.8f,.5f,.5f), alone=core(.5f,.2f,.5f,.5f);
  for(ArtificialLife e:new ArtificialLife[]{out,alone}){e.goal=ArtificialLife.COMPANY;e.goalAge=30000;}
  social(out,20000);social(alone,20000);
  check(out.utilities[ArtificialLife.COMPANY]>alone.utilities[ArtificialLife.COMPANY]+.03f,"sociability weights company");
  ArtificialLife easy=core(.5f,.5f,.5f,.8f), edgy=core(.5f,.5f,.5f,.2f);
  for(ArtificialLife e:new ArtificialLife[]{easy,edgy}){e.frustration=.5f;e.noise=.5f;e.goal=ArtificialLife.COMPANY;e.goalAge=30000;}
  social(easy,20000);social(edgy,20000);
  check(edgy.utilities[ArtificialLife.WITHDRAW]>easy.utilities[ArtificialLife.WITHDRAW]+.03f,"low calm makes space more tempting");
 }
 static void commitment(){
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
 static void voice(){
  Set<String> pool=new HashSet<String>();
  for(String s:ArtificialLife.INVITE_LINES){check(s.length()<=72&&s.indexOf((char)10)<0,"invite line stays short: "+s);check(pool.add(s),"invite lines are distinct");}
  ArtificialLife a=core(.5f,.5f,.5f,.5f);a.owner=true;a.social=true;a.owner=true;a.goal=ArtificialLife.COMPANY;a.goalAge=20000;a.play=.85f;a.frustration=0;a.fatigue=.2f;
  boolean invited=false;for(int i=0;i<400&&!invited;i++){String s=a.innerVoice(10000+i*1000L);if(s!=null)for(String x:ArtificialLife.INVITE_LINES)if(x.equals(s))invited=true;}
  check(invited,"a bonded playful mind invites company");
  ArtificialLife b=new ArtificialLife(life(),0);long w=wall(21,10,0);b.clock(w);b.signal(ArtificialLife.CUP,1000);
  String cb=b.callbackVoice(20000);check(cb!=null&&cb.contains("cup")&&cb.length()<=72,"a recent noticed event becomes a later callback: "+cb);
  ArtificialLife quiet=core(.5f,.5f,.5f,.5f), busy=core(.5f,.5f,.5f,.5f);
  for(ArtificialLife e:new ArtificialLife[]{quiet,busy}){e.goalAge=20000;e.owner=true;e.nextSetupAt=900000;e.goal=ArtificialLife.COMPANY;e.life.memory.setProperty("alive26.pending","I will get back to nonsense when things settle.");e.life.put("alive26.pendingAt",15000);}
  quiet.focus=.4f;busy.focus=.9f;long now=20000;
  quiet.maybeRemark(now,true,false);busy.maybeRemark(now,true,false);
  long qg=quiet.nextRemark-now,bg=busy.nextRemark-now;
  check(qg>0&&bg>qg+20000,"deep focus lowers chatter ("+qg+" vs "+bg+")");
  check(!quiet.caption(now).isEmpty()&&!busy.caption(now).isEmpty(),"both minds still share a grounded thought");
 }
 static void bonding(){
  ArtificialLife b=core(.5f,.5f,.5f,.5f);long w=wall(21,9,0);b.clock(w);float start=b.bond;
  for(int i=0;i<3;i++){b.beginAction(ArtificialLife.FEED,1000+i,w);b.observeAction(1500+i,true);b.life.put("aquarium.feedCount",b.life.num("aquarium.feedCount",0)+1);b.life.put("aquarium.lastFeed",w);b.observeAction(2600+i,false);}
  check(b.bond>start+.02f&&b.bond-start<.10f,"feeding builds a slow bond ("+start+" -> "+b.bond+")");
  ArtificialLife warm=core(.5f,.5f,.5f,.5f), cold=core(.5f,.5f,.5f,.5f);
  warm.bond=.8f;cold.bond=0f;for(ArtificialLife e:new ArtificialLife[]{warm,cold}){e.play=.6f;e.boredom=.5f;e.goal=ArtificialLife.COMPANY;e.goalAge=30000;e.playAfter=0;e.fatigue=.2f;e.frustration=.05f;}
  social(warm,20000);social(cold,20000);
  check(warm.utilities[ArtificialLife.PLAY]>cold.utilities[ArtificialLife.PLAY]+.05f,"bond raises the wish to play together");
  ArtificialLife d=core(.5f,.5f,.5f,.5f);d.clock(w);tick(d,1000,true,false);
  float c0=d.curiosity,s0=d.sociability,p0=d.playfulness,k0=d.calm,b0=d.bond;
  d.tGentle=4;d.tCare=1;d.tRough=0;d.tWork=1;d.tPlay=0;
  d.clock(w+86400000L);tick(d,86401000,true,false);
  check(d.curiosity>c0&&d.curiosity-c0<=.02f,"one good day shifts curiosity a little");
  check(d.sociability>s0&&d.sociability-s0<=.02f,"one good day shifts sociability a little");
  check(d.calm>k0&&d.calm-k0<=.02f,"one calm day shifts calm a little");
  check(d.playfulness<=p0+.001f,"a day without play does not inflate playfulness");
  check(d.bond>b0&&d.bond-b0<=.02f,"bonding stays slow");
  check(d.tGentle==0,"daily experience resets");
  for(int day=1;day<=120;day++){d.tRough=99;d.tGentle=0;d.tCare=0;d.tWork=0;d.tPlay=0;d.clock(w+86400000L*(day+1));tick(d,86401000L*(day+1),true,false);}
  check(d.calm>=.2f&&d.calm<=.8f&&d.sociability>=.2f&&d.sociability<=.8f&&d.curiosity>=.2f&&d.curiosity<=.8f&&d.playfulness>=.2f&&d.playfulness<=.8f,"traits stay inside steady bounds");
  check(d.calm<k0-.05f,"rough days slowly teach a calmer mind to withdraw");
  d.save();ArtificialLife r=new ArtificialLife(new LifeEngine(0,new Random(6),d.life.save()),0);
  check(Math.abs(r.calm-d.calm)<.002f&&Math.abs(r.bond-d.bond)<.002f,"trait and bond drift survive restart");
 }
 public static void main(String[] args){seeded();appraisal();commitment();voice();bonding();System.out.println("PASS personality core "+checks+" checks");}
}
