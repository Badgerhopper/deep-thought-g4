package com.deepthought.g4;
import java.util.Calendar;
import java.util.Random;

/** Persistent daily temperament and quiet, prop-free companionship. Local clock only. */
final class Personality {
 static final int CALM=0,PLAYFUL=1,DRY=2,SLEEPY=3,GRUMPY=4;
 static final int FRIENDLY_BANTER=139,DRY_BANTER=140,PLAY_BANTER=141,MORNING_BANTER=142;
 static final String[] NAMES={"Content","Playful","Dry humor","Sleepy","Grumpy"};
 static final String[] FRIENDLY={"I'm glad you're here.","Quiet company is underrated.","You do your thing. I'll do mine.","Not a bad little corner of the universe.","I rather like our arrangement.","I have your back. Figuratively."};
 static final String[] DRY_LINES={"Another exciting episode of Desk.","I have been busy contemplating being busy.","I would help, but apparently I lack fingers.","I see the desk has not escaped.","I'm not lazy. I'm conserving brilliance.","Surely there is a better use for Mondays.","I'd join the meeting, but I have standards.","My opinions are available. Unfortunately.","I have achieved a remarkable amount of nothing.","Management has approved my staring."};
 static final String[] PLAY_LINES={"Don't mind me. I have a plan.","What? That was a completely innocent look.","I'm very good at pretending to be sensible.","I bet I can make you smile.","Nothing suspicious happening here.","I am a delight. Mostly.","You saw nothing.","I'm practicing my innocent face."};
 static final String[] MORNING={"Morning. I'm still buffering.","I object to the concept of being awake.","Good morning. Allegedly.","My brain hasn't had its coffee.","I voted for five more minutes.","I'm awake. Let's not overdo it.","Early mornings are a design flaw.","I'm here physically. Mentally, not yet."};
 static final String[] NAPS={"Five more minutes. That's an executive decision.","I'm going back to bed. Briefly.","Wake me when it's a reasonable hour.","I am taking a very important nap."};
 static final String[] NOISE={"Was that really necessary?","My ears would like a word.","A little quieter, if you don't mind.","Ah. The sound of my peace ending.","I was enjoying the quiet.","No need to announce the entire universe."};
 static final String[] WAKE={"Right. I'm awake. Happy now?","I was resting my eyes. Obviously.","That was a very short retirement.","Fine. I'm up. Hi."};
 final Random random; final Calendar clock=Calendar.getInstance();
 long day=-1,minuteKey=Long.MIN_VALUE,nextComment,nextNoise,napUntil=-1,napStart=-1,peekAt=-1,lineAt=-1,grumpyUntil=-1,lastOwner=-1;
 LifeEngine loadedLife;long loadedDay=-1,loadedClockDay=-1;boolean napTaken;
 int minute,dayOfWeek,temperament,mood=CALM,napMinute=-1,expression=-1;long lastWall;
 float drowsiness,grump,playful,napBlend; String line="";
 Personality(long now,Random r){random=r;nextComment=now+90000;}
 boolean sleeping(long now){return napUntil>now;}
 boolean speaking(long now){return lineAt>=0&&now-lineAt<14000&&!line.isEmpty();}
 float alpha(long now){return speaking(now)?Core.ease((now-lineAt)/350f)*Core.ease((14000-(now-lineAt))/800f):0;}
 boolean refresh(LifeEngine l,long now,long wall,boolean owner,boolean visible){
  lastWall=wall;boolean changed=false;if(owner&&visible)lastOwner=now;
  long key=wall/60000;
  if(key!=minuteKey){minuteKey=key;clock.setTimeInMillis(wall);minute=clock.get(Calendar.HOUR_OF_DAY)*60+clock.get(Calendar.MINUTE);dayOfWeek=clock.get(Calendar.DAY_OF_WEEK);day=clock.get(Calendar.YEAR)*1000L+clock.get(Calendar.DAY_OF_YEAR);}
  // Only initialize a day actually observed on screen; no unattended catch-up.
  if(loadedLife!=l||loadedClockDay!=day){loadedLife=l;loadedClockDay=day;loadedDay=l.num("person.day",-1);napTaken=l.num("person.napDay",-1)==day;temperament=(int)Math.max(0,Math.min(3,l.num("person.temperament",0)));napMinute=(int)l.num("person.napMinute",-1);}
  if(owner&&visible&&loadedDay!=day){
   loadedDay=day;temperament=random.nextInt(4);napMinute=random.nextInt(3)==0?435+random.nextInt(51):-1;
   l.put("person.day",day);l.put("person.temperament",temperament);l.put("person.napMinute",napMinute);changed=true;
  }
  boolean morning=minute>=390&&minute<(temperament==DRY?510:480);
  mood=now<grumpyUntil?GRUMPY:morning?(temperament==DRY?GRUMPY:SLEEPY):temperament==1?PLAYFUL:temperament==2?DRY:CALM;
  if(napUntil>=0&&(!visible||now>=napUntil)){napUntil=-1;napStart=-1;peekAt=-1;}
  if(!visible){line="";lineAt=-1;}return changed;
 }
 String pick(LifeEngine l,String[] pool,String key){
  long mask=l.num("person.mask."+key,0),all=(1L<<pool.length)-1;
  if((mask&all)==all)mask=0;
  int previous=(int)l.num("person.last."+key,-1),count=0;
  for(int i=0;i<pool.length;i++)if((mask&(1L<<i))==0&&i!=previous)count++;
  // A full bag has just been reset; don't immediately repeat the previous line.
  if(count==0){mask=0;count=pool.length-1;}
  int roll=random.nextInt(Math.max(1,count)),pick=0;
  for(int i=0;i<pool.length;i++)if((mask&(1L<<i))==0&&i!=previous&&roll--==0){pick=i;break;}
  l.put("person.mask."+key,mask|(1L<<pick));l.put("person.last."+key,pick);return pool[pick];
 }
 void say(String text,int pose,long now){line=text;lineAt=now;expression=pose;nextComment=now+(4+random.nextInt(5))*LifeEngine.MIN;}
 boolean chooseNap(LifeEngine l,long now,boolean idle,boolean owner){
  if(!idle||!owner||l.level<=0||speaking(now)||sleeping(now)||day!=loadedDay)return false;
  boolean workday=dayOfWeek>=Calendar.MONDAY&&dayOfWeek<=Calendar.FRIDAY;
  if(workday&&napMinute>=0&&minute>=napMinute&&minute<napMinute+25&&!napTaken){
   napTaken=true;l.put("person.napDay",day);l.put("person.naps",l.num("person.naps",0)+1);
   napStart=now;napUntil=now+(120+random.nextInt(121))*1000L;peekAt=-1;
   say(pick(l,NAPS,"nap"),-1,now);return true;
  }
  return false;
 }
 boolean choose(LifeEngine l,long now,boolean idle,boolean owner){
  if(chooseNap(l,now,idle,owner))return true;
  if(!idle||!owner||l.level<=0||speaking(now)||sleeping(now)||day!=loadedDay)return false;
  if(now<nextComment)return false;
  DialogueComposer.Line composed=DialogueComposer.compose(l,random,lastWall,minute,dayOfWeek,temperament,mood,(float)l.familiarity,(float)l.play);
  if(composed!=null){
   say(composed.text,DialogueComposer.pose(composed.category,mood),now);
   l.beginBehavior(DialogueComposer.banner(composed.category,mood),lastWall);
   l.put("person.comments",l.num("person.comments",0)+1);return true;
  }
  String[] pool;
  if(mood==SLEEPY||mood==GRUMPY)pool=MORNING;
  else{
   double friendly=(1.4+l.familiarity)*(1+l.feedbackScore(FRIENDLY_BANTER)*.095);
   double dry=(mood==DRY?3:1.15)*(1+l.feedbackScore(DRY_BANTER)*.095);
   double fun=(mood==PLAYFUL?3:1+l.play)*(1+l.feedbackScore(PLAY_BANTER)*.095);
   double roll=random.nextDouble()*(friendly+dry+fun);pool=roll<friendly?FRIENDLY:roll<friendly+dry?DRY_LINES:PLAY_LINES;
  }
  String key=pool==MORNING?"morning":pool==PLAY_LINES?"play":pool==FRIENDLY?"friendly":"dry";
  say(pick(l,pool,key),pool==MORNING?87:pool==PLAY_LINES?96:pool==DRY_LINES?80:92,now);
  l.beginBehavior(pool==MORNING?MORNING_BANTER:pool==PLAY_LINES?PLAY_BANTER:pool==FRIENDLY?FRIENDLY_BANTER:DRY_BANTER,lastWall);
  l.put("person.comments",l.num("person.comments",0)+1);return true;
 }
 boolean loud(LifeEngine l,long now,boolean allowed){
  if(!allowed)return false;
  // A nap can be disturbed, but repeated noise cannot constantly restart the animation.
  if(sleeping(now)){
   if(now>=nextNoise){peekAt=now;nextNoise=now+90000;grumpyUntil=now+45000;say(pick(l,NOISE,"noise"),83,now);}
   return true;
  }
  if(now<nextNoise)return true;
  nextNoise=now+3*LifeEngine.MIN;grumpyUntil=now+45000;say(pick(l,NOISE,"noise"),83,now);return true;
 }
 void interrupt(){napUntil=napStart=peekAt=-1;line="";lineAt=-1;expression=-1;}
 void wake(LifeEngine l,long now){if(sleeping(now)){interrupt();say(pick(l,WAKE,"wake"),91,now);}}
 void pose(EyeAct e,long now,float dt,boolean free){
  float a=1-(float)Math.exp(-Math.min(100,dt)/1800f);
  float tired=free&&(mood==SLEEPY||mood==GRUMPY)?1:0,annoyed=free&&mood==GRUMPY?1:0,fun=free&&mood==PLAYFUL?1:0;
  drowsiness+=(tired-drowsiness)*a;grump+=(annoyed-grump)*a;playful+=(fun-playful)*a;
  napBlend+=((free&&sleeping(now)?1:0)-napBlend)*a;
  if(!free)return;
  if(speaking(now)&&expression>=0&&!sleeping(now)){
   float t=(now-lineAt)/1000f;
   e.update(expression,t,1);
   if(expression==80){float f=LittleWorld.hold(t,.3f,4.5f);e.slantLeft=e.slantRight=0;e.left=1-.30f*f;e.right=1-.05f*f;e.dx=.075f*f;e.asym=.018f*f;}
   if(expression==87){float f=LittleWorld.hold(t,.3f,4.5f);e.slantLeft=e.slantRight=0;e.dy=.025f*f;e.left=e.right=1-.35f*f;}
   if(expression==96)e.laugh(t,3.5f,6.2f);
  }
  e.left*=1-.24f*drowsiness;e.right*=1-.28f*drowsiness;
  e.dy+=.035f*drowsiness;e.asym+=.008f*playful;
  // A grumpy squint rather than an angry permanent slant.
  e.left*=1-.10f*grump;e.right*=1-.17f*grump;
  if(napBlend>.001f){
   float peek=peekAt<0?0:LittleWorld.hold((now-peekAt)/1000f,.1f,5.5f);
   e.left*=1-napBlend*(.91f-.66f*peek);e.right*=1-napBlend*(.94f-.12f*peek);
   e.dx+=.12f*napBlend;e.dy+=(.15f+.004f*(float)Math.sin(now*.0016))*napBlend;e.light*=1-.48f*napBlend;
  }
 }
 String summary(long now){return sleeping(now)?"Napping ("+Math.max(0,(napUntil-now)/1000)+" s)":NAMES[mood];}
}
