package com.deepthought.g4;
import java.util.*;
public class V35UpdateRegression {
 static int checks;static void check(boolean b,String why){checks++;if(!b)throw new AssertionError(why);}
 static ArtificialLife fresh(){return new ArtificialLife(new LifeEngine(0,new Random(11),""),0);}
 static void tick(ArtificialLife a,long n,boolean owner,boolean busy,float pressure){a.update(n,true,owner,owner,false,busy,false,true,pressure,false,false,70);a.pose(new EyeAct(),n,33,!busy,owner);}
 static void frame(FaceExpression f,long now){f.update(now,0xff77cfff,CompanionState.CALM,true,false,0,-1,0,false,false,false,true,true,true);}
 public static void main(String[] args){
  for(int kind=0;kind<3;kind++)for(float yg=0;yg<=1.0001f;yg+=.05f){float shut=ArtificialLife.yawnEyeShut(yg,kind);check(shut>=0&&shut<=.90f,"yawn eye shut bounded "+kind+" "+yg);check(1-shut>=.10f,"eye height stays positive "+kind);}
  check(ArtificialLife.yawnEyeShut(.64f,2)<=.90f,"largest yawn eye-height is clamped");
  ArtificialLife y=fresh();Set<Integer> kinds=new HashSet<>();
  for(int i=0;i<300;i++){long n=1000+i*5000;y.startYawn(n);kinds.add(y.yawnKind);long d=y.yawnDuration();check(d==(y.yawnKind==2?3400L:y.yawnKind==1?3000L:2200L),"yawn duration by kind");check(y.yawning(n)&&y.yawning(n+d-1)&&!y.yawning(n+d),"yawn envelope bounds");}
  check(kinds.size()==3,"all three yawn styles occur");
  FaceExpression f=new FaceExpression();f.yawn(0,2);long yd=3400;float peak=0,prev=0;int rising=0,falling=0;
  for(long t=0;t<yd;t+=50){frame(f,t);float m=f.mouth;if(m>peak)peak=m;if(m>prev)rising++;if(m<prev)falling++;prev=m;}
  check(peak>.5f&&rising>3&&falling>3,"yawn mouth opens and closes over time");
  f=new FaceExpression();f.yawn(0,2);frame(f,600);check(f.shape==FaceExpression.YAWN&&f.mouth>.1f,"yawn shape during yawn");frame(f,4200);check(f.shape!=FaceExpression.YAWN||f.mouth<.03f,"yawn releases after end");
  ArtificialLife n=fresh();long t=1000;n.fatigue=.9f;n.interest=.02f;n.play=.02f;n.goalAge=30000;n.nextNap=0;n.nextCalm=Long.MAX_VALUE/4;
  for(int i=0;i<60&&n.napAt<0;i++){t+=500;tick(n,t,true,false,0);}
  check(n.napAt>=0,"tired companion takes a short nap at rest");
  check(n.napLevel(n.napAt)>0f&&n.napLevel(n.napAt+3000)>0f,"nap level rises smoothly");
  long napAt=n.napAt;n.signal(ArtificialLife.WAVE,napAt+5000);check(n.napAt<0&&n.napUntil<0&&n.wakeAt>0,"gentle wave wakes from nap");
  check(n.wakeStretch(n.wakeAt+100)>0&&n.wakeStretch(n.wakeAt+5000)==0,"wake stretch pulse bounded");
  ArtificialLife n2=fresh();long w=100000;n2.napAt=w;n2.napUntil=w+20000;n2.nextNap=w+3600000;n2.fatigue=.9f;n2.interest=.02f;n2.play=.02f;n2.goalAge=30000;n2.nextCalm=Long.MAX_VALUE/4;
  for(int i=0;i<40&&n2.wakeAt<0;i++){w+=500;tick(n2,w,true,false,0);}
  check(n2.napAt<0&&n2.wakeAt>0&&n2.yawning(n2.wakeAt),"nap ends with wake stretch and yawn");
  ArtificialLife m=fresh();m.morningResidue=.8f;m.lastGentleMoodAt=-600000;long mt=1000;m.signal(ArtificialLife.WAVE,mt);float r1=m.morningResidue;
  check(r1<.8f&&r1>.6f,"one friendly wave eases morning mood slightly");
  m.signal(ArtificialLife.WAVE,mt+1000);check(m.morningResidue==r1,"repeated wave does not instantly reset mood");
  for(int i=1;i<=6;i++){mt+=50000;m.signal(ArtificialLife.WAVE,mt);check(m.morningResidue<=r1+1e-5f,"morning residue only eases");}
  check(m.morningResidue<r1,"gentle interactions over time improve mood");
  ArtificialLife d=fresh();long dt=100000;int prevIdle=-1;Set<Integer> idles=new HashSet<>();int idleHits=0;
  for(int i=0;i<80;i++){dt+=700;d.known=true;d.occupied=false;d.action=0;d.event=ArtificialLife.NONE;d.goal=ArtificialLife.REFLECT;d.goalAge=0;d.calmAt=-1;d.napAt=-1;d.routineAt=-1;d.touchAt=-1;d.wakeAt=-1;d.softHelloAt=-1;d.softByeAt=-1;d.frustration=0;d.noise=0;d.fatigue=.2f;d.nextIdle=dt;d.nextCalm=Long.MAX_VALUE/4;tick(d,dt,true,false,0);if(d.idleAt==dt){idleHits++;if(prevIdle>=0)check(d.idleKind!=prevIdle,"idle gesture does not repeat consecutively");prevIdle=d.idleKind;idles.add(d.idleKind);}}
  check(idleHits>40&&idles.size()>=3,"idle movements are varied, not a fixed routine");
  ArtificialLife g=fresh();check(g.calmMemoryVoice(1000)==null&&g.life.num("alive32.calmCount",0)==0,"no fabricated calm memory before any quiet moment");
  long gt=1000;g.known=true;g.occupied=false;g.action=0;g.event=ArtificialLife.NONE;g.goal=ArtificialLife.REFLECT;g.goalAge=0;g.fatigue=.2f;g.frustration=0;g.noise=0;g.calmAt=-1;g.napAt=-1;g.routineAt=-1;g.nextCalm=0;g.nextIdle=Long.MAX_VALUE/4;g.nextRoutine=Long.MAX_VALUE/4;g.nextNap=Long.MAX_VALUE/4;
  for(int i=0;i<40&&g.calmAt<0;i++){gt+=500;tick(g,gt,true,false,0);}
  check(g.calmAt>=0&&g.life.num("alive32.calmCount",0)>=1,"quiet moment is recorded as a real event");
  boolean logged=false;for(Object k:g.life.memory.keySet())if(k.toString().startsWith("alive24.log")&&"Took a quiet moment".equals(g.life.memory.getProperty(k.toString())))logged=true;
  check(logged,"calm memory is grounded in the recorded event");
  System.out.println("PASS V35 update "+checks+" checks: yawn styles, eye-height clamp, mouth envelope, naps, gradual mood, varied idle, grounded memories");
 }
}
