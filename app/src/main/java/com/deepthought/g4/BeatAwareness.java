package com.deepthought.g4;
/** Local amplitude onsets, not music classification. Requires several regular beats. */
final class BeatAwareness {
 long sampled=-1,last=-1,period=600,until;int regular;boolean high;
 void clear(){sampled=last=-1;until=0;regular=0;high=false;}
 void sample(long stamp,double level,double baseline,boolean allowed){
  if(!allowed){clear();return;}if(stamp<=sampled||Double.isNaN(level)||Double.isInfinite(level)||Double.isNaN(baseline)||Double.isInfinite(baseline)||level<0)return;
  sampled=stamp;boolean above=level>Math.max(.025,baseline*1.8);
  if(above&&!high){long gap=stamp-last;
   if(last>=0&&gap>=300&&gap<=1200){if(regular==0||Math.abs(gap-period)<=220){period=regular==0?gap:(period*2+gap)/3;regular++;}else regular=1;}
   else regular=0;
   last=stamp;if(regular>=4)until=stamp+3500;
  }high=above;if(last>=0&&stamp-last>3500){regular=0;until=0;}
 }
 boolean ready(long now){return regular>=4&&now<until;}
 float pulse(long now){return ready(now)?(float)Math.exp(-((now-last)%Math.max(300,period))/180.0):0;}
}
