package com.deepthought.g4;
import java.util.*;
/** Small continuing stories. No extra sensors; progress is earned at visible checkpoints. */
final class LivingStories {
 static final int PAPER=128,TOWER=129,DISCOVERY=130,CAUGHT=131,DISTRACTED=132,JOKE=133;
 static final int[] POOL={PAPER,TOWER,DISCOVERY,CAUGHT,DISTRACTED,JOKE};
 static final String[] NAMES={"Paper airplane experiments","An unfinished contraption","Beyond the little horizon","Caught in the act","A little distraction","Our running joke"};
 final Random random;int id,variant,outcome,stage,item,lastId,previewCounter;boolean dirty,preview,checkpoint,responded,wasOwner,centered;long start=-1,last=-1,next,ownerSince=-1,lastOwner=-1,awaySince=-1,centerSince=-1,lastAttention=-90000,lastResponse=-90000,token=-1;float noticeAge=-1;String status="Settling into his world";
 LivingStories(long now,Random r){random=r;next=now+180000;}
 static boolean valid(int k){return k>=PAPER&&k<=JOKE;}static String name(int k){return valid(k)?NAMES[k-PAPER]:"A little story";}
 boolean active(){return id!=0;}float age(long now){return start<0?0:Math.max(0,(now-start)/1000f);}static int actionDuration(int k){return k==PAPER?23:k==TOWER?22:k==DISCOVERY?24:k==CAUGHT?18:k==DISTRACTED?16:k==JOKE?19:0;}static int duration(int k){int d=actionDuration(k);return d==0?0:d+8;}
 static float ease(float x){return LittleWorld.ease(x);}static float hold(float t,float a,float b){return LittleWorld.hold(t,a,b);}
 void observe(boolean owner,float faceX,long now,boolean visible){
  if(!visible){wasOwner=false;ownerSince=centerSince=-1;return;}
  boolean returned=owner&&!wasOwner&&lastOwner>=0&&now-lastOwner>3000;
  if(owner){if(!wasOwner)ownerSince=now;lastOwner=now;}else ownerSince=-1;
  boolean middle=owner&&Math.abs(faceX)<.35f;
  if(!middle){if(awaySince<0)awaySince=now;centerSince=-1;centered=false;}
  else {if(centerSince<0)centerSince=now;if(!centered&&now-centerSince>=1000){centered=true;if(awaySince>=0&&now-awaySince>=3000)returned=true;awaySince=-1;}}
  if(returned&&now-lastAttention>45000){lastAttention=now;if(active()&&age(now)>2&&age(now)<duration(id)-5&&noticeAge<0)noticeAge=age(now);}
  wasOwner=owner;
 }
 int choose(LifeEngine life,long now,long wall,boolean blocked,boolean owner){
  if(active())return 0;if(blocked){if(next<now)next=now+4000;return 0;}if(life.level<=0||now<next||lastOwner<0||now-lastOwner>10*LifeEngine.MIN)return 0;
  if(!life.storageReady(wall))return 0;
  if(owner&&(ownerSince<0||now-ownerSince<3000))return 0;
  if(life.num("story.hour",-1)==LittleWorld.hour(wall)&&life.num("story.hourCount",0)>=3){next=now+15000;status="Resting between stories";return 0;}
  if(lastId==0)lastId=(int)life.num("story.last",0);
  // A persistent shuffle bag prevents favorite families from crowding out the rest.
  int available=63;if(!owner)available&=~((1<<(CAUGHT-PAPER))|(1<<(JOKE-PAPER)));if(life.num("story.bonds",0)==0)available&=~(1<<(JOKE-PAPER));int mask=(int)life.num("story.bag",0);if((mask&available)==available)mask=0;double total=0;
  for(int k:POOL)if(eligible(life,k,now,wall,owner,mask))total+=storyWeight(life,k);
  if(total<=0){next=now+15000;status="Waiting for a different story";return 0;}
  double roll=random.nextDouble()*total;for(int k:POOL)if(eligible(life,k,now,wall,owner,mask)){roll-=storyWeight(life,k);if(roll<0){life.put("story.bag",mask|(1<<(k-PAPER)));next=now+(long)((600000+random.nextInt(360001))*(1.25-Math.min(100,life.level)*.005));return k;}}
  return 0;
 }
 double storyWeight(LifeEngine l,int k){double motive=k==TOWER&&l.num("story.tower",0)>0?1.6:k==DISCOVERY? .8+l.num("home.drive0",45)/100.:k==JOKE?.8+l.num("home.drive2",35)/100.:1;return l.behaviorWeight(k)*motive;}
 boolean eligible(LifeEngine l,int k,long now,long wall,boolean owner,int mask){
  if(k==lastId||(mask&(1<<(k-PAPER)))!=0)return false;if((k==CAUGHT||k==JOKE)&&!owner)return false;
  if(k==JOKE&&l.num("story.bonds",0)==0)return false;
  long used=l.num("story.used."+k,0);return used<=0||wall>=used&&wall-used>=12*LifeEngine.MIN;
 }
 void start(LifeEngine l,int kind,long now,long wall,boolean demo){
  cancel("Replaced");if(!valid(kind))return;id=kind;start=last=now;preview=demo;checkpoint=responded=false;noticeAge=-1;stage=(int)Math.max(0,Math.min(5,l.num("story.tower",0)));item=(int)l.num("story.keepsake",2)%8;
  int previous=(int)l.num("story.variant."+kind,-1);variant=demo?(previewCounter++%3):(previous+1+random.nextInt(2))%3;
  if(kind==PAPER){long attempts=l.num("story.paperAttempts",0);outcome=demo?variant:attempts==0?1:random.nextDouble()<Math.max(.12,.40-attempts*.035)?1:variant==2?2:0;}
  else if(kind==TOWER)outcome=variant;else outcome=variant;
  if(kind==DISCOVERY)item=variant==0?2:variant==1?3:0;
  if(kind==JOKE)item=(int)l.num("story.favorite",PAPER);status=name(kind);
  if(!demo){l.storageVisit(wall);dirty=true;l.put("story.variant."+kind,variant);l.put("story.used."+kind,wall);l.beginBehavior(kind,wall);token=l.num("activitySerial",0);l.memory.setProperty("story.current",name(kind));}
 }
 void cancel(String why){if(active())status=why;id=0;start=last=-1;noticeAge=-1;preview=false;}
 boolean tick(LifeEngine l,long now,long wall,boolean visible,boolean blocked){
  if(!active())return false;if(blocked){cancel("Interrupted; saved work remains");return false;}
  long delta=Math.max(0,now-last);start+=visible?Math.max(0,delta-200):delta;last=now;if(!visible)return false;
  float t=age(now);
  if(!checkpoint&&sceneTime(now)>=12){checkpoint=true;if(!preview){dirty=true;
   if(id==PAPER){l.put("story.paperAttempts",l.num("story.paperAttempts",0)+1);l.put("story.paperStyle",variant);if(outcome!=1)l.put("story.paperFlights",l.num("story.paperFlights",0)+1);}
   if(id==TOWER){int built=outcome==1?Math.max(1,stage-1):stage+1;if(built>=6){l.put("story.finished",l.num("story.finished",0)+1);built=0;}l.put("story.tower",built);l.put("story.towerTouched",1);}
   if(id==DISCOVERY){l.put("story.keepsake",item);l.put("story.finds",l.num("story.finds",0)+1);}
  }}
  if(t<duration(id))return false;
  if(!preview){dirty=true;long hour=LittleWorld.hour(wall);if(l.num("story.hour",-1)!=hour){l.put("story.hour",hour);l.put("story.hourCount",0);}l.put("story.hourCount",l.num("story.hourCount",0)+1);l.put("story.completed",l.num("story.completed",0)+1);l.put("story.count."+id,l.num("story.count."+id,0)+1);l.put("completed",l.num("completed",0)+1);l.put("story.last",id);l.put("story.lastAt",wall);l.put("story.lastOutcome",outcome);l.put("story.lastToken",token);l.remember(name(id)+(outcome==1?": a mishap to learn from":outcome==2?": an unexpected ending":": a small success"),wall);lastId=id;}
  cancel("Finished; his world remembers");return true;
 }
 boolean respond(LifeEngine l,long now,long wall){
  if(preview||now-lastResponse<12000)return false;int kind=active()?id:(int)l.num("story.last",0);long age=wall-l.num("story.lastAt",0);
  if(!valid(kind)||!active()&&(age<0||age>30000)||active()&&(age(now)<2||responded))return false;
  long serial=active()?token:l.num("story.lastToken",-2);if(l.num("story.responseSerial",-1)==serial)return false;
  dirty=true;responded=true;lastResponse=now;l.put("story.responseSerial",serial);int learned=kind==JOKE?(int)l.num("story.favorite",PAPER):kind;
  long score=Math.min(12,l.num("story.bond."+learned,0)+1);l.put("story.bond."+learned,score);l.put("story.bonds",l.num("story.bonds",0)+1);
  int favorite=(int)l.num("story.favorite",PAPER);if(score>=l.num("story.bond."+favorite,0))l.put("story.favorite",learned);
  if(active()&&noticeAge<0)noticeAge=age(now);l.remember("A wave or tap became a shared joke",wall);return true;
 }
 float notice(long now){return noticeAge<0?0:hold(age(now)-noticeAge,0,3.3f);}
 float distance(long now){float t=sceneTime(now);int k=motif();if(k==DISCOVERY)return 1-.94f*ease(t/5)+.94f*ease((t-11)/6);if(k==CAUGHT)return 1-.20f*hold(t,2,9);return 1;}
 int motif(){return id==JOKE&&valid(item)&&item!=JOKE?item:id;}
 float sceneTime(long now){return Math.max(0,Math.min(actionDuration(motif()),(age(now)-4)*actionDuration(motif())/(float)(duration(id)-8)));}
 boolean laughing(long now){float t=age(now);return active()&&t>duration(id)-4&&t<duration(id)-.8f;}
 int emotion(long now){float t=sceneTime(now);return laughing(now)?95:notice(now)>0?91:(id==PAPER||id==TOWER)&&outcome==1&&t>10&&t<15?91:t<6?94:90;}
 void pose(EyeAct e,long now){if(!active())return;e.update(-1,0,1);float t=sceneTime(now),work=hold(t,1,12),n=notice(now);int k=motif();
  e.dy=.12f*work;e.dx=.025f*(float)Math.sin(t*1.7f)*work;
  if(k==PAPER){e.dx=.22f*(float)Math.sin((t-7)*.9f)*hold(t,7,15);e.dy=-.08f*hold(t,9,12)+.14f*hold(t,12,15)*(outcome==1?1:0);e.right=1-.42f*hold(t,3,6);}
  if(k==TOWER){e.dx=-.06f*hold(t,3,10);e.right=1-.35f*hold(t,5,8);if(outcome==1)e.left=e.right=1+.32f*hold(t,10,12.5f);}
  if(k==DISCOVERY){e.dx=.08f*(float)Math.sin(t)*hold(t,4,10);e.dy=.03f*hold(t,4,10)+.13f*hold(t,14,18);e.left=e.right=1+.20f*hold(t,13,15);}
  if(k==CAUGHT){e.dx=-.17f*hold(t,2,7)+.08f*hold(t,9,12);e.dy=.16f*hold(t,2,7);e.right=1-.6f*hold(t,7,9);}
  if(k==DISTRACTED){e.dx=(variant==0?.18f:-.18f)*hold(t,4,7);e.right=1-.65f*hold(t,7,9);if(variant==2){e.left=e.right=1-.85f*hold(t,6,7);e.dy-=.04f*hold(t,6.4f,7);}}
  if(id==JOKE){float wink=hold(age(now),.4f,2);e.right*=1-.75f*wink;}
  e.dx*=1-n;e.dy*=1-n;e.left=1+(e.left-1)*(1-n);e.right=1+(e.right-1)*(1-n);e.asym=.022f*n;
  if(laughing(now))e.laugh(age(now),duration(id)-4,duration(id)-.8f);
  float settle=ease((age(now)-duration(id)+1.8f)/1.8f);e.dx*=1-settle;e.dy*=1-settle;e.left=1+(e.left-1)*(1-settle);e.right=1+(e.right-1)*(1-settle);
 }
 String caption(long now){if(preview)return name(id)+" · ending "+(outcome+1);if(responded&&notice(now)>.2f)return "You remember!";return "";}
 String summary(LifeEngine l,long now){return status+"; next story in "+Math.max(0,(next-now)/1000)+" s\nStories completed: "+l.num("story.completed",0)+"; shared jokes: "+l.num("story.bonds",0)+"\nUnfinished contraption: "+l.num("story.tower",0)+"/6; built "+l.num("story.finished",0)+"; paper flights "+l.num("story.paperFlights",0)+"/"+l.num("story.paperAttempts",0);}
}
