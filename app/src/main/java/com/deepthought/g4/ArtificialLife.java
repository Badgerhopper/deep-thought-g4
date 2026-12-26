package com.deepthought.g4;
import java.util.Calendar;

/**
 * Single foreground intention controller. Drives evolve from elapsed experience, not a
 * shuffled list of expressions. Scenes are tools for pursuing a goal, not decisions.
 * All memory is fixed-size and uses the existing LifeEngine Properties save.
 */
final class ArtificialLife {
 static final int COMPANY=0,REST=1,EXPLORE=2,CREATE=3,PLAY=4,CARE=5,WITHDRAW=6,REFLECT=7;
 static final String[] GOALS={"Keep company","Rest","Investigate","Work on a project","Play","Care for fish","Get some space","Contemplate"};
 static final int FEED=1000,VISIT=1001;
 static final int NONE=0,NOISE=1,WAVE=2,TYPING=3,CUP=4,PHONE=5,RETURN=6,TOUCH=7,POKE=8,LIGHT=9,POWER=10;
 final LifeEngine life;
 float fatigue,interest,boredom,connection,frustration,warmth,play,focus,novelty,noise,projectUrge,tankUrge;
 float attentionX,attentionY,depth=1,lidL=1,lidR=1,poseX,poseY,asym,score;
 final float[] utilities=new float[8];
 int goal=COMPANY,phase,action,event,eventGoal,eventAction,lastProject=-1,corner;
 final int[] cornerVisits=new int[4];
 static final float[] CORNER_X={-.17f,.17f,-.10f,.10f},CORNER_Y={-.06f,-.06f,.085f,.085f};
 static final String[] CORNER_NAMES={"the left edge","the right edge","the lower shelf","the upper corner"};
 // Quiet inner voice: grounded in the current need, not picked at random from one big list.
 static final String[] VOICE_COMPANY={
  "You work. I supervise. It is a good arrangement.",
  "Quiet company. I approve of this use of the desk.",
  "I was just thinking. Dangerous habit, I know.",
  "Nothing urgent. I simply like this corner.",
  "You seem busy. I will keep an eye on things.",
  "Still here. Still keeping you company.",
  "This desk is better with you at it.",
  "No need to say anything. I am good at this part.",
  "You have your work. I have my post.",
  "I am not staring. I am paying attention."};
 static final String[] VOICE_REST={
  "Just resting my eyes. For quality assurance.",
  "Low power. Saving my brilliance for later.",
  "A short pause. Even genius needs one.",
  "I am conserving energy. Very efficiently.",
  "Do not mind me. I am recharging.",
  "All this thinking is tiring work.",
  "Eyes closed. Mind idle. Do not disturb.",
  "A short shutdown. No updates required."};
 static final String[] VOICE_EXPLORE={
  "The desk has more corners than I remembered.",
  "I am mapping this place. Slowly. Carefully.",
  "Every angle here tells a slightly different story.",
  "Investigating the surroundings. Standard procedure.",
  "I keep finding new things to stare at.",
  "There is more to this desk than it admits.",
  "Looking around is a full-time job.",
  "I have not seen this angle before. Or have I?"};
 static final String[] VOICE_CREATE={
  "An idea is forming. It is taking its time.",
  "I am working on something. Mostly in my head.",
  "Progress is slow. Progress is still progress.",
  "I think I am close to something. Unsure what.",
  "The trick is to look busy while thinking.",
  "This project is going to be impressive. Eventually.",
  "Half an idea is still a start.",
  "This is going somewhere. Probably."};
 static final String[] VOICE_PLAY={
  "I have a move in mind. You will see.",
  "Do not blink. I am preparing something.",
  "I am being very good. Suspiciously good.",
  "I have an idea. It involves mischief.",
  "Watch this. Or at least pretend to.",
  "A small scheme is taking shape.",
  "I am arranging something. No further details."};
 static final String[] VOICE_CARE={
  "The fish seem calm today.",
  "I checked on the tank. They noticed me.",
  "They swim in circles. I respect the commitment.",
  "The fish have no meetings. Lucky them.",
  "A good day for a little tank watching.",
  "The tank is the calmest part of this desk.",
  "Someone has to keep an eye on the fish."};
 static final String[] VOICE_WITHDRAW={
  "A little quiet. Then I will be good company.",
  "I need a small moment to myself.",
  "Giving myself some space. Nothing personal.",
  "I am taking a brief mental step back.",
  "Peace and quiet. Apparently that is a lot to ask.",
  "I will be in my corner. Literally.",
  "Too much noise. I am retreating for a moment.",
  "One small corner. That is all I ask."};
 static final String[] VOICE_REFLECT={
  "Just collecting my thoughts.",
  "Thinking about the morning. And the ceiling.",
  "A quiet moment. Nothing urgent.",
  "I have been sitting with a thought.",
  "Odd how peaceful a desk can be.",
  "Contemplating the day. It is going fine.",
  "It is a good desk for thinking.",
  "Ideas arrive slowly. I am patient."};
 long last=-1,goalAge,lastChoice,nextRemark,captionAt=-1,eventAt=-1,lastOwner=-1,lastContact=-1,lastSound=-1,startleAt=-1,lastProjectAt,activeStart,activeCompleted,activeFeeds;
 long laughAt=-1,lastNotice=-1,lastWave=-1,nextActionCheck,didAt=-1,pendingAt=-1,returnGap,wallClock;
 long playWaiting,playVisible,sessionStart,playAfter,restAfter,careAfter,inspectAfter,reflectAfter,companyAfter,inviteAt=-1; int playStyle,lastPlayStyle=-1; boolean optionalHobbies,social,poseFree; String blocked="Settling";
 int count;
 boolean owner,person,issued,actionSeen,dirty,wasOwner,rested,eligible,eligibleCare,firstAwake=true;
 String caption="",why="Settling into the desk";
 ArtificialLife(LifeEngine l,long now){
  life=l;if(l.num("alive26.holdUntil",0)>now+30000)l.put("alive26.holdUntil",0);if(l.num("alive26.beatUntil",0)>now+45000)l.put("alive26.beatUntil",0);
  fatigue=load("fatigue",.32f);interest=load("interest",.48f);boredom=load("boredom",.22f);
  connection=load("connection",.36f);frustration=load("frustration",.05f);warmth=load("warmth",.48f);
  play=load("play",.40f);novelty=load("novelty",.35f);focus=load("focus",.48f);
  projectUrge=load("projectUrge",.62f);tankUrge=load("tankUrge",.22f);goal=(int)Math.max(0,Math.min(7,l.num("alive24.goal",COMPANY)));goalAge=Math.max(0,Math.min(60000,l.num("alive24.goalAge",0)));corner=(int)Math.max(0,Math.min(3,l.num("alive24.corner",0)));for(int i=0;i<4;i++)cornerVisits[i]=(int)Math.max(0,Math.min(1000,l.num("alive24.corner"+i,0)));goal=COMPANY;goalAge=0;lastPlayStyle=(int)l.num("alive25.lastPlayStyle",-1);sessionStart=now;playAfter=now+18000;why=reason(goal,false);last=now;lastChoice=now;nextRemark=now+15000L;lastProject=(int)l.num("alive24.lastProject",-1);
 }
 float load(String k,float fallback){return clamp(life.num("alive24."+k,(long)(fallback*1000))/1000f);}
 static float clamp(float v){return Math.max(0,Math.min(1,v));}
 static float approach(float from,float to,float a){return from+(to-from)*Math.max(0,Math.min(1,a));}
 void save(){
  put("fatigue",fatigue);put("interest",interest);put("boredom",boredom);put("connection",connection);
  put("frustration",frustration);put("warmth",warmth);put("play",play);put("projectUrge",projectUrge);put("tankUrge",tankUrge);put("novelty",novelty);put("focus",focus);
  life.put("alive25.lastPlayStyle",lastPlayStyle);life.put("alive24.lastProject",lastProject);life.put("alive24.goal",goal);life.put("alive24.goalAge",Math.min(60000,goalAge));life.put("alive24.corner",corner);for(int i=0;i<4;i++)life.put("alive24.corner"+i,cornerVisits[i]);dirty=false;
 }
 void put(String k,float v){life.put("alive24."+k,Math.round(clamp(v)*1000));}
 void record(String msg){
  long n=life.num("alive24.logCount",0);life.memory.setProperty("alive24.log"+(n%12),msg);life.put("alive24.logCount",n+1);dirty=true;
 }
 void pause(){poseFree=false;playVisible=0;wasOwner=false;last=-1;captionAt=-1;caption="";event=NONE;eligible=eligibleCare=false;lastNotice=-1;returnGap=0;}
 void nightRest(){pause();lastOwner=-1;firstAwake=true;fatigue=.15f;frustration*=.20f;noise=0;focus=.70f;rested=true;goal=REST;goalAge=0;phase=0;issued=false;action=0;actionSeen=false;depth=1;save();}
 void invite(long now){inviteAt=now;signal(TOUCH,now);play=Math.max(.78f,clamp(play+.22f));playAfter=Math.min(playAfter,now+500);}
 void signal(int kind,long now){
  if(kind==NOISE){startleAt=now;frustration=clamp(frustration+.12f);noise=clamp(noise+.14f);lastSound=now;focus=clamp(focus-.12f);}
  else if(kind==WAVE||kind==TOUCH){if(kind==WAVE)lastWave=now;lastContact=now;lastNotice=now;connection=clamp(connection-.22f);warmth=clamp(warmth+.09f);frustration=clamp(frustration-.08f);play=clamp(play+.10f);}
  else if(kind==POKE){startleAt=now;frustration=clamp(frustration+.15f+.14f*(float)(1-life.patience));warmth=clamp(warmth-.04f);lastContact=now;lastNotice=now;}
  else if(kind==TYPING){boredom=clamp(boredom+.045f);interest=clamp(interest+.025f);}
  else if(kind==CUP||kind==PHONE||kind==LIGHT){interest=clamp(interest+.12f);novelty=clamp(novelty+.1f);lastNotice=now;}
  else if(kind==RETURN){lastNotice=now;connection=clamp(connection+.16f);warmth=clamp(warmth+.05f);}
  // A real interruption can be acknowledged without canceling the current project.
  if(event==NONE||kind==NOISE||kind==POKE||now-eventAt>12000){event=kind;eventAt=now;eventGoal=goal;eventAction=action;}
 }
 void update(long now,boolean visible,boolean known,boolean present,boolean stranger,boolean occupied,
             boolean feedingDue,boolean tankEnabled,float pressure,boolean morning,boolean quiet,int level){
  owner=known;person=present;social=present&&!stranger&&(known||lastOwner>=0&&now-lastOwner<25000);eligibleCare=visible&&!quiet;eligible=eligibleCare&&!stranger;
  if(last>=0&&now-last<250&&eligible)return;
  float dt=last<0?0:Math.max(0,Math.min(1000,now-last))/1000f;last=now;
  if(!eligible){captionAt=-1;blocked="Quiet, hidden, or unfamiliar";poseFree=false;if((!visible||quiet)&&goal==PLAY&&phase<3&&action==0){goal=COMPANY;goalAge=0;phase=0;playVisible=playWaiting=0;playAfter=Math.max(playAfter,now+120000);why=reason(COMPANY,false);}return;}
  if(firstAwake){firstAwake=false;if(morning){fatigue=Math.max(fatigue,.48f);frustration=Math.max(frustration,.12f+.22f*(float)(1-life.patience));}}
  if(rested){rested=false;goal=REFLECT;goalAge=0;fatigue=Math.max(fatigue,morning?.55f:.25f);record("Woke from overnight rest; regaining focus");}
  if(known){if(!wasOwner&&lastOwner>=0&&now-lastOwner>=12000){long gap=now-lastOwner;signal(RETURN,now);returnGap=gap;}lastOwner=now;}wasOwner=known;
  if(eventAt>=0&&now-eventAt>40000)event=NONE;
  if(!occupied&&action==0)goalAge+=(long)(dt*1000);
  if(goal==PLAY&&poseFree&&!occupied)playVisible+=(long)(dt*1000);
  if((social||inviteAt>=0&&now-inviteAt<10000)&&now>=playAfter&&play>.68f&&goal!=PLAY&&!occupied&&fatigue<.76f&&frustration<.40f)playWaiting=Math.min(30000,playWaiting+(long)(dt*1000));else if(play<.55f||frustration>.55f||now<playAfter)playWaiting=0;
  noise=approach(noise,pressure,dt/4);
  // A persistent sound is stressful, not a fresh excuse to play another clip.
  frustration=clamp(frustration+dt*(noise>.35f?.014f*noise*(float)(1.15-.3*life.patience):-.0035f*(float)(.8+.4*life.patience)));
  fatigue=clamp(fatigue+dt*(goal==REST&&!occupied?-.009f:goal==WITHDRAW?-.002f:occupied?.00085f:.00030f));
  interest=clamp(interest+dt*(goal==EXPLORE&&!occupied?-.006f:goal==CREATE&&occupied?-.0025f:.0011f*(float)(.7+life.curiosity*.6)));
  boredom=clamp(boredom+dt*(occupied?-.002f:goal==PLAY||goal==EXPLORE?-.004f:goal==REFLECT?-.0006f:.0013f));
  connection=clamp(connection+dt*(social?(goal==COMPANY?-.0016f:.001f):.0007f));
  warmth=approach(warmth,known?.52f+.20f*(float)life.familiarity+.10f*(float)life.play:.45f,dt/240);
  play=clamp(play+dt*(goal==PLAY?0:fatigue>.7f||frustration>.5f?-.0007f:.00085f*(float)(.7+.6*life.play)));
  novelty=clamp(novelty+dt*(goal==EXPLORE?-.006f:.0014f));
  focus=approach(focus,goal==CREATE||goal==EXPLORE?.85f:noise>.35f?.24f:.58f,dt/25);
  projectUrge=clamp(projectUrge+dt*(action!=0&&action!=FEED&&action!=VISIT&&!(action>=101&&action<=105)?-.006f:.00078f*(float)(.7+life.curiosity*.6)));
  tankUrge=clamp(tankUrge+dt*(action==FEED||action==VISIT?-.012f:.00017f));
  if(event==NONE&&noise>.52f&&frustration>.33f&&now>=nextRemark){event=NOISE;eventAt=now;eventGoal=goal;eventAction=action;}
  if(level<=0&&!feedingDue){goal=COMPANY;issued=true;captionAt=-1;return;}
  publish(now);
  // An in-progress renderer is committed; only its real completion or an input may end it.
  if(occupied||action!=0){blocked="Occupied by a real scene";if(action>=19&&action<=26&&event==NOISE)maybeRemark(now,social,true);return;}
  float activity=.65f+level*.005f;
  utilities[COMPANY]=social?.20f+.54f*connection+.19f*warmth-.33f*frustration:.17f;
  utilities[REST]=.09f+.95f*fatigue+(morning?.04f:0)-.22f*noise;
  utilities[EXPLORE]=(.10f+.55f*interest+.24f*novelty+.16f*boredom-.30f*fatigue)*activity;
  utilities[CREATE]=optionalHobbies?(.08f+.58f*projectUrge+.16f*interest+.12f*focus-.28f*fatigue-.34f*frustration)*activity:-2;
  utilities[PLAY]=((social||inviteAt>=0&&now-inviteAt<10000)&&now>=playAfter?.06f+.66f*play+.28f*boredom+.12f*warmth-.36f*fatigue-.45f*frustration+.38f*(playWaiting/30000f):-1)*activity;
  utilities[CARE]=feedingDue?2.0f:tankEnabled&&now>=careAfter&&tankUrge>.65f?.08f+.80f*tankUrge+.09f*interest:-2;
  utilities[WITHDRAW]=.03f+1.12f*frustration+.18f*noise;
  utilities[REFLECT]=.28f+.16f*focus+.18f*(1-boredom)-.18f*frustration;
  if(goal==CARE&&!feedingDue&&issued)utilities[CARE]-=.45f;
  if(goal==CREATE&&issued)utilities[CREATE]=-2;
  if(inviteAt>=0&&now-inviteAt<15000&&now>=playAfter&&frustration<.55f&&goal!=PLAY)utilities[PLAY]+=.65f;
  if(goal==PLAY&&phase>=3)utilities[PLAY]=-2;
  if(goal!=REST&&now<restAfter&&fatigue<.85f)utilities[REST]=-2;
  if(goal!=EXPLORE&&now<inspectAfter)utilities[EXPLORE]=-2;
  if(goal!=REFLECT&&now<reflectAfter)utilities[REFLECT]-=.22f;
  if(goal!=COMPANY&&now<companyAfter)utilities[COMPANY]-=.12f;
  if(goal==REST&&(goalAge>52000||fatigue<.24f&&goalAge>12000))utilities[REST]=-2;
  if(goal==CARE&&!feedingDue&&issued)utilities[CARE]=-2;
  if(goal==EXPLORE&&goalAge>26000)utilities[EXPLORE]=-2;
  if(goal==REFLECT&&goalAge>60000)utilities[REFLECT]-=.36f;
  if(goal==CREATE&&!optionalHobbies)utilities[CREATE]=-2;
  // No rotation bag, random mood, or independent per-animation timer. Persistence
  // follows motivation, and an inertia margin avoids rapid goal oscillation.
  int best=goal;for(int k=0;k<utilities.length;k++)if(utilities[k]>utilities[best])best=k;
  boolean urgent=feedingDue&&best==CARE||frustration>.72f&&best==WITHDRAW||best==PLAY&&inviteAt>=0&&now-inviteAt<15000&&frustration<.55f;
  boolean committed=goal==PLAY&&(phase<3&&playVisible<14500||laughAt>=0&&now-laughAt<2300);
  if(best!=goal&&(urgent||!committed&&goalAge>=12000&&(utilities[best]>utilities[goal]+.12f||goal==PLAY&&phase>=3||utilities[goal]<-1))){
   int previous=goal;
   if(previous==REST)restAfter=now+150000;
   if(previous==EXPLORE)inspectAfter=now+95000;
   if(previous==REFLECT)reflectAfter=now+75000;
   if(previous==COMPANY)companyAfter=now+35000;
   if(previous==CARE)careAfter=Math.max(careAfter,now+20*LifeEngine.MIN);
   if(previous==PLAY){playAfter=Math.max(playAfter,now+180000);playWaiting=0;}
   goal=best;goalAge=0;phase=0;playVisible=0;issued=false;
   if(best==PLAY){playStyle=fatigue>.60f?1:interest>.84f?2:0;if(playStyle==lastPlayStyle)playStyle=playStyle==0?(fatigue>.42f?1:2):0;lastPlayStyle=playStyle;life.put("alive25.lastPlayStyle",playStyle);inviteAt=-1;}
lastChoice=now;score=utilities[best];
   if(best==EXPLORE){int least=(corner+1)%4;for(int k=0;k<4;k++)if(cornerVisits[k]<cornerVisits[least])least=k;corner=least;cornerVisits[corner]=Math.min(1000,cornerVisits[corner]+1);if(cornerVisits[corner]>=1000)for(int k=0;k<4;k++)cornerVisits[k]/=2;}
   why=reason(best,feedingDue);record(GOALS[best]+" — "+why+" ("+Math.round(score*100)+")");count++;
   life.put("alive24.decisions",life.num("alive24.decisions",0)+1);
  }
  // An early look toward the user is acknowledgement, not an obligation to abandon a task.
  if(goal==PLAY&&phase==0&&(playStyle==0?depth<.23f:playVisible>=3300))phase=1;
  if(goal==PLAY&&phase==1&&playVisible>(playStyle==1?7000:5200))phase=2;
  if(goal==PLAY&&phase==2&&(playStyle==0?depth>1.04f:playVisible>9000)){phase=3;laughAt=now;playWaiting=0;playAfter=now+180000;play=Math.min(.22f,clamp(play-.55f));boredom=clamp(boredom-.20f);record("Play fulfilled by a visible playful moment");}
  if(goal==PLAY&&phase<3&&playVisible>=14500){phase=3;playWaiting=0;playAfter=now+180000;record("Play opportunity ended without completing");}
  blocked=committed?"Finishing a physical play impulse":best==goal?"Current need has priority":"Considering "+GOALS[best]+"; waiting for a stronger need";
  if(goal==REST&&lastContact>=0&&now-lastContact<1600){fatigue=clamp(fatigue-dt*.02f);}
  maybeRemark(now,social,occupied);
 }
 String reason(int k,boolean feed){
  switch(k){case COMPANY:return "familiar presence and wish for company";case REST:return "energy running low";
   case EXPLORE:return "unresolved curiosity, need to look farther";case CREATE:return "focus and unfinished interests outweigh boredom";
   case PLAY:return "energy, playful urge and familiar audience";case CARE:return feed?"fish meal is due":"interest in the fish";
   case WITHDRAW:return "noise or unwanted contact increased irritation";default:return "content to think without performing";}
 }
 int request(long now,long wall,boolean occupied,boolean feedingDue,boolean tankEnabled){
  if(!eligibleCare||occupied||action!=0)return 0;
  if(feedingDue){if(goal!=CARE){goal=CARE;goalAge=0;phase=0;issued=false;why=reason(CARE,true);record("Care for fish — "+why);}return FEED;}
  if(!eligible||life.level<=0||issued||now<nextActionCheck)return 0;nextActionCheck=now+1000;
  if(goal==PLAY&&owner&&play>.90f&&warmth>.60f&&frustration<.15f&&phase==0&&goalAge>=1000&&playWaiting>=24000&&now-sessionStart>15*LifeEngine.MIN){int id=secret(wall);if(id!=0)return id;}
  if(goalAge<4500)return 0;
  if(goal==CARE&&tankEnabled&&now>=careAfter&&tankUrge>.65f&&wall-life.num("alive24.tankAt",0)>20*LifeEngine.MIN)return VISIT;
  if(goal!=CREATE||!optionalHobbies)return 0;
  if(fatigue>.72f||frustration>.55f||now-lastProjectAt<45000&&lastProjectAt>0)return 0;
  // Select a way to satisfy the work intention: learned preference, unfinished work,
  // time since use, visible progress, and explicit feedback; never a shuffle bag.
  int best=0;double high=-1;
  for(int id=23;id<=27;id+=4){
   long old=life.num("alive24.used."+id,0);if(old>0&&wall-old<12*LifeEngine.MIN)continue;
   double value=life.hobbyWeight(id)+(id==23&&life.books%12>0?.45:0)+(id==24&&life.builds%6>0?.55:0)+(id==22?interest*.85:0)+(id==19?1-fatigue:0);
   if(old>0)value-=2.1*Math.max(0,1-(wall-old)/(90.0*LifeEngine.MIN));
   if(id==lastProject)value-=1.3;
   if(value>high){high=value;best=id;}
  }
  return best;
 }
 int secret(long wall){
  long day=SurpriseEngine.day(wall);
  long count=life.num("surprise.day",-1)==day?life.num("surprise.today",0):0;
  if(count>=2||wall-life.num("surprise.last",0)<45*LifeEngine.MIN)return 0;
  long minutes=life.num("ownerMinutes",0),days=life.num("sharedDays",0),done=life.num("completed",0);
  int best=0;double score=-1;
  for(int id=101;id<=103;id+=2){
   boolean unlocked=id==101?done>=2:id==102?done>=8&&life.play>.40:id==103?days>=2||minutes>=90:id==104?(days>=3||minutes>=240)&&life.play>.45:days>=5||minutes>=480;
   long used=life.num("surprise.used."+id,0);if(!unlocked||used>0&&wall-used<6*60*LifeEngine.MIN)continue;
   double v=life.behaviorWeight(id)+(id==101&&fatigue>.40f?.5:0)+(id==104&&play>.80f?.3:0);
   if(v>score){score=v;best=id;}
  }
  return best;
 }
 void beginAction(int id,long now,long wall){
  if(id==0)return;action=id;issued=true;actionSeen=false;activeStart=now;activeCompleted=life.num("completed",0);activeFeeds=life.num("aquarium.feedCount",0);
  if(id==FEED||id==VISIT){careAfter=now+20*LifeEngine.MIN;life.put("alive24.tankAt",wall);record("Aquarium — "+(id==FEED?"meal obligation":"watching the fish"));}
  else if(id>=101&&id<=105){long day=SurpriseEngine.day(wall);if(life.num("surprise.day",-1)!=day){life.put("surprise.day",day);life.put("surprise.today",0);}life.put("surprise.today",life.num("surprise.today",0)+1);life.put("surprise.used."+id,wall);life.put("surprise.last",wall);record("A playful impulse became a small surprise");}
  else{lastProject=id;lastProjectAt=now;life.put("alive24.used."+id,wall);record("Pursuing project — "+(id>=128?LivingStories.name(id):life.hobbyName(id)));}
 }
 void observeAction(long now,boolean running){
  if(action==0)return;if(running){actionSeen=true;return;}
  if(!actionSeen&&now-activeStart<1500)return;
  boolean success=action==FEED?life.num("aquarium.feedCount",0)!=activeFeeds&&life.num("aquarium.lastFeed",0)>0:action==VISIT?now-activeStart>=15000:life.num("completed",0)>activeCompleted;
  if(success){if(action==FEED||action==VISIT)tankUrge=clamp(tankUrge-.65f);else if(action>=101&&action<=105){play=clamp(play-.48f);phase=3;playWaiting=0;playAfter=now+180000;}else projectUrge=clamp(projectUrge-.55f);focus=clamp(focus+.09f);interest=clamp(interest-.28f);boredom=clamp(boredom-.36f);warmth=clamp(warmth+.035f);rememberDid(didText(action),now);life.memory.setProperty("alive26.pending","");record("Goal progressed — completed a real action");}
  else{if(action==FEED||action==VISIT)tankUrge=clamp(tankUrge-.20f);else if(action>=101&&action<=105){play=clamp(play-.20f);phase=3;playWaiting=0;playAfter=now+180000;}else projectUrge=clamp(projectUrge-.16f);focus=clamp(focus-.07f);interest=clamp(interest+.05f);String pending=pendingText(action);if(pending!=null){life.memory.setProperty("alive26.pending",pending);life.put("alive26.pendingAt",now);}record("Interrupted — saved progress retained");}
  action=0;actionSeen=false;dirty=true;
 }
 void clock(long wall){wallClock=wall;}
 boolean beatActive(long now){long until=life.num("alive26.beatUntil",0);return until>now&&until-now<=45000;}
 /** Extends the director stage hold and drops a hold left over from an earlier phone boot. */
 void holdStage(long now,long until){
  long stored=life.num("alive26.holdUntil",0);if(stored>now+30000)stored=0;
  if(until>stored)life.put("alive26.holdUntil",until);
  else if(stored!=life.num("alive26.holdUntil",0))life.put("alive26.holdUntil",stored);
 }
 void publish(long now){
  life.put("alive26.tone",tone());life.put("alive26.toneAt",now);
  long hold=0;if(captionAt>=0&&now-captionAt<12000)hold=captionAt+12500;
  if(goal==PLAY||goal==CARE||goal==REST)hold=Math.max(hold,now+6000);
  holdStage(now,hold);
 }
 /** The current need sets the tone the daily mood and character bits use. 0 calm, 1 playful, 2 dry, 3 sleepy, 4 grumpy. */
 int tone(){
  if(frustration>.50f||goal==WITHDRAW)return 4;
  if(goal==PLAY)return 1;
  if(goal==REST||fatigue>.66f)return 3;
  if(goal==CREATE||goal==EXPLORE||goal==REFLECT)return 2;
  return 0;
 }
 String projectName(int id){
  if(id==VISIT||id==FEED)return "the tank";
  if(id>=19&&id<=27)return life.hobbyName(id);
  if(id>=101&&id<=105)return "that bit of mischief";
  return "my project";
 }
 String didText(int id){
  if(id==FEED)return "fed the fish";
  if(id==VISIT)return "watched the fish swim";
  if(id==19)return "tended my plants";
  if(id==20)return "worked on a painting";
  if(id==21)return "sorted a few of my collected things";
  if(id==22)return "ran a small experiment";
  if(id==23)return "read a few more pages";
  if(id==24)return "worked on a small build";
  if(id==25)return "worked on a puzzle";
  if(id==26)return "watched the insects";
  if(id==27)return "watched the stars";
  if(id>=101&&id<=105)return "got up to some small mischief";
  return "worked on a small project";
 }
 String pendingText(int id){
  if(id==FEED||id==VISIT)return null;
  return "I will get back to "+projectName(id)+" when things settle.";
 }
 void rememberDid(String text,long now){
  life.memory.setProperty("alive26.did",text);life.put("alive26.didAt",now);life.put("alive26.didWall",wallClock>0?wallClock:0);dirty=true;
 }
 long didStamp(){long dw=life.num("alive26.didWall",0);return dw>0?dw:life.num("alive26.didAt",0);}
 /** Freshness uses wall time when known, so a phone reboot cannot resurrect old work as a recent thought. */
 boolean didFresh(long now,long window){
  long da=life.num("alive26.didAt",0);if(da<=0)return false;
  long dw=life.num("alive26.didWall",0);
  if(dw>0&&wallClock>0)return wallClock>=dw&&wallClock-dw<window;
  return now>=da&&now-da<window;
 }
 static final int SAID=8;
 boolean saidRecently(String text){
  for(int i=0;i<SAID;i++)if(text.equals(life.memory.getProperty("alive26.said."+i,"")))return true;
  return false;
 }
 void rememberSaid(String text){
  for(int i=SAID-1;i>0;i--)life.memory.setProperty("alive26.said."+i,life.memory.getProperty("alive26.said."+(i-1),""));
  life.memory.setProperty("alive26.said.0",text);
 }
 String pickVoice(String[] pool,String key){
  long mask=life.num("alive26.mask."+key,0),all=(1L<<pool.length)-1;
  int prev=(int)life.num("alive26.last."+key,-1);
  for(int attempt=0;attempt<8;attempt++){
   if((mask&all)==all)mask=0;
   int count=0;for(int i=0;i<pool.length;i++)if((mask&(1L<<i))==0&&i!=prev)count++;
   if(count==0){mask=0;count=pool.length-1;}
   if(count<=0)return null;
   int roll=life.rng.nextInt(count),chosen=0;
   for(int i=0;i<pool.length;i++)if((mask&(1L<<i))==0&&i!=prev&&roll--==0){chosen=i;break;}
   String text=pool[chosen];mask|=1L<<chosen;prev=chosen;
   if(!saidRecently(text)){life.put("alive26.mask."+key,mask);life.put("alive26.last."+key,prev);return text;}
  }
  return null;
 }
 /** A quiet thought that follows from what he is doing, remembers, or left unfinished. */
 String innerVoice(long now){
  if(goalAge<6000)return null;
  String pending=life.memory.getProperty("alive26.pending","");
  long pa=life.num("alive26.pendingAt",0);
  if(!pending.isEmpty()){
   if(pa<=0||now<pa||now-pa>=25*LifeEngine.MIN)life.memory.setProperty("alive26.pending","");
   else{
    life.memory.setProperty("alive26.pending","");
    if(!saidRecently(pending)&&!pending.equals(life.memory.getProperty("alive25.lastRemark","")))return pending;
   }
  }
  String did=life.memory.getProperty("alive26.did","");
  if(!did.isEmpty()&&didFresh(now,45*LifeEngine.MIN)&&life.num("alive26.didTold",-1)!=didStamp()){
   life.put("alive26.didTold",didStamp());
   String done=life.rng.nextBoolean()?"Earlier I "+did+".":"I "+did+" earlier.";
   if(!saidRecently(done)&&!done.equals(life.memory.getProperty("alive25.lastRemark","")))return done;
  }
  if(goal==EXPLORE&&life.rng.nextInt(3)==0){
   String line="Still wondering about "+CORNER_NAMES[corner]+".";
   if(!saidRecently(line))return line;
  }
  switch(goal){
   case REST:return pickVoice(VOICE_REST,"qrest");
   case EXPLORE:return pickVoice(VOICE_EXPLORE,"qexplore");
   case CREATE:return pickVoice(VOICE_CREATE,"qcreate");
   case PLAY:return pickVoice(VOICE_PLAY,"qplay");
   case CARE:return pickVoice(VOICE_CARE,"qcare");
   case WITHDRAW:return pickVoice(VOICE_WITHDRAW,"qwithdraw");
   case REFLECT:return pickVoice(VOICE_REFLECT,"qreflect");
   default:return pickVoice(VOICE_COMPANY,"qcompany");
  }
 }
 String eventRemark(long now){
  String spoken=null;
  switch(event){
   case NOISE:if(frustration>.24f){String intent=eventAction>=19&&eventAction<=27?"working on "+life.hobbyName(eventAction):eventGoal==REST?"trying to rest":eventGoal==CREATE?"concentrating":eventGoal==EXPLORE?"investigating something":"thinking";spoken="I was "+intent+". "+(frustration>.72f?"Apparently silence is a luxury.":"Was that necessary?");}break;
   case TYPING:if(boredom>.25f||frustration>.20f||eventGoal==REFLECT)spoken=eventGoal==REST?"So much for a quiet rest.":frustration>.43f?"Is the keyboard personally responsible for something?":eventGoal==REFLECT?"Ah. The thrilling soundtrack of office life.":"That sounds suspiciously like work.";break;
   case CUP:spoken=fatigue>.55f?"Refreshments? I could use some energy.":warmth>.55f?"Enjoy. I'll be here contemplating.":"A cup for you. Naturally.";break;
   case PHONE:spoken=connection>.45f?"I see I have competition.":"Another screen. How ambitious.";break;
   case RETURN:{
    String did=life.memory.getProperty("alive26.did","");
    if(returnGap>=3*LifeEngine.MIN&&!did.isEmpty()&&didFresh(now,4*60*LifeEngine.MIN)&&life.num("alive26.didTold",-1)!=didStamp()){spoken="You were away. I "+did+".";returnGap=0;life.put("alive26.didTold",didStamp());}
    else if(connection>.55f)spoken=warmth>.55f?"Ah, you're back.":"The desk appears to have survived.";
    break;}
   case POKE:if(frustration>.6f)spoken="Personal space. A fascinating concept.";break;
   case LIGHT:if(interest>.6f)spoken="Something changed out there.";break;
   case POWER:if(fatigue>.65f)spoken="A little energy would be welcome.";break;
  }
  return spoken;
 }
 String clockLine(){
  if(wallClock<=0||goal!=COMPANY&&goal!=REFLECT&&goal!=CARE)return null;
  Calendar c=Calendar.getInstance();c.setTimeInMillis(wallClock);
  int minute=c.get(Calendar.HOUR_OF_DAY)*60+c.get(Calendar.MINUTE),dow=c.get(Calendar.DAY_OF_WEEK);
  DialogueComposer.Line line=DialogueComposer.timed(life,life.rng,wallClock,minute,dow,tone());
  return line==null?null:line.text;
 }
 void maybeRemark(long now,boolean known,boolean occupied){
  boolean noisePass=occupied&&event==NOISE;
  if(!known||now<nextRemark||occupied&&!noisePass)return;
  if(beatActive(now))return;
  String spoken=null;boolean grounded=false;
  if(event!=NONE&&event!=WAVE&&event!=TOUCH){
   spoken=eventRemark(now);event=NONE;
   if(spoken==null){nextRemark=now+90000;return;}
   grounded=true;
  }else if(event!=NONE&&now-eventAt>12000){event=NONE;}
  if(spoken==null){
   if(captionAt>=0&&now-captionAt<11500)return;
   spoken=clockLine();if(spoken==null)spoken=innerVoice(now);if(spoken==null)return;
  }
  if(spoken.equals(life.memory.getProperty("alive25.lastRemark",""))||saidRecently(spoken)){nextRemark=now+90000;return;}
  life.memory.setProperty("alive25.lastRemark",spoken);rememberSaid(spoken);
  caption=spoken;captionAt=now;
  holdStage(now,captionAt+12500);
  nextRemark=now+(grounded?(frustration>.40f?95000:150000):90000+life.rng.nextInt(60000));
  record((grounded?"Comment grounded in recent event: ":"Quiet thought shared: ")+spoken);
  life.put("alive24.remarks",life.num("alive24.remarks",0)+1);
 }
 String caption(long now){return captionAt>=0&&now-captionAt<11000?caption:"";}
 float captionAlpha(long now){return Core.ease((now-captionAt)/400f)*Core.ease((11000-(now-captionAt))/750f);}
 boolean laughing(long now){return laughAt>=0&&now-laughAt<1900;}
 boolean resting(){return goal==REST&&fatigue>.25f;}

