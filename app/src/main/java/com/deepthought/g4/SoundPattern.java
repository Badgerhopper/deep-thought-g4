package com.deepthought.g4;
// Amplitude cadence heuristic, not a semantic phone-ring classifier.
final class SoundPattern {
 double baseline=.008;long began=-1,lastReaction=-45000,lastPulse=-1,highSince;int pulses;boolean high;
 int sample(double level,long now){
  if(Double.isNaN(level)||Double.isInfinite(level)||level<0)return 0;
  if(began<0)began=now;
  if(now-began<5000){baseline=Math.max(.003,baseline+(level-baseline)*.08);return 0;}
  boolean above=level>Math.max(.035,baseline*2.5);
  int event=0;
  if(above&&!high){
   if(lastPulse>=0&&now-lastPulse>=600&&now-lastPulse<=4000)pulses++;else pulses=1;
   lastPulse=now;highSince=now;
   if(pulses>=3&&now-lastReaction>=45000){event=2;pulses=0;}
   else if(level>.06&&level>baseline*3.5&&now-lastReaction>=45000){event=1;}
  }
  high=above;
  if(lastPulse>=0&&now-lastPulse>5000)pulses=0;
  if(!above)baseline=Math.max(.003,baseline+(level-baseline)*.02);
  if(event!=0)lastReaction=now;
  return event;
 }
}
