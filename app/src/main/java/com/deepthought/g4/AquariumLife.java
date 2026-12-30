package com.deepthought.g4;
import java.util.*;
/** Foreground-time aquarium scheduling. No missed-feed debt or offline accrual. */
final class AquariumLife {
 final AquariumPlay play=new AquariumPlay();final AquariumPreview studioPreview=new AquariumPreview();boolean demoPlay;
 void requestPreview(int kind,long now){demoPlay=true;play.cancel();studioPreview.request(kind,now);}
 int advancePreview(LifeEngine life,long now,boolean visible){int action=studioPreview.tick(now,visible);long held=studioPreview.heldMillis;if(held>0){if(play.active())play.started+=held;if(feedAt>=0)feedAt+=held;started+=held;}if(action!=0){if(action==AquariumPreview.FEED){preview=true;feeding=true;feedAt=now;}else{preview=false;play.preview(action,now);}life.memory.setProperty("aquarium.preview.last",studioPreview.summary(now));}return action;}

 int updatePlay(LifeEngine life,long now,boolean owner,boolean quiet,boolean stranger){if(started<0){play.cancel();return 0;}if(studioPreview.pending())return 0;if(studioPreview.active==AquariumPreview.FEED&&now-studioPreview.started>=14000){studioPreview.complete(now);demoPlay=false;life.memory.setProperty("aquarium.preview.last",studioPreview.summary(now));}boolean blocked=(feedAt>=0&&now-feedAt<16000)||(stranger&&!demoPlay);int event=play.tick(now,blocked,owner&&!quiet&&(manual||now-started<=9000));if(event<0){if(!demoPlay)life.put("aquarium.play.completed",life.num("aquarium.play.completed",0)+1);else{studioPreview.complete(now);life.memory.setProperty("aquarium.preview.last",studioPreview.summary(now));demoPlay=false;play.demo=false;play.next=now+60000;}}return event;}
 boolean greet(float x,float y,long now){if(studioPreview.pending()||studioPreview.running())return false;boolean accepted=play.respond(x,y,now,feedAt>=0&&now-feedAt<16000);if(accepted)manual=true;return accepted;}

