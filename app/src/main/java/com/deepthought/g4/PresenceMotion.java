package com.deepthought.g4;

/** Continuous attention and body language, independent of intention selection.
 * No camera work, random animation queue, or per-frame allocations. */
final class PresenceMotion {
 float x,y,targetX,targetY,postureX,postureY,lean,expression,restlessness;
 float aimX,aimY,aimLean,aimExpression,sceneWeight;float pendingX,pendingY;boolean pendingJump;
 long sample=-1,gestureAt=-1;
 int adjustments,acknowledgements,anchor;
 boolean fresh,holding,wasFresh,wasAcknowledging;
 static float bound(float v,float lo,float hi){return Math.max(lo,Math.min(hi,v));}
 static float ease(float x){x=bound(x,0,1);return x*x*(3-2*x);}
 static float step(float from,float to,float dt,float tau){return from+(to-from)*(1-(float)Math.exp(-dt/tau));}
 void reset(){sample=-1;pendingJump=false;fresh=holding=wasFresh=wasAcknowledging=false;x=y=targetX=targetY=postureX=postureY=lean=expression=restlessness=aimX=aimY=aimLean=aimExpression=sceneWeight=0;gestureAt=-1;}
 void track(long now,float dt,long seen,float tx,float ty,boolean stranger,boolean enabled){
  long age=seen>0?now-seen:Long.MAX_VALUE;
  fresh=enabled&&age>=0&&age<1800;
  holding=enabled&&age>=1800&&age<3200;
  if(fresh&&seen!=sample){
   float nx=bound(tx*1.9f,-1,1),ny=bound((ty+.035f)*1.35f,-.85f,.85f);
   boolean initial=sample<0||seen-sample>2400;
   boolean jump=!initial&&(Math.abs(nx-targetX)>.76f||Math.abs(ny-targetY)>.68f);
   if(!jump||pendingJump&&Math.abs(nx-pendingX)<.36f&&Math.abs(ny-pendingY)<.33f){targetX=nx;targetY=ny;pendingJump=false;}
   else{pendingX=nx;pendingY=ny;pendingJump=true;}
   sample=seen;
  }
  float fade=fresh?1:holding?1-ease((age-1800)/1400f):0;
  float shy=stranger?.68f:1;
  x=step(x,targetX*fade*shy,dt,230);y=step(y,targetY*fade*shy,dt,260);
  if(!enabled){x=step(x,0,dt,420);y=step(y,0,dt,420);targetX=targetY=0;sample=-1;pendingJump=false;}
 }
 /** Small body-language adjustments are prompted by sustained stillness, curiosity,
  * social availability or annoyance; they are not autonomous scene starts. */
 void pose(EyeAct e,ArtificialLife life,long now,float dt,boolean free,boolean scene,boolean enabled,boolean stranger){
  boolean reacting=enabled&&life.lastNotice>=0&&now-life.lastNotice<2300;
  boolean noise=enabled&&life.startleAt>=0&&now-life.startleAt<2200;
  if(reacting&&!wasAcknowledging)acknowledgements++;
  wasAcknowledging=reacting;
  float notice=reacting?ease((now-life.lastNotice)/200f)*ease((2300-(now-life.lastNotice))/550f):0;
  float startle=noise?ease((now-life.startleAt)/100f)*ease((2200-(now-life.startleAt))/650f):0;
  if(enabled&&free&&!stranger&&life.life.level>0){
   // Accumulate from *actual* free render time, not wall-clock or frames counted.
   float appetite=.42f+.37f*life.interest+.28f*life.play+.18f*life.connection;
   if(fresh&&Math.abs(targetX-x)+Math.abs(targetY-y)>.18f)appetite*=.18f;
   if(life.goal==ArtificialLife.PLAY)appetite*=.20f;
   if(life.resting())appetite*=.66f;
   restlessness=bound(restlessness+dt*.000074f*appetite,0,1);
   if(restlessness>=1){
    restlessness=0;gestureAt=now;adjustments++;
    // Choose a direction towards the person, or a less recently inspected side.
    anchor=(anchor+1)%4;
    float side=fresh?(Math.abs(x)>.15f?Math.signum(x):(anchor%2==0?-1:1)):(anchor%2==0?-1:1);
    aimX=side*(fresh?.025f:.075f+.025f*life.interest);
    aimY=life.resting()?.03f:life.frustration>.38f?.022f:anchor%3==0?.025f:-.018f-.012f*life.interest;
    aimLean=life.resting()?-.10f:life.frustration>.42f?-.08f:.055f+.08f*life.interest;
    aimExpression=life.frustration>.30f?-.32f:life.resting()?-.30f:anchor%3==0?-.18f:.12f+.11f*life.interest;
   }
  }else restlessness=Math.min(restlessness,.65f);
  if((gestureAt>=0&&now-gestureAt>4200)||!free||!enabled||stranger){aimX=aimY=aimLean=aimExpression=0;}
  if(!fresh&&wasFresh&&enabled&&free){aimX=aimY=0;}
  wasFresh=fresh;
  postureX=step(postureX,aimX,dt,460);postureY=step(postureY,aimY,dt,500);
  lean=step(lean,aimLean,dt,550);expression=step(expression,aimExpression,dt,350);
  sceneWeight=step(sceneWeight,enabled&&scene&&!stranger?1:0,dt,180);
  if(!enabled)return;
  if(free&&!stranger){
   e.dx+=postureX*(1-notice*.75f)*(1-.75f*Math.abs(x));e.dy+=postureY+.004f*(float)Math.sin(now*.0023)+notice*.014f;
   e.scale*=1+lean;e.left*=1+expression*.75f;e.right*=1+expression;
   // V26.5: unmistakable wave reply. A longer, bouncy two-beat wink with both eyes joining in.
   long waveAt=Math.max(life.lastWave,life.helloAt);long waveAge=waveAt>=0?now-waveAt:-1;
   float wave=waveAge>=0&&waveAge<2600?ease(waveAge/150f)*ease((2600-waveAge)/450f):0;
   float bob=wave*(float)Math.sin(waveAge*.0048f);
   e.left*=1+.15f*notice+.14f*wave;e.right*=1+.10f*notice-.66f*wave;e.dy-=.045f*wave+.016f*bob;
   e.asym+=.014f*wave;e.dx+=.020f*wave*(float)Math.sin(waveAge*.0052f);
   // Initial surprise gives way to a clear annoyed/skeptical expression.
   if(startle>0){float recoil=ease((now-life.startleAt-260)/500f)*startle;e.left*=1-.35f*recoil;e.right*=1-.18f*recoil;e.dy+=.035f*recoil;e.asym+=.017f*recoil;}
  }else if(scene&&sceneWeight>.01f){
   // Keep object/hand alignment; just acknowledge through the lids, not a teleport.
   e.left*=1+.10f*notice-.16f*startle;e.right*=1-.32f*notice-.09f*startle;
   e.asym+=.006f*notice;
  }
 }
 String summary(long now,long seen,long lastFrame){
  return "Tracking: "+(fresh?"Following":holding?"Holding last target":"No fresh face")+
    " · face age "+(seen>0?Math.max(0,now-seen)+" ms":"none")+
    " · preview age "+(lastFrame>0?Math.max(0,now-lastFrame)+" ms":"none")+
    "\nGaze target "+Math.round(targetX*100)+", "+Math.round(targetY*100)+" · applied "+Math.round(x*100)+", "+Math.round(y*100)+
    "\nBody adjustments "+adjustments+" · acknowledgements "+acknowledgements;
 }
}
