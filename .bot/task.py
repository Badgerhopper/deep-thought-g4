def rep(path,old,new):
    s=open(path).read()
    assert s.count(old)==1,(path,old[:50],s.count(old))
    open(path,'w').write(s.replace(old,new))
src='app/src/main/java/com/deepthought/g4/'

open(src+'AquariumFamily.java','w').write('''package com.deepthought.g4;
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
  long active=life.num("aquarium.family.dayMs",0)+elapsed;int count=(int)life.num("aquarium.family.dayCount",0),before=stage(life);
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
''')

rep(src+'AquariumLife.java','life.put("aquarium.lastFeed",wall);life.remember("Shared a quiet aquarium visit",wall);','life.put("aquarium.lastFeed",wall);life.remember("Shared a quiet aquarium visit",wall);life.memory.setProperty("aquarium.feedNote","The bold angelfish reached the food first");')
rep(src+'AquariumLife.java','''   float facing=turn(vx,26f);
   if(familyStage>=2&&familyStage<=5){x=.20f+(i==0?-.055f:.075f)+.03f*(float)Math.sin(t*.22f+i);y=.52f+(i==0?-.09f:.08f);facing=familyStage>=2&&familyStage<=4?(i==0?1:-1):(float)Math.cos(t*.095f+i*.30f);if(familyStage==2)x+=(i==0?1:-1)*.025f*(.5f+.5f*(float)Math.sin(t*.45f));}
   float approach=(familyStage==3||familyStage==4)&&i==0?0:attraction;out[0]=x+(targetX-x)*approach*.58f;out[1]=y+(targetY-y)*approach*.62f;out[2]=.65f+.14f*(float)Math.sin(t*.09f+i*.4f);out[3]=facing;''','''   float facing=turn(vx,26f);
   // The bold angelfish leads the pair and reaches food first; the shy one trails and holds back.
   float lead=i==0?1.12f:.88f,reachHabit=i==0?1.12f:.70f;
   x=.50f+(x-.50f)*lead;y=.405f+(y-.405f)*lead;
   if(familyStage>=2&&familyStage<=5){x=.20f+(i==0?-.055f:.075f)+.03f*(float)Math.sin(t*.22f+i);y=.52f+(i==0?-.09f:.08f);facing=familyStage>=2&&familyStage<=4?(i==0?1:-1):(float)Math.cos(t*.095f+i*.30f);if(familyStage==2)x+=(i==0?1:-1)*.025f*(.5f+.5f*(float)Math.sin(t*.45f));}
   float approach=(familyStage==3||familyStage==4)&&i==0?0:Math.min(1f,attraction*reachHabit);out[0]=x+(targetX-x)*approach*.58f;out[1]=y+(targetY-y)*approach*.62f;out[2]=.65f+.14f*(float)Math.sin(t*.09f+i*.4f);out[3]=facing;''')

rep(src+'WorldArt.java',' WorldArt(){\n  prepareAtlas();\n  int[][] colors=',' WorldArt(){\n  int[][] colors=')
rep(src+'WorldArt.java','if(frames==null){species(freshwater,c,x,y,size,facing,kind,t,fade);return;}','if(frames==null){if(!atlasStarted)prepareAtlas();species(freshwater,c,x,y,size,facing,kind,t,fade);return;}')
rep(src+'WorldArt.java','float targetX=followX+(.48f-followX)*eating,targetY=followY+(.20f-followY)*eating;','float sated=feed>=12&&feed<900?HandMotion.ease((feed-12)/25f)*HandMotion.ease((900-feed)/90f):0;\n  float targetX=followX+(.48f-followX)*eating+(.50f-followX)*sated*.5f,targetY=followY+(.20f-followY)*eating+(.38f-followY)*sated*.7f;')
s=open(src+'WorldArt.java').read()
i=s.index('tank.pose(t,i,');j=s.find(',targetX,targetY,fishPos);',i)
if j<0:j=s.find(',targetX,targetY,fishPose);',i)
assert j>i,('pose call',i)
s=s[:i]+'tank.pose(t,i,Math.max(touch*.65f,Math.max(eating,sated*.16f))'+s[j:]
open(src+'WorldArt.java','w').write(s)