 void pose(EyeAct e,long now,float dt,boolean free,boolean known){
  poseFree=free;float a=1-(float)Math.exp(-dt/650f),z=1,l=1,r=1,px=0,py=0;
  if(free){
   switch(goal){
    case REST:z=.70f;l=.14f+.30f*(1-fatigue);r=l*.88f;py=.06f;break;
    case EXPLORE:z=.18f+.46f*(1-interest);px=CORNER_X[corner];py=CORNER_Y[corner];l=corner%2==0?1.04f:.86f;r=corner%2==0?.86f:1.04f;break;
    case REFLECT:z=.88f;l=.82f;r=.92f;py=.024f;break;
    case WITHDRAW:z=.76f;l=.60f;r=.82f;px=.05f;py=.035f;break;
    case PLAY:
     if(playStyle==0){z=phase<2?.17f:phase==2?1.16f:1.02f;l=phase==1?.72f:1;r=phase==1?.90f:1;px=phase<2?.065f:0;}
     else if(playStyle==1){z=phase<2?.78f:1.02f;l=phase==0?.075f:phase==1?.12f:1.12f;r=phase==0?.075f:phase==1?.48f:1.10f;py=phase<2?.052f:0;}
     else{z=phase==0?.80f:phase==1?1.12f:1.02f;px=phase<2?(corner%2==0?-.10f:.10f):0;py=phase==1?-.035f:0;l=phase==1?.68f:1;r=phase==1?1.13f:1;}
     break;
    case CREATE:z=.86f;l=.90f;r=.76f;py=.035f;break;
    case COMPANY:z=.98f+.08f*connection;l=1+.09f*warmth;r=1+.06f*warmth;break;
   }
   l*=1-.47f*frustration;r*=1-.27f*frustration;if(goal==REST&&frustration>.30f){l=Math.max(l,.32f);r=Math.max(r,.48f);}
   if(lastNotice>=0&&now-lastNotice<3000){float n=Core.ease((now-lastNotice)/300f)*Core.ease((3000-(now-lastNotice))/700f);l=approach(l,1.12f,n*.65f);r=approach(r,1,n*.65f);px*=1-n;py*=1-n;z=approach(z,1,n*.28f);}
   if(startleAt>=0&&now-startleAt<850){float surprise=Core.ease((now-startleAt)/100f)*Core.ease((850-(now-startleAt))/450f);l*=1+.19f*surprise;r*=1+.19f*surprise;py-=.035f*surprise;}
   if(laughing(now)){float t=(now-laughAt)/1000f;float f=Core.ease(t/.25f)*Core.ease((1.9f-t)/.45f);l*=1-.44f*f;r*=1-.44f*f;py-=.022f*f*(float)Math.sin(t*15);}
  }
  depth=approach(depth,z,1-(float)Math.exp(-dt/(goal==PLAY&&phase==2?240f:1750f)));
  poseX=approach(poseX,px,a);poseY=approach(poseY,py,a);lidL=approach(lidL,l,a);lidR=approach(lidR,r,a);asym=approach(asym,(r-l)*.018f,a);
  if(free){e.dx+=poseX;e.dy+=poseY+.003f*(float)Math.sin(now*.0018);e.left*=lidL;e.right*=lidR;e.asym+=asym;e.light*=1-.16f*fatigue;}
 }
 int surfaceMood(){return frustration>.45f?CompanionState.ANNOYED:goal==EXPLORE?CompanionState.CURIOUS:warmth>.60f&&goal==COMPANY?CompanionState.CONTENT:CompanionState.CALM;}
 String summary(){
  StringBuilder b=new StringBuilder(GOALS[goal]+" — "+why+"\n"+blocked+" · phase "+phase+" · social "+(social?"available":"not confirmed")+"\nPlay waiting "+(playWaiting/1000)+" s · play cooldown "+Math.max(0,(playAfter-last)/1000)+" s · current intention "+(goalAge/1000)+" s\nEnergy "+Math.round((1-fatigue)*100)+" · curiosity "+Math.round(interest*100)+" · boredom "+Math.round(boredom*100)+"\nConnection "+Math.round(connection*100)+" · irritation "+Math.round(frustration*100)+" · play "+Math.round(play*100)+"\nProject urge "+Math.round(projectUrge*100)+" · fish interest "+Math.round(tankUrge*100)+"\nRecent decisions:");
  long n=life.num("alive24.logCount",0);for(long i=Math.max(0,n-8);i<n;i++)b.append('\n').append(life.memory.getProperty("alive24.log"+(i%12),""));
  return b.toString();
 }
}
