package com.deepthought.g4;
/** Continuing virtual family. One credit per genuinely observed foreground day, no offline debt. */
final class AquariumFamily {
 static final long DAY_MS=20*LifeEngine.MIN;
 // V30's original, deliberately slow life cycle. The array is the single timeline for art and voice.
 private static final int[] DAYS={0,20,45,60,63,68,90,120,150};
 private static final int[] FAST_DAYS={0,5,18,36,39,44,66,96,119};
 static int stageFor(long days){for(int i=7;i>0;i--)if(days>=DAYS[i])return i;return 0;}
 // Keep both stage and within-stage growth visible at upgrade from V31's faster credit system.
 static long migrateFastDays(long credits){
  credits=Math.max(0,credits);
  for(int i=0;i<FAST_DAYS.length-1;i++)if(credits<FAST_DAYS[i+1])
   return DAYS[i]+(credits-FAST_DAYS[i])*(DAYS[i+1]-DAYS[i])/(FAST_DAYS[i+1]-FAST_DAYS[i]);
  return Math.max(150,credits-119+150);
 }
 static void ensureTimeline(LifeEngine life){
  if(life.num("aquarium.family.timeline",0)>=2)return;
  // dayCount is V31-only; V30 saves have one credit and must not be reinterpreted as fast credits.
  if(life.memory.getProperty("aquarium.family.dayCount")!=null){
   long old=Math.max(0,life.num("aquarium.family.days",0));
   life.put("aquarium.family.days",migrateFastDays(old));
   long day=life.num("aquarium.family.day",-1),last=life.num("aquarium.family.lastDay",-1);
   // Once any credit was earned today, do not grant a second one when upgrading.
   long partial=life.num("aquarium.family.dayMs",0);
   life.put("aquarium.family.dayMs",day==last&&day>=0?DAY_MS:Math.max(0,Math.min(DAY_MS-1,partial)));
   // V31 left the old announcement thresholds in its code. Preserve already-announced
   // milestones, but never mark an unachieved stage as announced.
   long announced=life.num("alive31.familyMention",0);
   life.put("alive31.familyMention",Math.max(0,Math.min(stageFor(migrateFastDays(old)),announced)));
  }
  life.memory.remove("aquarium.family.dayCount");life.put("aquarium.family.timeline",2);
 }
 static long days(LifeEngine life){ensureTimeline(life);return Math.max(0,life.num("aquarium.family.days",0));}
 static int stage(LifeEngine life){return stageFor(days(life));}
 static void observe(LifeEngine life,long wall,long elapsed){if(elapsed>0&&elapsed<=250)credit(life,wall,elapsed);}
 static void credit(LifeEngine life,long wall,long elapsed){
  if(elapsed<=0||elapsed>2000)return;ensureTimeline(life);long day=life.localDay(wall);
  if(day<=life.num("aquarium.family.lastDay",-1))return;
  if(life.num("aquarium.family.day",-1)!=day){life.put("aquarium.family.day",day);life.put("aquarium.family.dayMs",0);}
  long active=Math.min(DAY_MS,Math.max(0,life.num("aquarium.family.dayMs",0))+elapsed);life.put("aquarium.family.dayMs",active);
  if(active<DAY_MS)return;
  long beforeDays=days(life);int before=stageFor(beforeDays);long newDays=beforeDays+1;
  life.put("aquarium.family.lastDay",day);life.put("aquarium.family.days",newDays);int after=stageFor(newDays);
  if(after!=before){String[] notes={"Settling into their little aquarium","The angelfish began staying together","The angelfish chose a broad leaf","The angelfish laid eggs on their leaf","Tiny movement appeared on the angelfish leaf","Two baby angelfish began swimming","The young angelfish grew their long fins","The angelfish family is growing up"};life.remember(notes[after],wall);}
 }
 static float juvenileSize(long days,int stage){
  if(stage<5)return 0;days=Math.max(days,DAYS[Math.min(7,stage)]);
  return .007f+.039f*Math.max(0,Math.min(1,(days-DAYS[5])/(float)(DAYS[8]-DAYS[5])));
 }
 static String summary(LifeEngine life){long days=days(life);String[] names={"settling in","staying together","tending a leaf","guarding eggs","tending newly hatched young","swimming with two babies","raising two juveniles","a family of four"};return "Angelfish: "+names[stageFor(days)]+"; family progress days "+days;}
}
