package com.deepthought.g4;
// Amplitude cadence heuristic, not a semantic phone-ring classifier.
final class SoundPattern {
 double baseline=.008;long began=-1,lastReaction=-45000,lastPulse=-1,highSince;int pulses;boolean high;
 int sample(double level,long now){
  if(Double.isNaN(level)||Double.isInfinite(level)||level<0)return 0;
  if(began<0)began=now;
  if(now-began<2500){baseline=Math.max(.002,baseline+(level-baseline)*.10);return 0;}
  boolean above=level>Math.max(.012,baseline*1.8);
  int event=0;
  if(above&&!high){
   if(lastPulse>=0&&now-lastPulse>=350&&now-lastPulse<=4000)pulses++;else pulses=1;
   lastPulse=now;highSince=now;
   boolean ready=now-lastReaction>=12000;
   if(ready&&pulses>=3){event=2;pulses=0;}
   else if(ready&&level>Math.max(.050,baseline*3.0)){event=1;}
  }
  high=above;
  if(lastPulse>=0&&now-lastPulse>5000)pulses=0;
  if(!above)baseline=Math.max(.002,baseline+(level-baseline)*.02);
  if(event!=0)lastReaction=now;
  return event;
 }
}
