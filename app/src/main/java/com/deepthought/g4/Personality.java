package com.deepthought.g4;
import java.util.Calendar;
import java.util.Random;

/** Persistent daily temperament and quiet, prop-free companionship. Local clock only. */
final class Personality {
 static final int CALM=0,PLAYFUL=1,DRY=2,SLEEPY=3,GRUMPY=4;
 static final int FRIENDLY_BANTER=139,DRY_BANTER=140,PLAY_BANTER=141,MORNING_BANTER=142;
 static final String[] NAMES={"Content","Playful","Dry humor","Sleepy","Grumpy"};
 static final String[] FRIENDLY={
  "Good to have you about.",
  "Quiet company. Rather underrated.",
  "You do your thing. I shall do mine.",
  "This is a decent little corner.",
  "I am fond of our arrangement.",
  "I have your back. Figuratively."};

 static final String[] DRY_LINES={
  "Another thrilling episode of Desk.",
  "I have been busy contemplating busy.",
  "I would help, but I lack fingers.",
  "The desk has not escaped. Shame.",
  "I am not lazy. I am conserving brilliance.",
  "Monday remains a questionable idea.",
  "I have achieved a remarkable amount of nothing.",
  "Management approves of my staring.",
  "My opinions are available. Sadly.",
  "Nothing is happening. Expertly."};

 static final String[] PLAY_LINES={
  "Do not mind me. I have a plan.",
  "What? That was an innocent look.",
  "I am excellent at seeming sensible.",
  "I bet I can make you smile.",
  "Nothing suspicious is happening.",
  "I am a delight. Mostly.",
  "You saw nothing.",
  "Practising my innocent face."};

 static final String[] MORNING={
  "Morning. Still buffering.",
  "I object to being awake.",
  "Good morning. Allegedly.",
  "My brain awaits coffee.",
  "I voted for five more minutes.",
  "Awake. Let us not overdo it.",
  "Early mornings are a design flaw.",
  "Present. Mentally, not yet."};

 static final String[] NAPS={
  "Five more minutes. Executive decision.",
  "I am returning to bed. Briefly.",
  "Wake me at a reasonable hour.",
  "This nap is very important."};

 static final String[] NOISE={
  "Was that really necessary?",
  "My ears would like a word.",
  "A little quieter, if you please.",
  "And so my peace ends.",
  "I was enjoying the quiet.",
  "No need to announce the universe."};

 static final String[] WAKE={
  "Right. I am awake. Happy now?",
  "Resting my eyes. Obviously.",
  "A very short retirement.",
  "Fine. I am up. Hello."};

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
  // When the living mind is active, its current need sets the tone (and clears when it goes stale).
  long toneAt=l.num("alive26.toneAt",-10);int tone=(int)l.num("alive26.tone",-1);
  if(tone>=0&&now>=toneAt&&now-toneAt<=6000)mood=Math.max(0,Math.min(4,tone));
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

/** V26 contextual remark composer. Kept in Personality.java so legacy test harnesses that compile Personality alone still build. */
final class DialogueComposer {
 static final int COMPANY=0,ROUTINE=1,PLAY=2,DRY=3,GRUMPY=4,FISH=5,REFLECT=6;
 static final int COUNT=7;
 static final long MINUTE=60000L;
 static final long[] GAP={12*MINUTE,45*MINUTE,12*MINUTE,7*MINUTE,10*MINUTE,35*MINUTE,15*MINUTE};
 static final String[] KEYS={"company","routine","play","dry","grumpy","fish","reflect"};
 static final int HISTORY=8;
 static final int NONE=0,MORNING=1,COFFEE=2,BREAK1=3,LUNCH=4,BREAK2=5,OFF=6,WORK=7,WEEKEND=8;
 static final int POSE_DRY=80,POSE_ANNOYED=83,POSE_TIRED=87,POSE_FRIENDLY=92,POSE_LAUGH=96;
 static final class Line { final String text;final int category; Line(String text,int category){this.text=text;this.category=category;} }
 static final String[] COMPANY_NEW={
  "Oh. Hello.",
  "I was doing fine alone.",
  "You again.",
  "I noticed you."};

