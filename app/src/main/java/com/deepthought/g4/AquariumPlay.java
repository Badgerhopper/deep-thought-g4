package com.deepthought.g4;
import java.util.Random;
/** Short aquarium performances; feeding and direct user interaction always have priority. */
final class AquariumPlay {
 static final int CURIOUS=1,TAP=2,CLEAN=3;
 final Random random;int kind,last=-1;long started,next,lastTap=-10000;boolean demo;
 float targetX=.5f,targetY=.5f,eyeX,eyeY,left=1,right=1;
 AquariumPlay(){this(new Random());}AquariumPlay(Random random){this.random=random;}
 static float duration(int kind){return kind==CURIOUS?8:kind==TAP?8:kind==CLEAN?10:0;}
 void enter(long now){kind=0;demo=false;next=now+4500+random.nextInt(1501);reset();}
 void cancel(){kind=0;reset();}
 void reset(){eyeX=eyeY=0;left=right=1;}
 boolean active(){return kind!=0;}
 float age(long now){return (now-started)/1000f;}
 float envelope(long now){return HandMotion.ease((now-started)/650f)*HandMotion.ease((duration(kind)*1000-(now-started))/850f);}
 void begin(int id,long now){kind=id;started=now;last=id;sample(now);}
 void preview(int id,long now){demo=true;begin(id,now);next=Long.MAX_VALUE;}
 int tick(long now,boolean blocked,boolean autonomous){
  if(blocked){cancel();if(!demo)next=Math.max(next,now+8000);return 0;}
  int finished=0;if(active()&&now-started>=duration(kind)*1000){finished=-kind;cancel();if(!demo)next=now+60000+random.nextInt(30001);}
  if(!active()&&!demo&&autonomous&&now>=next){int id=last==CURIOUS?CLEAN:last==CLEAN?CURIOUS:random.nextBoolean()?CURIOUS:CLEAN;begin(id,now);next=now+60000;return id;}
  sample(now);return finished;
 }
 boolean respond(float x,float y,long now,boolean blocked){
  if(blocked||now-lastTap<700)return false;lastTap=now;targetX=Math.max(.06f,Math.min(.94f,x));targetY=Math.max(.08f,Math.min(.87f,y));begin(TAP,now);if(!demo)next=now+60000;return true;
 }
 float curiousX(float t){return .49f+.11f*(float)Math.sin(t*.95f);}
 float curiousY(float t){return .46f+.035f*(float)Math.sin(t*1.5f);}
 void sample(long now){
  reset();if(!active())return;float t=age(now),e=envelope(now);
  if(kind==CURIOUS){eyeX=(curiousX(t)-.5f)*.36f*e;eyeY=(curiousY(t)-.47f)*.55f*e;float squint=HandMotion.ease((t-1.7f)/.4f)*HandMotion.ease((3.8f-t)/.7f);left=1-.34f*squint*e;right=1-.15f*squint*e;}
  else if(kind==TAP){eyeX=(targetX-.5f)*.24f*e;eyeY=(targetY-.47f)*.24f*e;left=right=1+.12f*e;}
  else if(kind==CLEAN){eyeX=.035f*(float)Math.sin(t*1.9f)*e;eyeY=-.035f*e;left=right=1-.18f*e;}
 }
 void fish(int index,long now,float[] pose){
  if(index!=5||!active()||kind==CLEAN)return;float e=envelope(now),t=age(now),x=kind==CURIOUS?curiousX(t):targetX,y=kind==CURIOUS?curiousY(t):targetY;
  float facing=kind==CURIOUS?(float)Math.cos(t*.95f):(targetX<.5f?-.85f:.85f);
  pose[0]+=(x-pose[0])*e;pose[1]+=(y-pose[1])*e;pose[2]+=(.95f-pose[2])*e;pose[3]+=(facing-pose[3])*e;
 }
}
