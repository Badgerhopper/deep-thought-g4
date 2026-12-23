package com.deepthought.g4;
import java.util.Random;
public class PresenceRegression {
 static int checks;
 static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
 static ArtificialLife fresh(){return new ArtificialLife(new LifeEngine(0,new Random(7),""),0);}
 static void tracking(int interval){
  PresenceMotion p=new PresenceMotion();long t=1000;
  // Camera samples at warm budget, display at real frame cadence, identity independent.
  for(int i=0;i<1000/interval;i++){t+=interval;p.track(t,interval,1000,.35f,-.2f,false,true);}
  check(p.x>.56f&&p.y<-.17f,"visible follow within one second @"+interval);
  long stamp=t;
  for(int i=0;i<1400/interval;i++){t+=interval;long frame=stamp+(t-stamp)/300*300;p.track(t,interval,frame,-.35f,.2f,false,true);}
  check(p.x<-.55f&&p.y>.25f,"reverse smoothly @"+interval);
  stamp=p.sample;t=stamp+2000;p.track(t,interval,stamp,-.35f,.2f,false,true);check(p.holding&&p.x<-.4f,"short camera dropout held");
  for(int i=0;i<2000/interval;i++){t+=interval;p.track(t,interval,stamp,-.35f,.2f,false,true);}
  check(Math.abs(p.x)<.03f&&Math.abs(p.y)<.03f&&!p.fresh,"stale face releases");
  p.track(t,interval,t,1,1,false,false);check(!p.fresh&&Math.abs(p.x)<.03f&&Math.abs(p.y)<.03f,"stopped camera no retained gaze");
 }
 static void drive(int interval){
  ArtificialLife a=fresh();PresenceMotion p=new PresenceMotion();
  a.goal=ArtificialLife.COMPANY;a.goalAge=15000;a.play=1;a.connection=.95f;a.interest=.7f;a.fatigue=.46f;a.projectUrge=.08f;a.boredom=.07f;
  long start=1000,lastSample=start,now=start;
  boolean far=false,rushed=false,laughed=false,playChosen=false;
  int active=0;long ends=0;long lastAdjustment=0,maxGap=0;int initialAdjustments=0;
  float maxHeadChange=0;float lastHead=0;
  for(int i=0;i<900000/interval;i++){
   now+=interval;
   if(now-lastSample>=300)lastSample=now;
   boolean known=i%((int)(10000/interval))<6000/interval; // periodic uncertain identity, still nearby
   boolean present=true;
   if(active!=0&&now>=ends){a.life.put("completed",a.life.num("completed",0)+1);a.observeAction(now,false);active=0;}
   a.update(now,true,known,present,false,active!=0,false,true,0,false,false,70);
   if(active==0&&i>60000/interval){int request=a.request(now,1766400000000L+now,false,false,true);if(request!=0){a.beginAction(request,now,1766400000000L+now);a.observeAction(now,true);active=request;ends=now+15000;}}
   p.track(now,interval,lastSample,0,0,false,true);
   EyeAct eye=new EyeAct();a.pose(eye,now,interval,active==0,known);p.pose(eye,a,now,interval,active==0,active!=0,true,false);
   if(a.goal==ArtificialLife.PLAY)playChosen=true;
   if(a.goal==ArtificialLife.PLAY&&a.depth<.24f)far=true;
   if(far&&a.goal==ArtificialLife.PLAY&&a.depth>1.05f)rushed=true;
   if(rushed&&a.laughing(now))laughed=true;
   if(p.adjustments!=initialAdjustments){if(lastAdjustment>0)maxGap=Math.max(maxGap,now-lastAdjustment);lastAdjustment=now;initialAdjustments=p.adjustments;}
   maxHeadChange=Math.max(maxHeadChange,Math.abs(eye.dx-lastHead));lastHead=eye.dx;
   check(Float.isFinite(eye.dx)&&Float.isFinite(eye.left)&&eye.left>0&&eye.right>0&&a.depth>=.13f&&a.depth<=1.2f,"bounded real-frame pose");
   if(i==90000/interval){check(playChosen&&far&&rushed&&laughed,"saturated play must actually retreat, rush, and laugh within 90 seconds @"+interval);check(p.adjustments>=2,"presence during first minute");}
  }
  check(p.adjustments>=18,"15 minute presence should not be static @"+interval);
  check(maxGap<95000,"no prolonged physical-presence starvation @"+interval);
  check(maxHeadChange>.002f,"visible posture shifts");
  a.signal(ArtificialLife.WAVE,now);EyeAct eye=new EyeAct();for(int i=0;i<600/interval;i++){now+=interval;eye=new EyeAct();p.pose(eye,a,now,interval,true,false,true,false);}
  check(eye.right<.65f&&eye.left>eye.right+.22f,"obvious asymmetric wave reply");
  a.signal(ArtificialLife.NOISE,now);for(int i=0;i<900/interval;i++){now+=interval;eye=new EyeAct();p.pose(eye,a,now,interval,true,false,true,false);}
  check(eye.left<.85f,"noise causes visible recoil");
  System.out.println("Real-frame "+interval+" ms: adjustments "+p.adjustments+", max adjustment gap "+maxGap+" ms, retreat/rush/laugh "+far+"/"+rushed+"/"+laughed);
 }
 public static void main(String[] args){for(int interval:new int[]{33,66,93}){tracking(interval);drive(interval);}System.out.println("PASS continuous presence "+checks+" checks");}
}
