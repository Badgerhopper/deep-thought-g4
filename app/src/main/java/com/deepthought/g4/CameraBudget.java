package com.deepthought.g4;
final class CameraBudget {
 // Keep optional color sampling independent from the neural object detector.
 static boolean recentOwner(long now,long ownerAt){return ownerAt>0&&now>=ownerAt&&now-ownerAt<6000;}
 static boolean colorPreview(float batteryC,int tier,boolean enrolling,boolean objects,boolean recentOwner){return batteryC<39&&tier==0&&!enrolling&&(objects||recentOwner);}
 static int trackingInterval(float batteryC){return batteryC>=39?150:75;}
 static int recognitionInterval(float batteryC,boolean enrolling,boolean owner){
  if(batteryC>=39)return enrolling?650:owner?2200:1000;
  return enrolling?350:owner?1100:450;
 }
}
