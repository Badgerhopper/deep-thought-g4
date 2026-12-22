package com.deepthought.g4;
import java.util.*;
/** Quiet, motivated life between performances. Offline authored behavior, not general AI. */
final class BuddyWorld {
 static final int EXPLORE=134,REST=135,GLASS=136,TEND=137,COMPANY=138;
 final Random random;int mode,variant;long start=-1,last=-1,next,lastMeter=-1,lastOwner=-1,signalAt=-10000;boolean preview,dirty;float fromX=.5f,fromZ=1,x=.5f,z=1,lookX,lookY,openness=1,notice;String status="At home";
 BuddyWorld(long now,Random r){random=r;next=now+90000;}
 boolean active(){return mode!=0;}float age(long now){return start<0?0:Math.max(0,(now-start)/1000f);}static int duration(int k){return k==REST?25:k==EXPLORE?20:k==TEND?18:k==GLASS?14:k==COMPANY?12:0;}
 void observe(LifeEngine l,long now,boolean owner,boolean visible,boolean occupied){
  if(owner&&visible){if(lastOwner>=0&&now-lastOwner>3000)signal(now);lastOwner=now;}if(!visible){lastMeter=-1;return;}
  if(lastMeter<0)lastMeter=now;if(now-lastMeter<30000)return;lastMeter=now;
  for(int k=0;k<3;k++){long v=l.num("home.drive"+k,k==0?45:k==1?25:35);l.put("home.drive"+k,Math.max(0,Math.min(100,v+(k==0?2:k==1?(occupied?3:1):owner?2:-1))));}dirty=true;
 }
 int choose(LifeEngine l,long now,long wall,boolean blocked,boolean owner){
  if(active()||blocked||now<next||l.level<=0||lastOwner<0||now-lastOwner>10*LifeEngine.MIN)return 0;
  if(l.num("home.hour",-1)==LittleWorld.hour(wall)&&l.num("home.count",0)>=5){next=now+15000;return 0;}
  int previous=(int)l.num("home.last",0),best=0;double high=-1;
  for(int k=EXPLORE;k<=COMPANY;k++){if(k==previous||k==COMPANY&&!owner||k==TEND&&(l.num("story.towerTouched",0)==0||!l.storageReady(wall)))continue;
   double drive=k==EXPLORE?l.num("home.drive0",45):k==REST?l.num("home.drive1",25):k==COMPANY?l.num("home.drive2",35):k==TEND?30+Math.min(30,l.num("story.tower",0)*6):25;
   double score=(drive+random.nextDouble()*15)*l.behaviorWeight(k);if(score>high){high=score;best=k;}
  }next=now+180000+random.nextInt(180001);return best;
 }
 void start(LifeEngine l,int k,long now,long wall,boolean demo){if(duration(k)==0)return;mode=k;start=last=now;preview=demo;fromX=x;fromZ=z;variant=random.nextInt(3);status=k==EXPLORE?"Curious about the far corner":k==REST?"Taking a small rest":k==GLASS?"Checking his window":k==TEND?"Checking his unfinished work":"Keeping you company";
  if(!demo){if(k==TEND)l.storageVisit(wall);l.beginBehavior(k,wall);dirty=true;}}
 void cancel(){mode=0;start=last=-1;x=.5f;z=openness=1;lookX=lookY=notice=0;preview=false;status="At home";}
 boolean tick(LifeEngine l,long now,long wall,boolean visible,boolean blocked){
  if(!active())return false;if(blocked){cancel();return false;}long delta=Math.max(0,now-last);start+=visible?Math.max(0,delta-200):delta;last=now;if(!visible)return false;
  float t=age(now),end=duration(mode),go=LittleWorld.ease((t-1)/3),back=LittleWorld.ease((t-(end-4))/4),away=go*(1-back),side=variant%2==0?-.29f:.29f;
  float targetZ=mode==EXPLORE?.13f:mode==REST?.38f:mode==TEND?.46f:mode==GLASS?1.12f:.98f;
  float targetX=mode==TEND?.16f:mode==REST?.76f:mode==EXPLORE?(variant%2==0?.42f:.67f):.5f+(mode==GLASS?0:side);
  x=WorldStage.mix(fromX,.5f,LittleWorld.ease(t))* (1-away)+targetX*away;z=WorldStage.mix(fromZ,1,LittleWorld.ease(t))*(1-away)+targetZ*away;
  lookX=side*LittleWorld.hold(t,.2f,1.8f)+(float)Math.sin(t*.8f)*.028f*away;lookY=mode==TEND?.05f*away:mode==GLASS?.02f*away:0;
  openness=mode==REST?1-.86f*LittleWorld.hold(t,5,end-5):1;notice=LittleWorld.hold((now-signalAt)/1000f,0,3);openness+=(1-openness)*notice;
  if(mode==REST&&variant==1)openness+=.28f*LittleWorld.hold(t,12,14); // One suspicious peek, then back to resting.
  if(t<end)return false;
  if(!preview){int drive=mode==REST?1:mode==COMPANY?2:0;l.put("home.drive"+drive,Math.max(5,l.num("home.drive"+drive,35)-35));long hour=LittleWorld.hour(wall);if(l.num("home.hour",-1)!=hour){l.put("home.hour",hour);l.put("home.count",0);}l.put("home.count",l.num("home.count",0)+1);l.put("home.last",mode);l.put("home.moments",l.num("home.moments",0)+1);dirty=true;}
  cancel();return true;
 }
 void signal(long now){signalAt=now;}
 void pose(EyeAct e,long now){if(!active())return;e.update(-1,0,1);float t=age(now);e.dx=WorldStage.projectX(x,z)-.5f+lookX*z*.18f;e.dy=WorldStage.floor(z)-.41f*z-.47f+lookY*z;e.left=e.right=Math.max(.08f,openness);if(mode==REST&&variant==1)e.right=Math.max(.08f,openness-.20f*LittleWorld.hold(t,12,14));if(mode==GLASS){e.right*=1-.36f*LittleWorld.hold(t,5,9);}if(mode==COMPANY){e.asym=.015f*LittleWorld.hold(t,4,8);e.left=e.right=1-.22f*LittleWorld.hold(t,6,9);}e.left+=(1-e.left)*notice;e.right+=(1-e.right)*notice;}
 static void stageEyes(EyeAct e,WorldStage s){e.dx=s.screenX-.5f+e.dx*s.z*.35f+s.look*s.z;e.dy=s.headY-.47f+e.dy*s.z*.18f;}
 float depth(){return active()?z:1;}
 String summary(LifeEngine l){return status+"; quiet moments "+l.num("home.moments",0)+"\nCuriosity "+l.num("home.drive0",45)+" · rest "+l.num("home.drive1",25)+" · company "+l.num("home.drive2",35);}
}
