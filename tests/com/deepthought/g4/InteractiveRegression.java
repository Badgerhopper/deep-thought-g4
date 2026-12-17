package com.deepthought.g4;
import java.util.Random;
public final class InteractiveRegression {
 static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
 public static void main(String[] args){
  long wall=1800000000000L;LifeEngine life=new LifeEngine(0,new Random(1),"");
  AquariumLife tank=new AquariumLife(0,new Random(1));
  check(!tank.due(0,false,true)&&!tank.due(60*LifeEngine.MIN,true,true)&&!tank.due(60*LifeEngine.MIN,false,false),"aquarium gated by startup, busy and owner");
  tank.observe(life,0,true);tank.observe(life,100,true);tank.observe(life,900000,true);check(tank.activeMs==100,"stalled time not accrued");
  tank.observe(life,900100,false);tank.observe(life,9999999,true);check(tank.activeMs==100,"background time not accrued");
  tank.flush(life);check(life.num("aquarium.activeMs",0)==100,"foreground time persisted");
  tank.start(life,0,wall,false,false);check(!tank.tick(life,5000,wall+5000,false),"no early feeding");tank.tick(life,20000,wall+20000,false);check(tank.started<0,"automatic visit short and exits");
  life.put("aquarium.activeMs",45*LifeEngine.MIN);tank.start(life,30000,wall,true,false);
  check(tank.tick(life,35000,wall+35000,false),"first scheduled feeding");check(life.num("aquarium.feedCount",0)==1,"first feed reserved");
  check(!tank.tick(life,35100,wall+35100,false),"one feed per event");tank.tick(life,50000,wall+50000,true);check(tank.started<0,"pause cancels");
  life=new LifeEngine(0,new Random(1),life.save());tank=new AquariumLife(0,new Random(1));
  check(!tank.canFeed(life,wall+60000),"restart preserves feed cooldown");
  long later=wall+4*60*LifeEngine.MIN;tank.start(life,60000,later,true,false);check(tank.tick(life,65000,later+5000,false),"second feed later in day");
  check(life.num("aquarium.feedCount",0)==2&&!tank.canFeed(life,wall+8*60*LifeEngine.MIN),"two per local day cap");
  check(!tank.canFeed(life,wall-1000),"clock rollback does not feed");
  check(tank.canFeed(life,wall+86400000L),"new observed day eligible without catch-up debt");
  long feeds=life.num("aquarium.feedCount",0),visits=life.num("aquarium.visits",0);
  tank.start(life,100000,wall,true,true);check(tank.tick(life,105000,wall,false),"preview shows feeding");check(!tank.tick(life,120000,wall,false),"preview does not feed repeatedly");
  check(life.num("aquarium.feedCount",0)==feeds&&life.num("aquarium.visits",0)==visits,"preview leaves history unchanged");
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
