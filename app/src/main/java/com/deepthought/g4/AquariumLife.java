package com.deepthought.g4;
import java.util.*;
/** Foreground-time aquarium scheduling. No missed-feed debt or offline accrual. */
final class AquariumLife {
 long activeMs,lastTick=-1,nextVisit,started=-1,feedAt=-1,rippleAt=-10000;boolean manual,feeding,preview;
 float touchX=.5f,touchY=.5f;long touchAt=-10000,lastContact=-10000;
 AquariumLife(long now,Random r){nextVisit=now+(12+r.nextInt(9))*LifeEngine.MIN;}
 void observe(LifeEngine life,long now,boolean running){
  if(running&&lastTick>=0){long dt=now-lastTick;if(dt>0&&dt<=250)activeMs+=dt;}
  lastTick=running?now:-1;
 }
 boolean canFeed(LifeEngine life,long wall){
  long day=SurpriseEngine.day(wall);
  long count=life.num("aquarium.feedDay",-1)==day?life.num("aquarium.feedCount",0):0;
  return count<2&&life.num("aquarium.activeMs",0)+activeMs>=45*LifeEngine.MIN&&
   (life.num("aquarium.lastFeed",0)==0||wall-life.num("aquarium.lastFeed",0)>=3*60*LifeEngine.MIN);
 }
 boolean due(long now,boolean busy,boolean owner){return started<0&&!busy&&owner&&now>=nextVisit;}
 void start(LifeEngine life,long now,long wall,boolean manual,boolean preview){
  this.manual=manual;this.preview=preview;started=now;feedAt=-1;feeding=false;nextVisit=now+(long)Math.max(20*LifeEngine.MIN,Math.min(90*LifeEngine.MIN,35*LifeEngine.MIN/life.behaviorWeight(109)));
  if(!preview){life.beginBehavior(109,wall);life.put("aquarium.visits",life.num("aquarium.visits",0)+1);}
 }
 boolean tick(LifeEngine life,long now,long wall,boolean paused){
  if(started<0)return false;
  if(paused){stop(life,now);return false;}
  if(!manual&&now-started>=20000){stop(life,now);return false;}
  if(feeding&&now-feedAt>=12000)feeding=false;
  if(!feeding&&now-started>=5000&&((preview&&feedAt<0)||(!preview&&canFeed(life,wall)))){
   feeding=true;feedAt=now;
   if(!preview){long day=SurpriseEngine.day(wall);if(life.num("aquarium.feedDay",-1)!=day){life.put("aquarium.feedDay",day);life.put("aquarium.feedCount",0);}
    life.put("aquarium.feedCount",life.num("aquarium.feedCount",0)+1);life.put("aquarium.lastFeed",wall);life.remember("Shared a quiet aquarium visit",wall);}
   return true;
  }
  return false;
 }
 void stop(LifeEngine life,long now){if(started>=0){started=-1;feeding=false;nextVisit=Math.max(nextVisit,now+20*LifeEngine.MIN);}flush(life);touchAt=lastContact=-10000;}
 void flush(LifeEngine life){life.put("aquarium.activeMs",life.num("aquarium.activeMs",0)+activeMs);activeMs=0;}
 void tap(float x,float y,long now){touchX=Math.max(.05f,Math.min(.95f,x));touchY=Math.max(.08f,Math.min(.9f,y));if(now-lastContact>700)touchAt=now;lastContact=rippleAt=now;}
 float fade(long now){if(started<0)return 0;return HandMotion.ease((now-started)/1400f)*(manual?1:HandMotion.ease((20000-(now-started))/1800f));}
 float feed(long now){return feedAt<0?-1:(now-feedAt)/1000f;}
 static void fish(float t,int i,float attraction,float targetX,float targetY,float[] out){
  float phase=t*(.13f+i*.012f)+i*1.7f;
  float x=.5f+.44f*(float)Math.sin(phase),y=.25f+(i%3)*.20f+.055f*(float)Math.sin(t*.37f+i*2);
  out[0]=x+(targetX-x)*attraction*.65f;out[1]=y+(targetY-y)*attraction*.55f;
  out[2]=.52f+.38f*(float)Math.sin(t*.14f+i*.9f);out[3]=(float)Math.cos(phase);
 }
}