 long activeMs,lastTick=-1,nextVisit,started=-1,feedAt=-1,rippleAt=-10000;boolean manual,feeding,preview;
 static final long NO_MEAL=Long.MIN_VALUE,REST_MS=15*LifeEngine.MIN;
 long lastMealUptime=NO_MEAL;float swimOffset;boolean familyLoaded;int familyStage;long familyDays, familyWall=-1, familyDay=-1, familyPending;float touchX=.5f,touchY=.5f;long touchAt=-10000,lastContact=-10000;
 AquariumLife(long now,Random r){nextVisit=now+(12+r.nextInt(9))*LifeEngine.MIN;}
 void observe(LifeEngine life,long now,boolean running){
  if(running&&lastTick>=0){long dt=now-lastTick;if(dt>0&&dt<=250)activeMs+=dt;}
  lastTick=running?now:-1;
 }
 void observe(LifeEngine life,long now,long wall,boolean running){
  long delta=running&&lastTick>=0?now-lastTick:0;observe(life,now,running);
  if(!familyLoaded){familyLoaded=true;familyDays=AquariumFamily.days(life);familyStage=AquariumFamily.stageFor(familyDays);}
  long day=life.localDay(wall);if(familyWall>=0&&(day!=familyDay||!running))flushFamily(life);familyDay=day;
  if(running&&delta>0&&delta<=250){
   familyWall=wall;familyPending+=delta;
   if(familyPending>=1000)flushFamily(life);
  }
 }
 void flushFamily(LifeEngine life){if(familyPending>0){AquariumFamily.credit(life,familyWall,familyPending);familyPending=0;familyDays=AquariumFamily.days(life);familyStage=AquariumFamily.stageFor(familyDays);}}
 int slot(LifeEngine life,long wall){
  if(life.num("aquarium.feedingEnabled",1)==0)return -1;Calendar c=Calendar.getInstance();c.setTimeInMillis(wall);int weekday=c.get(Calendar.DAY_OF_WEEK)-1,minute=c.get(Calendar.HOUR_OF_DAY)*60+c.get(Calendar.MINUTE);
  if((life.num("aquarium.workDays",62)&(1L<<weekday))==0||minute<life.num("aquarium.workStart",420)||minute>=life.num("aquarium.workEnd",960))return -1;
  int second=(int)life.num("aquarium.feedMinute1",780),first=(int)life.num("aquarium.feedMinute0",540);return minute>=second?1:minute>=first?0:-1;
 }
 long fedMask(LifeEngine life,long wall){long day=SurpriseEngine.day(wall);if(life.num("aquarium.slotDay",-1)==day)return life.num("aquarium.slotMask",0);if(life.num("aquarium.feedDay",-1)!=day)return 0;if(life.num("aquarium.feedCount",0)>=2)return 3;if(life.num("aquarium.feedCount",0)==0)return 0;Calendar c=Calendar.getInstance();c.setTimeInMillis(life.num("aquarium.lastFeed",0));return c.get(Calendar.HOUR_OF_DAY)*60+c.get(Calendar.MINUTE)<life.num("aquarium.feedMinute1",780)?1:2;}
 boolean shouldVisit(LifeEngine life,long now,long wall,boolean busy,boolean owner,boolean casual){return started<0&&!busy&&(canFeed(life,wall)||(casual&&owner&&now>=nextVisit));}
 boolean canFeed(LifeEngine life,long wall){
  int slot=slot(life,wall);if(slot<0||(fedMask(life,wall)&(1L<<slot))!=0)return false;
  long day=SurpriseEngine.day(wall);if(life.num("aquarium.feedDay",-1)==day&&life.num("aquarium.feedCount",0)>=2)return false;
  long last=life.num("aquarium.lastFeed",0);return last==0||wall-last>=120*LifeEngine.MIN;
 }
 long nextFeeding(LifeEngine life,long wall){
  if(life.num("aquarium.feedingEnabled",1)==0)return -1;
  Calendar day=Calendar.getInstance();day.setTimeInMillis(wall);day.set(Calendar.HOUR_OF_DAY,0);day.set(Calendar.MINUTE,0);day.set(Calendar.SECOND,0);day.set(Calendar.MILLISECOND,0);
  long earliest=Long.MAX_VALUE,last=life.num("aquarium.lastFeed",0);int workStart=(int)life.num("aquarium.workStart",420),workEnd=(int)life.num("aquarium.workEnd",960),second=(int)life.num("aquarium.feedMinute1",780),first=(int)life.num("aquarium.feedMinute0",540);
  for(int d=0;d<8;d++,day.add(Calendar.DAY_OF_YEAR,1)){
   int weekday=day.get(Calendar.DAY_OF_WEEK)-1;if((life.num("aquarium.workDays",62)&(1L<<weekday))==0)continue;
   boolean today=SurpriseEngine.day(day.getTimeInMillis())==SurpriseEngine.day(wall);
   if(today&&life.num("aquarium.feedDay",-1)==SurpriseEngine.day(wall)&&life.num("aquarium.feedCount",0)>=2)continue;
   long mask=today?fedMask(life,wall):0;
   for(int i=0;i<2;i++){if((mask&(1L<<i))!=0)continue;int minute=Math.max(workStart,i==0?first:second),end=Math.min(workEnd,i==0?second:workEnd);if(minute<0||end>1440||end<=minute)continue;
    Calendar start=(Calendar)day.clone(),finish=(Calendar)day.clone();start.add(Calendar.MINUTE,minute);finish.add(Calendar.MINUTE,end);
    long candidate=Math.max(wall,start.getTimeInMillis());if(last>0)candidate=Math.max(candidate,last+120*LifeEngine.MIN);
    if(candidate<finish.getTimeInMillis())earliest=Math.min(earliest,candidate);
   }
  }return earliest==Long.MAX_VALUE?-1:earliest;
 }
 String feedingStatus(LifeEngine life,long wall,long now,boolean quiet,boolean foreground,boolean occupied){
  int current=slot(life,wall);long mask=fedMask(life,wall);
  Calendar clock=Calendar.getInstance();clock.setTimeInMillis(wall);int minute=clock.get(Calendar.HOUR_OF_DAY)*60+clock.get(Calendar.MINUTE);
  String morning=(mask&1)!=0?"Started":minute>=(int)life.num("aquarium.feedMinute1",780)?"Not fed in morning slot":"Not yet";
  String afternoon=(mask&2)!=0?"Started":minute>=(int)life.num("aquarium.workEnd",960)?"Not fed in afternoon slot":"Not yet";
  boolean workToday=(life.num("aquarium.workDays",62)&(1L<<(clock.get(Calendar.DAY_OF_WEEK)-1)))!=0;if(!workToday){if((mask&1)==0)morning="Not scheduled";if((mask&2)==0)afternoon="Not scheduled";}
  String state;
  if(life.num("aquarium.feedingEnabled",1)==0)state="Feeding paused";
  else if(started>=0&&(preview||studioPreview.pending()||studioPreview.running()))state="Studio preview; meal records unchanged";
  else if(started>=0&&feedAt>=0&&now-feedAt<14000)state="Feeding now";
  else if(canFeed(life,wall))state=!foreground?"Due; app must be open":quiet?"Due; waiting for quiet mode to end":occupied?"Due; waiting for an idle moment":"Due; ready for next idle moment";
  else if(current>=0&&(mask&(1L<<current))==0)state="Waiting for safe spacing between meals";
  else state="Waiting for next scheduled feeding";
  long next=nextFeeding(life,wall);String nextText=next<0?"Paused or no eligible slot":next<=wall?"Due now":new java.text.SimpleDateFormat("EEE h:mm a",java.util.Locale.US).format(new Date(next));
  return "Meals today — "+new java.text.SimpleDateFormat("h:mm a",java.util.Locale.US).format(mealClock(wall,(int)life.num("aquarium.feedMinute0",540)))+": "+morning+"; "+new java.text.SimpleDateFormat("h:mm a",java.util.Locale.US).format(mealClock(wall,(int)life.num("aquarium.feedMinute1",780)))+": "+afternoon+"\n"+state+"\nNext feeding: "+nextText+" (phone local time; app running)\nA meal is recorded when the real feeding starts.";
 }
 Date mealClock(long wall,int minute){Calendar c=Calendar.getInstance();c.setTimeInMillis(wall);c.set(Calendar.HOUR_OF_DAY,0);c.set(Calendar.MINUTE,0);c.set(Calendar.SECOND,0);c.set(Calendar.MILLISECOND,0);c.add(Calendar.MINUTE,minute);return c.getTime();}

