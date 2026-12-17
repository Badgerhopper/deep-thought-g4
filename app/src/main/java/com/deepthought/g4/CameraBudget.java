package com.deepthought.g4;
final class CameraBudget {
 static int trackingInterval(float batteryC){return batteryC>=39?150:75;}
 static int recognitionInterval(float batteryC,boolean enrolling,boolean owner){
  if(batteryC>=39)return enrolling?650:owner?2200:1000;
  return enrolling?350:owner?1100:450;
 }
}
