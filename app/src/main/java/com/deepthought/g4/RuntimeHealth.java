package com.deepthought.g4;
/** Bounded, hysteretic background budget. Never overrides thermal limits or raises frame target. */
final class RuntimeHealth {
 final long started; volatile int tier; int bad,good; long lastCheck=-1;
 final String[] history=new String[12];int count,head;
 RuntimeHealth(long now){started=now;}
 void sample(long now,float interval,int target,boolean eligible){
  if(!eligible){bad=good=0;lastCheck=-1;return;}
  if(lastCheck>=0&&now-lastCheck<15000)return;lastCheck=now;
  if(interval>1000f/target*1.45f){bad++;good=0;if(bad>=3){tier=Math.min(2,tier+1);bad=0;}}
  else if(interval<1000f/target*1.16f){good++;bad=0;if(good>=8){tier=Math.max(0,tier-1);good=0;}}
  else{bad=good=0;}
 }
 int tracking(float temp){return Math.max(CameraBudget.trackingInterval(temp),tier==2?300:tier==1?220:0);}
 int recognition(float temp,boolean enrolling,boolean owner){int base=CameraBudget.recognitionInterval(temp,enrolling,owner);return enrolling?base:base+(tier==1?350:tier==2?800:0);}
 void record(String value){history[head]=value;head=(head+1)%history.length;count=Math.min(history.length,count+1);}
 String recent(){StringBuilder b=new StringBuilder();for(int i=0;i<count;i++){if(i>0)b.append('\n');b.append(history[(head-count+i+history.length)%history.length]);}return b.toString();}
}
