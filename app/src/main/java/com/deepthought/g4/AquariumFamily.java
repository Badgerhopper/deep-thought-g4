package com.deepthought.g4;
/** Continuing virtual family. One credit per genuinely observed foreground day, no offline debt. */
final class AquariumFamily {
 static final long DAY_MS=20*LifeEngine.MIN;
 // Moderate life-cycle pacing: one earned day per real local day, not an accelerated scene playlist.
 // The last value is full growth; all preceding entries are visible milestone boundaries.
 private static final int[] DAYS={0,7,15,25,28,33,50,75,90};
 private static final int[] SLOW_DAYS={0,20,45,60,63,68,90,120,150};
 private static final int[] FAST_DAYS={0,5,18,36,39,44,66,96,119};
 static final int TIMELINE=3;
 static int stageFor(long days){for(int i=7;i>0;i--)if(days>=DAYS[i])return i;return 0;}
 // Preserve the visible stage and relative progress toward the next milestone, rounding
 // toward progress but never skipping an unearned milestone. This applies to both earlier timelines.
 static long migrateDays(long credits,int[] previous){
  credits=Math.max(0,credits);
  for(int i=0;i<previous.length-1;i++)if(credits<previous[i+1]){
   long denominator=previous[i+1]-previous[i],numerator=(credits-previous[i])*(DAYS[i+1]-DAYS[i]);
   return Math.min(DAYS[i+1]-(i==7?0:1),DAYS[i]+(numerator+denominator-1)/denominator);
  }
  return credits-previous[8]+DAYS[8];
 }
 static void ensureTimeline(LifeEngine life){
  long version=life.num("aquarium.family.timeline",0);
  if(version>=TIMELINE)return;
  // dayCount belongs to Freebuff's V31 fast timeline. The initial V31 refinement
  // (timeline 2) and V30's older saves use the slow timeline.
  boolean fast=version<2&&life.memory.getProperty("aquarium.family.dayCount")!=null;
  long old=Math.max(0,life.num("aquarium.family.days",0));
  long migrated=migrateDays(old,fast?FAST_DAYS:SLOW_DAYS);
  life.put("aquarium.family.days",migrated);
  long day=life.num("aquarium.family.day",-1),last=life.num("aquarium.family.lastDay",-1);
  long partial=life.num("aquarium.family.dayMs",0);
  // A credited local day remains credited across any upgrade. Preserve partial active usage.
  life.put("aquarium.family.dayMs",day==last&&day>=0?DAY_MS:Math.max(0,Math.min(DAY_MS-1,partial)));
  long announced=life.num("alive31.familyMention",0);
  life.put("alive31.familyMention",Math.max(0,Math.min(stageFor(migrated),announced)));
  life.memory.remove("aquarium.family.dayCount");life.put("aquarium.family.timeline",TIMELINE);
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
  return .007f+.039f*growth(days);
 }
 static float growth(long days){return Math.max(0,Math.min(1,(days-DAYS[5])/(float)(DAYS[8]-DAYS[5])));}
 static String summary(LifeEngine life){long days=days(life);String[] names={"settling in","staying together","tending a leaf","guarding eggs","tending newly hatched young","swimming with two babies","raising two juveniles","a family of four"};return "Angelfish: "+names[stageFor(days)]+"; family progress days "+days;}
}
