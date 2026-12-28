package com.deepthought.g4;
/** Tracks paths rather than screen pressure, which is not dependable on this phone. */
final class TouchPlay {
 static final int NONE=0,TAP=1,PET=2,TICKLE=3,SWIPE=4,HIGH_FIVE=5,MENU=6,HOLD=7;
 long start=-1,lastMove,resultAt=-10000;float secondX,secondY;float x,y,originX,originY,path,lastX,lastY;int reversals,lastDirection,pointers=1,result;boolean moved;
 void down(float x,float y,long now){start=lastMove=now;this.x=originX=lastX=x;this.y=originY=lastY=y;secondX=x+.10f;secondY=y;path=0;reversals=lastDirection=0;pointers=1;moved=false;}
 void move(float x,float y,int count,long now){
  if(start<0)return;float dx=x-lastX,dy=y-lastY;path+=(float)Math.hypot(dx,dy);
  if(Math.abs(dx)>.006f){int d=dx>0?1:-1;if(lastDirection!=0&&d!=lastDirection)reversals++;lastDirection=d;}
  moved|=path>.035f;pointers=Math.max(pointers,count);this.x=lastX=x;this.y=lastY=y;lastMove=now;
 }
 int up(long now,boolean canceled){
  if(start<0)return NONE;long duration=now-start;start=-1;
  if(canceled){result=NONE;return NONE;}
  if(pointers>1)result=HIGH_FIVE;
  else if(duration>700&&path<.06f)result=MENU;
  else if(reversals>=3&&path>.20f&&duration>=350)result=TICKLE;
  else if(path>.12f&&duration>350)result=PET;
  else if(path>.12f)result=SWIPE;
  else if(duration>=420&&path<.06f)result=HOLD;
  else result=TAP;
  resultAt=now;return result;
 }
 boolean active(){return start>=0;}
 float after(long now,int type){return result==type?HandMotion.ease((now-resultAt)/180f)*HandMotion.ease((1800-(now-resultAt))/500f):0;}
 void cancel(){start=-1;result=NONE;}
}
