package com.deepthought.g4;
import java.util.Random;
public final class LifeEngineRegression {
 static void batchChecks(){
 long wall=1800000000000L;LifeEngine b=new LifeEngine(0,new Random(4),"");
 b.beginBehavior(101,wall);check(b.feedback(true,wall+100),"feedback accepted");check(!b.feedback(true,wall+200),"one vote per performance");
 check(b.feedbackScore(101)==1,"explicit positive score");b=new LifeEngine(0,new Random(4),b.save());check(b.feedbackScore(101)==1,"feedback survives restart");
 b.beginBehavior(23,wall);check(!b.feedback(false,wall+11*LifeEngine.MIN),"stale feedback rejected");check(!b.feedback(false,wall-1),"backward clock rejected");
 long likes=b.num("encouraged",0);b.complete(23,wall);check(b.num("encouraged",0)==likes&&b.feedbackScore(23)==0,"completion does not infer enjoyment");
 for(int i=0;i<100;i++){b.beginBehavior(101,wall);b.feedback(false,wall);}check(b.feedbackScore(101)==-8&&b.behaviorWeight(101)>=.25,"negative feedback bounded");
 for(int id:SurpriseEngine.IDS){check(SurprisePose.duration(id)<=20,"short performances");for(int variant=0;variant<2;variant++)for(float time=0;time<=SurprisePose.duration(id)+.2f;time+=.0896f){EyeAct eye=new EyeAct();SurprisePose pose=new SurprisePose();pose.apply(eye,id,time,variant);check(Float.isFinite(eye.left)&&Float.isFinite(eye.right)&&Float.isFinite(pose.distance)&&pose.distance>=.09f,"finite bounded pose");}EyeAct eye=new EyeAct();SurprisePose pose=new SurprisePose();pose.apply(eye,id,SurprisePose.duration(id),0);check(eye.left==1&&eye.right==1&&pose.distance==1,"neutral recovery");}
 EyeAct eye=new EyeAct();SurprisePose pose=new SurprisePose();pose.apply(eye,101,6.5f,0);check(eye.right-eye.left>.15f,"sleeping eye cracks visibly");pose.apply(eye,101,9.7f,0);check(eye.left>1&&eye.right>1,"wake opens both eyes");
 b.put("completed",100);b.put("sharedDays",10);b.put("ownerMinutes",1000);SurpriseEngine scheduler=new SurpriseEngine(0,new Random(2));
 scheduler.next=0;check(scheduler.choose(b,0,wall,false,false)==0,"no owner no surprise");check(scheduler.choose(b,4000,wall,true,true)==0,"busy suppresses");scheduler.next=0;
 int first=scheduler.choose(b,8000,wall,false,true);check(first>=101&&first<=105,"unlocked surprise starts");check(b.num("surprise.today",0)==1,"start reserves daily cap");
 SurpriseEngine restarted=new SurpriseEngine(0,new Random(2));check(!restarted.eligible(b,first,wall+LifeEngine.MIN),"per scene cooldown persists");check(restarted.choose(b,1,wall,false,true)==0,"restart does not immediately play");
 b.put("surprise.today",3);restarted.next=0;restarted.ownerSince=0;check(restarted.choose(b,900000,wall+30*LifeEngine.MIN,false,true)==0,"daily cap");
 check(HandMotion.reach(0,3,72)==0&&HandMotion.reach(75,3,72)==0&&HandMotion.reach(30,3,72)>.99,"hands reach hold release");
 for(int i=0;i<10000;i++)b.touch(true);check(b.play<.9&&b.patience<.9,"personality does not saturate from repetition");
 System.out.println("PASS feedback persistence, bounded adaptation, hidden scheduler and performance recovery");
 }
 static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 public static void main(String[] args){
  batchChecks();
  check(Math.abs(DepthJourney.scale(0)-1)<.001,"journey starts at normal depth");
  check(DepthJourney.scale(6000)<.12,"eyes reach deep distance");
  check(DepthJourney.scale(10400)>1.3,"charge reaches glass");
  check(Math.abs(DepthJourney.scale(18000)-1)<.001,"journey recovers");
  for(long age=0;age<=18000;age+=25){float size=DepthJourney.scale(age);check(size>=.08&&size<=1.4&&!Float.isNaN(size),"depth bounds");if(age>0)check(Math.abs(size-DepthJourney.scale(age-25))<.08,"continuous depth");}
  System.out.println("PASS deep retreat, charge, braking and recovery");
  Core.Identity warmIdentity=new Core.Identity();warmIdentity.clear(true);
  warmIdentity.observe(.7f,0,true,true,true);warmIdentity.observe(.7f,450,true,true,true);warmIdentity.observe(.7f,900,true,true,true);
  long lastWarm=900;
  for(long t=1000;t<20000;t+=CameraBudget.trackingInterval(41)){if(t-lastWarm>=CameraBudget.recognitionInterval(41,false,true)){warmIdentity.observe(.7f,t,true,true,true);lastWarm=t;}warmIdentity.expire(t,true);check(warmIdentity.state.equals("Owner"),"warm budget preserves continuous owner state");}
  warmIdentity.expire(25000,false);check(!warmIdentity.state.equals("Owner"),"warm budget does not keep absent owner");
  System.out.println("PASS warm camera budget identity continuity and absence expiry");
  ObjectEncounter encounter=new ObjectEncounter();
  check(encounter.observe("cup",0)==null&&encounter.observe("cup",5000)==null,"single sightings ignored");
  check("cup".equals(encounter.observe("cup",10000)),"three sightings confirmed");
  check(encounter.observe("cup",200000)==null,"stationary object remains latched");
  encounter.observe("",205000);encounter.observe("",230000);
  encounter.observe("cell phone",235000);encounter.observe("cell phone",240000);
  check("cell phone".equals(encounter.observe("cell phone",245000)),"new encounter after absence");
  ObjectEncounter stale=new ObjectEncounter();stale.observe("cup",0);stale.observe("cup",5000);
  check(stale.observe("cup",60000)==null,"stale confirmations reset");
  System.out.println("PASS object confirmation, absence and stale sample gating");
  LightAwareness light=new LightAwareness();
  light.sample(100,0);light.sample(0,1000);
  check(light.tick(16000)==null,"startup changes are silent");
  light.reset();light.sample(100,0);check(light.tick(15000)==null,"baseline silent");
  light.sample(2,181000);check(light.tick(183000)==null,"brief shadow ignored");
  light.sample(100,184000);check(light.tick(190000)==null,"recovered shadow silent");
  light.sample(2,200000);check(light.tick(206000)!=null,"sustained dark change");
  light.sample(9,210000);check(light.tick(220000)==null,"dark threshold hysteresis");
  light.reset();light.sample(1,230000);check(light.tick(250000)==null,"resume baseline silent");
  System.out.println("PASS startup light, sustained change and hysteresis");
  SoundPattern noise=new SoundPattern();
  for(long t=0;t<6000;t+=200)check(noise.sample(.008,t)==0,"quiet calibration");
  check(noise.sample(.2,6000)==1,"loud onset");
  check(noise.sample(.2,6200)==0,"steady noise does not repeat");
  noise.sample(.008,6400);
  check(noise.sample(.2,7000)==0,"sound cooldown");
  SoundPattern cadence=new SoundPattern();
  for(long t=0;t<6000;t+=200)cadence.sample(.008,t);
  check(cadence.sample(.04,6000)==0,"moderate pulse one");
  cadence.sample(.008,6400);
  check(cadence.sample(.04,7400)==0,"moderate pulse two");
  cadence.sample(.008,7800);
  check(cadence.sample(.04,8800)==2,"repeated cadence");
  check(cadence.sample(Double.NaN,9000)==0,"invalid sound level");
  System.out.println("PASS sound calibration, onsets, cadence and cooldown");
  CompanionState social=new CompanionState(0);
  check(social.tick(90000,true,false,false)==-1,"presence must settle");
  check(social.tick(94000,true,false,false)==85,"attention bid");
  check(social.tick(100000,true,false,false)==-1,"wait before follow-through");
  check(social.tick(106000,true,false,false)==97,"attention follow-through");
  check(social.tick(110000,true,false,false)==-1,"attention cooldown");
  social.touch(111000,true);
  check(social.mood==CompanionState.CONTENT&&social.stage==0,"gentle attention resolves bid");
  social.touch(112000,false);
  check(social.mood==CompanionState.ANNOYED,"poke changes mood");
  social.success(113000);
  check(social.mood==CompanionState.ANNOYED,"success respects irritation");
  social.tick(150000,false,false,true);
  check(social.mood==CompanionState.CALM,"mood expires");
  CompanionState interrupted=new CompanionState(0);
  interrupted.tick(90000,true,false,false);interrupted.tick(94000,true,false,false);
  interrupted.tick(95000,true,false,true);
  check(interrupted.stage==0&&interrupted.tick(106000,true,false,false)==-1,"interrupted bids do not resume stale");
  System.out.println("PASS connected companion mood and attention sequences");
  CompanionState emotions=new CompanionState(0);
  emotions.touch(1000,true);
  check(emotions.tick(1500,false,false,false)==-1,"affection waits for beat");
  check(emotions.tick(2200,false,false,false)==92,"petting leads to affection");
  emotions.success(3000);
  check(emotions.pendingEmotion==-1,"emotion cooldown prevents pileup");
  emotions.request(91,"test mishap",23000);
  check(emotions.tick(50000,false,false,false)==-1,"stale emotion discarded");
  emotions.touch(51000,true);emotions.touch(51100,false);
  check(emotions.pendingEmotion==-1,"poke cancels queued affection");
  EyeAct eyes=new EyeAct();
  for(int emotion=90;emotion<=97;emotion++){
   for(int frame=0;frame<=240;frame++){eyes.update(emotion,frame/40f,1);check(eyes.left>.1f&&eyes.right>.1f&&eyes.scale>.5f,"new emotional geometry");check(!Float.isNaN(eyes.dx)&&!Float.isNaN(eyes.dy),"finite emotional pose");}
   eyes.update(emotion,6,1);check(Math.abs(eyes.dx)<.0001&&Math.abs(eyes.dy)<.0001&&Math.abs(eyes.left-1)<.0001,"six-second emotion recovery");
  }
  eyes.update(90,1,1);check(eyes.dy>.05f,"pride inspects project");eyes.update(90,2.6f,1);check(eyes.dy<0&&eyes.left>1,"pride seeks approval");
  eyes.update(91,1.7f,1);float noticed=eyes.dx;eyes.update(91,3.0f,1);check(noticed>0&&eyes.dx<0&&eyes.dy>0,"embarrassment checks then looks away");
  eyes.update(92,1.65f,1);check(eyes.left<.2&&eyes.right<.2,"affection slow blink");eyes.update(92,4,1);check(eyes.scale>1.1,"affection settles close");
  eyes.update(97,1,1);check(eyes.dy>.08&&eyes.left<.4,"disappointment droop");eyes.update(97,3.8f,1);check(eyes.dy<0&&eyes.left>1,"disappointment recovery");
  System.out.println("PASS contextual emotion queue, story beats, cooldown, cancellation and eight performances");

  for(int frame=0;frame<=400;frame++){float t=frame/40f;eyes.update(-1,t,1);eyes.laugh(t,2,5);check(eyes.left>=.65f&&eyes.left<=1&&eyes.right>=.65f&&eyes.right<=1,"gentle laugh lid range");check(eyes.dy>=-.011f&&eyes.dy<=0,"small laugh bob");}
  eyes.update(-1,6,1);eyes.laugh(6,2,5);check(eyes.left==1&&eyes.right==1&&eyes.dy==0,"laugh recovery");
  System.out.println("PASS subtle laugh envelope and recovery");

  for(int scene:new int[]{2,9,11,12}){
   for(int frame=0;frame<=400;frame++){float t=frame/40f;eyes.update(-1,t,1);eyes.scene(scene,t);check(eyes.left>0&&eyes.right>0&&eyes.scale>0,"legacy scene eye geometry");check(eyes.light>0&&eyes.light<=1,"legacy scene light bounds");}
   eyes.update(-1,10,1);eyes.scene(scene,10);check(Math.abs(eyes.dx)<.0001&&Math.abs(eyes.dy)<.0001&&Math.abs(eyes.light-1)<.0001,"legacy scene recovery");
  }
  System.out.println("PASS knock, bubbles, hiding and pretend-energy choreography");

  for(int emotion=80;emotion<=87;emotion++){
   for(int frame=0;frame<=360;frame++){
    eyes.update(emotion,frame/40f,1);
    check(eyes.left>0&&eyes.right>0&&!Float.isNaN(eyes.slantLeft),"expression geometry");
    check(Math.abs(eyes.dx)<.3&&Math.abs(eyes.dy)<.3,"expression travel");
   }
   eyes.update(emotion,9,1);
   check(Math.abs(eyes.dx)<.0001&&Math.abs(eyes.slantLeft)<.0001&&Math.abs(eyes.left-1)<.0001,"expression recovery");
  }
  System.out.println("PASS eight emotion performances and recovery");
  for(int id=19;id<=27;id++){
   for(int frame=0;frame<=(int)(EyeAct.duration(id)*40);frame++){
    eyes.hobby(id,frame/40f);
    check(!Float.isNaN(eyes.dx)&&!Float.isInfinite(eyes.dy),"finite choreography");
    check(eyes.left>.1f&&eyes.right>.1f&&eyes.scale>.5f,"eye geometry");
   }
   check(EyeAct.duration(id)<=20,"activity duration cap");
   eyes.hobby(id,EyeAct.duration(id));
   check(Math.abs(eyes.dx)<.0001&&Math.abs(eyes.dy)<.0001&&Math.abs(eyes.left-1)<.0001,"recovery");
  }
  System.out.println("PASS nine hobby choreographies at 40 fps");
  LifeEngine learned=new LifeEngine(0,new Random(4),"books=7\ncustomLegacyKey=preserved\n");
  int before=learned.preference(23);
  for(int i=0;i<200;i++)learned.complete(23,1800000000000L+i);
  check(learned.preference(23)==before,"completion preserves explicit preference");
  LifeEngine loaded=new LifeEngine(0,new Random(4),learned.save());
  check(loaded.preference(23)==learned.preference(23),"preference restore");
  check("preserved".equals(loaded.memory.getProperty("customLegacyKey")),"legacy memory retained");
  check(learned.hobbyWeight(19)>0&&learned.hobbyWeight(27)>0,"all hobbies eligible");
  java.util.Calendar day=java.util.Calendar.getInstance();
  day.setTimeInMillis(1800000000000L);learned.reflect(day);
  learned.touch(true);learned.touch(true);day.add(java.util.Calendar.DATE,1);learned.reflect(day);
  check(learned.memory.getProperty("reflectionNote","").contains("Gentle"),"interaction reflection");
  long reflections=learned.num("reflections",0);learned.reflect(day);
  check(learned.num("reflections",0)==reflections,"one reflection per observed day");
  long wall=1800000000000L;
  LifeEngine corrupt=new LifeEngine(0,new Random(1),"play=9000\npatience=-100\ncuriosity=2000\nfamiliar=-20\n");
  check(corrupt.play==1&&corrupt.patience==0&&corrupt.curiosity==1&&corrupt.familiarity==0,"trait bounds");
  for(int level:new int[]{0,70,100}){
   LifeEngine e=new LifeEngine(0,new Random(123+level),"");
   e.level=level;
   int hobbies=0,major=0;long lastMajor=-1;
   for(long now=0;now<365L*24*60*60000;now+=15000){
    int id=e.choose(now,wall+now,false,true);
    if(id>0){
     if(id<19){if(lastMajor>=0)check(now-lastMajor>=15*60000L,"major cooldown");lastMajor=now;major++;}
     else hobbies++;
     e.complete(id,wall+now);
    }
    if(now%(8*60*60000L)==0){
     String saved=e.save();
     LifeEngine restored=new LifeEngine(now,new Random(42),saved);
     check(restored.books==e.books&&restored.builds==e.builds&&restored.painting==e.painting,"project persistence");
     check(restored.memory.getProperty("completed", "0").equals(e.memory.getProperty("completed","0")),"memory persistence");
    }
   }
   check(hobbies>100&&major>100,"scheduler starvation");
   check(e.curiosity>=0&&e.curiosity<=1,"year trait bounds");
   e.next=0;check(e.choose(99999999999L,wall,true,true)==0,"busy interruption");
   System.out.println("PASS level="+level+" year hobbies="+hobbies+" major="+major);
  }
 }
}
