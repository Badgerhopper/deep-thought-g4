package com.deepthought.g4;
/** Vsync deadlines, not a delay added after drawing. Does not raise the warm rendering budget. */
final class FramePacer {
 long next=-1,last=-1,renderedAt=-1,period;long delivered,late;int target=30;
 void reset(){next=last=renderedAt=-1;period=0;}
 boolean due(long now,float batteryC){
  return dueFps(now,batteryC>=39?15:30);
 }
 boolean dueFps(long now,int fps){long step=1000000000L/fps;
  if(now<0)return false;if(last>=0&&now<=last){if(now==last)return false;reset();}
  last=now;if(step!=period){period=step;target=fps;next=renderedAt>=0?renderedAt+step:now;}
  if(next>=0&&now+500000L<next)return false;
  if(next>=0&&now-next>step)late++;
  if(next<0||now-next>step*2)next=now+step;else next+=step;
  renderedAt=now;delivered++;return true;
 }
 long delayMs(long stamp){return next<0?0:Math.max(0,(next-stamp)/1000000L-17);}
 String summary(){return target+" fps target; "+delivered+" scheduled; "+late+" late callbacks";}
}
