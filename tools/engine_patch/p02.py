rep(''' static float approach(float from,float to,float a){return from+(to-from)*Math.max(0,Math.min(1,a));}
''',''' static float approach(float from,float to,float a){return from+(to-from)*Math.max(0,Math.min(1,a));}
 float load27(String k,float fallback){String v=life.memory.getProperty("alive27."+k);if(v==null)return fallback;try{return clamp(Long.parseLong(v)/1000f);}catch(Exception e){return fallback;}}
 void put27(String k,float v){life.put("alive27."+k,Math.round(clamp(v)*1000));}
 static float clampTrait(float v){return Math.max(.2f,Math.min(.8f,v));}
 static float tf(float t){return .70f+.60f*t;}
 static float res(float t){return .70f+.60f*(1-t);}
 void ensureTraits(long now){
  if(traitsReady)return;
  long day=wallClock>0?SurpriseEngine.day(wallClock):0;
  if(day>0&&curiosity<0){
   long h=(day+37)*0x9E3779B97F4A7C15L;h^=h>>>29;h*=0xBF58476D1CE4E5B9L;h^=h>>>31;
   curiosity=clampTrait(.50f+((int)(h&15)-7)*.012f);
   sociability=clampTrait(.50f+((int)((h>>>4)&15)-7)*.012f);
   playfulness=clampTrait(.50f+((int)((h>>>8)&15)-7)*.012f);
   calm=clampTrait(.50f+((int)((h>>>12)&15)-7)*.012f);
   traitDay=day;traitsReady=true;
  }else if(curiosity<0){curiosity=sociability=playfulness=calm=.5f;}
 }
''')
