package com.deepthought.g4;
final class LightAwareness {
 long started=-1,candidateSince,lastRemark;int baseline=-1,candidate=-1;float lux=-1;
 void reset(){started=-1;baseline=candidate=-1;lux=-1;}
 void sample(float value,long now){
  if(Float.isNaN(value)||Float.isInfinite(value)||value<0)return;
  lux=value;if(started<0){started=now;lastRemark=now;}
  int band=value<8?0:value>800?2:1;
  if(baseline==0&&value<12)band=0;
  if(baseline==2&&value>650)band=2;
  if(baseline==1&&value>=5&&value<=950)band=1;
  if(band!=candidate){candidate=band;candidateSince=now;}
 }
 String tick(long now){
  if(started<0||candidate<0)return null;
  if(now-started<15000)return null;
  if(baseline<0){baseline=candidate;return null;}
  if(candidate==baseline||now-candidateSince<5000)return null;
  baseline=candidate;
  if(now-lastRemark<180000)return null;
  lastRemark=now;
  return baseline==0?"Someone turned the lights down.":baseline==2?"Rather bright in here.":"That's more comfortable.";
 }
}
