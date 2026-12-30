package com.deepthought.g4;
/** Slow virtual-family story; advances on observed days, never by offline catch-up. */
final class AquariumFamily {
 static int stageFor(long days){return days>=96?7:days>=66?6:days>=44?5:days>=39?4:days>=36?3:days>=18?2:days>=5?1:0;}
 static int stage(LifeEngine life){return stageFor(Math.max(0,life.num("aquarium.family.days",0)));}
 static void observe(LifeEngine life,long wall,long elapsed){
  if(elapsed<=0||elapsed>250)return;credit(life,wall,elapsed);
 }
 // Up to three family days per local day; each needs eight observed tank minutes.
 static final long DAY_MS=8*LifeEngine.MIN;static final int MAX_PER_DAY=3;
 static void credit(LifeEngine life,long wall,long elapsed){
  if(elapsed<=0||elapsed>2000)return;long day=life.localDay(wall);
  long lastDay=life.num("aquarium.family.lastDay",-1);if(day<lastDay)return;
  if(life.num("aquarium.family.day",-1)!=day){life.put("aquarium.family.day",day);life.put("aquarium.family.dayMs",0);life.put("aquarium.family.dayCount",0);}
  long active=life.num("aquarium.family.dayMs",0)+elapsed;int count=lastDay==day?(int)life.num("aquarium.family.dayCount",0):0,before=stage(life);
  while(active>=DAY_MS&&count<MAX_PER_DAY){active-=DAY_MS;count++;life.put("aquarium.family.days",life.num("aquarium.family.days",0)+1);}
  life.put("aquarium.family.dayMs",active);life.put("aquarium.family.dayCount",count);if(count>0)life.put("aquarium.family.lastDay",day);
  int after=stage(life);
  if(after!=before){String[] notes={"Settling into their little aquarium","The angelfish began staying together","The angelfish chose a broad leaf","The angelfish laid eggs on their leaf","Tiny movement appeared on the angelfish leaf","Two baby angelfish began swimming","The young angelfish grew their long fins","The angelfish family is growing up"};life.remember(notes[after],wall);}
 }
 // Continuous size across the stage boundaries; two surviving virtual young.
 static float juvenileSize(long days,int stage){
  if(stage<5)return 0;days=Math.max(days,stage==7?96:stage==6?66:44);
  return .007f+.039f*Math.max(0,Math.min(1,(days-44)/75f));
 }
 static String summary(LifeEngine life){String[] names={"settling in","staying together","tending a leaf","guarding eggs","tending newly hatched young","swimming with two babies","raising two juveniles","a family of four"};return "Angelfish: "+names[stage(life)]+"; shared aquarium days "+life.num("aquarium.family.days",0);}
}