rep(src+'ShowAndTell.java',' long lastSample=-10000,darkSince=-1,lastPeek=-30000,lastColorAt=-30000;\n boolean darkReady;int candidate=NONE,streak;',' long lastSample=-10000,darkSince=-1,lastPeek=-30000,lastColorAt=-30000;\n long coverStart=-1,firstCoverAt=-30000;int covers;\n boolean darkReady;int candidate=NONE,streak;')
rep(src+'ShowAndTell.java','void reset(){lastSample=-10000;darkSince=-1;darkReady=false;lastPeek=-30000;lastColorAt=-30000;candidate=NONE;streak=0;}','void reset(){lastSample=-10000;darkSince=-1;darkReady=false;lastPeek=-30000;lastColorAt=-30000;candidate=NONE;streak=0;coverStart=-1;firstCoverAt=-30000;covers=0;}')
rep(src+'ShowAndTell.java','void interrupt(){lastSample=-10000;darkSince=-1;darkReady=false;clearColor();}','void interrupt(){lastSample=-10000;darkSince=-1;darkReady=false;coverStart=-1;covers=0;clearColor();}')
rep(src+'ShowAndTell.java','if(gap<0||gap>8000){darkSince=-1;darkReady=false;clearColor();}','if(gap<0||gap>8000){darkSince=-1;darkReady=false;coverStart=-1;covers=0;clearColor();}')
rep(src+'ShowAndTell.java','if(darkSince<0)darkSince=now;if(now-darkSince>=1500)darkReady=true;clearColor();return NONE;','if(darkSince<0){darkSince=now;if(now-firstCoverAt>30000)covers=0;}if(now-darkSince>=1500)darkReady=true;clearColor();return NONE;')
rep(src+'ShowAndTell.java','if(darkReady&&darkSince>=0&&now-darkSince<=9000&&now-lastPeek>12000){darkReady=false;darkSince=-1;lastPeek=now;clearColor();return PEEKABOO;}','if(darkReady&&darkSince>=0&&now-darkSince<=9000&&now-lastPeek>12000){darkReady=false;darkSince=-1;lastPeek=now;covers=0;clearColor();return PEEKABOO;}')
rep(src+'ShowAndTell.java','''  // A short cover must not accumulate across separate bright intervals.
  darkReady=false;darkSince=-1;''','''  // A short cover must not accumulate across separate bright intervals. Two covers in a row can play peekaboo.
  if(darkSince>=0){long held=now-darkSince;if(held>=400){if(now-firstCoverAt>30000){firstCoverAt=now;covers=1;}else covers++;if(covers>=2){covers=0;darkReady=false;darkSince=-1;if(now-lastPeek>12000){lastPeek=now;clearColor();return PEEKABOO;}}}}
  darkReady=false;darkSince=-1;''')

rep('tools/test_v30_sensor_regression.py','''  check(sample(s,dark,10000)==0,"dark entry");
  check(sample(s,light,10400)==0,"short cover not peek");
  check(sample(s,dark,11600)==0,"new cover independent");
  check(sample(s,light,12000)==0,"second short cover not peek");
  check(sample(s,dark,13000)==0,"long cover begins");''','''  check(sample(s,dark,10000)==0,"dark entry");
  check(sample(s,light,10400)==0,"first short cover");
  check(sample(s,dark,11600)==0,"new cover");
  check(sample(s,light,12000)==ShowAndTell.PEEKABOO,"two short covers play peekaboo");
  check(sample(s,light,12400)==0,"peekaboo once");
  s.reset();
  check(sample(s,dark,13000)==0,"long cover begins");''')

rep('tests/com/deepthought/g4/InteractiveRegression.java','''  for(int day=0;day<121;day++){
   family.put("aquarium.family.day",SurpriseEngine.day(at(day,9,0)));family.put("aquarium.family.dayMs",20*LifeEngine.MIN-250);
   AquariumFamily.observe(family,at(day,9,0),250);long count=family.num("aquarium.family.days",0);AquariumFamily.observe(family,at(day,10,0),250);check(count==day+1&&family.num("aquarium.family.days",0)==count,"one family day after actual use");
   if(day==18)check(AquariumFamily.stage(family)==0,"no rushed pairing");if(day==19)check(AquariumFamily.stage(family)==1,"pairing after weeks");if(day==59)check(AquariumFamily.stage(family)==3,"eggs after months");if(day==67)check(AquariumFamily.stage(family)==5,"free swimming babies");if(day==89)check(AquariumFamily.stage(family)==6,"gradual juvenile growth");
   family=new LifeEngine(0,new Random(1),family.save());check(AquariumFamily.stage(family)==AquariumFamily.stageFor(day+1),"family restores");
  }check(AquariumFamily.stage(family)==7,"bounded grown family");AquariumFamily.observe(family,at(0,9,0),250);check(family.num("aquarium.family.days",0)==121,"clock rollback cannot fast forward family");''','''  for(int day=0;day<36;day++){
   family.put("aquarium.family.day",SurpriseEngine.day(at(day,9,0)));family.put("aquarium.family.dayMs",AquariumFamily.DAY_MS-250);
   AquariumFamily.observe(family,at(day,9,0),250);long count=family.num("aquarium.family.days",0);AquariumFamily.observe(family,at(day,10,0),250);check(count==day*3+1&&family.num("aquarium.family.days",0)==count,"one family day after actual use");
   family.put("aquarium.family.dayMs",AquariumFamily.DAY_MS-250);AquariumFamily.observe(family,at(day,11,0),250);family.put("aquarium.family.dayMs",AquariumFamily.DAY_MS-250);AquariumFamily.observe(family,at(day,12,0),250);family.put("aquarium.family.dayMs",AquariumFamily.DAY_MS-250);AquariumFamily.observe(family,at(day,13,0),250);check(family.num("aquarium.family.days",0)==day*3+3,"at most three family days per local day");
   if(day==0)check(AquariumFamily.stage(family)==0,"no rushed pairing");if(day==1)check(AquariumFamily.stage(family)==1,"pairing after two active tank days");if(day==5)check(AquariumFamily.stage(family)==2,"leaf chosen at eighteen days");if(day==11)check(AquariumFamily.stage(family)==3,"eggs at thirty-six days");if(day==12)check(AquariumFamily.stage(family)==4,"hatch at thirty-nine days");if(day==14)check(AquariumFamily.stage(family)==5,"free swimming babies at forty-four days");if(day==21)check(AquariumFamily.stage(family)==6,"gradual juvenile growth");
   family=new LifeEngine(0,new Random(1),family.save());check(AquariumFamily.stage(family)==AquariumFamily.stageFor((day+1)*3),"family restores");
  }check(AquariumFamily.stage(family)==7,"bounded grown family");long total=family.num("aquarium.family.days",0);AquariumFamily.observe(family,at(0,9,0),250);check(family.num("aquarium.family.days",0)==total,"clock rollback cannot fast forward family");''')
