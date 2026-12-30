package com.deepthought.g4;
/** Slow virtual-family story; advances on observed days, never by offline catch-up. */
final class AquariumFamily {
 static int stageFor(long days){return days>=120?7:days>=90?6:days>=68?5:days>=63?4:days>=60?3:days>=45?2:days>=20?1:0;}
 static int stage(LifeEngine life){return stageFor(Math.max(0,life.num("aquarium.family.days",0)));}
 static void observe(LifeEngine life,long wall,long elapsed){
  if(elapsed<=0||elapsed>250)return;credit(life,wall,elapsed);
 }
 // Caller batches only verified foreground intervals, never a wall-clock jump.
 static void credit(LifeEngine life,long wall,long elapsed){
  if(elapsed<=0||elapsed>2000)return;long day=life.localDay(wall);
  if(life.num("aquarium.family.day",-1)!=day){life.put("aquarium.family.day",day);life.put("aquarium.family.dayMs",0);}
  if(day<=life.num("aquarium.family.lastDay",-1))return;
  long active=life.num("aquarium.family.dayMs",0)+elapsed;life.put("aquarium.family.dayMs",active);
  if(active<20*LifeEngine.MIN)return;
  life.put("aquarium.family.lastDay",day);long days=life.num("aquarium.family.days",0)+1;int before=stage(life);life.put("aquarium.family.days",days);int after=stage(life);
  if(after!=before){String[] notes={"Settling into their little aquarium","The angelfish began staying together","The angelfish chose a broad leaf","The angelfish laid eggs on their leaf","Tiny movement appeared on the angelfish leaf","Two baby angelfish began swimming","The young angelfish grew their long fins","The angelfish family is growing up"};life.remember(notes[after],wall);}
 }
 // Continuous size across the stage boundaries; two surviving virtual young.
 static float juvenileSize(long days,int stage){
  if(stage<5)return 0;days=Math.max(days,stage==7?120:stage==6?90:68);
  return .007f+.039f*Math.max(0,Math.min(1,(days-68)/82f));
 }
 static String summary(LifeEngine life){String[] names={"settling in","staying together","tending a leaf","guarding eggs","tending newly hatched young","swimming with two babies","raising two juveniles","a family of four"};return "Angelfish: "+names[stage(life)]+"; shared aquarium days "+life.num("aquarium.family.days",0);}
}
