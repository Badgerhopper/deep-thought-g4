package com.deepthought.g4;
/** Preview lifecycle policy, distinct from detection success and deliberate thermal rest. */
final class CameraRecovery {
 static final int WAIT=0,OPEN=1,RESTART=2,STOP_HOT=3;
 boolean heatPaused;
 long nextAttempt,openedAt=-1,lastFailure=-1;
 int failures,restarts;
 String reason="Starting";
 boolean allowed(float c){
  if(c>=42)heatPaused=true;
  if(heatPaused&&c<39)heatPaused=false;
  return !heatPaused&&c<42;
 }
 int tick(long now,float c,boolean active,boolean sleeping,boolean permission,boolean running,long frame,boolean worked,boolean analysisBusy,long analysisAt){
  if(!active||sleeping||!permission){reason=sleeping?"Night rest":!active?"App paused":"Camera permission unavailable";return WAIT;}
  if(!allowed(c)){reason="Thermal pause; resumes below 102.2 F";return running?STOP_HOT:WAIT;}
  if(running&&frame>0&&now-frame<2500&&worked){failures=0;nextAttempt=0;reason=analysisBusy&&now-analysisAt>8000?"Preview live; analysis is delayed":"Preview live";return WAIT;}
  if(now<nextAttempt){reason="Waiting to retry";return WAIT;}
  if(!running){reason="Recovering camera";return OPEN;}
  if(now-Math.max(frame,openedAt)>5000){reason="Preview stalled; restarting";restarts++;return RESTART;}
  reason="Waiting for preview";return WAIT;
 }
 void opening(long now){openedAt=now;nextAttempt=now+6000;reason="Opening camera";}
 void failed(long now){failures=Math.min(6,failures+1);lastFailure=now;nextAttempt=now+Math.min(60000,2000L*(1L<<Math.min(5,failures)));reason="Camera open/error; retry scheduled";}
 String summary(){return reason+" · restarts "+restarts+" · failed attempts "+failures;}
}