rep('tests/com/deepthought/g4/InteractiveRegression.java','''  batched.put("aquarium.family.day",SurpriseEngine.day(w));batched.put("aquarium.family.dayMs",20*LifeEngine.MIN-1000);batched.put("aquarium.family.days",67);
  tank.observe(batched,0,w,true);for(int i=1;i<=9;i++)tank.observe(batched,i*100,w+i*100,true);
  check(batched.num("aquarium.family.days",0)==67,"no early day credit or per-frame writes");
  tank.observe(batched,1000,w+1000,true);check(tank.familyStage==5&&tank.familyDays==68,"batched real frames hatch babies");
  tank.observe(batched,2000000,w+2000000,true);tank.flush(batched);check(batched.num("aquarium.family.days",0)==68,"no long-gap growth");
  float size=0;for(int day=68;day<=150;day++){float next=AquariumFamily.juvenileSize(day,AquariumFamily.stageFor(day));check(next>=size&&next<=.047f,"gradual bounded growth");size=next;}''','''  batched.put("aquarium.family.day",SurpriseEngine.day(w));batched.put("aquarium.family.dayMs",AquariumFamily.DAY_MS-950);batched.put("aquarium.family.dayCount",2);batched.put("aquarium.family.days",43);
  tank.observe(batched,0,w,true);for(int i=1;i<=8;i++)tank.observe(batched,i*100,w+i*100,true);
  check(batched.num("aquarium.family.days",0)==43,"no early day credit or per-frame writes");
  tank.observe(batched,1000,w+1000,true);check(tank.familyStage==5&&tank.familyDays==44,"batched real frames hatch babies");
  tank.observe(batched,2000000,w+2000000,true);tank.flush(batched);check(batched.num("aquarium.family.days",0)==44,"no long-gap growth");
  float size=0;for(int day=44;day<=150;day++){float next=AquariumFamily.juvenileSize(day,AquariumFamily.stageFor(day));check(next>=size&&next<=.047f,"gradual bounded growth");size=next;}''')

rep('tools/test_interactive_world.py','WorldArt art=new WorldArt();for(int i=0;i<500&&WorldArt.atlas==null;i++)Thread.sleep(10);if(WorldArt.atlas==null)throw new AssertionError("atlas unavailable");int bitmaps=Bitmap.created;','WorldArt art=new WorldArt();if(WorldArt.atlas!=null)throw new AssertionError("atlas must start lazily");WorldArt.prepareAtlas();for(int i=0;i<500&&WorldArt.atlas==null;i++)Thread.sleep(10);if(WorldArt.atlas==null)throw new AssertionError("atlas unavailable");int bitmaps=Bitmap.created;')

rep('.github/workflows/android.yml','    branches: [build/v30-personality-aquarium]','    branches: [build/v31-polish]')
rep('.github/workflows/android.yml','$tag = "g4-v$version-life-review-$($env:GITHUB_SHA.Substring(0,7))"','$tag = "g4-v$version-life-polish-$($env:GITHUB_SHA.Substring(0,7))"')
rep('.github/workflows/android.yml','$apk = "DeepThought-G4-v$version-Personality-Aquarium-Review.apk"','$apk = "DeepThought-G4-v$version-Life-Polish-Review.apk"')
rep('.github/workflows/android.yml','- Personality and Aquarium Review','- Life Polish Review')
rep('.github/workflows/android.yml','          V30 life review: enduring moods, natural eye-only behavior, fewer props, dry context-aware remarks, real fish-family milestones and visible growth, full-screen layered aquarium and cached species artwork. Includes prior camera responsiveness fixes, all enrollment and progress data preserved.','          V31 life polish: soft aquarium fish habits, feeding then rest, earlier family milestones with up to three family days per day, lazy fish art cache, two-cover peekaboo play, and earlier personality and camera review fixes. All enrollment and progress data preserved.')
print('batch 3 patched')