 boolean due(long now,boolean busy,boolean owner){return started<0&&!busy&&owner&&now>=nextVisit;}
 void start(LifeEngine life,long now,long wall,boolean manual,boolean preview){
  studioPreview.reset();play.enter(now);demoPlay=false;familyLoaded=true;familyDays=AquariumFamily.days(life);familyStage=AquariumFamily.stageFor(familyDays);this.manual=manual;this.preview=preview;started=now;feedAt=-1;feeding=false;
  // Scene age controls animation choreography; wall time gives a different swimming phase
  // on subsequent visits without depending on a continually running simulation.
  swimOffset=((wall%86400000L+86400000L)%86400000L)/1000f;
  long meal=life.num("aquarium.lastFeed",0),age=wall-meal;
  lastMealUptime=meal>0&&age>=0&&age<REST_MS?now-age:NO_MEAL;nextVisit=now+(long)Math.max(20*LifeEngine.MIN,Math.min(90*LifeEngine.MIN,35*LifeEngine.MIN/life.behaviorWeight(109)));
  if(!preview){life.beginBehavior(109,wall);life.put("aquarium.visits",life.num("aquarium.visits",0)+1);}
 }
 boolean tick(LifeEngine life,long now,long wall,boolean paused){
  if(started<0)return false;
  if(paused){stop(life,now);return false;}
  if(!manual&&now-started>=sceneMillis()){stop(life,now);return false;}
  if(feeding&&now-feedAt>=12000)feeding=false;
  if(!demoPlay&&!feeding&&now-started>=2000&&(manual||preview||now-started<=5000)&&((preview&&feedAt<0)||(!preview&&canFeed(life,wall)))){
   feeding=true;feedAt=now;
   if(!preview){int slot=slot(life,wall);long mask=fedMask(life,wall)|(1L<<slot);long day=SurpriseEngine.day(wall);life.put("aquarium.slotDay",day);life.put("aquarium.slotMask",mask);if(life.num("aquarium.feedDay",-1)!=day){life.put("aquarium.feedDay",day);life.put("aquarium.feedCount",0);}
    life.put("aquarium.feedCount",life.num("aquarium.feedCount",0)+1);life.put("aquarium.lastFeed",wall);lastMealUptime=now;life.remember("Shared a quiet aquarium visit",wall);life.memory.remove("aquarium.feedNote");}
   return true;
  }
  return false;
 }
 void stop(LifeEngine life,long now){studioPreview.cancel(now,"tank closed");if(studioPreview.last!=0)life.memory.setProperty("aquarium.preview.last",studioPreview.summary(now));play.cancel();demoPlay=false;if(started>=0){started=-1;feeding=false;nextVisit=Math.max(nextVisit,now+20*LifeEngine.MIN);}flush(life);touchAt=lastContact=-10000;}
 void flush(LifeEngine life){flushFamily(life);life.put("aquarium.activeMs",life.num("aquarium.activeMs",0)+activeMs);activeMs=0;}
 void tap(float x,float y,long now){touchX=Math.max(.05f,Math.min(.95f,x));touchY=Math.max(.08f,Math.min(.9f,y));if(now-lastContact>700)touchAt=now;lastContact=rippleAt=now;}
 static float turn(float velocity,float gain){return Math.max(-1f,Math.min(1f,velocity*gain));}
 void pose(float t,int i,float attraction,float targetX,float targetY,float[] out){pose(t,i,attraction,targetX,targetY,0,out);}
 void pose(float t,int i,float attraction,float targetX,float targetY,float rest,float[] out){
  fish(t,i,attraction,targetX,targetY,out);
  if(i<2){
   // A slow angelfish pair glides in soft arcs and small linked turns.
   float phase=t*.095f+i*(familyStage>=1?.30f:4.6f),drift=(float)Math.cos(t*.21f+i*1.3f);
   float vx=.27f*.095f*(float)Math.cos(phase)+.05f*.21f*drift;
   float x=.50f+.27f*(float)Math.sin(phase)+.05f*(float)Math.sin(t*.21f+i*1.3f);
   float y=.405f+(i==0?-.07f:.08f)+.04f*(float)Math.sin(t*.165f+i*1.2f)+.015f*(float)Math.sin(t*.43f+i);
   float facing=turn(vx,26f);
   // The bold angelfish leads the pair and reaches food first; the shy one trails and holds back.
   float lead=i==0?1.12f:.88f,reachHabit=i==0?1.12f:.70f;
   x=.50f+(x-.50f)*lead;y=.405f+(y-.405f)*lead;
   if(familyStage>=2&&familyStage<=5){x=.20f+(i==0?-.055f:.075f)+.03f*(float)Math.sin(t*.22f+i);y=.52f+(i==0?-.09f:.08f);facing=familyStage>=2&&familyStage<=4?(i==0?1:-1):(float)Math.cos(t*.095f+i*.30f);if(familyStage==2)x+=(i==0?1:-1)*.025f*(.5f+.5f*(float)Math.sin(t*.45f));}
   // When the fry are free-swimming, the shy parent stays beside their growing
   // school while the bolder one patrols and can still approach a meal.
   if(familyStage==5){x+=.30f*AquariumFamily.growth(familyDays);if(i==1)y=.62f+.018f*(float)Math.sin(t*.23f);facing=i==1?-1:facing;}
   boolean guard=((familyStage==3||familyStage==4)&&i==0)||(familyStage==5&&i==1);
   float approach=guard?0:Math.min(familyStage==5?.65f:1f,attraction*reachHabit);out[0]=x+(targetX-x)*approach*.58f;out[1]=y+(targetY-y)*approach*.62f;out[2]=.65f+.14f*(float)Math.sin(t*.09f+i*.4f);out[3]=facing;
  }else if(i==4){
   // A corydoras makes short darts along the sand, then rests.
   float swing=(float)Math.sin(t*.043f),x=.50f+.33f*(float)Math.sin(t*.11f+.8f*swing)+.05f*(float)Math.sin(t*.31f+1.7f);
   float vx=.33f*(.11f+.8f*.043f*(float)Math.cos(t*.043f))*(float)Math.cos(t*.11f+.8f*swing)+.05f*.31f*(float)Math.cos(t*.31f+1.7f);
   out[0]=x+(targetX-x)*attraction*.45f;out[1]=.835f+.02f*(float)Math.sin(t*.33f+.3f)+.012f*(float)Math.sin(t*.31f+.7f)+(targetY-.835f)*attraction*.5f;out[2]=.72f+.09f*(float)Math.sin(t*.07f+1.1f);out[3]=turn(vx,15f);
  }
  // After a real meal, each species rests in its own preferred zone. Guarding
  // parents stay by the leaf. A tap can still attract them.
  float settle=Math.max(0,Math.min(1,rest))*(1-Math.min(1,attraction));
  if(settle>0){
   boolean guarding=i<2&&familyStage>=2&&familyStage<=5;
   float strength=settle*(i==4?.82f:i<2?.57f:.23f);
   float rx=guarding?(.20f+(i==0?-.055f:.075f)+(familyStage==5?.30f*AquariumFamily.growth(familyDays):0)):i==0?.43f:i==1?.61f:i==4?.68f:.50f+(i-3)*.05f;
   float ry=guarding?(i==0?.43f:familyStage==5?.62f:.60f):i==0?.49f:i==1?.57f:i==4?.85f:.52f;
   out[0]+=(rx-out[0])*strength;out[1]+=(ry-out[1])*strength;
  }
 }
 long sceneMillis(){return feedAt>=0&&!preview?36000:20000;}
 float swimTime(long now){return swimOffset+Math.max(0,now-started)/1000f;}
 float sated(long now){
  if(lastMealUptime==NO_MEAL)return 0;long age=now-lastMealUptime;
  if(age<12000||age>=REST_MS)return 0;
  return HandMotion.ease((age-12000)/10000f)*HandMotion.ease((REST_MS-age)/90000f);
 }
 static float appetite(float feedSeconds,int fish){
  // The bold fish leads; the shy fish approaches the same meal a little later.
  float delay=fish==1?2f:fish==4?1.2f:0;
  return feedSeconds>=3+delay&&feedSeconds<12?HandMotion.ease((feedSeconds-3-delay)/1.5f)*HandMotion.ease((12-feedSeconds)/2):0;
 }
 float fade(long now){if(started<0)return 0;return HandMotion.ease((now-started)/1400f)*(manual?1:HandMotion.ease((sceneMillis()-(now-started))/1800f));}
 float feed(long now){return feedAt<0?-1:(now-feedAt)/1000f;}
 static void fish(float t,int i,float attraction,float targetX,float targetY,float[] out){
  float x,y,z,facing;
  if(i==2||i==3){
   // Two neon tetras keep a loose school around one drifting centre.
   float sway=(float)Math.sin(t*.047f),centerX=.50f+.30f*(float)Math.sin(t*.125f+.65f*sway),centerY=.47f+.085f*(float)Math.sin(t*.073f+1.1f);
   float own=(i==2?-.045f:.050f),weave=(float)Math.sin(t*.43f+i*1.9f);
   float vx=.30f*(.125f+.65f*.047f*(float)Math.cos(t*.047f))*(float)Math.cos(t*.125f+.65f*sway)-own*.19f*(float)Math.sin(t*.19f+i*.35f)+.022f*.43f*(float)Math.cos(t*.43f+i*1.9f);
   x=centerX+own*(float)Math.cos(t*.19f+i*.35f)+.022f*weave;y=centerY+(i==2?-.030f:.028f)+.020f*(float)Math.sin(t*.25f+i*1.7f);
   z=.50f+.22f*(float)Math.sin(t*.058f+i*.42f+.9f)+.06f*(float)Math.sin(t*.17f+i*.8f);facing=turn(vx,14f);
  }else if(i==4){
   float swing=(float)Math.sin(t*.043f);
   float vx=.33f*(.11f+.8f*.043f*(float)Math.cos(t*.043f))*(float)Math.cos(t*.11f+.8f*swing)+.05f*.31f*(float)Math.cos(t*.31f+1.7f);
   x=.50f+.33f*(float)Math.sin(t*.11f+.8f*swing)+.05f*(float)Math.sin(t*.31f+1.7f);y=.835f+.02f*(float)Math.sin(t*.33f+.3f)+.012f*(float)Math.sin(t*.31f+.7f);
   z=.72f+.09f*(float)Math.sin(t*.07f+1.1f);facing=turn(vx,15f);
  }else{
   // The lone swimmer and the angelfish base path: broad lazy figure curves.
   float vx=.37f*.105f*(float)Math.cos(t*.105f+i*.9f+1.3f)+.06f*.27f*(float)Math.cos(t*.27f+i*1.4f+.5f);
   x=.5f+.37f*(float)Math.sin(t*.105f+i*.9f+1.3f)+.06f*(float)Math.sin(t*.27f+i*1.4f+.5f);
   y=.50f+(i==0?-.09f:i==1?.06f:.02f)+.14f*(float)Math.sin(t*.071f+i*1.1f+.4f)+.04f*(float)Math.sin(t*.21f+i*2f);
   z=.55f+.28f*(float)Math.sin(t*.052f+i*.6f+2.2f)+.07f*(float)Math.sin(t*.13f+i);facing=turn(vx,16f);
  }
  out[0]=x+(targetX-x)*attraction*.65f;out[1]=y+(targetY-y)*attraction*.55f;out[2]=z;out[3]=facing;
 }
}