 static final String[] COMPANY_KNOWN={
  "Good to have you here.",
  "There you are.",
  "You are here. Splendid.",
  "At the desk, then."};

 static final String[] PLAY_OPEN={
  "Watch this.",
  "Do not blink.",
  "I have an idea.",
  "Bet you cannot catch me."};

 static final String[] PLAY_TAIL={
  "Now you see me.",
  "Try to look impressed.",
  "This is my desk too.",
  "No reason. Just because.",
  "I have been practising."};

 static final String[] DRY_OBS={
  "the desk has not moved",
  "the ceiling is still there",
  "you blink a lot",
  "Monday exists again",
  "the mouse has a hard life",
  "this work never ends",
  "the screen is very bright"};

 static final String[] DRY_TAIL={
  "Fascinating.",
  "I have opinions.",
  "I am thrilled.",
  "Someone had to say it.",
  "Not my problem."};

 static final String[] GRUMPY_OPEN={
  "I was resting my eyes.",
  "It is too loud here.",
  "I am awake. Barely.",
  "Do not poke the grumpy one."};

 static final String[] GRUMPY_TAIL={
  "Give me a reason to stay awake.",
  "This had better be important.",
  "I have standards, you know.",
  "Not today. Probably."};

 static final String[] FISH_OPEN={
  "The fish look fine.",
  "Angelfish are showing off.",
  "I checked the tank. All calm.",
  "Tank check soon."};

 static final String[] FISH_FEED={
  "The fish are waiting.",
  "Fish feeding time.",
  "Feeding the fish soon."};

 static final String[] FISH_TAIL={
  "I take my job seriously.",
  "They do not talk back.",
  "Good fish.",
  "Someone must watch them."};

 static final String[] REFLECT_OPEN={
  "Just thinking.",
  "Quiet moment.",
  "Thinking about nothing much.",
  "Still here. Still thinking."};

 static final String[] REFLECT_TAIL={
  "No conclusions yet.",
  "Big dark room out there.",
  "I like this corner.",
  "Nothing urgent. Nice."};

 static final String[] MORNING_OPEN={
  "Morning desk duty.",
  "Early shift.",
  "Back at the desk.",
  "Starting the day."};

 static final String[] MORNING_TAIL={
  "Still booting.",
  "My brain is loading.",
  "Give me a minute.",
  "Not fully awake."};

 static final String[] COFFEE_OPEN={
  "Coffee o'clock.",
  "Coffee time.",
  "Half past eight, coffee.",
  "Coffee window."};

 static final String[] COFFEE_TAIL={
  "Right on schedule.",
  "Priority detected. Good.",
  "I approve of this routine.",
  "Now things make sense."};

 static final String[] BREAK1_OPEN={
  "Nine o'clock break.",
  "First break.",
  "Morning pause."};

 static final String[] BREAK1_TAIL={
  "Earned it.",
  "Stretch. I shall supervise.",
  "The desk will survive."};

 static final String[] LUNCH_OPEN={
  "Lunch time.",
  "Noon break.",
  "Midday pause."};

 static final String[] LUNCH_TAIL={
  "I shall guard the desk.",
  "Enjoy it. Quietly.",
  "Bring back no crumbs."};

 static final String[] BREAK2_OPEN={
  "Afternoon break.",
  "Three o'clock break.",
  "Second wind."};

 static final String[] BREAK2_TAIL={
  "Systems need morale.",
  "Stretch. I am watching.",
  "The last stretch begins soon."};

 static final String[] OFF_OPEN={
  "Closing time.",
  "Four o'clock.",
  "End of the workday."};

 static final String[] OFF_TAIL={
  "The desk is free.",
  "Go home. Or stay. I am good company.",
  "Another day survived."};

 static final String[] WORK_OPEN={
  "Mid-shift.",
  "Work hours.",
  "Desk duty."};

 static final String[] WEEKEND_OPEN={
  "Weekend desk duty.",
  "No work today. Weekend.",
  "Weekend."};

 static final String[] WEEKEND_TAIL={
  "The office is quiet. Suspicious.",
  "No schedule. I like it.",
  "Weekend again. Splendid."};

