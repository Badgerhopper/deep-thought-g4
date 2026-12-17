package com.deepthought.g4;
/** Small relative tilt and debounced motion gestures, not position measurement. */
final class MotionPlay {
 float baseX,baseY,tiltX,tiltY;boolean ready,moving;long started=-1,lastMotion=-1,lastCue=-30000,baselineAt=-1;int rotation=-1;
 void reset(){ready=false;moving=false;started=lastMotion=-1;tiltX=tiltY=0;}
 int sample(float gx,float gy,float dynamic,int rotation,long now){
  float sx=rotation==90?gy:rotation==270?-gy:rotation==180?-gx:gx;
  float sy=rotation==90?-gx:rotation==270?gx:rotation==180?-gy:gy;
  if(!ready||this.rotation!=rotation){baseX=sx;baseY=sy;tiltX=tiltY=0;baselineAt=now;ready=true;this.rotation=rotation;return 0;}
  if(now-baselineAt<1500){baseX+=(sx-baseX)*.08f;baseY+=(sy-baseY)*.08f;return 0;}
  tiltX+=((Math.max(-1,Math.min(1,(sx-baseX)/4)))-tiltX)*.12f;
  tiltY+=((Math.max(-1,Math.min(1,(sy-baseY)/4)))-tiltY)*.12f;
  if(dynamic>1.1f){lastMotion=now;if(started<0)started=now;if(!moving&&now-started>=180){moving=true;if(now-lastCue>15000){lastCue=now;return 1;}}}
  else if(started>=0&&!moving&&now-lastMotion>220){started=-1;}
  if(moving&&now-lastMotion>1600){moving=false;started=-1;if(now-lastCue>1500){lastCue=now;return 2;}}
  return 0;
 }
}
