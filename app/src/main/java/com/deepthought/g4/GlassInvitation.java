package com.deepthought.g4;
/** Two short, nearby taps on empty glass. Caller excludes eyes, drags, games and menus. */
final class GlassInvitation {
 static final int WAIT=0,INVITE=1,SINGLE=2;
 static final long WINDOW=360,COOLDOWN=30000;
 long at=-1,next;float x,y;
 boolean pending(){return at>=0;}
 boolean pending(long now){return pending()&&now>=at&&now-at<=WINDOW;}
 int tap(float xx,float yy,long now,boolean allowed){
  if(!allowed){cancel();return SINGLE;}
  if(pending()){
   long gap=now-at;boolean pair=gap>=65&&gap<=WINDOW&&Math.hypot(xx-x,yy-y)<=.16;
   cancel();if(pair&&now>=next){next=now+COOLDOWN;return INVITE;}return SINGLE;
  }
  at=now;x=xx;y=yy;return WAIT;
 }
 boolean singleDue(long now){if(pending()&&now-at>WINDOW){cancel();return true;}return false;}
 void cancel(){at=-1;}
}
