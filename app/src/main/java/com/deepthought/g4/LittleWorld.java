package com.deepthought.g4;
import java.util.*;
/** Bounded scenes and persistent, completion-only progress. Uptime drives motion; local dates gate projects. */
final class LittleWorld {
 static final int EXPEDITION=111,PROJECT=112,FOLLOW=113,DODGE=114,STARE=115,COLLECTION=116,FREEZE=117,CORNER=118,GLASS=119,REFLECTION=120,CONDUCT=121,WELCOME=122,MISHAP=123,PRANK=124;
 boolean habitatMode;final Random random;final BeatAwareness beat=new BeatAwareness();
 int requested,id,lastId,item,stage,outcome,actionFrames;boolean preview,touching,engaged,ownerEver,ownerWas,returnPending,windingDown,invitationPassed,welcomeHasProject,welcomeHasItem;
 long visibleSince=-1,started=-1,lastFrame=-1,next,ownerSince=-1,lastOwner=-1,returnAt=-1,resultAt=-1,windDownAt=-1,invitationAt=-1;
 float pointerX=.5f,pointerY=.5f,travel;String status="Idle";
 LittleWorld(long now,Random r){random=r;next=now+(4+r.nextInt(4))*LifeEngine.MIN;}
 static boolean valid(int id){return id>=111&&id<=124;}
 static int studioKind(int row){return row>=43&&row<=56?111+row-43:0;}
 static int duration(int id){switch(id){case EXPEDITION:return 18;case PROJECT:return 16;case FOLLOW:case DODGE:return 16;case STARE:return 13;case COLLECTION:return 12;case FREEZE:return 11;case CORNER:return 13;case GLASS:return 12;case REFLECTION:return 14;case CONDUCT:return 12;case WELCOME:return 14;case MISHAP:return 14;case PRANK:return 16;default:return 0;}}
 static final String[] NAMES={"Distant discovery","Workbench project","Follow my hand","Catch me","Staring contest","Show a keepsake","Frozen prank","Around the corner","At the glass","Chasing a reflection","A little conducting","Look what I made","A small mishap","A secret performance"};
 static String name(int id){return valid(id)?NAMES[id-111]:"Little world";}
 static long date(long wall){Calendar c=Calendar.getInstance();c.setTimeInMillis(wall);return c.get(Calendar.YEAR)*1000L+c.get(Calendar.DAY_OF_YEAR);}
 static long hour(long wall){Calendar c=Calendar.getInstance();c.setTimeInMillis(wall);return (c.get(Calendar.YEAR)*1000L+c.get(Calendar.DAY_OF_YEAR))*24+c.get(Calendar.HOUR_OF_DAY);}
 static float ease(float x){x=Math.max(0,Math.min(1,x));return x*x*(3-2*x);}
 static float hold(float t,float a,float b){return ease((t-a)/.7f)*ease((b-t)/.9f);}
 boolean busy(){return requested!=0||id!=0;}
 boolean game(){return id==FOLLOW||id==DODGE||id==STARE;}
 boolean inviting(long now){return game()&&outcome==0&&!invitationPassed&&age(now)<2.3f;}
 int fromGlass(LifeEngine life){int[] pool={FREEZE,CORNER,GLASS,REFLECTION,FOLLOW,DODGE};double total=0;for(int k:pool)if(k!=lastId)total+=life.behaviorWeight(k);double roll=random.nextDouble()*total;for(int k:pool)if(k!=lastId){roll-=life.behaviorWeight(k);if(roll<0)return k;}return GLASS;}
 float propExit(long now){return ease((duration(id)-age(now))/1.8f);}
 float age(long now){return started<0?0:windingDown?duration(id)-2+Math.max(0,(now-windDownAt)/1000f):Math.max(0,(now-started)/1000f);}
 void request(int kind,boolean demo,long now){if(!valid(kind))return;cancel("Replaced");requested=kind;preview=demo;status="Waiting for display";lastFrame=now;}
 void observeOwner(boolean owner,long now){
  if(owner){if(!ownerWas)ownerSince=now;if(ownerEver&&lastOwner>=0&&now-lastOwner>2*LifeEngine.MIN){returnPending=true;returnAt=now;}ownerEver=true;lastOwner=now;}
  else ownerSince=-1;ownerWas=owner;
  if(returnPending&&now-returnAt>30000)returnPending=false;
 }
 boolean tick(LifeEngine life,long now,long wall,boolean visible,boolean blocked){
  if(blocked){cancel("Interrupted");return false;}
  if(requested!=0){if(!visible){visibleSince=-1;return false;}if(visibleSince<0)visibleSince=now;if(now-visibleSince<450)return false;
   id=requested;requested=0;started=lastFrame=now;item=(int)Math.max(0,Math.min(7,life.num("world.favorite",0)));stage=(int)Math.max(0,Math.min(5,life.num("world.stage",0)));outcome=0;engaged=touching=windingDown=invitationPassed=false;invitationAt=-1;travel=0;actionFrames=0;resultAt=-1;
   if(id==EXPEDITION)item=random.nextInt(8);if(id==WELCOME&&stage==0&&life.num("world.finished",0)>0)stage=6;welcomeHasProject=stage>0;welcomeHasItem=life.num("world.items",0)!=0;status=name(id);if(!preview){life.beginBehavior(id,wall);life.lastMajor=wall;}
  }
  if(id==0)return false;
  long delta=Math.max(0,now-lastFrame),held=visible?Math.max(0,delta-200):delta;started+=held;if(windingDown)windDownAt+=held;lastFrame=now;
  if(!visible){if(invitationAt>=0)invitationAt+=delta;return false;}
  if(game()&&!invitationPassed&&outcome==0){
   if(touching){invitationPassed=true;}
   else if(age(now)>=2){if(invitationAt<0)invitationAt=now;
    long remaining=2500-(now-invitationAt);if(remaining>0)started+=Math.min(Math.max(0,now-started-2000),Math.min(delta,200));else invitationPassed=true;
   }
  }
  float t=age(now);if(id==STARE&&t>=7&&outcome==0){outcome=1;resultAt=now;}
  if(id==CONDUCT&&t>4&&!preview&&!windingDown&&!beat.ready(now)){windDownAt=now;windingDown=true;}
  if(age(now)<duration(id))return false;
  finish(life,wall);return true;
 }
 void finish(LifeEngine life,long wall){
  if(id==0)return;
  if(!preview){long hour=hour(wall);if(life.num("world.hour",-1)!=hour){life.put("world.hour",hour);life.put("world.hourCount",0);}life.put("world.hourCount",life.num("world.hourCount",0)+1);life.put("world.lastScene",id);long day=date(wall);life.put("world.completed",life.num("world.completed",0)+1);life.put("completed",life.num("completed",0)+1);
   if(life.num("world.countDay",-1)!=day){life.put("world.countDay",day);life.put("world.today",0);}life.put("world.today",life.num("world.today",0)+1);
   if(id==PROJECT&&life.num("world.projectDay",-1)!=day){life.put("world.projectDay",day);life.put("world.stage",(stage+1)%6);if(stage==5)life.put("world.finished",life.num("world.finished",0)+1);}
   if(id==EXPEDITION&&life.num("world.findDay",-1)!=day){life.put("world.findDay",day);life.put("world.items",life.num("world.items",0)|(1L<<item));life.put("world.finds",life.num("world.finds",0)+1);if(life.num("world.finds",0)==1)life.put("world.favorite",item);}
   if(engaged){life.put("world.engaged",life.num("world.engaged",0)+1);life.put("like."+id,Math.min(8,life.feedbackScore(id)+1));if(id==COLLECTION||id==EXPEDITION||id==WELCOME)life.put("world.favorite",item);life.play=life.clamp(life.play+.001);}
   if(id==WELCOME)life.put("world.welcomeAt",wall);
   if(id>=MISHAP)life.put("world.rareDay",life.num("sharedDays",0));
   life.remember(id==PROJECT?"Worked on a continuing project":id==EXPEDITION?"Brought back a discovery":id==WELCOME?"Shared a welcome-back moment":"A little world performance",wall);
  }
  lastId=id;id=0;started=-1;touching=false;status="Complete";
 }
 void cancel(String reason){if(busy())status=reason;requested=id=0;started=visibleSince=lastFrame=-1;touching=false;}
 int choose(LifeEngine life,long now,long wall,boolean blocked,boolean owner){
  if(blocked||busy()||!owner||ownerSince<0||now-ownerSince<3000||life.level<=0)return 0;
  if(!returnPending&&!beat.ready(now)&&now<next)return 0;
  if(lastId==0)lastId=(int)life.num("world.lastScene",0);if(life.num("world.hour",-1)==hour(wall)&&life.num("world.hourCount",0)>=6){next=now+15000;return 0;}
  if(returnPending&&habitatMode)returnPending=false;
  if(returnPending&&wall-life.num("world.welcomeAt",0)>=30*LifeEngine.MIN){returnPending=false;next=now+5*LifeEngine.MIN;return WELCOME;}
  if(beat.ready(now)&&eligible(life,CONDUCT,wall,now)){life.put("world.used."+CONDUCT,wall);next=now+5*LifeEngine.MIN;return CONDUCT;}
  if(now<next)return 0;next=now+(4+random.nextInt(5))*LifeEngine.MIN;
  int[] pool={EXPEDITION,PROJECT,FOLLOW,DODGE,STARE,COLLECTION,FREEZE,CORNER,GLASS,REFLECTION,CONDUCT,MISHAP,PRANK};
  double total=0;for(int k:pool)if(eligible(life,k,wall,now))total+=life.behaviorWeight(k);
  double roll=random.nextDouble()*total;for(int k:pool)if(eligible(life,k,wall,now)){roll-=life.behaviorWeight(k);if(roll<0){life.put("world.used."+k,wall);return k;}}return 0;
 }
 boolean eligible(LifeEngine life,int k,long wall,long now){
  if(habitatMode&&(k==PROJECT||k==EXPEDITION||k==COLLECTION||k==WELCOME||k==MISHAP||k==PRANK))return false;if(k==lastId)return false;long used=life.num("world.used."+k,0);if(used>0&&(wall<used||wall-used<45*LifeEngine.MIN))return false;
  if(k==PROJECT&&life.num("world.projectDay",-1)==date(wall))return false;
  if(k==EXPEDITION&&life.num("world.findDay",-1)==date(wall))return false;
  if(k==COLLECTION&&life.num("world.items",0)==0)return false;
  if(k==CONDUCT&&!beat.ready(now))return false;
  if(k>=MISHAP&&(life.num("sharedDays",0)<3||life.num("sharedDays",0)-life.num("world.rareDay",-3)<3))return false;
  return true;
 }
 void down(float x,float y,long now){invitationPassed=true;pointerX=x;pointerY=y;touching=true;travel=0;if(age(now)>=1.5f&&id==STARE&&outcome==0){outcome=2;resultAt=now;}}
 void catchEye(boolean hit,long now){if(hit&&id==DODGE&&age(now)>=1.5f&&outcome==0){outcome=1;resultAt=now;}}
 void move(float x,float y){travel+=(float)Math.hypot(x-pointerX,y-pointerY);pointerX=x;pointerY=y;}
 void up(long now,boolean canceled){touching=false;if(canceled)return;if(game()&&age(now)>1.5f){engaged=true;if(id==FOLLOW&&travel>.10f){outcome=1;resultAt=now;}}else if(!game())engaged=true;}
 void pose(EyeAct e,long now){
  e.update(-1,0,1);float t=age(now),f=hold(t,.3f,duration(id)-1),end=hold(t,duration(id)-3,duration(id));
  switch(id){
   case EXPEDITION:e.dx=.08f*(float)Math.sin(t*1.2f)*hold(t,3,10);e.dy=.06f*hold(t,4,9);e.left=e.right=1+.25f*hold(t,9,11);e.laugh(t,15,17.7f);break;
   case PROJECT:e.dy=.16f*hold(t,1,12);e.dx=.035f*(float)Math.sin(t*2)*hold(t,2,12);e.right=1-.38f*hold(t,5,8);e.dy-=.06f*end;e.left=e.right=1-.35f*end;break;
   case FOLLOW:if(touching){e.dx=Math.max(-.23f,Math.min(.23f,(pointerX-.5f)*.55f));e.dy=Math.max(-.16f,Math.min(.16f,(pointerY-.5f)*.4f));}else e.dx=.12f*(float)Math.sin(t*1.3f)*f;e.right=1-.35f*hold(t,1,3);if(outcome==1)e.laugh((now-resultAt)/1000f,0,2.5f);break;
   case DODGE:e.dx=(touching?(pointerX>.5f?-.20f:.20f):.15f*(float)Math.sin(t*1.5f))*f;e.dy=-.06f*(float)Math.abs(Math.sin(t*2))*f;if(outcome==1){e.left=e.right=.45f;e.laugh((now-resultAt)/1000f,.4f,2.7f);}break;
   case STARE:e.left=e.right=1+.15f*hold(t,1,5);if(outcome!=0)e.laugh((now-resultAt)/1000f,.7f,3.5f);else e.dy=-.02f*hold(t,3,6);break;
   case COLLECTION:e.dy=.11f*hold(t,1,5)-.04f*hold(t,6,10);e.dx=-.09f*hold(t,2,4);e.left=e.right=1-.4f*hold(t,7,10.5f);break;
   case WELCOME:e.left=e.right=1+.18f*hold(t,.3f,3)-.35f*hold(t,8,11);e.dy=.11f*hold(t,4,7)-.035f*hold(t,8,11);e.dx=-.065f*hold(t,4,6);e.asym=.018f*hold(t,6.5f,8);break;
   case FREEZE:e.dx=.07f*ease(t/.7f);if(t>6){e.right=1-.85f*hold(t,6.2f,7.2f);e.laugh(t,7.5f,10.5f);}break;
   case CORNER:e.dx=.96f*ease(t/2)-.32f*hold(t,4,7)-.96f*ease((t-8)/3);e.right=1-.8f*hold(t,4,7);e.laugh(t,10,12.7f);break;
   case GLASS:e.dy=.08f*hold(t,1,6);e.left=e.right=1-.45f*hold(t,2,6);e.dy-=.06f*hold(t,6.3f,7.2f);e.left=e.right=1+.30f*hold(t,6.3f,7.2f)-.4f*end;e.laugh(t,8.2f,11.5f);break;
   case REFLECTION:e.dx=.15f*(float)Math.sin(t*1.1f)*hold(t,1,10);e.dy=-.10f*(float)Math.cos(t*.9f)*hold(t,1,10);e.right=1-.50f*hold(t,7,9);e.laugh(t,11,13.7f);break;
   case CONDUCT:float pulse=preview?.5f+.5f*(float)Math.sin(t*10):beat.pulse(now);e.dy=-.035f*pulse*f;e.left=e.right=1-.2f*pulse*f;break;
   case MISHAP:e.dy=.13f*hold(t,2,6);e.left=e.right=1+.35f*hold(t,5,6.5f);e.dx=-.12f*hold(t,7,10);e.right=1-.6f*hold(t,8,10);e.laugh(t,11,13.7f);break;
   case PRANK:e.dx=.18f*(float)Math.sin(t*.8f)*hold(t,2,11);e.left=e.right=1-.7f*hold(t,7,9);e.laugh(t,12,15.7f);break;
  }
  if(inviting(now)){float invite=hold(t,.3f,2.8f);e.dx*=.35f;e.dy=-.025f*invite;e.left=1+.14f*invite;e.right=1-.18f*invite;}
  float settle=ease((t-(duration(id)-1.8f))/1.8f);e.dx*=1-settle;e.dy*=1-settle;e.asym*=1-settle;e.left=1+(e.left-1)*(1-settle);e.right=1+(e.right-1)*(1-settle);e.scale=1+(e.scale-1)*(1-settle);e.light=1+(e.light-1)*(1-settle);
 }
 float distance(long now){float t=age(now);if(id==WELCOME)return .45f+.55f*ease(t/3);if(id==EXPEDITION)return 1-.92f*ease(t/4)+.92f*ease((t-10)/4);if(id==PRANK)return 1-.80f*ease(t/4)+.98f*ease((t-8)/1.3f)-.18f*ease((t-10)/2);if(id==GLASS)return 1+.20f*hold(t,1,6)-.10f*hold(t,6,8);return 1;}
 boolean laughing(long now){float t=age(now);if(game()&&outcome!=0&&resultAt>=0)return now-resultAt>700&&now-resultAt<2600;return id==EXPEDITION&&t>15&&t<17.7f||id==FREEZE&&t>7.5f&&t<10.5f||id==CORNER&&t>10&&t<12.7f||id==GLASS&&t>8.2f&&t<11.5f||id==REFLECTION&&t>11&&t<13.7f||id==MISHAP&&t>11&&t<13.7f||id==PRANK&&t>12&&t<15.7f;}
 String prompt(long now){if(inviting(now))return "Want to play?";if(id==FOLLOW)return outcome==1?"Got it!":"Move a finger across the glass";if(id==DODGE)return outcome==1?"You caught me!":"Try to catch me";if(id==STARE)return outcome==1?"I blinked!":outcome==2?"Another round sometime?":"Staring contest · tap if you blink";return preview?name(id):"";}
 String summary(LifeEngine life){return status+"; action frames "+actionFrames+"\nWorkbench: "+life.num("world.stage",0)+"/6; finished "+life.num("world.finished",0)+"\nKeepsakes: "+Long.bitCount(life.num("world.items",0))+"/8; shared moments "+life.num("world.engaged",0);}
}
