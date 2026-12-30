package com.deepthought.g4;
import java.util.Random;
public final class InteractiveRegression {
 static void aquariumPlayChecks(){
  AquariumPreview state=new AquariumPreview();state.request(AquariumPlay.CLEAN,1000);
  check(state.tick(12000,false)==0&&state.pending(),"hidden menu cannot consume preview time");check(state.tick(20000,true)==0&&state.tick(20449,true)==0,"preview waits for visible menu dismissal");check(state.tick(20450,true)==AquariumPlay.CLEAN&&state.age(20450)==0,"clock starts on visible frame");
  state.tick(80450,true);check(state.running()&&state.age(80450)<=.201f,"a stalled UI cannot skip the preview");
  state.recordAction();state.complete(90450);check(!state.running()&&state.result.equals("Complete")&&state.actionFrames==1,"preview completion recorded");state.request(AquariumPreview.FEED,40000);state.cancel(40010,"pause");check(!state.pending()&&state.result.contains("pause"),"pending preview cancels cleanly");
  AquariumPlay p=new AquariumPlay(new Random(4));p.enter(0);check(p.tick(3000,false,true)==0,"no immediate aquarium act");
  check(p.tick(7000,false,false)==0&&!p.active(),"no autonomous act without owner");
  int event=p.tick(7000,false,true);check(event==AquariumPlay.CURIOUS||event==AquariumPlay.CLEAN,"short autonomous aquarium moment");
  check(p.tick(7200,true,true)==0&&!p.active(),"feeding preempts aquarium play");check(p.tick(7300,false,true)==0,"quiet recovery after feeding");
  for(int id=1;id<=3;id++){
   p.enter(0);p.preview(id,0);float[] pose={.4f,.5f,.6f,1};for(long now=0;now<AquariumPlay.duration(id)*1000;now+=90){
    p.tick(now,false,false);check(Float.isFinite(p.eyeX)&&Float.isFinite(p.eyeY)&&p.left>.5f&&p.right>.5f,"finite readable eye play pose");
    pose[0]=.4f;pose[1]=.5f;pose[2]=.6f;pose[3]=1;p.fish(5,now,pose);for(float v:pose)check(Float.isFinite(v),"finite fish interaction");check(pose[0]>.1f&&pose[0]<.9f&&pose[1]>.1f&&pose[1]<.9f,"interactive fish remains in tank");
   }
   check(p.tick((long)(AquariumPlay.duration(id)*1000),false,false)==-id&&!p.active()&&p.left==1&&p.eyeX==0,"aquarium moment recovers to neutral");
   check(p.tick(120000,false,true)==0,"preview does not repeat");
  }
  p.enter(0);check(p.respond(.7f,.4f,1000,false),"glass tap receives reply");check(!p.respond(.7f,.4f,1100,false),"tap debounce");check(!p.respond(.7f,.4f,3000,true),"feeding blocks a new tap act");
  p.tick(3000,true,true);check(!p.active(),"feeding cancels tap act");
  LifeEngine brain=new LifeEngine(0,new Random(1),"");AquariumLife tank=new AquariumLife(0,new Random(1));tank.start(brain,0,at(0,8,0),false,false);
  tank.updatePlay(brain,15000,true,false,false);check(!tank.play.active(),"late owner recognition cannot start a truncated automatic moment");
  check(tank.greet(.5f,.4f,18000)&&tank.manual,"engaging with a short visit keeps it open for the full reply");tank.stop(brain,19000);check(!tank.play.active(),"closing tank cancels moment");
  tank.start(brain,20000,at(0,9,0),true,false);tank.demoPlay=true;tank.play.preview(AquariumPlay.CLEAN,20000);
  check(!tank.tick(brain,23000,at(0,9,0),false),"moment preview does not consume a meal");
  tank.updatePlay(brain,31000,true,false,false);check(!tank.demoPlay&&brain.num("aquarium.feedCount",0)==0,"preview hands control back to feeding");
  check(tank.tick(brain,31100,at(0,9,0),false),"feeding resumes after preview");tank.updatePlay(brain,31100,true,false,false);check(!tank.play.active(),"feeding owns the pose");
  System.out.println("PASS aquarium play gating, three short eye/fish performances, tap reply, feeding priority, previews and cancellation");
 }
 static long at(int offset,int hour,int minute){java.util.Calendar c=java.util.Calendar.getInstance();c.clear();c.set(2026,java.util.Calendar.DECEMBER,21+offset,hour,minute);return c.getTimeInMillis();}
 static void familyChecks(){
  LifeEngine family=new LifeEngine(0,new Random(1),"");AquariumFamily.observe(family,at(0,9,0),100000000);check(AquariumFamily.stage(family)==0,"offline gap cannot advance family");
  int[] days={0,7,15,25,28,33,50,75};
  for(int day=0;day<90;day++){
   long wall=at(day,9,0);
   family.put("aquarium.family.day",family.localDay(wall));family.put("aquarium.family.dayMs",AquariumFamily.DAY_MS-250);
   AquariumFamily.observe(family,wall,250);
   check(AquariumFamily.days(family)==day+1,"one credit per active day");
   family.put("aquarium.family.dayMs",AquariumFamily.DAY_MS-250);AquariumFamily.observe(family,wall+3600000,250);
   check(AquariumFamily.days(family)==day+1,"no second daily credit");
   int expected=0;for(int i=1;i<days.length;i++)if(day+1>=days[i])expected=i;
   family=new LifeEngine(0,new Random(1),family.save());check(AquariumFamily.stage(family)==expected,"stage timing survives restart");
  }
  check(AquariumFamily.stage(family)==7&&AquariumFamily.growth(AquariumFamily.days(family))==1,"bounded grown family");AquariumFamily.observe(family,at(0,9,0),250);check(AquariumFamily.days(family)==90,"clock rollback cannot fast forward family");
  int[] fast={0,5,18,36,39,44,66,96},slow={0,20,45,60,63,68,90,120};
  for(int version=0;version<3;version++)for(int old=0;old<160;old++){
   LifeEngine prior=new LifeEngine(0,new Random(2),"");prior.put("aquarium.family.days",old);
   if(version==1)prior.put("aquarium.family.dayCount",2);if(version==2)prior.put("aquarium.family.timeline",2);
   int[] previous=version==1?fast:slow;int expected=0;for(int i=1;i<previous.length;i++)if(old>=previous[i])expected=i;
   check(AquariumFamily.stage(prior)==expected,"each older timeline preserves visible family stage");
   long migrated=AquariumFamily.days(prior);
   if(expected>=5){float oldGrowth=Math.min(1,(old-previous[5])/(float)(version==1?75:82));check(AquariumFamily.growth(migrated)+.00001f>=oldGrowth,"juvenile appearance does not shrink on upgrade");}
   prior=new LifeEngine(0,new Random(2),prior.save());check(AquariumFamily.days(prior)==migrated,"upgrade is idempotent");
  }
  LifeEngine sameDay=new LifeEngine(0,new Random(2),"");long w=at(0,9,0);sameDay.put("aquarium.family.day",sameDay.localDay(w));sameDay.put("aquarium.family.lastDay",sameDay.localDay(w));sameDay.put("aquarium.family.dayCount",2);sameDay.put("aquarium.family.days",44);AquariumFamily.observe(sameDay,w,250);check(AquariumFamily.days(sameDay)==33,"upgrade cannot grant duplicate day");
  LifeEngine batched=new LifeEngine(0,new Random(2),"");AquariumLife tank=new AquariumLife(0,new Random(3));batched.put("aquarium.family.timeline",AquariumFamily.TIMELINE);
  batched.put("aquarium.family.day",batched.localDay(w));batched.put("aquarium.family.dayMs",AquariumFamily.DAY_MS-950);batched.put("aquarium.family.days",32);
  tank.observe(batched,0,w,true);for(int i=1;i<=8;i++)tank.observe(batched,i*100,w+i*100,true);
  check(AquariumFamily.days(batched)==32,"no early day credit or per-frame writes");
  tank.observe(batched,1000,w+1000,true);check(tank.familyStage==5&&tank.familyDays==33,"batched real frames produce swimming babies");
  tank.observe(batched,2000000,w+2000000,true);tank.flush(batched);check(AquariumFamily.days(batched)==33,"no long-gap growth");
  float size=0;for(int day=33;day<=90;day++){float next=AquariumFamily.juvenileSize(day,AquariumFamily.stageFor(day));check(next>=size&&next<=.047f,"gradual bounded growth");size=next;}
  float[] normal=new float[4],attracted=new float[4],rested=new float[4];tank.familyStage=5;tank.familyDays=49;
  for(int frame=0;frame<1000;frame++){
   float t=frame*.09f,center=.20f+.30f*AquariumFamily.growth(tank.familyDays);
   tank.pose(t,1,0,.95f,.15f,normal);tank.pose(t,1,1,.95f,.15f,attracted);tank.pose(t,1,0,.95f,.15f,1,rested);
   check(Math.abs(normal[0]-center)<.11f&&Math.abs(normal[1]-.62f)<.03f,"one parent remains near free swimmers");
   check(normal[0]==attracted[0]&&normal[1]==attracted[1]&&Math.abs(rested[0]-center)<.11f,"guard stays with fry through meals, taps and rest");
  }
  System.out.println("PASS 90-day family progression, migration of all three previous saves, one-credit daily cap, bounded growth and parental guarding");
 }
 static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
 public static void main(String[] args){
  aquariumPlayChecks();familyChecks();long wall=at(0,9,0);LifeEngine life=new LifeEngine(0,new Random(1),"");
  AquariumLife tank=new AquariumLife(0,new Random(1));
  check(!tank.due(0,false,true)&&!tank.due(60*LifeEngine.MIN,true,true)&&!tank.due(60*LifeEngine.MIN,false,false),"casual visits require startup, idle and owner");
  tank.observe(life,0,true);tank.observe(life,100,true);tank.observe(life,900000,true);check(tank.activeMs==100,"stalled time not accrued");
  tank.observe(life,900100,false);tank.observe(life,9999999,true);check(tank.activeMs==100,"background time not accrued");tank.flush(life);
  check(!tank.canFeed(life,at(0,8,59))&&tank.canFeed(life,wall),"morning schedule");
  check(tank.shouldVisit(life,0,wall,false,false,false),"scheduled feeding independent of casual visit timer and owner certainty");
  check(!tank.shouldVisit(life,0,wall,true,true,false),"feeding waits for idle");
  tank.start(life,0,wall,false,false);check(!tank.tick(life,1000,wall+1000,false),"feeding anticipation");check(tank.tick(life,2000,wall+2000,false),"morning feeding starts");
  check(life.num("aquarium.feedCount",0)==1&&!tank.tick(life,2100,wall+2100,false),"feed reserved once");tank.tick(life,20000,wall+20000,false);check(tank.started>=0&&tank.sated(20000)>0,"meal visit continues into rest");tank.tick(life,36000,wall+36000,false);check(tank.started<0,"feeding visit stays bounded");
  LifeEngine meals=new LifeEngine(0,new Random(1),life.save());AquariumLife rested=new AquariumLife(0,new Random(1));rested.start(meals,0,wall+120000,true,false);check(rested.sated(0)>.9f,"fish rest survives a restart and new visit");check(rested.sated(15*LifeEngine.MIN)==0,"rest expires");
  check(AquariumLife.appetite(4.5f,0)>AquariumLife.appetite(4.5f,1),"shy fish approaches later");float[] active=new float[4],settled=new float[4];rested.pose(8,4,0,.5f,.5f,active);rested.pose(8,4,0,.5f,.5f,1,settled);check(Math.abs(settled[0]-.68f)<Math.abs(active[0]-.68f),"cory returns to resting zone");
  life=new LifeEngine(0,new Random(1),life.save());tank=new AquariumLife(0,new Random(1));check(!tank.canFeed(life,at(0,11,30)),"same morning slot survives restart");
  check(tank.canFeed(life,at(0,13,0)),"afternoon schedule");tank.start(life,30000,at(0,13,0),false,false);check(tank.tick(life,32000,at(0,13,0)+2000,false),"afternoon feeding starts");
  check(life.num("aquarium.feedCount",0)==2&&!tank.canFeed(life,at(0,15,30)),"two workday feeds maximum");
  check(!tank.canFeed(life,at(0,16,0))&&!tank.canFeed(life,at(5,9,0))&&!tank.canFeed(life,at(6,13,0)),"no after-work or weekend feeds");
  check(tank.canFeed(life,at(1,9,0))&&!tank.canFeed(life,wall-1000),"new weekday and rollback safety");
  LifeEngine late=new LifeEngine(0,new Random(1),"");AquariumLife lateTank=new AquariumLife(0,new Random(1));lateTank.start(late,0,at(0,14,0),false,false);
  check(lateTank.tick(late,2000,at(0,14,0)+2000,false)&&late.num("aquarium.slotMask",0)==2,"late launch skips missed morning rather than catching up twice");
  check(!lateTank.canFeed(late,at(0,15,59)),"no duplicate late meal");
  late.put("aquarium.feedingEnabled",0);check(!lateTank.canFeed(late,at(1,9,0)),"feeding switch");
  LifeEngine legacy=new LifeEngine(0,new Random(1),"");legacy.put("aquarium.feedDay",SurpriseEngine.day(wall));legacy.put("aquarium.feedCount",1);legacy.put("aquarium.lastFeed",wall);
  check(!tank.canFeed(legacy,at(0,11,0))&&tank.canFeed(legacy,at(0,13,0)),"legacy morning feed migrates to morning slot");legacy.put("aquarium.feedCount",2);check(!tank.canFeed(legacy,at(0,13,0)),"legacy daily cap preserved");
  LifeEngine delayed=new LifeEngine(0,new Random(1),"");AquariumLife delayedTank=new AquariumLife(0,new Random(1));delayedTank.start(delayed,0,at(0,12,30),false,false);delayedTank.tick(delayed,2000,at(0,12,30),false);
  check(!delayedTank.canFeed(delayed,at(0,13,0))&&delayedTank.canFeed(delayed,at(0,14,31)),"delayed meals do not bunch together");
  LifeEngine crossing=new LifeEngine(0,new Random(1),"");AquariumLife crossingTank=new AquariumLife(0,new Random(1));crossingTank.start(crossing,0,at(0,8,59),false,false);
  check(!crossingTank.tick(crossing,15000,at(0,9,0),false),"ending casual visit cannot start a truncated feeding");crossingTank.tick(crossing,20000,at(0,9,0),false);
  check(crossingTank.shouldVisit(crossing,20000,at(0,9,0),false,true,true),"due feeding follows casual visit");crossingTank.start(crossing,20000,at(0,9,0),false,false);check(crossingTank.tick(crossing,22000,at(0,9,0)+2000,false),"fresh scene gives full feeding time");
  long feeds=life.num("aquarium.feedCount",0),visits=life.num("aquarium.visits",0);
  tank.start(life,100000,wall,true,true);check(tank.tick(life,102000,wall,false),"feeding preview anytime");check(!tank.tick(life,120000,wall,false),"preview feeds once");
  check(life.num("aquarium.feedCount",0)==feeds&&life.num("aquarium.visits",0)==visits,"preview does not change history");
  check(tank.started>=0,"manual aquarium stays open");tank.tap(20,-10,121000);check(tank.touchX<=.95f&&tank.touchY>=.08f,"tap bounds");
  float[] f=new float[4],prior=new float[4];int fishChecks=0;
  for(int i=0;i<6;i++)for(int tick=0;tick<6000;tick++){float time=tick*.0896f;AquariumLife.fish(time,i,0,.5f,.5f,f);for(float v:f)check(Float.isFinite(v),"finite fish pose");
   check(f[0]>=.05f&&f[0]<=.95f&&f[1]>.1f&&f[1]<.9f&&f[2]>.1f&&f[2]<1,"bounded fish world");if(tick>0)check(Math.abs(f[0]-prior[0])<.012f&&Math.abs(f[2]-prior[2])<.01f,"continuous fish movement at warm cadence");System.arraycopy(f,0,prior,0,4);fishChecks++;}
  System.out.println("PASS aquarium foreground time, daily feed cap, restart, preview and "+fishChecks+" fish poses");
  TouchPlay touch=new TouchPlay();touch.down(.2f,.3f,0);touch.move(.5f,.3f,1,800);check(touch.up(900,false)==TouchPlay.PET,"slow pet is not menu");
  touch.down(.2f,.3f,0);touch.move(.5f,.3f,1,200);touch.move(.2f,.3f,1,400);touch.move(.5f,.3f,1,600);touch.move(.2f,.3f,1,800);check(touch.up(900,false)==TouchPlay.TICKLE,"tickling reversals");
  touch.down(.2f,.3f,0);check(touch.up(1000,false)==TouchPlay.MENU,"stationary menu hold");
  touch.down(.2f,.3f,0);check(touch.up(1000,true)==TouchPlay.NONE,"cancel not poke");
  touch.down(.2f,.3f,0);touch.move(.2f,.3f,2,200);check(touch.up(300,false)==TouchPlay.HIGH_FIVE,"two finger high five");
  touch.down(.2f,.3f,0);touch.move(.5f,.3f,1,100);check(touch.up(150,false)==TouchPlay.SWIPE,"fast swipe");
  touch.down(.2f,.3f,0);check(touch.up(100,false)==TouchPlay.TAP,"quick tap");
  System.out.println("PASS pet, tickle, high-five, swipe, menu hold and cancel classification");
  MotionPlay motion=new MotionPlay();check(motion.sample(0,9.8f,0,90,0)==0,"motion initial baseline");
  motion.sample(0,9.8f,0,90,1600);motion.sample(0,9.8f,2,90,1700);check(motion.sample(0,9.8f,2,90,1950)==1,"sustained handling");
  check(motion.sample(0,9.8f,0,90,3700)==2,"settles after handling");
  for(int i=0;i<100;i++)motion.sample(8,9.8f,0,90,4000+i*50);check(Math.abs(motion.tiltX)<=1&&Math.abs(motion.tiltY)<=1,"tilt bounded");
  motion.sample(0,9.8f,0,270,10000);check(motion.tiltX==0&&motion.tiltY==0,"orientation resets relative tilt");
  System.out.println("PASS motion baseline, handling debounce, settling and orientation reset");
  RhythmPlay rhythm=new RhythmPlay(0,"");rhythm.tap(100);rhythm.tap(600);rhythm.tap(1000);String saved=rhythm.save();check(saved.equals("0,500,900"),"stores rhythm intervals");
  int echoed=0;for(int t=2401;t<=5000;t+=50)if(rhythm.tick(t))echoed++;check(echoed==3&&rhythm.mode==RhythmPlay.REPEAT,"echoes all beats");
  rhythm.tap(6000);rhythm.tap(6500);rhythm.tap(6900);check(rhythm.mode==RhythmPlay.WON,"matched rhythm");
  RhythmPlay restored=new RhythmPlay(10000,saved);check(restored.mode==RhythmPlay.ECHO,"unfinished game restores as invitation");
  check(new RhythmPlay(0,"0,500,400").mode==RhythmPlay.INPUT&&new RhythmPlay(0,"garbage").count==0,"malformed game safely reset");
  RhythmPlay timeout=new RhythmPlay(0,"");timeout.tick(21000);check(timeout.mode==RhythmPlay.RETRY,"bounded game wait");
  for(int kind=0;kind<=6;kind++){short[] pcm=SoundMotif.samples(kind);check(pcm.length>=1280&&pcm.length<=5600&&pcm[0]==0,"short local motif");for(short v:pcm)check(Math.abs((int)v)<=9500,"audio amplitude bounded");}
  life.beginBehavior(109,wall);check(life.feedback(true,wall+1),"aquarium accepts feedback");life.beginBehavior(110,wall+2);check(life.feedback(true,wall+3),"shared game accepts feedback");
  System.out.println("PASS rhythm timing, matching, saved invitation, timeout, local PCM and feedback");
 }
}
