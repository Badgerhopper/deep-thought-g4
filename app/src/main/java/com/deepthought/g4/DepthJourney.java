package com.deepthought.g4;
final class DepthJourney {
 static final long DURATION=18000;
 static float ease(float t){t=Math.max(0,Math.min(1,t));return t*t*(3-2*t);}
 static float scale(long age){
  if(age<0||age>=DURATION)return 1;
  float t=age/1000f;
  if(t<5)return 1-.90f*ease(t/5);
  if(t<9)return .10f+.008f*(float)Math.sin((t-5)*3);
  if(t<10.4f)return .10f+1.28f*ease((t-9)/1.4f);
  if(t<11.6f)return 1.38f-.55f*ease((t-10.4f)/1.2f);
  if(t<13)return .83f+.25f*ease((t-11.6f)/1.4f);
  return 1.08f-.08f*ease((t-13)/5);
 }
 static float hop(long age){float t=age/1000f;return t>10.4f&&t<13?(float)Math.sin((t-10.4f)*6)*.025f*(1-ease((t-10.4f)/2.6f)):0;}
}