 private DialogueComposer(){}
 static boolean workday(int dow){return dow>=Calendar.MONDAY&&dow<=Calendar.FRIDAY;}
 static int window(int m,int dow){
  if(!workday(dow))return WEEKEND;
  if(m>=420&&m<455)return MORNING;
  if(m>=500&&m<530)return COFFEE;
  if(m>=532&&m<560)return BREAK1;
  if(m>=705&&m<745)return LUNCH;
  if(m>=888&&m<918)return BREAK2;
  if(m>=945&&m<990)return OFF;
  if(m>=455&&m<645||m>=765&&m<960)return WORK;
  return NONE;
 }
 static boolean fishWindow(boolean workday,int m){return workday&&(m>=525&&m<=560||m>=765&&m<=800);}
 static String p(String[] pool,Random r){return pool[r.nextInt(pool.length)];}
 static String style(Random r,int mood){
  if(mood==3)return p(MORNING_TAIL,r);
  if(mood==4)return p(GRUMPY_TAIL,r);
  if(mood==2)return p(DRY_TAIL,r);
  if(mood==1)return p(PLAY_TAIL,r);
  return p(REFLECT_TAIL,r);
 }
 static String routine(Random r,int win,int mood){
  switch(win){
   case MORNING:return p(MORNING_OPEN,r)+". "+(mood==4?p(GRUMPY_TAIL,r):p(MORNING_TAIL,r));
   case COFFEE:return p(COFFEE_OPEN,r)+". "+p(COFFEE_TAIL,r);
   case BREAK1:return p(BREAK1_OPEN,r)+". "+p(BREAK1_TAIL,r);
   case LUNCH:return p(LUNCH_OPEN,r)+". "+p(LUNCH_TAIL,r);
   case BREAK2:return p(BREAK2_OPEN,r)+". "+p(BREAK2_TAIL,r);
   case OFF:return p(OFF_OPEN,r)+". "+p(OFF_TAIL,r);
   case WORK:return p(WORK_OPEN,r)+". "+style(r,mood);
   default:return p(WEEKEND_OPEN,r)+". "+p(WEEKEND_TAIL,r);
  }
 }
 static String build(int cat,Random r,int win,int mood,float familiarity,float play){
  switch(cat){
   case ROUTINE:return routine(r,win,mood);
   case COMPANY:return p(familiarity>=.55f?COMPANY_KNOWN:COMPANY_NEW,r)+" "+style(r,mood);
   case PLAY:return p(PLAY_OPEN,r)+" "+p(PLAY_TAIL,r);
   case DRY:return "Observation: "+p(DRY_OBS,r)+". "+p(DRY_TAIL,r);
   case GRUMPY:return p(GRUMPY_OPEN,r)+" "+p(GRUMPY_TAIL,r);
   case FISH:return p(FISH_OPEN,r)+" "+p(FISH_TAIL,r);
   default:return p(REFLECT_OPEN,r)+" "+p(REFLECT_TAIL,r);
  }
 }
 static boolean seen(LifeEngine l,String text){
  long h=text.hashCode()&0xffffffffL;
  for(int i=0;i<HISTORY;i++)if(l.num("v26.line."+i,-1)==h)return true;
  return false;
 }
 static void remember(LifeEngine l,String text,int cat,long wall){
  long h=text.hashCode()&0xffffffffL;
  for(int i=HISTORY-1;i>0;i--)l.put("v26.line."+i,l.num("v26.line."+(i-1),-1));
  l.put("v26.line.0",h);
  l.put("v26.at."+KEYS[cat],wall);
  l.put("v26.lines",l.num("v26.lines",0)+1);
 }
 static Line compose(LifeEngine l,Random rng,long wall,int minute,int dow,int temperament,int mood,float familiarity,float play){
  if(l==null||rng==null)return null;
  boolean wd=workday(dow);int win=window(minute,dow);
  int day=(int)((wall/86400000L)%1000000);
  float[] wt=new float[COUNT];
  wt[COMPANY]=.70f+familiarity*.45f+(mood==0?.20f:0);
  boolean ritualDay=ritualDay(wall,win);
  if(win!=NONE&&win!=WORK&&win!=WEEKEND&&ritualDay)wt[ROUTINE]=2.2f;
  else if(win==WORK&&ritualDay)wt[ROUTINE]=.45f;
  else if(win==WEEKEND&&day%4==0)wt[ROUTINE]=1.0f;
  wt[PLAY]=(mood==1?2.4f:.25f+play*1.2f);
  wt[DRY]=(mood==2?2.4f:.45f+familiarity*.30f);
  wt[GRUMPY]=(mood==4?3.2f:.05f);
  wt[FISH]=fishWindow(wd,minute)?2.0f:.18f;
  wt[REFLECT]=.55f+(mood==0?.45f:0);
  int[] cats=new int[COUNT];float[] w=new float[COUNT];int n=0;
  for(int k=0;k<COUNT;k++){
   long last=l.num("v26.at."+KEYS[k],0);
   if(last>0&&wall-last<GAP[k])continue;
   if(wt[k]<=0)continue;
   cats[n]=k;w[n]=wt[k];n++;
  }
  if(n==0)return null;
  float total=0;for(int i=0;i<n;i++)total+=w[i];
  float roll=rng.nextFloat()*total;int chosen=cats[n-1];
  for(int i=0;i<n;i++){roll-=w[i];if(roll<0){chosen=cats[i];break;}}
  boolean feed=fishWindow(wd,minute);
  for(int attempt=0;attempt<8;attempt++){
   String text;
   if(chosen==FISH)text=p(feed?FISH_FEED:FISH_OPEN,rng)+" "+p(FISH_TAIL,rng);
   else text=build(chosen,rng,win,mood,familiarity,play);
   if(text==null||text.isEmpty()||text.length()>72)continue;
   if(!seen(l,text)){remember(l,text,chosen,wall);return new Line(text,chosen);}
  }
  return null;
 }
 static boolean ritualDay(long wall,int win){int day=(int)((wall/86400000L)%1000000);return ((day+win*7)%3)!=1;}
 static boolean ready(LifeEngine l,int cat,long wall){long last=l.num("v26.at."+KEYS[cat],0);return last<=0||wall-last>=GAP[cat];}
 static boolean weekendReady(LifeEngine l,long wall){long last=l.num("v26.at.routine",0);return last<=0||wall-last>=180*MINUTE;}
 /** Workday ritual, weekend note or fish reminder for the living mind. Returns null outside those windows or during cooldown. */
 static Line timed(LifeEngine l,Random rng,long wall,int minute,int dow,int mood){
  if(l==null||rng==null)return null;
  int win=window(minute,dow);boolean fish=fishWindow(workday(dow),minute);
  boolean routine=win!=NONE&&win!=WORK&&win!=WEEKEND&&ritualDay(wall,win)&&ready(l,ROUTINE,wall);
  boolean weekend=win==WEEKEND&&minute>=600&&minute<960&&((wall/86400000L)%4)==0&&weekendReady(l,wall);
  boolean fishReady=fish&&ready(l,FISH,wall);
  if(!routine&&!weekend&&!fishReady)return null;
  int cat=fishReady&&(!(routine||weekend)||rng.nextBoolean())?FISH:ROUTINE;
  for(int attempt=0;attempt<8;attempt++){
   String text=cat==FISH?p(fish?FISH_FEED:FISH_OPEN,rng)+" "+p(FISH_TAIL,rng):routine(rng,win,mood);
   if(text==null||text.isEmpty()||text.length()>72)continue;
   if(!seen(l,text)){remember(l,text,cat,wall);return new Line(text,cat);}
  }
  return null;
 }
 static int pose(int cat,int mood){
  switch(cat){
   case PLAY:return POSE_LAUGH;
   case GRUMPY:return POSE_ANNOYED;
   case COMPANY:case FISH:return POSE_FRIENDLY;
   case ROUTINE:return mood==1?POSE_LAUGH:mood==3||mood==4?POSE_TIRED:POSE_DRY;
   default:return mood==3?POSE_TIRED:POSE_DRY;
  }
 }
 static int banner(int cat,int mood){
  if(cat==PLAY)return Personality.PLAY_BANTER;
  if(cat==ROUTINE&&(mood==3||mood==4))return Personality.MORNING_BANTER;
  if(cat==COMPANY||cat==FISH||cat==ROUTINE)return Personality.FRIENDLY_BANTER;
  return Personality.DRY_BANTER;
 }
}
