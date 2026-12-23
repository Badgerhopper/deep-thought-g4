package com.deepthought.g4;
/** Final normal-body geometry. Fit the whole rotated eye pair (including glow),
 * then slew the pair's common center; never independently squash/crop one eye. */
final class ScreenPose {
 float cx,cy,vx,vy,scale=1,angle; boolean initialized;int limited;
 static float clamp(float x,float a,float b){return Math.max(a,Math.min(b,x));}
 static float step(float x,float t,float dt,float tau){return x+(t-x)*(1-(float)Math.exp(-dt/tau));}
 void reset(){initialized=false;vx=vy=0;}
 void solve(float w,float h,float targetX,float targetY,float spacing,float rx,float ryL,float ryR,float asym,float degrees,float dt,boolean fast){
  if(w<=0||h<=0)return;
  dt=clamp(dt,1,100);
  angle=clamp(degrees,-12,12);
  double rad=Math.toRadians(angle);float c=(float)Math.abs(Math.cos(rad)),s=(float)Math.abs(Math.sin(rad));
  float ex=spacing+Math.abs(rx),ey=Math.max(Math.abs(ryL),Math.abs(ryR))+Math.abs(asym);
  float extX=ex*c+ey*s,extY=ex*s+ey*c;
  float pad=Math.min(w,h)*.036f+8;
  scale=Math.min(1,Math.min((w*.5f-pad)/Math.max(1,extX),(h*.5f-pad)/Math.max(1,extY)));
  scale=clamp(scale,.05f,1);extX=extX*scale+pad;extY=extY*scale+pad;
  float lx=Math.min(w*.5f,extX),ly=Math.min(h*.5f,extY);
  float tx=clamp(targetX,lx,w-lx),ty=clamp(targetY,ly,h-ly);
  if(tx!=targetX||ty!=targetY||scale<.999f)limited++;
  if(!initialized){cx=tx;cy=ty;vx=vy=0;initialized=true;return;}
  float seconds=dt*.001f, speed=fast?2.0f:.85f, accel=fast?7f:3.1f;
  float wantX=clamp((tx-cx)*5,-w*speed,w*speed),wantY=clamp((ty-cy)*5,-h*speed,h*speed);
  vx+=clamp(wantX-vx,-w*accel*seconds,w*accel*seconds);vy+=clamp(wantY-vy,-h*accel*seconds,h*accel*seconds);
  float nx=cx+vx*seconds,ny=cy+vy*seconds;
  if((tx-cx)*(tx-nx)<=0){nx=tx;vx=0;}if((ty-cy)*(ty-ny)<=0){ny=ty;vy=0;}
  cx=clamp(nx,lx,w-lx);cy=clamp(ny,ly,h-ly);
  if(cx!=nx)vx=0;if(cy!=ny)vy=0;
 }
}
