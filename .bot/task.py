import pathlib, subprocess
root=pathlib.Path('.').resolve()
def wr(p,s): (root/p).write_text(s,encoding='utf-8')
TEST='tests/com/deepthought/g4/V35UpdateRegression.java'
wr(TEST,r'''package com.deepthought.g4;
import java.util.*;
public class V35UpdateRegression {
 static int checks;static void check(boolean b,String why){checks++;if(!b)throw new AssertionError(why);}
 static ArtificialLife fresh(){return new ArtificialLife(new LifeEngine(0,new Random(11),""),0);}
 static void tick(ArtificialLife a,long n,boolean owner,boolean busy,float pressure){a.update(n,true,owner,owner,false,busy,false,true,pressure,false,false,70);a.pose(new EyeAct(),n,33,!busy,owner);}
 static void frame(FaceExpression f,long now){f.update(now,0xff77cfff,CompanionState.CALM,true,false,0,-1,0,false,false,false,true,true,true);}
 public static void main(String[] args){
  // Three yawn styles, bounded durations and a non-negative eye height even for the largest yawn.
  for(int kind=0;kind<3;kind++)for(float yg=0;yg<=1.0001f;yg+=.05f){float shut=ArtificialLife.yawnEyeShut(yg,kind);check(shut>=0&&shut<=.90f,"yawn eye shut bounded "+kind+" "+yg);check(1-shut>=.10f,"eye height stays positive "+kind);}
  check(ArtificialLife.yawnEyeShut(.64f,2)<=.90f,"largest yawn eye-height is clamped");
  ArtificialLife y=fresh();Set<Integer> kinds=new HashSet<>();
  for(int i=0;i<300;i++){long n=1000+i*5000;y.startYawn(n);kinds.add(y.yawnKind);long d=y.yawnDuration();check(d==(y.yawnKind==2?3400L:y.yawnKind==1?3000L:2200L),"yawn duration by kind");check(y.yawning(n)&&y.yawning(n+d-1)&&!y.yawning(n+d),"yawn envelope bounds");}
  check(kinds.size()==3,"all three yawn styles occur");
  // Mouth shape opens and closes over the yawn envelope instead of fading a static shape.
  FaceExpression f=new FaceExpression();f.yawn(0,2);long yd=3400;float peak=0,prev=0;int rising=0,falling=0;
  for(long t=0;t<yd;t+=50){frame(f,t);float m=f.mouth;if(m>peak)peak=m;if(m>prev)rising++;if(m<prev)falling++;prev=m;}
  check(peak>.5f&&rising>3&&falling>3,"yawn mouth opens and closes over time");
  f=new FaceExpression();f.yawn(0,2);frame(f,600);check(f.shape==FaceExpression.YAWN&&f.mouth>.1f,"yawn shape during yawn");frame(f,4200);check(f.shape!=FaceExpression.YAWN||f.mouth<.03f,"yawn releases after end");
  // Napping: starts when tired at rest, cancels on a gentle wave, ends with wake stretch and yawn.
  ArtificialLife n=fresh();long t=1000;n.fatigue=.9f;n.interest=.02f;n.play=.02f;n.goalAge=600000;n.goal=ArtificialLife.REST;n.nextNap=0;n.nextCalm=Long.MAX_VALUE/4;
  for(int i=0;i<80&&n.napAt<0;i++){t+=500;n.interest=.02f;n.play=.02f;n.goal=ArtificialLife.REST;n.goalAge=600000;tick(n,t,true,false,0);}
  check(n.napAt>=0,"tired companion takes a short nap at rest");
  check(n.napLevel(n.napAt)>0f&&n.napLevel(n.napAt+3000)>0f,"nap level rises smoothly");
  long napAt=n.napAt;n.signal(ArtificialLife.WAVE,napAt+5000);check(n.napAt<0&&n.napUntil<0&&n.wakeAt>0,"gentle wave wakes from nap");
  check(n.wakeStretch(n.wakeAt+100)>0&&n.wakeStretch(n.wakeAt+5000)==0,"wake stretch pulse bounded");
  ArtificialLife n2=fresh();long w=100000;n2.napAt=w;n2.napUntil=w+20000;n2.nextNap=w+3600000;n2.fatigue=.9f;n2.interest=.02f;n2.play=.02f;n2.goalAge=600000;n2.nextCalm=Long.MAX_VALUE/4;
  for(int i=0;i<60&&n2.wakeAt<0;i++){w+=500;tick(n2,w,true,false,0);}
  check(n2.napAt<0&&n2.wakeAt>0&&n2.yawning(n2.wakeAt),"nap ends with wake stretch and yawn");
  // Morning mood eases gradually from friendly interactions, never in one instant.
  ArtificialLife m=fresh();m.morningResidue=.8f;m.lastGentleMoodAt=-600000;long mt=1000;m.signal(ArtificialLife.WAVE,mt);float r1=m.morningResidue;
  check(r1<.8f&&r1>.6f,"one friendly wave eases morning mood slightly");
  m.signal(ArtificialLife.WAVE,mt+1000);check(m.morningResidue==r1,"repeated wave does not instantly reset mood");
  for(int i=1;i<=6;i++){mt+=50000;m.signal(ArtificialLife.WAVE,mt);check(m.morningResidue<=r1+1e-5f,"morning residue only eases");}
  check(m.morningResidue<r1,"gentle interactions over time improve mood");
  // Idle movements vary and never repeat the same gesture twice in a row.
  ArtificialLife d=fresh();long dt=100000;int prevIdle=-1;Set<Integer> idles=new HashSet<>();int idleHits=0;
  for(int i=0;i<80;i++){dt+=700;d.action=0;d.event=ArtificialLife.NONE;d.goal=ArtificialLife.REFLECT;d.goalAge=600000;d.calmAt=-1;d.napAt=-1;d.routineAt=-1;d.touchAt=-1;d.wakeAt=-1;d.softHelloAt=-1;d.softByeAt=-1;d.frustration=0;d.noise=0;d.fatigue=.2f;d.nextIdle=dt;d.nextCalm=Long.MAX_VALUE/4;tick(d,dt,true,false,0);if(d.idleAt==dt){idleHits++;if(prevIdle>=0)check(d.idleKind!=prevIdle,"idle gesture does not repeat consecutively");prevIdle=d.idleKind;idles.add(d.idleKind);}}
  check(idleHits>40&&idles.size()>=3,"idle movements are varied, not a fixed routine ("+idleHits+"/"+idles.size()+")");
  // Memories stay grounded: calm memories require a real quiet moment and a recorded event.
  ArtificialLife g=fresh();check(g.calmMemoryVoice(1000)==null&&g.life.num("alive32.calmCount",0)==0,"no fabricated calm memory before any quiet moment");
  long gt=1000;g.action=0;g.event=ArtificialLife.NONE;g.goal=ArtificialLife.REFLECT;g.goalAge=600000;g.fatigue=.2f;g.frustration=0;g.noise=0;g.calmAt=-1;g.napAt=-1;g.routineAt=-1;g.nextCalm=0;g.nextIdle=Long.MAX_VALUE/4;g.nextRoutine=Long.MAX_VALUE/4;g.nextNap=Long.MAX_VALUE/4;
  for(int i=0;i<40&&g.calmAt<0;i++){gt+=500;g.goal=ArtificialLife.REFLECT;g.goalAge=600000;tick(g,gt,true,false,0);}
  check(g.calmAt>=0&&g.life.num("alive32.calmCount",0)>=1,"quiet moment is recorded as a real event");
  boolean logged=false;for(Object k:g.life.memory.keySet())if(k.toString().startsWith("alive24.log")&&"Took a quiet moment".equals(g.life.memory.getProperty(k.toString())))logged=true;
  check(logged,"calm memory is grounded in the recorded event");
  // Aquarium migration from both earlier timelines preserves visible stage at every milestone and midpoint.
  int[][] prevs={{0,20,45,60,63,68,90,120,150},{0,5,18,36,39,44,66,96,119}};
  for(int p=0;p<prevs.length;p++){int[] prev=prevs[p];
   for(int k=1;k<prev.length;k++){long[] points={prev[k],(prev[k]+(k+1<prev.length?prev[k+1]:prev[8]+30))/2};
    for(long credits:points){LifeEngine ml=new LifeEngine(0,new Random(3),"");ml.put("aquarium.family.days",credits);ml.put("alive31.familyMention",7);if(p==1)ml.memory.setProperty("aquarium.family.dayCount","1");
     int expected=k>=8?7:k;AquariumFamily.ensureTimeline(ml);long migrated=ml.num("aquarium.family.days",-1);
     check(ml.num("aquarium.family.timeline",0)==AquariumFamily.TIMELINE,"legacy timeline marked "+p+" "+k);check(migrated>=0&&AquariumFamily.stageFor(migrated)==expected,"stage preserved for legacy "+p+" credits "+credits+" got days "+migrated);
     check(ml.num("alive31.familyMention",-1)<=expected,"unearned family mention not carried over");check(ml.memory.getProperty("aquarium.family.dayCount")==null,"legacy day counter removed");}}
  }
  // Multi-day operation stays bounded, varied and free of memory growth.
  ArtificialLife sim=fresh();long base=1766400000000L,ms=0;sim.clock(base);Set<Integer> affects=new HashSet<>();Set<Integer> simIdles=new HashSet<>();int yawnStarts=0,idleChanges=0;long lastYawn=-1,lastIdle=-1;
  for(int i=0;i<2*8*3600;i++){ms+=1000;if(i==8*3600)sim.clock(base+86400000L);boolean owner=(i/60)%10<8;sim.update(ms,true,owner,owner,false,false,false,true,owner&&i%2700>=2520?.7f:0f,false,false,70);sim.pose(new EyeAct(),ms,1000,true,owner);
   if(sim.yawnAt!=lastYawn&&sim.yawnAt>=0){yawnStarts++;lastYawn=sim.yawnAt;}if(sim.idleAt>=0&&sim.idleAt!=lastIdle){idleChanges++;lastIdle=sim.idleAt;simIdles.add(sim.idleKind);}
   check(sim.fatigue>=0&&sim.fatigue<=1&&sim.frustration>=0&&sim.frustration<=1&&sim.depth>=.10f&&sim.depth<=1.25f,"drives and pose bounded over days");if(i%1800==0)affects.add(sim.affect);
   if(i%3600==0)check(sim.life.memory.size()<80,"saved state does not accumulate over days");}
  check(yawnStarts>=4,"yawning recurs naturally across workdays");check(affects.size()>=3,"persistent moods vary across days ("+affects+")");check(idleChanges>=60&&simIdles.size()>=3,"idle variety stays present across days ("+idleChanges+"/"+simIdles.size()+")");check(sim.life.memory.size()<80,"extended run keeps bounded memory");
  System.out.println("PASS V35 update "+checks+" checks: yawn styles, eye-height clamp, mouth envelope, naps, gradual mood, varied idle, grounded memories, aquarium migration, 2-day bounded simulation; yawns "+yawnStarts+", moods "+affects.size()+", idle changes "+idleChanges);
 }
}
''')
subprocess.run(['git','config','user.email','actions@github.com'],check=True)
subprocess.run(['git','config','user.name','github-actions'],check=True)
subprocess.run(['git','add','tests/com/deepthought/g4/V35UpdateRegression.java'],check=True)
subprocess.run(['git','commit','-m','V35: fix and extend regression test (migration, multi-day)'],check=True)
subprocess.run(['git','push','origin','HEAD:build/v35-consolidated'],check=True)
