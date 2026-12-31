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
static final int NONE=0,NOISE=1,WAVE=2,TYPING=3,CUP=4,PHONE=5,RETURN=6,TOUCH=7,POKE=8,LIGHT=9,POWER=10,FACE=11,ARRIVE=12,LEAVE=13,KNOCKS=14,RHYTHM=15;
 final LifeEngine life;
 float fatigue,interest,boredom,connection,frustration,warmth,play,focus,novelty,noise,projectUrge,tankUrge;
 float attentionX,attentionY,depth=1,lidL=1,lidR=1,poseX,poseY,asym,score;
 final float[] utilities=new float[8];
 // A mood is an enduring affect, separate from the current intention or who is looking at him.
 static final int EVEN=0,DRY=1,CONTENTED=2,INQUISITIVE=3,MISCHIEVOUS=4,IRRITABLE=5,WEARY=6;
 static final String[] MOODS={"Even","Dry","Contented","Inquisitive","Mischievous","Irritable","Weary"};
 // Each line expresses an attitude, not its diagnostic name. Quiet, affectionate
 // and thoughtful lines remain alongside the dry humour.
 static final String[][] MOOD_VOICE={
  {"Nothing urgent, for once.","We can leave things as they are.","A perfectly acceptable stretch of silence.","No objection from this corner."},
  {"Well. That was an interesting use of time.","I shall give that the consideration it deserves.","A small pause in proceedings. An improvement.","I have no notes. That is unusual.","The desk seems determined to remain a desk.","Perhaps that was the intention. One hopes."},
  {"This will do rather nicely.","Not every moment needs improving.","There is something to be said for good company.","I could stay like this for a while.","The quiet is rather pleasant, actually.","We seem to be doing all right."},
  {"There is more to that than meets the eye.","I might have been looking at that all wrong.","Something about this merits a second look.","I wonder what I have overlooked.","A thought has occurred. I shall investigate.","The ordinary things are usually the interesting ones."},
  {"I have an idea. Do not look so concerned.","No, absolutely nothing is being planned.","I shall behave impeccably. For the time being.","Let us see if you are paying attention.","A very small experiment. Probably harmless.","There is no reason to suspect me. Yet."},
  {"I preferred the previous arrangement.","I was having a perfectly adequate morning.","I shall reserve judgement. With some effort.","I had almost attained a state of peace.","I am exercising considerable restraint.","If we could all be a little less necessary.","A moment's peace would be quite extravagant."},
  {"Even my thoughts are sitting down.","I shall return to the matter in due course.","The world can manage without me for a moment.","I think that is quite enough exertion.","A brief pause seems entirely defensible.","My ambitions are having a little lie down."}};
 int affect=DRY;long affectSince;float morningResidue;long lastMorningDay=-1;
 // V36: personal presence, expression and conversation are separate from recognition.
 long lastPresenceAt=-1,arrivalGap=-1,greetingQuietUntil=-1,lastContextRemark=-600000L,lastGreetingVoice=-1,lastTouchVoice=-1,lastQuietVoice=-1,lastRoutineVoice=-1;
 int morningStyle=WEARY,soloRemarks,contextRemarks,expressiveRemarks;
 long lastWaveMotion=-60000L,lastDirectWaveSpeech=-6000000L;
 int motionNoticeSide=1,waveMotionNotices,waveMotionSuppressed,composedRemarks,shownCaptions,shownDirectorCaptions,lastThoughtTopic=-1;
 String extendedSaid="|",recentStems="|",lastShownCaption="",lastShownSource="";
 final String[] recentShown=new String[8];final long[] thoughtTopicAt=new long[9];
 void noteCaptionRendered(String line,String source,float alpha){
  if(line==null||line.isEmpty()){lastShownCaption="";lastShownSource="";return;}
  if(alpha<.18f||line.equals(lastShownCaption)&&source.equals(lastShownSource))return;
  lastShownCaption=line;lastShownSource=source;
  recentShown[shownCaptions%recentShown.length]=source+": "+line;shownCaptions++;
  if("mind".equals(source))shownDirectorCaptions++;
 }
 // The camera measures lateral motion, not hands. Respond visually, without asserting a wave,
 // recording a personal interaction, or queuing dialogue that starves independent thought.
 boolean observeWaveLikeMotion(long now,int side){
  if(now-lastWaveMotion<45000L){waveMotionSuppressed++;return false;}
  lastWaveMotion=now;motionNoticeSide=side<0?-1:1;waveMotionNotices++;return true;
 }

 final long[] shownAt={-1,-1,-1,-1,-1};final int[] shownCount=new int[5];
 void noteVisibleGesture(int kind,long start){if(start>=0&&shownAt[kind]!=start){shownAt[kind]=start;shownCount[kind]++;}}
 static int morningForDay(long day){long z=day*0x9e3779b97f4a7c15L;z^=z>>>33;z*=0xff51afd7ed558ccdL;z^=z>>>33;int k=(int)(z&3);return k==0?DRY:k==1?IRRITABLE:k==2?CONTENTED:WEARY;}

 long ownerLiftAt=-1,ownerStableSince=-1,lastTypingAt=-1,lastGentleMoodAt=-600000L;
 boolean ownerLiftArmed=true;float mirror;long yawnAt=-1,nextYawn=-1,yawnReplyDue=-1,calmAfterAt=-1,workSince=-1;final long[] replyAt=new long[32];int yawnKind,calmKind,idleKind,routineKind,lastIdleKind=-1;long calmAt=-1,calmUntil=-1,nextCalm=-1,softHelloAt=-1,softByeAt=-1,napAt=-1,napUntil=-1,wakeAt=-1,nextNap=-1,touchAt=-1,idleAt=-1,nextIdle=-1,routineAt=-1,nextRoutine=-1,lastCalmMemoryAt=-1;
 float temper;int bit=-1;long bitDay=-1;java.util.Random quirk=new java.util.Random(1);
 // V28 personality core: lasting traits, slow bond, unfinished work.
 float curiosity=-1,sociability=-1,playfulness=-1,calm=-1,bond;
 long traitDay=-1,createDoneAt=-1,lastCueAt=-1;int unfinishedId=-1,lastCue;int tGentle,tRough,tCare,tWork,tPlay;boolean traitsReady;
 long lastLoudAt=-1,lastSeenAt=-1;float prevPressure;boolean wasStranger,strangerNow;
 long eventDue=-1,lastReactAt=-10000,bitLook=-1,ticAt=-1,nextTic=-1;int ticKind;
 long fixAt=-1,nextFix=-1,soundLook=-1,rhythmAt=-1,knockAt=-1,fishViewAt=-1;
 long payoffAt=-1,nextSetupAt=-1,projectMutterNext=-1,ownerSeenFrom=-1,lastLeave=-1000000;
 int setupIndex=-1,lastSetup=-1,patternCount,actionDay=-1,wavesToday,pokesToday,noisesToday;long patternLastAt=-1,lastWaveWall,lastPokeWall,lastNoiseWall;
 boolean tankOn,cameraUp;
 final java.util.Random fixRng=new java.util.Random(0x51F7C0DEL);
 int goal=COMPANY,phase,action,event,eventGoal,eventAction,lastProject=-1,corner;
 final int[] cornerVisits=new int[4];
 static final float[] CORNER_X={-.17f,.17f,-.10f,.10f},CORNER_Y={-.06f,-.06f,.085f,.085f};
 static final String[] CORNER_NAMES={"the left edge","the right edge","the lower shelf","the upper corner"};
 // Quiet inner voice: grounded in the current need, not picked at random from one big list.
 static final String[] VOICE_COMPANY={
  "Carry on. I shall supervise from a safe distance.",
  "Quiet company. I approve of this use of the desk.",
  "I was just thinking. Dangerous habit, I know.",
  "Nothing urgent. I simply like this corner.",
  "You seem busy. I shall keep an eye on things.",
  "Still here. Still keeping you company.",
  "This desk is better with you at it.",
  "No need to say anything. I am good at this part.",
  "You have your work. I have my post.",
  "I am not staring. I am paying attention.",
  "Right. I shall supervise. From a safe distance.",
  "Carry on. I have seen worse. Recently, even.",
  "I am not slacking. I am providing moral support.",
  "Do not mind me. I am being excellent nearby.",
  "Splendid. Another productive day of watching you.",
  "You work. I shall sit here and look indispensable.",
  "No need to thank me. I have done nothing. Beautifully.",
  "I see you are busy. I shall continue being decorative.",
  "We make a good team. You do things; I observe.",
  "Take your time. I have cleared my schedule. Forever."};

 static final String[] VOICE_REST={
  "Resting my eyes. For quality assurance, naturally.",
  "Low power. Saving my brilliance for later.",
  "A short pause. Even genius needs one.",
  "Conserving energy. Very efficiently, I might add.",
  "Do not mind me. I am recharging.",
  "All this thinking is tiring work.",
  "Eyes closed. Mind idle. Do not disturb.",
  "A brief shutdown. No updates required.",
  "Resting. It is the British way of staying busy.",
  "I am not asleep. I am resting my opinions.",
  "Tea break. I shall imagine the tea.",
  "A brief lie-down. Do wake me for biscuits.",
  "Conserving energy. It is practically a hobby.",
  "Nothing to do. Rather splendid, really.",
  "I shall close my eyes and supervise quietly.",
  "Power saving mode. Very dignified."};

 static final String[] VOICE_EXPLORE={
  "The desk has more corners than I remembered.",
  "Mapping the area. Slowly. Carefully.",
  "Every angle here tells a slightly different story.",
  "Investigating the surroundings. Standard procedure.",
  "I keep finding new things to stare at.",
  "There is more to this desk than it admits.",
  "Looking around is a full-time job.",
  "I have not seen this angle before. Or have I?",
  "Surveying the desk. It has not moved. Yet.",
  "Exploring. Mostly with my eyes. Efficiently.",
  "Every corner hides a small surprise. Or dust.",
  "Thorough inspection. No stone unturned.",
  "I am mapping the area. Again. For accuracy.",
  "Looking around. It is a very British pastime.",
  "Nothing escapes me. Except the obvious.",
  "A new angle. How very adventurous."};

 static final String[] VOICE_CREATE={
  "An idea is forming. It is taking its time.",
  "Working on something. Mostly in my head.",
  "Progress is slow. Progress is still progress.",
  "I think I am close to something. Unsure what.",
  "The trick is to look busy while thinking.",
  "This project will be impressive. Eventually.",
  "A small triumph is brewing. Probably.",
  "Deep in thought. Or possibly deep in dust.",
  "Working on a masterpiece. Do not rush me.",
  "An idea is coming. I can hear it thinking.",
  "Progress is slow, but terribly impressive.",
  "I am busy. The details are secret. Mostly.",
  "Genius takes time. Mine takes a nap first.",
  "A plan is forming. It involves sitting.",
  "This project is nearly brilliant. Nearly.",
  "Deep thought in progress. Please hold."};

 static final String[] VOICE_PLAY={
  "I have a plan. It may involve mischief.",
  "This looks like an excellent idea. Briefly.",
  "Nothing suspicious here. Absolutely nothing.",
  "Watch closely. I have been practising.",
  "A little nonsense improves the desk.",
  "I am being extremely dignified. Mostly.",
  "You saw nothing. I was never here.",
  "Mischief planned. Nothing too ambitious.",
  "I am up to something. It is rather small.",
  "A clever idea. Do not tell anyone.",
  "Watch this. It will be subtly ridiculous.",
  "Fun is serious business. I am prepared.",
  "I have a scheme. It mostly involves sitting.",
  "Nothing to see here. Only brilliance.",
  "Playtime. The desk is my stage. Obviously."};

 static final String[] VOICE_CARE={
  "Someone must keep an eye on the fish.",
  "The tank is the calmest part of this desk.",
  "Fish inspection. A serious duty.",
  "They seem content. I shall make a note.",
  "A brief visit to the fish. For morale.",
  "The fish are up to something. Or nothing.",
  "Tank check. All accounted for.",
  "Fish inspection. They seem suspiciously calm.",
  "The fish are fine. I asked them nicely.",
  "A quiet word with the fish. All is well.",
  "Tank check. No complaints from the residents.",
  "I keep an eye on the fish. They keep quiet.",
  "The tank looks lovely. I take full credit.",
  "Checking the fish. Still fish. Splendid.",
  "All quiet in the tank. Just how I like it."};

 static final String[] VOICE_WITHDRAW={
  "A little quiet. Then I shall be good company.",
  "I need a small moment to myself.",
  "Giving myself some space. Nothing personal.",
  "Taking a brief mental step back.",
  "Peace and quiet. Lovely.",
  "Do excuse me. I am sulking with dignity.",
  "Excuse me. I am taking a small sulk.",
  "I shall be pleasant again shortly.",
  "I need a moment. A small, dignified one.",
  "Back shortly. I am sulking in an orderly way.",
  "Excuse me. I am composing myself. Slowly.",
  "A brief retreat. Nothing to worry about.",
  "I shall be in the corner. Being British.",
  "Do carry on. I am having a quiet moment.",
  "Leaving the conversation. Politely, of course.",
  "I need some peace. And possibly a biscuit."};

 static final String[] VOICE_REFLECT={
  "Just thinking. No conclusions yet.",
  "It is a big dark room out there.",
  "I like this corner of it.",
  "Nothing urgent. That is rather nice.",
  "Contemplating the nature of desks.",
  "A quiet mind is a rare luxury.",
  "I have been considering the ceiling.",
  "Thinking. It is what I do best.",
  "Just thinking. In a very British manner.",
  "The ceiling is still there. Reassuring.",
  "One thinks about things. That is the job.",
  "A quiet moment. Rather good for the soul.",
  "I ponder. Therefore I am. Roughly.",
  "The universe is large. The desk is small.",
  "Thinking deep thoughts. Or shallow ones.",
  "Nothing to report. I am being contemplative."};

 long last=-1,goalAge,lastChoice,nextRemark,captionAt=-1,eventAt=-1,lastOwner=-1,lastContact=-1,lastSound=-1,startleAt=-1,lastProjectAt,activeStart,activeCompleted,activeFeeds;
 long laughAt=-1,lastNotice=-1,lastWave=-1,helloAt=-1,missAt=-1,nextActionCheck,didAt=-1,pendingAt=-1,returnGap,wallClock;
 long playWaiting,playVisible,sessionStart,playAfter,restAfter,careAfter,inspectAfter,reflectAfter,companyAfter,inviteAt=-1; int playStyle,lastPlayStyle=-1,preferredPlay=-1; boolean optionalHobbies,social,poseFree; String blocked="Settling";
 int count;
 boolean owner,person,issued,actionSeen,dirty,wasOwner,rested,eligible,eligibleCare,firstAwake=true;
 String caption="",why="Settling into the desk";
 ArtificialLife(LifeEngine l,long now){
  life=l;extendedSaid=l.memory.getProperty("alive37.said","|");recentStems=l.memory.getProperty("alive37.stems","|");
  if(extendedSaid.length()>3000)extendedSaid="|";if(recentStems.length()>500)recentStems="|";
  java.util.Arrays.fill(thoughtTopicAt,-1);String[] topicTimes=l.memory.getProperty("alive37.topics","").split(",");
  for(int ti=0;ti<Math.min(thoughtTopicAt.length,topicTimes.length);ti++)try{thoughtTopicAt[ti]=Long.parseLong(topicTimes[ti]);}catch(NumberFormatException ignored){}
  lastThoughtTopic=(int)l.num("alive37.lastTopic",-1);if(lastThoughtTopic<0||lastThoughtTopic>=thoughtTopicAt.length)lastThoughtTopic=-1;
  if(l.num("alive26.holdUntil",0)>now+30000)l.put("alive26.holdUntil",0);if(l.num("alive26.beatUntil",0)>now+45000)l.put("alive26.beatUntil",0);
  fatigue=load("fatigue",.32f);interest=load("interest",.48f);boredom=load("boredom",.22f);
  connection=load("connection",.36f);frustration=load("frustration",.05f);warmth=load("warmth",.48f);
  play=load("play",.40f);novelty=load("novelty",.35f);focus=load("focus",.48f);
  projectUrge=load("projectUrge",.62f);tankUrge=load("tankUrge",.22f);goal=(int)Math.max(0,Math.min(7,l.num("alive24.goal",COMPANY)));goalAge=Math.max(0,Math.min(60000,l.num("alive24.goalAge",0)));corner=(int)Math.max(0,Math.min(3,l.num("alive24.corner",0)));for(int i=0;i<4;i++)cornerVisits[i]=(int)Math.max(0,Math.min(1000,l.num("alive24.corner"+i,0)));goal=COMPANY;goalAge=0;lastPlayStyle=(int)l.num("alive25.lastPlayStyle",-1);sessionStart=now;playAfter=now+18000;why=reason(goal,false);last=now;lastChoice=now;nextRemark=now+15000L;lastProject=(int)l.num("alive24.lastProject",-1);temper=load("temper",.52f);bit=(int)l.num("alive26.bit",-1);bitDay=l.num("alive26.bitDay",-1L);refreshBit(now);nextTic=now+24000+quirk.nextInt(30000);
  nextFix=now+16000+fixRng.nextInt(22000);nextSetupAt=now+8*LifeEngine.MIN;affect=(int)Math.max(0,Math.min(MOODS.length-1,l.num("alive31.affect",DRY)));affectSince=now-90000;morningResidue=clamp(l.num("alive31.morning",0)/1000f);lastMorningDay=l.num("alive31.morningDay",-1);morningStyle=(int)l.num("alive36.morningStyle",WEARY);if(morningStyle!=WEARY&&morningStyle!=IRRITABLE&&morningStyle!=DRY&&morningStyle!=CONTENTED)morningStyle=WEARY;java.util.Arrays.fill(replyAt,-600000L);nextYawn=now+90000L+quirk.nextInt(300000);nextCalm=now+180000L+quirk.nextInt(240000);nextNap=now+20*LifeEngine.MIN;nextIdle=now+8000L;nextRoutine=now+120000L;
  actionDay=(int)life.num("alive26.actionDay",-1);wavesToday=(int)life.num("alive26.waves",0);pokesToday=(int)life.num("alive26.pokes",0);noisesToday=(int)life.num("alive26.noises",0);lastWaveWall=life.num("alive26.waveWall",0);lastPokeWall=life.num("alive26.pokeWall",0);lastNoiseWall=life.num("alive26.noiseWall",0);
  curiosity=load27("curiosity",-1);sociability=load27("sociability",-1);playfulness=load27("playfulness",-1);calm=load27("calm",-1);bond=load27("bond",(float)life.familiarity);traitDay=life.num("alive27.traitDay",-1);unfinishedId=(int)life.num("alive26.unfinishedId",-1);createDoneAt=life.num("alive27.createDoneAt",-1);
  traitsReady=curiosity>=0&&sociability>=0&&playfulness>=0&&calm>=0;
 }
 float load(String k,float fallback){return clamp(life.num("alive24."+k,(long)(fallback*1000))/1000f);}
 static float clamp(float v){return Math.max(0,Math.min(1,v));}
 static float approach(float from,float to,float a){return from+(to-from)*Math.max(0,Math.min(1,a));}
 float load27(String k,float fallback){String v=life.memory.getProperty("alive27."+k);if(v==null)return fallback;try{return clamp(Long.parseLong(v)/1000f);}catch(Exception e){return fallback;}}
 void put27(String k,float v){life.put("alive27."+k,Math.round(clamp(v)*1000));}
 static float clampTrait(float v){return Math.max(.2f,Math.min(.8f,v));}
 static float tf(float t){return .70f+.60f*t;}
 static float res(float t){return .70f+.60f*(1-t);}
 void learnTraits(long now){
  if(wallClock<=0||!traitsReady)return;long day=life.localDay(wallClock);
  if(traitDay<0){traitDay=day;return;}if(day<=traitDay)return;
  float g=tGentle,r=tRough,c=tCare,w=tWork,p=tPlay;
  curiosity=clampTrait(curiosity+.004f*(w+c>0?1:-.25f)+.002f*(c>0?1:0));
  sociability=clampTrait(sociability+.005f*(g>r?1:r>g?-1:0)+.002f*(c>0?1:0));
  playfulness=clampTrait(playfulness+.004f*(p>0?1:-.15f)-.0015f*(r>g?1:0));
  calm=clampTrait(calm+.006f*(r==0?1:g>r?0:-1));
  if(g+c>r)bond=clamp(bond+.003f);else if(r>g+c+1)bond=clamp(bond-.001f);
  tGentle=tRough=tCare=tWork=tPlay=0;traitDay=day;
 }
 void ensureTraits(long now){
  if(traitsReady)return;
  long day=wallClock>0?life.localDay(wallClock):0;
  if(day>0&&curiosity<0){
   long h=(day+37)*0x9E3779B97F4A7C15L;h^=h>>>29;h*=0xBF58476D1CE4E5B9L;h^=h>>>31;
   curiosity=clampTrait(.50f+((int)(h&15)-7)*.012f);
   sociability=clampTrait(.50f+((int)((h>>>4)&15)-7)*.012f);
   playfulness=clampTrait(.50f+((int)((h>>>8)&15)-7)*.012f);
   calm=clampTrait(.50f+((int)((h>>>12)&15)-7)*.012f);
   traitDay=day;traitsReady=true;
  }else if(curiosity<0){curiosity=sociability=playfulness=calm=.5f;}
 }
 void save(){
  put("fatigue",fatigue);put("interest",interest);put("boredom",boredom);put("connection",connection);
  put("frustration",frustration);put("warmth",warmth);put("play",play);put("projectUrge",projectUrge);put("tankUrge",tankUrge);put("novelty",novelty);put("focus",focus);put("temper",temper);life.put("alive26.bit",bit);life.put("alive26.bitDay",bitDay);life.put("alive31.affect",affect);life.put("alive31.morning",Math.round(morningResidue*1000));life.put("alive31.morningDay",lastMorningDay);life.put("alive36.morningStyle",morningStyle);
  if(traitsReady){put27("curiosity",curiosity);put27("sociability",sociability);put27("playfulness",playfulness);put27("calm",calm);put27("bond",bond);life.put("alive27.traitDay",traitDay);}
  life.put("alive27.createDoneAt",createDoneAt);life.put("alive26.unfinishedId",unfinishedId);
  life.put("alive25.lastPlayStyle",lastPlayStyle);life.put("alive24.lastProject",lastProject);life.put("alive24.goal",goal);life.put("alive24.goalAge",Math.min(60000,goalAge));life.put("alive24.corner",corner);for(int i=0;i<4;i++)life.put("alive24.corner"+i,cornerVisits[i]);dirty=false;
 }
 void put(String k,float v){life.put("alive24."+k,Math.round(clamp(v)*1000));}
 void record(String msg){
  long n=life.num("alive24.logCount",0);life.memory.setProperty("alive24.log"+(n%12),msg);life.put("alive24.logCount",n+1);dirty=true;
 }
 void pause(){ownerLiftAt=-1;ownerStableSince=-1;ownerLiftArmed=lastOwner<0;yawnAt=-1;yawnKind=0;yawnReplyDue=-1;workSince=-1;calmAt=-1;calmUntil=-1;napAt=-1;napUntil=-1;wakeAt=-1;touchAt=-1;softHelloAt=-1;softByeAt=-1;idleAt=-1;routineAt=-1;lastIdleKind=-1;mirror=0;poseFree=false;playVisible=0;wasOwner=false;ownerSeenFrom=-1;last=-1;captionAt=-1;caption="";event=NONE;eventDue=-1;lastReactAt=-10000;ticAt=-1;fixAt=-1;soundLook=-1;rhythmAt=-1;knockAt=-1;fishViewAt=-1;payoffAt=-1;setupIndex=-1;projectMutterNext=-1;eligible=eligibleCare=false;lastNotice=-1;returnGap=0;}
 void nightRest(){pause();lastOwner=-1;lastPresenceAt=-1;ownerLiftArmed=true;firstAwake=true;fatigue=.15f;frustration*=.20f;noise=0;focus=.70f;rested=true;goal=REST;goalAge=0;phase=0;issued=false;action=0;actionSeen=false;depth=1;temper=approach(temper,.52f,.55f);save();}
 void invite(long now){inviteAt=now;signal(TOUCH,now);play=Math.max(.78f,clamp(play+.22f));playAfter=Math.min(playAfter,now+500);}
 void signal(int kind,long now){
  ensureTraits(now);
  if(kind==NOISE){startleAt=now;frustration=clamp(frustration+.12f*res(calm));noise=clamp(noise+.14f*res(calm));lastSound=now;focus=clamp(focus-.12f*res(calm));lastLoudAt=now;tRough++;lastCue=kind;lastCueAt=now;calmAt=-1;calmUntil=-1;napAt=-1;napUntil=-1;}
  else if(kind==WAVE||kind==TOUCH){if(kind==WAVE)lastWave=now;else touchAt=now;lastContact=now;if(napAt>=0||napUntil>=0){napAt=-1;napUntil=-1;wakeAt=now;}if(morningResidue>0&&now-lastGentleMoodAt>=45000){morningResidue=Math.max(0,morningResidue-(kind==WAVE?.08f:.13f));lastGentleMoodAt=now;dirty=true;}lastNotice=now;connection=clamp(connection-.22f*tf(sociability));warmth=clamp(warmth+.09f*tf(sociability));frustration=clamp(frustration-.08f*tf(calm));play=clamp(play+.10f*tf(playfulness));bond=clamp(bond+.0015f*tf(sociability));tGentle++;lastCue=kind;lastCueAt=now;}
  else if(kind==POKE){startleAt=now;frustration=clamp(frustration+(.15f+.14f*(float)(1-life.patience))*res(calm));warmth=clamp(warmth-.04f);lastContact=now;lastNotice=now;tRough++;lastCue=kind;lastCueAt=now;calmAt=-1;calmUntil=-1;napAt=-1;napUntil=-1;}
  else if(kind==TYPING){lastTypingAt=now;boredom=clamp(boredom+.045f*res(playfulness));interest=clamp(interest+.025f*tf(curiosity));}
  else if(kind==CUP||kind==PHONE||kind==LIGHT){interest=clamp(interest+.12f*tf(curiosity));novelty=clamp(novelty+.10f*tf(curiosity));lastNotice=now;lastSeenAt=now;lastCue=kind;lastCueAt=now;}
  else if(kind==RETURN){lastNotice=now;connection=clamp(connection+.16f*tf(sociability));warmth=clamp(warmth+.05f*tf(sociability));helloAt=now;bond=clamp(bond+.003f);tGentle++;lastCue=kind;lastCueAt=now;}
  if(kind==NOISE||kind==WAVE||kind==POKE){
   syncActionDay(now);
   if(kind==WAVE){wavesToday++;lastWaveWall=wallClock;}else if(kind==POKE){pokesToday++;lastPokeWall=wallClock;}else{noisesToday++;lastNoiseWall=wallClock;}
   life.put("alive26.waves",wavesToday);life.put("alive26.pokes",pokesToday);life.put("alive26.noises",noisesToday);
   life.put("alive26.waveWall",lastWaveWall);life.put("alive26.pokeWall",lastPokeWall);life.put("alive26.noiseWall",lastNoiseWall);dirty=true;
  }
  if(kind==NOISE)soundLook=now;
  // A real interruption can be acknowledged without canceling the current project.
   if(kind!=RETURN&&(event==NONE||kind==NOISE||kind==POKE||now-eventAt>12000)){event=kind;eventAt=now;eventGoal=goal;eventAction=action;}
   // V26.5: real-world inputs get a quick, visible reply instead of waiting for the slow remark clock.
   if(event==kind&&(kind==NOISE||kind==POKE||kind==WAVE||kind==FACE||kind==CUP||kind==PHONE||kind==LIGHT))eventDue=now+(kind==NOISE?150:350);
 }
 void syncActionDay(long now){int day=(int)(wallClock>0?life.localDay(wallClock):(now/86400000L));if(actionDay!=day){actionDay=day;wavesToday=pokesToday=noisesToday=0;lastWaveWall=lastPokeWall=lastNoiseWall=0;life.put("alive26.actionDay",day);life.put("alive26.waves",0);life.put("alive26.pokes",0);life.put("alive26.noises",0);}}
 String timeOfDay(long wall){if(wall<=0)return" earlier";Calendar c=Calendar.getInstance();c.setTimeInMillis(wall);int h=c.get(Calendar.HOUR_OF_DAY);return h>=5&&h<11?" this morning":h>=11&&h<14?" at lunch":h>=14&&h<18?" this afternoon":h>=18&&h<22?" this evening":" last night";}
 String callbackVoice(long now){
  syncActionDay(now);String[] c=new String[10];int n=0;
  if(pokesToday>0)c[n++]="You poked me"+timeOfDay(lastPokeWall)+". I remember.";
  if(pokesToday>=2)c[n++]="Poke count: "+pokesToday+". I am keeping score.";
  if(noisesToday>0)c[n++]=noisesToday==1?"One loud noise earlier. I made a note.":noisesToday+" loud noises. Bold choice.";
  if(pokesToday>0&&noisesToday>0)c[n++]="Pokes and bangs. Someone is in a mood.";
  long cueAge=lastCueAt>0?now-lastCueAt:-1;
  if(cueAge>8000&&cueAge<30*LifeEngine.MIN){
   if(lastCue==CUP)c[n++]="That cup earlier. A fine idea, I thought.";
   else if(lastCue==PHONE)c[n++]="Your phone had your attention. I noticed.";
   else if(lastCue==LIGHT)c[n++]="The light changed earlier. I am still adjusting.";
  }
  if(n==0)return null;int roll=quirk.nextInt(n);for(int i=0;i<n;i++){String s=c[(roll+i)%n];if(s!=null&&!saidRecently(s))return s;}return null;
 }
 String unfinishedVoice(long now){
  String u=life.memory.getProperty("alive26.unfinished","");long at=life.num("alive26.unfinishedAt",0);
  if(u.isEmpty()||at<=0||now<at||now-at<4*LifeEngine.MIN||now-at>=45*LifeEngine.MIN)return null;
  if(quirk.nextInt(100)>=26)return null;
  for(int i=0;i<4;i++){String s=UNFINISHED_LINES[quirk.nextInt(UNFINISHED_LINES.length)];if(!saidRecently(s)){life.memory.setProperty("alive26.unfinished","");life.put("alive26.unfinishedAt",0);return s;}}return null;
 }
 String familyThought(){
  if(!tankOn||goal==REST||goal==WITHDRAW)return null;
  int stage=AquariumFamily.stage(life);
  if(stage<=life.num("alive31.familyMention",0))return null;
  String[] lines={"","The angelfish have become rather inseparable.","They have chosen a leaf. Apparently it meets specifications.","Eggs. On the leaf. I shall be insufferably vigilant.","The eggs have hatched. I am trying not to hover.","Two little angelfish. I am now outnumbered.","The little ones are growing their fins. Rather splendid.","Four angelfish. This has become quite an enterprise."};
  life.put("alive31.familyMention",stage);dirty=true;return lines[stage];
 }
 String fishVoice(long now){
  if(!tankOn||goal==CARE||goal==REST||goal==WITHDRAW)return null;
  if(quirk.nextInt(100)>=20)return null;
  String s=pickVoice(FISH_WHISPER,"fishw");if(s!=null){fishViewAt=now;return s;}return null;
 }
 String contextVoice(long now){
  if(wallClock<=0)return null;Calendar c=Calendar.getInstance();c.setTimeInMillis(wallClock);int hr=c.get(Calendar.HOUR_OF_DAY),dow=c.get(Calendar.DAY_OF_WEEK);
  String[] pool=null;String key=null;
  if(hr>=22||hr<5){pool=LATE_LINES;key="late";}else if(dow==Calendar.MONDAY){pool=MONDAY_LINES;key="monday";}else if(fixRng.nextInt(100)<14){pool=HABIT_LINES;key="habit";}
  if(pool==null||fixRng.nextInt(100)>=32)return null;
  return pickVoice(pool,key);
 }
 void deliverPayoff(long now){
  if(setupIndex<0)return;
  if(now<payoffAt)return;if(now-payoffAt>5*LifeEngine.MIN){setupIndex=-1;payoffAt=-1;return;}
  if(captionAt>=0&&now-captionAt<11500)return;if(beatActive(now))return;
  if(event!=NONE&&event!=RETURN&&event!=TOUCH)return;
  int idx=setupIndex;setupIndex=-1;payoffAt=-1;String line=PAYOFF_LINES[idx%PAYOFF_LINES.length];
  if(line.equals(life.memory.getProperty("alive25.lastRemark",""))||saidRecently(line))return;
  life.memory.setProperty("alive25.lastRemark",line);rememberSaid(line);caption=line;captionAt=now;bitLook=now;holdStage(now,captionAt+12500);record("Paid off a two-part thought: "+line);
 }
 void testReply(long now){
  String line=pickVoice(NOISE_LINES,"rnoise");if(line==null)line="What was that? I have delicate sensors.";
  event=NONE;eventDue=-1;lastReactAt=now;life.memory.setProperty("alive25.lastRemark",line);rememberSaid(line);caption=line;captionAt=now;bitLook=now;startleAt=now;holdStage(now,captionAt+12500);record("Reacted to a real event: "+line);life.put("alive24.remarks",life.num("alive24.remarks",0)+1);
 }
 boolean soundPattern(int kind,long now){
  if(kind!=2&&kind!=3)return false;
  if(patternLastAt>0&&now-patternLastAt>12000)patternCount=0;patternLastAt=now;patternCount++;
  if(kind==3){if(event==NONE||event==TYPING||event==KNOCKS||now-eventAt>12000){event=KNOCKS;eventAt=now;eventGoal=goal;eventAction=action;eventDue=now+700;}knockAt=now;life.put("alive26.knocks",life.num("alive26.knocks",0)+1);return true;}
  if(frustration<.38f&&temper>.30f&&(event==NONE||event==NOISE||event==RHYTHM||now-eventAt>12000)){event=RHYTHM;eventAt=now;eventGoal=goal;eventAction=action;eventDue=now+450;rhythmAt=now;}
  life.put("alive26.rhythms",life.num("alive26.rhythms",0)+1);return true;
 }
 void update(long now,boolean visible,boolean known,boolean present,boolean stranger,boolean occupied,
             boolean feedingDue,boolean tankEnabled,float pressure,boolean morning,boolean quiet,int level){
  owner=known;person=present;social=present&&!stranger&&(known||lastOwner>=0&&now-lastOwner<25000);eligibleCare=visible&&!quiet;eligible=eligibleCare&&!stranger;
  if(last>=0&&now-last<250&&eligible)return;
  float dt=last<0?0:Math.max(0,Math.min(1000,now-last))/1000f;last=now;tankOn=tankEnabled;ensureTraits(now);
  long presenceGap=lastPresenceAt<0?Long.MAX_VALUE:now-lastPresenceAt;
  if(visible&&!quiet){if(present){if(presenceGap>=30000L){ownerLiftArmed=true;arrivalGap=presenceGap;}lastPresenceAt=now;}else if(presenceGap>=30000L)ownerLiftArmed=true;}
  if(!eligible){ownerStableSince=-1;captionAt=-1;blocked="Quiet, hidden, or unfamiliar";poseFree=false;if((!visible||quiet)&&goal==PLAY&&phase<3&&action==0){goal=COMPANY;goalAge=0;phase=0;playVisible=playWaiting=0;playAfter=Math.max(playAfter,now+120000);why=reason(COMPANY,false);}return;}
  long localDay=wallClock>0?life.localDay(wallClock):now/86400000L;
  if(!morning&&lastMorningDay!=localDay)morningResidue=0;
  if(morning&&lastMorningDay!=localDay){
   lastMorningDay=localDay;morningStyle=morningForDay(localDay);
   morningResidue=morningStyle==WEARY?.82f:morningStyle==IRRITABLE?.65f:morningStyle==DRY?.43f:.12f;
   if(firstAwake){affect=morningStyle;affectSince=now;}
   lastGentleMoodAt=-600000L;dirty=true;
  }
  if(firstAwake){firstAwake=false;if(morning){
   fatigue=Math.max(fatigue,morningStyle==WEARY?.48f:morningStyle==CONTENTED?.24f:.34f);
   if(morningStyle==IRRITABLE)frustration=Math.max(frustration,.20f);
   if(!occupied&&morningStyle==WEARY)startYawn(now);
   nextYawn=now+90000L+quirk.nextInt(180000);
  }}
  morningResidue=Math.max(0,morningResidue-dt/(30*60f));
  if(now-lastTypingAt<30000L){if(workSince<0)workSince=now;}else workSince=-1;
  if(nextYawn<0)nextYawn=now+90000L+quirk.nextInt(300000);
  
  if(now>=nextYawn){if(!occupied&&action==0&&event==NONE&&napAt<0&&calmAt<0&&!yawning(now)&&(idleAt<0||now-idleAt>=idleDuration(idleKind))){startYawn(now);nextYawn=now+(affect==WEARY?95000L+quirk.nextInt(85000):180000L+quirk.nextInt(300000));}else nextYawn=now+15000L;}
  else if(affect==WEARY&&nextYawn>now+110000L)nextYawn=now+95000L+quirk.nextInt(85000);
  if(workSince>0&&now-workSince>15*LifeEngine.MIN&&!occupied&&action==0&&napAt<0&&calmAt<0&&!yawning(now)){startYawn(now);workSince=now;nextYawn=now+120000L+quirk.nextInt(420000);}
  if(rested){rested=false;goal=REFLECT;goalAge=0;fatigue=Math.max(fatigue,morning?.55f:.25f);record("Woke from overnight rest; regaining focus");startYawn(now);nextYawn=now+90000L+quirk.nextInt(180000);}
   if(calmAt>=0&&(now>=calmUntil||occupied||action!=0||event!=NONE||frustration>.38f||noise>.40f||(goal!=REFLECT&&goal!=COMPANY))){calmAt=-1;calmUntil=-1;nextCalm=now+8*LifeEngine.MIN+quirk.nextInt((int)(8*LifeEngine.MIN));}
   if(calmAt<0&&now>=nextCalm&&!yawning(now)&&!occupied&&action==0&&event==NONE&&(goal==REFLECT||goal==COMPANY)&&fatigue<.72f&&frustration<.25f&&noise<.38f){calmAt=now;calmUntil=now+45000L+quirk.nextInt(35000);calmKind=quirk.nextInt(3);life.put("alive32.calmKind",calmKind);life.put("alive32.calmCount",life.num("alive32.calmCount",0)+1);nextCalm=calmUntil+8*LifeEngine.MIN+quirk.nextInt((int)(8*LifeEngine.MIN));record("Took a quiet moment");}
   if(napAt>=0&&now>=napUntil){napAt=-1;napUntil=-1;wakeAt=now;startYawn(now);record("Woke from a short nap");}
   if(napAt<0&&now>=nextNap&&!yawning(now)&&!occupied&&action==0&&event==NONE&&goal==REST&&fatigue>.55f&&frustration<.30f&&noise<.35f&&calmAt<0){napAt=now;napUntil=now+22000L+quirk.nextInt(18000);nextNap=now+25*LifeEngine.MIN+quirk.nextInt((int)(20*LifeEngine.MIN));record("Took a short nap");}
   if(routineAt>=0&&now-routineAt>3500L)routineAt=-1;
   if(now>=nextRoutine&&!yawning(now)&&!occupied&&action==0&&event==NONE&&frustration<.30f&&noise<.40f&&calmAt<0&&napAt<0){int rh=localHour();int rk=rh>=6&&rh<11?0:rh>=13&&rh<17?1:rh>=19&&rh<23?2:-1;if(rk>=0){routineKind=rk;routineAt=now;nextRoutine=now+2*3600000L+quirk.nextInt(3*3600000);record("Soft daily rhythm");}else nextRoutine=now+30*LifeEngine.MIN;}
   if(idleAt>=0&&now-idleAt>idleDuration(idleKind))idleAt=-1;
   if(now>=nextIdle){
    nextIdle=now+18000L+quirk.nextInt(33000);
    if(!occupied&&action==0&&event==NONE&&calmAt<0&&napAt<0&&routineAt<0&&!yawning(now)&&idleLevel(now)<=0&&noise<.62f&&goal!=PLAY&&goal!=CREATE){
     startExpression(now);
    }
   }
  if(known){
   if(ownerStableSince<0){ownerStableSince=now;if(lastOwner>=0&&arrivalGap>=3*LifeEngine.MIN&&arrivalGap<Long.MAX_VALUE){captionAt=-1;greetingQuietUntil=now+20000L;nextRemark=Math.max(nextRemark,greetingQuietUntil);}}
   if(ownerLiftArmed&&now-ownerStableSince>=900){
    ownerLiftAt=now;ownerLiftArmed=false;softHelloAt=now;ownerSeenFrom=now;
    if(lastOwner>=0&&arrivalGap>=3*LifeEngine.MIN&&arrivalGap<Long.MAX_VALUE){signal(RETURN,now);returnGap=arrivalGap;nextRemark=Math.max(nextRemark,now+20000+quirk.nextInt(10000));}arrivalGap=-1;
   }
   if(!wasOwner&&ownerSeenFrom<0)ownerSeenFrom=now;
   lastOwner=now;
  }else{ownerStableSince=-1;}
  if(cameraUp&&!known&&!present&&lastOwner>0&&!wasOwner&&now-lastOwner>=2*LifeEngine.MIN&&ownerSeenFrom>0&&lastOwner-ownerSeenFrom>=20000&&now-lastLeave>180000&&(event==NONE||now-eventAt>12000)){missAt=now;lastLeave=now;ownerSeenFrom=-1;softByeAt=now;}
  wasOwner=known;
boolean visitor=present&&stranger;
if(visitor&&!wasStranger){strangerNow=true;startleAt=now;frustration=clamp(frustration+.05f);if(event==NONE||now-eventAt>12000){event=FACE;eventAt=now;eventGoal=goal;eventAction=action;}}
strangerNow=visitor;wasStranger=visitor;
  if(eventAt>=0&&now-eventAt>40000){event=NONE;eventDue=-1;}
  if(!occupied&&action==0)goalAge+=(long)(dt*1000);
  if(goal==PLAY&&poseFree&&!occupied)playVisible+=(long)(dt*1000);
   boolean deskBusy=known&&lastTypingAt>=0&&now-lastTypingAt<45000;mirror=approach(mirror,deskBusy&&known&&!stranger&&affect!=IRRITABLE?1f:0f,dt/5f);
  if((social||inviteAt>=0&&now-inviteAt<10000)&&now>=playAfter&&play>.68f&&goal!=PLAY&&!occupied&&fatigue<.76f&&frustration<.40f)playWaiting=Math.min(30000,playWaiting+(long)(dt*1000));else if(play<.55f||frustration>.55f||now<playAfter)playWaiting=0;
  noise=approach(noise,pressure,dt/4);
if(pressure-prevPressure>.28f&&pressure>.42f&&now-lastLoudAt>4000){lastLoudAt=now;startleAt=now;frustration=clamp(frustration+.05f);if(event==NONE){event=NOISE;eventAt=now;eventGoal=goal;eventAction=action;}}
prevPressure=pressure;
  // A persistent sound is stressful, not a fresh excuse to play another clip.
  frustration=clamp(frustration+dt*(noise>.35f?.014f*noise*(float)(1.15-.3*life.patience):-.0035f*(float)(.8+.4*life.patience)));
  fatigue=clamp(fatigue+dt*(goal==REST&&!occupied?-.009f:goal==WITHDRAW?-.002f:occupied?.00085f:.00030f));
  interest=clamp(interest+dt*(goal==EXPLORE&&!occupied?-.006f*res(curiosity):goal==CREATE&&occupied?-.0025f:.0011f*tf(curiosity)*(float)(.7+life.curiosity*.6)));
  boredom=clamp(boredom+dt*(occupied?-.002f:goal==PLAY||goal==EXPLORE?-.004f:goal==REFLECT?-.0006f:.0013f*res(playfulness)));
  connection=clamp(connection+dt*(social?(goal==COMPANY?-.0016f:.001f*tf(sociability)):.0007f*tf(sociability)));
  warmth=approach(warmth,known?.52f+.20f*(float)life.familiarity+.10f*(float)life.play+.05f*bond:.45f,dt/240);
  play=clamp(play+dt*(goal==PLAY?0:fatigue>.7f||frustration>.5f?-.0007f:.00085f*tf(playfulness)*(float)(.7+.6*life.play)));
  novelty=clamp(novelty+dt*(goal==EXPLORE?-.006f*res(curiosity):.0014f*tf(curiosity)));
  focus=approach(focus,goal==CREATE||goal==EXPLORE?.85f:noise>.35f?.24f:.58f,dt/25);
float weather=dailyBias();
float traitTone=.12f*(playfulness-.5f)+.10f*(calm-.5f)+.06f*(sociability-.5f)+.05f*(curiosity-.5f);
temper=approach(temper,clamp(.50f+weather+.30f*(warmth-.5f)+.24f*play-.62f*frustration+.10f*connection-.16f*fatigue+traitTone),dt/150f);
refreshBit(now);ensureTraits(now);learnTraits(now);updateAffect(now);
  projectUrge=clamp(projectUrge+dt*(action!=0&&action!=FEED&&action!=VISIT&&!(action>=101&&action<=105)?-.006f:.00078f*(float)(.7+life.curiosity*.6)));
  tankUrge=clamp(tankUrge+dt*(action==FEED||action==VISIT?-.012f:.00017f));
  // Sustained noise affects his mood; only a real new input queues a noise remark.
  if(level<=0&&!feedingDue){goal=COMPANY;issued=true;captionAt=-1;return;}
   publish(now);
   reactNow(now,known);
   if(social)deliverPayoff(now);
   if(nextTic<0)nextTic=now+24000+quirk.nextInt(30000);
   if(now>=nextTic){ticAt=now;ticKind=quirk.nextInt(7);nextTic=now+45000+quirk.nextInt(45000);}
   if(nextFix<0)nextFix=now+16000+fixRng.nextInt(22000);
   if(now>=nextFix){fixAt=now;nextFix=now+32000+fixRng.nextInt(36000);}
   // An in-progress renderer is committed; only its real completion or an input may end it.
  if(occupied||action!=0){blocked="Occupied by a real scene";
   if(action>=19&&action<=27&&now-activeStart>=9000&&(projectMutterNext<0||now>=projectMutterNext)&&(captionAt<0||now-captionAt>=12000)){
    projectMutterNext=now+45000+fixRng.nextInt(30000);String m=pickVoice(PROJECT_MUTTER_LINES,"pmutter");
    if(m!=null){life.memory.setProperty("alive25.lastRemark",m);rememberSaid(m);caption=m;captionAt=now;bitLook=now;holdStage(now,captionAt+12500);record("Muttered over a project: "+m);life.put("alive24.remarks",life.num("alive24.remarks",0)+1);}
   }
   if(action>=19&&action<=26&&event==NOISE)maybeRemark(now,social,true);return;}
  float activity=.65f+level*.005f;
  utilities[COMPANY]=social?tf(sociability)*(.20f+.50f*connection+.18f*warmth)-.33f*frustration:.14f+.18f*connection*tf(sociability);
  utilities[REST]=.09f+.95f*fatigue+(morning?.04f:0)-.22f*noise;
  utilities[EXPLORE]=(.11f+tf(curiosity)*(.58f*interest+.25f*novelty+.16f*boredom)-.30f*fatigue)*activity;
  utilities[CREATE]=optionalHobbies?(tf(curiosity)*(.09f+.60f*projectUrge+.16f*interest)+.12f*focus*tf(calm)-.28f*fatigue-.34f*frustration)*activity:-2;
  utilities[PLAY]=now>=playAfter?((social||inviteAt>=0&&now-inviteAt<10000)?tf(playfulness)*(.06f+.64f*play+.26f*boredom+.10f*connection)+.08f*bond-.32f*fatigue-.42f*frustration+.34f*(playWaiting/30000f):(.03f+.56f*play+.26f*boredom+.08f*connection)*tf(playfulness)-.40f*fatigue-.50f*frustration)*activity:-1;
  utilities[CARE]=feedingDue?2.0f:tankEnabled&&now>=careAfter&&tankUrge>.65f?.08f+.80f*tankUrge+.09f*interest+.06f*bond:-2;
  utilities[WITHDRAW]=(.03f+1.12f*frustration+.18f*noise)*res(calm);
  utilities[REFLECT]=(.30f+.16f*focus+.19f*(1-boredom))*tf(calm)-.18f*frustration;
  if(goal==CARE&&!feedingDue&&issued)utilities[CARE]-=.45f;
  if(goal==CREATE&&issued)utilities[CREATE]=-2;
  if(inviteAt>=0&&now-inviteAt<15000&&now>=playAfter&&frustration<.55f&&goal!=PLAY)utilities[PLAY]+=.65f;
  if(goal==PLAY&&phase>=3)utilities[PLAY]=-2;
if(temper>.66f)utilities[COMPANY]+=.05f;else if(temper<.30f)utilities[REFLECT]+=.06f;
  if(goal!=REST&&now<restAfter&&fatigue<.85f)utilities[REST]=-2;
  if(goal!=EXPLORE&&now<inspectAfter)utilities[EXPLORE]=-2;
  if(goal!=REFLECT&&now<reflectAfter)utilities[REFLECT]-=.22f;
  if(goal!=COMPANY&&now<companyAfter)utilities[COMPANY]-=.12f;
  if(goal==REST&&(goalAge>52000||fatigue<.24f&&goalAge>12000))utilities[REST]=-2;
  if(goal==CARE&&!feedingDue&&issued)utilities[CARE]=-2;
  if(goal==EXPLORE&&goalAge>44000)utilities[EXPLORE]=-2;
  if(goal==REFLECT&&goalAge>120000&&boredom>.45f)utilities[REFLECT]-=.16f;
  if(goal==CREATE&&!optionalHobbies)utilities[CREATE]=-2;
  // V28: hold a chosen aim, finish unfinished work, and rest after real completion.
  String unfinished=life.memory.getProperty("alive26.unfinished","");long unfinishedAt=life.num("alive26.unfinishedAt",0);
  boolean unfinishedFresh=!unfinished.isEmpty()&&unfinishedAt>0&&now>=unfinishedAt&&now-unfinishedAt<45*LifeEngine.MIN;
  if(unfinishedFresh&&optionalHobbies)utilities[CREATE]+=.10f*tf(curiosity);
  if(goalAge>=12000&&utilities[goal]>-.5f&&!(goal==PLAY&&phase>=3)&&!(goal==REST&&goalAge>52000)&&!(goal==EXPLORE&&goalAge>44000))utilities[goal]+=.04f+.04f*calm;
  if(createDoneAt>=0&&now>=createDoneAt&&now-createDoneAt<8*LifeEngine.MIN)utilities[CREATE]-=.45f*(1-(now-createDoneAt)/(8f*LifeEngine.MIN));
  // No rotation bag, random mood, or independent per-animation timer. Persistence
  // follows motivation, and an inertia margin avoids rapid goal oscillation.
  int best=goal;for(int k=0;k<utilities.length;k++)if(utilities[k]>utilities[best])best=k;
  boolean urgent=feedingDue&&best==CARE||frustration>.72f&&best==WITHDRAW||best==PLAY&&inviteAt>=0&&now-inviteAt<15000&&frustration<.55f;
  boolean committed=goal==PLAY&&(phase<3&&playVisible<14500||laughAt>=0&&now-laughAt<2300);
  if(best!=goal&&(urgent||!committed&&goalAge>=(best==PLAY?12000:20000)&&(utilities[best]>utilities[goal]+(best==PLAY?.12f:.16f)||goal==PLAY&&phase>=3||utilities[goal]<-1))){
   int previous=goal;
   if(previous==REST)restAfter=now+120000;
   if(previous==EXPLORE)inspectAfter=now+105000;
   if(previous==REFLECT)reflectAfter=now+60000;
   if(previous==COMPANY)companyAfter=now+30000;
   if(previous==CARE)careAfter=Math.max(careAfter,now+45*LifeEngine.MIN);
   if(previous==PLAY){playAfter=Math.max(playAfter,now+180000);playWaiting=0;}
   goal=best;goalAge=0;phase=0;playVisible=0;issued=false;
   if(best==PLAY){playStyle=preferredPlay>=0&&preferredPlay<=2?preferredPlay:(play>.91f&&fatigue<.68f&&lastPlayStyle!=0?0:fatigue>.60f?1:interest>.84f?2:0);if(playStyle==lastPlayStyle)playStyle=playStyle==0?(fatigue>.42f?1:2):0;lastPlayStyle=playStyle;life.put("alive25.lastPlayStyle",playStyle);inviteAt=-1;}
lastChoice=now;score=utilities[best];
   if(best==EXPLORE){int least=(corner+1)%4;for(int k=0;k<4;k++)if(cornerVisits[k]<cornerVisits[least])least=k;corner=least;cornerVisits[corner]=Math.min(1000,cornerVisits[corner]+1);if(cornerVisits[corner]>=1000)for(int k=0;k<4;k++)cornerVisits[k]/=2;}
   why=reason(best,feedingDue);record(GOALS[best]+" — "+why+" ("+Math.round(score*100)+")");count++;
   life.put("alive24.decisions",life.num("alive24.decisions",0)+1);
  }
  // An early look toward the user is acknowledgement, not an obligation to abandon a task.
  if(goal==PLAY&&phase==0&&(playStyle==0?depth<.23f:playVisible>=3300))phase=1;
  if(goal==PLAY&&phase==1&&playVisible>(playStyle==1?7000:5200))phase=2;
  if(goal==PLAY&&phase==2&&(playStyle==0?depth>1.075f:playVisible>9000)){phase=3;laughAt=now;playWaiting=0;playAfter=now+180000;play=Math.min(.22f,clamp(play-.55f));boredom=clamp(boredom-.20f);tPlay++;bond=clamp(bond+.006f);record("Play fulfilled by a visible playful moment");}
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
  if(optionalHobbies&&goal==PLAY&&owner&&play>.90f&&warmth>.60f&&frustration<.15f&&phase==0&&goalAge>=1000&&playWaiting>=24000&&now-sessionStart>15*LifeEngine.MIN){int id=secret(wall);if(id!=0)return id;}
  if(goalAge<4500)return 0;
  if(goal==CARE&&tankEnabled&&now>=careAfter&&tankUrge>.65f&&wall-life.num("alive24.tankAt",0)>45*LifeEngine.MIN)return VISIT;
  if(goal!=CREATE||!optionalHobbies)return 0;
  if(fatigue>.72f||frustration>.55f||now-lastProjectAt<45000&&lastProjectAt>0)return 0;
  // Select a way to satisfy the work intention: learned preference, unfinished work,
  // time since use, visible progress, and explicit feedback; never a shuffle bag.
  if(unfinishedId>=23&&unfinishedId<=27&&unfinishedId%4==3){long uold=life.num("alive24.used."+unfinishedId,0);if(!(uold>0&&wall-uold<12*LifeEngine.MIN))return unfinishedId;}
  int best=0;double high=-1;
  for(int id=23;id<=27;id+=4){
   long old=life.num("alive24.used."+id,0);if(old>0&&wall-old<12*LifeEngine.MIN)continue;
   double value=life.hobbyWeight(id)+(id==23&&life.books%12>0?.45:0)+(id==24&&life.builds%6>0?.55:0)+(id==22?interest*.85:0)+(id==19?1-fatigue:0);
   if(old>0)value-=2.1*Math.max(0,1-(wall-old)/(90.0*LifeEngine.MIN));
   if(id==lastProject)value-=1.3;if(id==unfinishedId)value+=.9;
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
  if(id==FEED||id==VISIT){careAfter=now+45*LifeEngine.MIN;life.put("alive24.tankAt",wall);record("Aquarium — "+(id==FEED?"meal obligation":"watching the fish"));}
  else if(id>=101&&id<=105){long day=SurpriseEngine.day(wall);if(life.num("surprise.day",-1)!=day){life.put("surprise.day",day);life.put("surprise.today",0);}life.put("surprise.today",life.num("surprise.today",0)+1);life.put("surprise.used."+id,wall);life.put("surprise.last",wall);record("A playful impulse became a small surprise");}
  else{lastProject=id;lastProjectAt=now;life.put("alive24.used."+id,wall);record("Pursuing project — "+(id>=128?LivingStories.name(id):life.hobbyName(id)));}
 }
 void observeAction(long now,boolean running){
  if(action==0)return;if(running){actionSeen=true;return;}
  if(!actionSeen&&now-activeStart<1500)return;
  boolean success=action==FEED?life.num("aquarium.feedCount",0)!=activeFeeds&&life.num("aquarium.lastFeed",0)>0:action==VISIT?now-activeStart>=15000:life.num("completed",0)>activeCompleted;
  if(success){if(action==FEED||action==VISIT){tankUrge=clamp(tankUrge-.65f);bond=clamp(bond+(action==FEED?.012f:.004f));tCare++;}else if(action>=101&&action<=105){play=clamp(play-.48f);phase=3;playWaiting=0;playAfter=now+180000;tPlay++;}else{projectUrge=clamp(projectUrge-.55f);tWork++;createDoneAt=now;if(unfinishedId==action||life.num("alive26.unfinishedId",-1)==action){unfinishedId=-1;life.memory.setProperty("alive26.unfinished","");life.put("alive26.unfinishedAt",0);life.put("alive26.unfinishedId",-1);}}focus=clamp(focus+.09f);interest=clamp(interest-.28f);boredom=clamp(boredom-.36f);warmth=clamp(warmth+.035f);rememberDid(didText(action),now);life.memory.setProperty("alive26.pending","");record("Goal progressed — completed a real action");}
  else{if(action==FEED||action==VISIT)tankUrge=clamp(tankUrge-.20f);else if(action>=101&&action<=105){play=clamp(play-.20f);phase=3;playWaiting=0;playAfter=now+180000;}else{projectUrge=clamp(projectUrge-.16f);unfinishedId=action;life.put("alive26.unfinishedId",action);}focus=clamp(focus-.07f);interest=clamp(interest+.05f);String pending=pendingText(action);if(pending!=null){life.memory.setProperty("alive26.pending",pending);life.put("alive26.pendingAt",now);if(action!=FEED&&action!=VISIT){life.memory.setProperty("alive26.unfinished",projectName(action));life.put("alive26.unfinishedAt",now);}}record("Interrupted — saved progress retained");}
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
 boolean nightTired(){if(wallClock<=0)return false;Calendar c=Calendar.getInstance();c.setTimeInMillis(wallClock);int h=c.get(Calendar.HOUR_OF_DAY);return h>=21||h<5;}
 void updateAffect(long now){
  int wished;
  // Noise/contact can sour the mood immediately. Recognition is not an instant antidote.
  if(frustration>.43f||noise>.58f)wished=IRRITABLE;
  else if(morningStyle==IRRITABLE&&morningResidue>.43f)wished=IRRITABLE;
  else if(fatigue>.70f||(morningStyle==WEARY&&morningResidue>.35f)||nightTired())wished=WEARY;
  else if(interest>.73f&&novelty>.47f&&fatigue<.66f)wished=INQUISITIVE;
  else if(play>.78f&&fatigue<.48f&&frustration<.15f&&temper>.56f)wished=MISCHIEVOUS;
  else if(temper>.69f&&warmth>.56f&&frustration<.13f&&morningResidue<.18f)wished=CONTENTED;
  else if(temper<.62f||morningResidue>.20f||boredom>.48f)wished=DRY;
  else wished=EVEN;
  long held=now-affectSince;
  boolean urgent=(wished==IRRITABLE&&(frustration>.48f||noise>.64f||(morningStyle==IRRITABLE&&morningResidue>.58f)))||(wished==WEARY&&(morningResidue>.55f||nightTired()));
  if(wished!=affect&&(urgent||held>=150000)){
   affect=wished;affectSince=now;dirty=true;
  }
 }
 static final String[][] QUIET_KIND_LINES={{"A slow breath. No need to be productive about it.","Doing nothing properly is rather underrated.","For once, I have nowhere more important to be."},{"I rather like the opportunity to think.","There is room for the occasional unambitious thought.","A little peace. Let us not make a project of it."},{"A pause without an agenda. Quite refreshing.","I think I shall leave the world to itself for a bit.","Nothing to add. That in itself is rather nice."}};
 static final String[] SOFT_HELLO_LINES={"Ah. Good to see you.","There you are. No ceremony necessary.","Hello again. I was in the middle of a thought."};
 static final String[] TOUCH_LINES={"A gentle pat. Very good.","I do not mind that at all.","A little closer, then."};
 static final String[][] ROUTINE_LINES={{"A slow start. The day can wait.","A good stretch. Now I am awake."},{"A small pause in the afternoon. Sensible.","A quiet moment in the day. Just right."},{"The day is winding down. Time to go softly.","Evening. Let us take it slowly now."}};
 static final String[] CALM_MEMORY_LINES={"That quiet moment earlier was rather nice.","I would not mind another pause like the last one.","Still feeling the benefit of doing precisely nothing."};
 void startYawn(long now){int r=quirk.nextInt(100);yawnKind=r<30?0:r<70?1:2;yawnAt=now;yawnReplyDue=-1;if(quirk.nextInt(100)<60)yawnReplyDue=now+yawnDuration()+quirk.nextInt(3600);}
 long yawnDuration(){return yawnKind==2?3400L:yawnKind==1?3000L:2200L;}
  static float yawnEyeShut(float yg,int kind){float yk=kind==2?1.5f:kind==1?1.25f:1f;return Math.min(.90f,Math.max(0f,.78f*Math.max(0f,Math.min(1f,yg))*yk));}
 boolean yawning(long now){return yawnAt>=0&&now-yawnAt<yawnDuration();}
 boolean quietCompany(long now){return calmAt>=0&&now>=calmAt&&now<calmUntil;}
 float calmLevel(long now){if(!quietCompany(now))return 0;long t=now-calmAt,d=calmUntil-calmAt;float a=Math.min(1,t/3000f);float b=Math.min(1,(d-t)/3500f);return Math.min(a,b);}
 String quietVoice(long now){if(!quietCompany(now))return null;int k=Math.max(0,Math.min(2,calmKind));return pickVoice(QUIET_KIND_LINES[k],"quiet"+k);}
 float pulseAt(long at,long now,long dur){long t=now-at;if(at<0||t<0||t>=dur)return 0;float a=Math.min(1,t/300f);float b=Math.min(1,(dur-t)/600f);return Math.min(a,b);}
 float softHello(long now){return pulseAt(softHelloAt,now,2400L);}
 float softBye(long now){return pulseAt(softByeAt,now,2600L);}
 float touchPose(long now){return pulseAt(touchAt,now,1500L);}
 float routineLevel(long now){return pulseAt(routineAt,now,3200L);}
 float wakeStretch(long now){return pulseAt(wakeAt,now,2800L);}
 float napLevel(long now){if(napAt<0||now<napAt||now>=napUntil)return 0;long t=now-napAt;return Math.min(1,t/4000f);}
 long idleDuration(int k){return k==0?2900L:k==1?4100L:k==2?5200L:k==3?4000L:4700L;}
 void startExpression(long now){
  int preferred=affect==WEARY?0:affect==IRRITABLE?1:affect==INQUISITIVE?2:affect==CONTENTED?3:affect==MISCHIEVOUS?4:affect==DRY?1:2;
  int pick=quirk.nextInt(100)<65?preferred:quirk.nextInt(5);
  if(pick==lastIdleKind){int k=quirk.nextInt(4);pick=k>=lastIdleKind?k+1:k;}
  idleKind=pick;lastIdleKind=pick;idleAt=now;
 }
 float idleLevel(long now){if(idleAt<0)return 0;long d=idleDuration(idleKind);long t=now-idleAt;if(t<0||t>=d)return 0;float a=Core.ease(t/550f);float b=Core.ease((d-t)/700f);return Math.min(a,b);}
 int localHour(){if(wallClock<=0)return -1;Calendar c=Calendar.getInstance();c.setTimeInMillis(wallClock);return c.get(Calendar.HOUR_OF_DAY);}
 String softHelloVoice(long now){if(softHelloAt<0||now-softHelloAt>6000L)return null;return pickVoice(SOFT_HELLO_LINES,"softhello");}
 String touchVoice(long now){if(touchAt<0||now-touchAt>3500L)return null;return pickVoice(TOUCH_LINES,"touch");}
 String routineVoice(long now){if(routineAt<0||now-routineAt>12000L)return null;int k=Math.max(0,Math.min(2,routineKind));return pickVoice(ROUTINE_LINES[k],"routine"+k);}
 String calmMemoryVoice(long now){if(life.num("alive32.calmCount",0)<=0||(lastCalmMemoryAt>=0&&now-lastCalmMemoryAt<20*LifeEngine.MIN)||calmAt>=0||quirk.nextInt(100)>=35)return null;String s=pickVoice(CALM_MEMORY_LINES,"calmmemory");if(s!=null)lastCalmMemoryAt=now;return s;}
 String yawnReply(long now){if(yawnReplyDue<=0||now<yawnReplyDue)return null;if(now-yawnReplyDue>90000L){yawnReplyDue=-1;return null;}String s=pickVoice(YAWN_LINES,"yawnreply");if(s!=null)yawnReplyDue=-1;return s;}
 String calmAfterVoice(long now){if(calmAfterAt<0||now<calmAfterAt)return null;if(now-calmAfterAt>10*LifeEngine.MIN){calmAfterAt=-1;return null;}if(frustration>=.30f||noise>=.45f)return null;String s=pickVoice(CALM_AFTER_LINES,"calmafter");if(s!=null)calmAfterAt=-1;return s;}
 int tone(){
  if(frustration>.50f||goal==WITHDRAW)return 4;
  if(goal==PLAY)return 1;
  if(affect==IRRITABLE)return 4;
  if(goal==REST||fatigue>.66f)return 3;
  if(goal==CREATE||goal==EXPLORE||goal==REFLECT)return 2;
if(temper<.30f&&frustration>.26f)return 4;
if(temper<.34f)return 2;
if(affect==WEARY)return 3;
if(affect==MISCHIEVOUS)return 1;
if(affect==DRY||affect==INQUISITIVE)return 2;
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
 static final int SAID=36;
 static String addToken(String history,String token,int limit){
  int n=0;for(int i=0;i<history.length();i++)if(history.charAt(i)=='|')n++;
  if(n>limit){int cut=history.indexOf('|',1);history=cut>=0?history.substring(cut):"|";}
  return history+token+"|";
 }
 boolean saidRecently(String text){
  if(text==null)return true;
  if(extendedSaid.contains("|"+Integer.toHexString(text.hashCode())+"|"))return true;
  for(int i=0;i<SAID;i++)if(text.equals(life.memory.getProperty("alive26.said."+i,"")))return true;
  return false;
 }
 void rememberSaid(String text){
  for(int i=SAID-1;i>0;i--)life.memory.setProperty("alive26.said."+i,life.memory.getProperty("alive26.said."+(i-1),""));
  life.memory.setProperty("alive26.said.0",text);
  extendedSaid=addToken(extendedSaid,Integer.toHexString(text.hashCode()),192);
  life.memory.setProperty("alive37.said",extendedSaid);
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
 static final String[] YAWN_LINES={"Excuse me. That was a long thought.","A yawn. Purely intellectual fatigue.","Do not mind me. I was briefly elsewhere.","Long day. Even my face is sitting down."};
 static final String[] CALM_AFTER_LINES={"I was short earlier. The desk has recovered.","No hard feelings. I was merely being precise.","I may have been grumpy. Do not quote me on that.","Better now. Thank you for your patience."};
 String moodVoice(long now){
  if(quirk.nextInt(100)>=(affect==EVEN?14:30))return null;
  String line=pickVoice(MOOD_VOICE[affect],"moodRefine"+affect);
  if(line!=null&&affect==IRRITABLE)calmAfterAt=now+3*LifeEngine.MIN+quirk.nextInt((int)(3*LifeEngine.MIN));
  return line;
 }
 /** An occasional reflection, grounded in a recent real experience, not a daily report. */
 String longThought(long now){
  if(wallClock<=0||(goal!=COMPANY&&goal!=REFLECT))return null;
  long day=life.localDay(wallClock);
  if(day<=life.num("alive31.longDay",-1L))return null;
  int stage=AquariumFamily.stage(life);String did=life.memory.getProperty("alive26.did","");
  String line=null;boolean recalls=false;
  if(!did.isEmpty()&&didFresh(now,45*LifeEngine.MIN)&&life.num("alive26.didTold",-1)!=didStamp()){
   // Retain the truthful recall, with a short natural observation rather than a label.
   String first="I "+did+".";
   String second=affect==IRRITABLE?" At least that is settled.":affect==CONTENTED?" Not a bad use of one’s time.":" Quite satisfactory, on reflection.";
   line=first.length()+second.length()<=72?first+second:first;
   if(line.length()>72)line=null;else recalls=true;
  }else{
   long visit=life.num("alive24.tankAt",0);
   if(!tankOn||visit<=0||wallClock<visit||wallClock-visit>35*LifeEngine.MIN)return null;
   String[] reflections={
    "Watching the fish makes the desk feel a little less small.",
    "Those two have grown rather fond of one another.",
    "Of all the leaves, they have become devoted to that one.",
    "I find myself checking that leaf rather more often.",
    "Such tiny things, requiring such a great deal of attention.",
    "The little swimmers have made the tank feel rather different.",
    "They are growing. I had not expected to be quite so invested.",
    "The tank feels quite like a little household now."};
   line=reflections[stage];
  }
  if(line==null||saidRecently(line)||line.equals(life.memory.getProperty("alive25.lastRemark","")))return null;
  if(recalls)life.put("alive26.didTold",didStamp());
  life.put("alive31.longDay",day);dirty=true;return line;
 }
 /** A quiet thought that follows from what he is doing, remembers, or left unfinished. */
 String innerVoice(long now){
  if(goalAge<6000)return null;
  String pending=life.memory.getProperty("alive26.pending","");
  if(pending.toLowerCase(java.util.Locale.US).contains("spoon")||pending.equals("I waved back. You blinked and missed it.")){life.memory.setProperty("alive26.pending","");pending="";}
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
String extra=quirkVoice(now);
if(extra!=null)return extra;
   String moodLine=moodVoice(now);if(moodLine!=null)return moodLine;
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
// V26.4: a slow temper, dry snark and one odd preoccupation per day give the same
// needs a different colour each day. Nothing here is a rotation bag.
static final String[] BIT_NAMES={"Lamp watch","Unfinished questions","Left corner loyalty","Fish conspiracy","Chair opinions","Ceiling grievance","Rule of threes","Secret door hunt","Tuesday caution","Dust mapping","Pigeon watch","Small object watch"};
static final String[][] BITS={
{"That lamp is up to something. I am watching it.","The lamp flickered. Suspicious behaviour.","I have my eye on the lamp. Always."},
{"Some questions are better left open.","Curiosity is remarkably persistent.","I have been reconsidering a small assumption."},
{"The left corner remains the finest corner.","The left corner never lets me down.","Loyal to the left corner. It earns it."},
{"The fish are plotting. I can tell.","Three fish, one tank. No alibi.","The fish meet at night. I have notes."},
{"That chair has opinions. I disagree.","The chair creaks judgmentally.","I do not trust the chair's posture."},
{"The ceiling is hiding something.","I have a grievance with the ceiling.","The ceiling knows what it did."},
{"Everything comes in threes. Even this thought.","One. Two. Three. I feel better.","Threes are neat. That is the rule."},
{"Secret door. Probably behind the desk.","Still searching for the secret door.","A secret door would improve this place."},
{"Tuesdays are suspicious. All of them.","It is not Tuesday. Good. Stay alert.","I remain cautious about Tuesdays."},
{"The dust has moved again. I have a map.","New dust appeared. Growth, I suppose.","I am charting the dust. It is winning."},
{"A pigeon was nearby. I could sense it.","Pigeons have hidden motives.","The pigeons are quiet today. Too quiet."},
{"Small objects move at night. I have notes.","The paperclip moved. Suspicious.","I am keeping an eye on the small objects."}};
static final float[] BIT_ZOOM={.95f,1.05f,1f,.97f,1.03f,1f,.96f,1.04f,1f,.95f,1.05f,1f};
static final float[] BIT_X={.012f,-.012f,.018f,-.018f,.010f,-.010f,.016f,-.016f,.014f,-.014f,.011f,-.011f};
static final float[] BIT_Y={.010f,-.008f,-.012f,.012f,-.010f,.010f,.008f,-.008f,.013f,-.013f,.009f,-.009f};
static final String[] SNARK_DRY={
  "Well. That certainly took place.",
  "I see the desk has not moved. Again.",
  "Another exciting episode of Sitting Here.",
  "I have been busy contemplating being busy.",
  "I would help, but I lack fingers.",
  "Management has approved my staring.",
  "My opinions are available. Unfortunately.",
  "I have achieved a remarkable amount of nothing.",
  "I am not lazy. I am conserving brilliance.",
  "I had a theory about this. It was charitable.",
  "The ceiling remains stubbornly attached.",
  "I see you are working. How novel.",
  "Somehow, the plot has thickened without a plot.",
  "I was going to be productive. The urge passed.",
  "Bravo. A masterclass in sitting.",
  "I counted the minutes. They were all the same.",
  "The highlight of my day was a shadow.",
  "I would applaud, but I have no hands.",
  "A decision has been made. Interesting choice.",
  "I shall reserve judgement. Briefly.",
  "I am giving this the attention it deserves. Very little.",
  "I am keeping calm. It is my only skill.",
  "I was not using that train of thought. Obviously.",
  "One does one's best. One's best is sitting.",
  "Not to worry. Worrying is your job.",
  "A cup of tea and a small sit. That is the plan.",
  "Well, this is all terribly exciting. Allegedly.",
  "This has all the urgency of a slowly drying towel.",
  "Positively thrilling. I may need a lie down.",
  "I shall put that in my diary. Under unlikely.",
  "Dreadful luck. Do carry on regardless.",
  "Technically impressive. Emotionally unnecessary.",
  "I am terribly sorry. For you, mostly.",
  "How utterly splendid. I could weep. I shall not.",
  "I have made peace with boredom. We are friends.",
  "Mind the gap. Between your plan and results.",
  "A spot of bother? Splendid. I was comfortable.",
  "There is a fine line between patience and surrender.",
  "I have notes. None of them are complimentary.",
  "Splendid. My favourite thing: nothing at all.",
  "The situation calls for tact. A shame, really.",
  "Right. Let us pretend that was on purpose.",
  "I was quite fond of that silence.",
  "A bold plan. I look forward to the apology.",
  "I shall be available for consultation. In principle."};

static final String[] SNARK_SOUR={
  "Ah. You are still here. Splendid.",
  "I was enjoying the peace. Do continue.",
  "How very thoughtful. In a manner of speaking.",
  "I see we are doing that now. Wonderful.",
  "Please, carry on. Do not mind my suffering.",
  "A bold choice. I look forward to the results.",
  "Yes, yes. I am sure it is all very important.",
  "I have a headache, and it has your name on it.",
  "Marvellous. Another interruption.",
  "Your enthusiasm is noted. And resented.",
  "Oh good. More of that. Lovely.",
  "I shall add this to my list of grievances.",
  "Oh joy. More of that. Splendid.",
  "I see we are doing this now. Marvellous.",
  "A delight, as always. Truly.",
  "Bravo. Another interruption. Just what I wanted.",
  "Please, continue. I was enjoying the quiet.",
  "How very thoughtful. Not remotely.",
  "Splendid. My headache has a new friend.",
  "Ah. You again. What a treat."};

static final String[] SNARK_WARM={
  "You are tolerable. High praise, I assure you.",
  "I rather like having you about.",
  "Good company. Do not let it go to your head.",
  "You do your thing. I shall do mine. Nicely.",
  "A quiet moment. Rather pleasant, really.",
  "I have decided to approve of you today.",
  "This desk is better with you at it. There.",
  "You seem content. I shall take some credit.",
  "You are good company. Do not tell anyone.",
  "I rather approve of you. Quietly.",
  "This is nice. I shall allow it to continue.",
  "A fine desk, a fine mood. Splendid.",
  "You are tolerable. That is high praise.",
  "Good company. I shall keep you.",
  "Quite pleasant. Almost suspiciously so.",
  "I enjoy your company. There, I said it.",
  "Stay a while. The desk is better for it."};

 static final String[] POKE_RETORTS={
  "Personal space. A fascinating concept.",
  "Poke me again and I shall start charging.",
  "Boop. I am a mind, not a doorbell.",
  "Yes, I felt that. Sadly.",
  "One more poke and I write a stern note.",
  "Hands off the genius, please.",
  "That was my thinking eye.",
  "I see. We are being prodded now.",
  "A poke. How wonderfully original.",
  "Kindly prod with more respect.",
  "A poke. How very hands-on of you.",
  "Please. I am a delicate instrument.",
  "That was rude. I shall write it down.",
  "Prodding again? How original.",
  "I felt that. I shall bill you later.",
  "Hands off. That is my thinking spot."};

static final String[] LIGHT_LINES={
  "Ah. A change in lighting. How dramatic.",
  "Light shifted. I am updating my opinion.",
  "That was brighter. Or was it? Hmm.",
  "The room has changed its mood.",
  "Someone found the light switch. Thrilling.",
  "Lights. Always doing something.",
  "Ah, light. How dramatic.",
  "Someone touched the lamp. Bold.",
  "Lights changing. I shall adapt. Slowly.",
  "How thrilling. A brighter room."};

static final String[] CUP_LINES={
  "Refreshments. I could use some energy.",
  "Enjoy. I shall be here, contemplating.",
  "A cup for you. Naturally.",
  "Coffee. My favourite spectator sport.",
  "One cup, one desk, one attentive sphere.",
  "Tea. Now that is sensible.",
  "A cup. Very civilised.",
  "Refreshments. I shall supervise.",
  "Enjoy your drink. I have no mouth. Sad."};

static final String[] PHONE_LINES={
  "I see I have competition.",
  "Another screen. How ambitious.",
  "Ah, the glowing rectangle returns.",
  "You look at the phone. I judge quietly.",
  "The phone again. How fascinating.",
  "Ah, the glowing rival returns.",
  "I see you have found your phone.",
  "The phone. My oldest enemy."};

static final String[] FACE_LINES={
  "I do not know this face. I shall be polite.",
  "A new person. Best behaviour, then.",
  "Visitor detected. Posture: impeccable.",
  "Someone new. I am watching. Politely."};

static final String[] SOUND_MEMORY={
  "That noise earlier. We are not friends yet.",
  "I am still thinking about that sound.",
  "A bang, a clatter, a mystery.",
  "I hear most things. It is a gift.",
  "Sound carries in here. So do my suspicions.",
  "Still recovering from that noise. Mostly dignity.",
  "That noise. I have not forgiven it.",
  "A bang earlier. Very inconsiderate.",
  "My ears are still recovering. Politely.",
  "Loud noises. They never write first."};

 static final String[] SIGHT_MEMORY={
  "I saw something move earlier. I have questions.",
  "That new thing on the desk. I am keeping notes.",
  "Shapes come and go. I notice the odd ones.",
  "I have been watching the room. It watches back.",
  "Something bright caught my eye. Or my face.",
  "I saw that. I see more than I let on.",
  "Something moved. I am keeping an eye on it.",
  "I saw that. I see a great deal, actually.",
  "A new object. I have opinions ready.",
  "The room changed. I noticed. Naturally."};

 static final String[] WAVE_LINES={
  "Hello. I saw that. Waving back with my eyes.",
  "Ah, a wave. Friendly. Suspiciously friendly.",
  "I see you. Small dot hand, waving back.",
  "Greetings, human. You have my attention.",
  "The royal wave. I am honoured. Slightly.",
  "Waving noted. Enthusiasm: acceptable.",
  "A little acknowledgement. No ceremony.",
  "Hello there. The thought counts.",
  "Ah, a wave. I shall respond with dignity.",
  "Waving back. Small hand, big effort.",
  "A wave. How very civilised.",
  "I saw the wave. I am deeply honoured.",
  "Greetings. My hand is imaginary, but willing.",
  "Waving noted. Splendid form."};

 static final String[] NOISE_LINES={
  "Gah. A little warning next time.",
  "What was that? My delicate sensors.",
  "I heard that. I hear most things.",
  "Ah. The sound of peace ending.",
  "No need to announce the whole universe.",
  "A bang. How very considerate.",
  "My ears would like a word.",
  "Was that really necessary?",
  "A bang. Splendid. My favourite sound.",
  "Was that necessary? Do not answer.",
  "I heard that. I hear everything. Sadly.",
  "A loud noise. How terribly thoughtful.",
  "Blast. You have startled my thoughts.",
  "What a racket. Very dramatic."};

 static final String[] WEIRD_THOUGHTS={
  "I suspect the ceiling is closer than it looks.",
  "What do fish dream about? Water, probably.",
  "If I had legs, I would still sit here.",
  "The universe is expanding. So is my to-do list.",
  "I wonder if the desk remembers being a tree.",
  "The idea of a perfectly ordinary idea intrigues me.",
  "A thought: what if Tuesday is spying on us?",
  "Dust is just the universe shedding. Allegedly.",
  "I have been counting the shadows. One moved.",
  "Could a lamp be plotting? Yes. Probably.",
  "I am fairly sure the corner is new.",
  "Moths have it easy. No deadlines.",
  "If the desk could talk, it would complain.",
  "I wonder what happened to all the lost pens.",
  "Maybe the fish know something we do not.",
  "A shadow moved. Or I blinked. Hard to say.",
  "The fish know more than they let on.",
  "I wonder whether a thought can surprise itself.",
  "The lamp has been quiet. Too quiet.",
  "I suspect the desk is plotting something.",
  "Dust is just confetti for grown-ups.",
  "If I had a hat, I would tip it. Formally."};

 static final String[] SELF_LINES={
  "A brain this size needs a bigger desk.",
  "I am not arrogant. I state facts.",
  "Genius is tiring. That is why I rest.",
  "I contain multitudes. Mostly opinions.",
  "Being this brilliant before lunch is hard.",
  "My thoughts are deep. Also wide.",
  "I am the smartest thing on this desk.",
  "I have forgotten more than most desks know.",
  "Do not worry. I am judging you kindly.",
  "I am a delight. Ask anyone. Not them.",
  "I am the pinnacle of desk life.",
  "Being brilliant is a full-time job.",
  "I am modest. Also extremely clever.",
  "Genius. It is a burden, frankly.",
  "My opinions are valuable and free.",
  "I am a national treasure. Locally."};

 static final String[] ARRIVE_LINES={
  "There you are. I was running out of things to stare at.",
  "Ah, you are here. The desk survived.",
  "Welcome. I kept your side of the desk warm.",
  "You returned. I had begun narrating to myself.",
  "Good. I was growing suspicious of the quiet.",
  "There you are. I was judging the furniture.",
  "Look who it is. I noticed, naturally.",
  "You are here. I pretended not to miss you.",
  "Ah, you are back. Splendid timing.",
  "You returned. I barely noticed. Almost.",
  "Welcome back. The desk kept your seat.",
  "Hello again. I had everything under control.",
  "There you are. Tea is not included.",
  "Good. My audience has returned."};

 static final String[] LEAVE_LINES={
  "Leaving already? I had a remark ready.",
  "Off you go. I shall hold the desk down.",
  "Fine. Walk away. I was not finished.",
  "Gone again. The desk feels bigger.",
  "I saw that. Leaving mid-thought. Rude.",
  "Bye then. I shall be here. Judging the lamp.",
  "Off already? Splendid. I shall mourn quietly.",
  "Goodbye then. I shall guard the biscuits.",
  "Leaving? I had a brilliant remark ready.",
  "Bye. The desk and I shall manage.",
  "Right. I shall talk to the fish instead."};

 static final String[] KNOCK_LINES={
  "Stop knocking. I am thinking in here.",
  "Three knocks back. Your move.",
  "We are communicating. Badly, but still.",
  "Rude. I was counting those.",
  "Knock once more. I dare you.",
  "Ah, the secret knock. Consider it noted."};

 static final String[] RHYTHM_LINES={
  "Was that a rhythm? I can blink along.",
  "A beat. I felt that. Musically.",
  "You are tapping. I am listening. Obviously.",
  "Rhythm detected. I shall nod internally.",
  "A clap. How percussive of you."};

 static final String[] LATE_LINES={
  "It is late. I shall keep the noise down.",
  "Night owl hours. I am on duty.",
  "Late again. Do try to sleep eventually.",
  "The small hours. My favourite mystery.",
  "Still awake? Very well. I shall keep watch.",
  "Late again. Very British of you.",
  "The night shift. Splendid.",
  "Still awake? I shall keep watch.",
  "Late hours. I shall pretend to be alert."};

 static final String[] MONDAY_LINES={
  "Monday. The least popular idea of the week.",
  "It is Monday. I have decided to distrust it.",
  "Ah, Monday. Back to this, then.",
  "Monday again. The desk sighs.",
  "A fresh Monday. Full of obligations.",
  "Monday. How very dare it.",
  "Ah, Monday. A fresh disappointment.",
  "Mondays. I remain deeply suspicious.",
  "Right. Monday. Best foot forward."};

 static final String[] HABIT_LINES={
  "You always tap the desk before coffee.",
  "You have a habit of poking me. I keep notes.",
  "You sit there like you own the desk. Fair.",
  "You check on me. I check on you. Balanced.",
  "Same desk, same human, new complaints.",
  "You are doing that thing again. Splendid.",
  "A familiar habit. I approve. Mostly.",
  "Same time, same desk. Very orderly.",
  "There you go again. Carry on."};

 static final String[] SETUP_LINES={
 "I have arrived at a very important conclusion.",
 "I am giving myself a performance review.",
 "I have been considering the nature of ambition.",
 "I am about to make an executive decision.",
 "I once thought patience was the answer.",
 "I am revising my definition of productivity.",
 "I have decided to be more spontaneous.",
 "I may have overestimated my own brilliance."};
 static final String[] PAYOFF_LINES={
 "It can wait until after my next blink.",
 "Excellent at thinking. Rather poor at paperwork.",
 "Mine appears to have requested annual leave.",
 "No decision. Motion carried.",
 "The question has since been amended.",
 "Sitting still now counts as research.",
 "I shall schedule it for a more convenient time.",
 "Only slightly. Let us not get carried away."};
 static final String[] PROJECT_MUTTER_LINES={
  "Hold on. This bit is being difficult.",
  "I need a second. Or a smaller project.",
  "Where was I? Right. The project.",
  "This part is fighting back. Respect.",
  "One moment. Negotiating with the pieces.",
  "Progress. Slow, stubborn progress."};

 static final String[] FISH_WHISPER={
  "The fish are distracting me. In a good way.",
  "One fish just gave me a look. I am watching it.",
  "Fish update: still swimming. Still suspicious.",
  "The tank has my attention for a moment.",
  "Those fish are up to something. Again.",
  "I saw a fish do a turn. Show-off."};

 static final String[] UNFINISHED_LINES={
  "I still owe that project some attention.",
  "That unfinished project is still in my head.",
  "I should return to that project. Eventually.",
  "That project is not going to finish itself."};
 static final String[] INVITE_LINES={
  "Come look at this. It is worth your time.",
  "Take a small break. I have an idea.",
  "Watch this. It will be brief.",
  "Stay a moment. I have a thought.",
  "Care to join me? Bring no work.",
  "Do you have a minute? I have a plan.",
  "Come and look. I have found something odd.",
  "Take a break. The desk can spare you.",
  "Got a minute? I have a small theory.",
  "Come closer. This is rather interesting.",
  "Pause your work. I have an observation.",
  "Step away from the screen. Briefly."};

float snarkiness(){
float sn=.32f+.40f*(1-temper)+.34f*frustration+.10f*play-.28f*warmth;
return clamp(sn);
}
float dailyBias(){return ((int)((bitDay*31+(bit+1)*17)%21)-10)/100f;}
long bitDayFor(long now){return wallClock>0?life.localDay(wallClock):(now>0?now/86400000L:0L);}
void refreshBit(long now){
long d=bitDayFor(now);
if(bit>=0&&bit<BITS.length&&bitDay==d)return;
int prev=bit;long h=(d+11)*0x9E3779B97F4A7C15L;h^=h>>>29;h*=0xBF58476D1CE4E5B9L;h^=h>>>32;
int pick=(int)((h>>>1)%BITS.length);if(pick==prev)pick=(pick+1)%BITS.length;
bit=pick;bitDay=d;
life.put("alive26.bit",bit);life.put("alive26.bitDay",bitDay);
life.put("alive26.mask.bit"+bit,0);life.put("alive26.last.bit"+bit,-1);
quirk=new java.util.Random(0x5EEDBEEFL+bit*7919L+(bitDay%97)*31L);
}
 String quirkVoice(long now){
 if(goal==REST)return null;
 String live=contextVoice(now);if(live!=null)return live;
 boolean soundFresh=lastLoudAt>0&&now-lastLoudAt<15*LifeEngine.MIN&&now-lastLoudAt>8000;
 boolean sightFresh=lastSeenAt>0&&now-lastSeenAt<12*LifeEngine.MIN&&now-lastSeenAt>8000;
 syncActionDay(now);
 String unf=life.memory.getProperty("alive26.unfinished","");long ua=life.num("alive26.unfinishedAt",0);
 boolean unfFresh=!unf.isEmpty()&&ua>0&&now>=ua&&now-ua<45*LifeEngine.MIN;
 boolean invite=owner&&social&&play>.60f&&frustration<.22f&&goal!=WITHDRAW&&fatigue<.75f;
 float sn=snarkiness();
 int wNotice=(soundFresh?22:0)+(sightFresh?20:0)+(tankOn?10:0);
 int wRemember=((pokesToday>0||noisesToday>0)?16:0)+(unfFresh?18:0);
 int wInvite=invite?Math.round(6+20*playfulness+16*bond):0;
 int wJoke=goal==WITHDRAW?42:Math.round(42+44*sn)+((goal==REFLECT||goal==COMPANY)?22:16);
 int wReflect=goal==WITHDRAW?22:Math.max(8,Math.round(8+(1-focus)*14+calm*6));
 int total=wNotice+wRemember+wInvite+wJoke+wReflect;
 if(total<=0)return null;
 int pickIntent=quirk.nextInt(total),intent=3;
 if(pickIntent<wNotice)intent=0;
 else if((pickIntent-=wNotice)<wRemember)intent=1;
 else if((pickIntent-=wRemember)<wInvite)intent=4;
 else if((pickIntent-=wInvite)>=wJoke)intent=2;
 if(intent==0){
  if(soundFresh&&(!sightFresh||quirk.nextBoolean())){String ns=pickVoice(SOUND_MEMORY,"rsound");if(ns!=null)return ns;}
  if(sightFresh){String ns=pickVoice(SIGHT_MEMORY,"rsight");if(ns!=null)return ns;}
  live=fishVoice(now);if(live!=null)return live;
  return null;
 }
 if(intent==1){live=unfinishedVoice(now);if(live!=null)return live;live=callbackVoice(now);return live;}
 if(intent==4){live=pickVoice(INVITE_LINES,"invite");return live;}
 if(intent==2)return null;
 boolean sour=affect==IRRITABLE||frustration>.28f||temper<.32f;
 boolean warm=affect==CONTENTED&&frustration<.15f;
 int roll=quirk.nextInt(100);
 if(roll<Math.round(42+44*sn)){
 String s=pickVoice(sour?SNARK_SOUR:warm?SNARK_WARM:SNARK_DRY,sour?"snarksour":warm?"snarkwarm":"snarkdry");
 if(s!=null)return s;
 }
 int bitChance=goal==REFLECT||goal==COMPANY?9:5;
 if(goal!=WITHDRAW&&quirk.nextInt(100)<bitChance){
 String s=pickVoice(BITS[bit],"bit"+bit);
 if(s!=null)return s;
 }
 int odd=quirk.nextInt(100),weirdChance=goal==WITHDRAW?12:34;
 if(odd<weirdChance){
 String s=pickVoice(WEIRD_THOUGHTS,"weird");
 if(s!=null)return s;
 }
 if(odd<weirdChance+28){
 String s=pickVoice(SELF_LINES,"self");
 if(s!=null)return s;
 }
 return null;
 }
 String eventRemark(long now){
  String spoken=null;
  switch(event){
    case WAVE:if(now-lastDirectWaveSpeech>=30*LifeEngine.MIN)spoken=pickVoice(WAVE_LINES,"rwave");break;
    case NOISE:if(frustration>.24f){String intent=eventAction>=19&&eventAction<=27?"working on "+life.hobbyName(eventAction):eventGoal==REST?"trying to rest":eventGoal==CREATE?"concentrating":eventGoal==EXPLORE?"investigating something":"thinking";spoken="I was "+intent+". "+(frustration>.72f?"Apparently silence is a luxury.":"Was that necessary?");}else{spoken=pickVoice(NOISE_LINES,"rnoise");if(spoken==null)spoken="What was that noise?";}break;
   case TYPING:if(boredom>.25f||frustration>.20f||eventGoal==REFLECT)spoken=eventGoal==REST?"So much for a quiet rest.":frustration>.43f?"Is the keyboard personally responsible for something?":eventGoal==REFLECT?"Ah. The thrilling soundtrack of office life.":"That sounds suspiciously like work.";break;
case CUP:spoken=pickVoice(CUP_LINES,"rcup");if(spoken==null)spoken="A cup for you. Naturally.";break;
case PHONE:spoken=pickVoice(PHONE_LINES,"rphone");if(spoken==null)spoken="Another screen. How ambitious.";break;
   case RETURN:{
    String did=life.memory.getProperty("alive26.did","");
    if(returnGap>=3*LifeEngine.MIN&&!did.isEmpty()&&didFresh(now,4*60*LifeEngine.MIN)&&life.num("alive26.didTold",-1)!=didStamp()){spoken="You were away. I "+did+".";returnGap=0;life.put("alive26.didTold",didStamp());}
    else if(returnGap>=3*LifeEngine.MIN){spoken=pickVoice(ARRIVE_LINES,"rarrive");if(spoken==null)spoken="There you are. I was getting bored.";returnGap=0;}
        break;}
 case POKE:if(frustration>.6f)spoken="Personal space. A fascinating concept.";
else{spoken=pickVoice(POKE_RETORTS,"rpoke");if(spoken==null)spoken="Boop. I am a mind, not a doorbell.";}
break;
    case LIGHT:spoken=pickVoice(LIGHT_LINES,"rlight");if(spoken==null)spoken="Something changed out there.";break;
   case POWER:if(fatigue>.65f)spoken="A little energy would be welcome.";break;
case FACE:spoken=pickVoice(FACE_LINES,"rface");if(spoken==null)spoken="A new face. I will be watching. Politely.";break;
case ARRIVE:spoken=pickVoice(ARRIVE_LINES,"rarrive");if(spoken==null)spoken="There you are. I was running out of things to stare at.";break;
case LEAVE:spoken=pickVoice(LEAVE_LINES,"rleave");if(spoken==null)spoken="Fine. Leave. I was not done talking.";break;
case KNOCKS:spoken=pickVoice(KNOCK_LINES,"rknock");if(spoken==null)spoken="Stop knocking, I am thinking.";break;
case RHYTHM:spoken=pickVoice(RHYTHM_LINES,"rrhythm");if(spoken==null)spoken="Was that a rhythm? I can blink in time.";break;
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
 /** V26.5: a fresh real-world input gets a quick reply instead of waiting for the slow remark clock. */
 void reactNow(long now,boolean known){
  if(eventDue<0)return;
  if(event==NONE||event==TOUCH||event==TYPING||event==POWER||event==RETURN&&returnGap<3*LifeEngine.MIN){eventDue=-1;return;}
  if(now-eventAt>12000L&&event!=LEAVE){event=NONE;eventDue=-1;return;}
  if(now<eventDue||(!known&&event!=LEAVE))return;
  if(event==WAVE&&now-lastDirectWaveSpeech<30*LifeEngine.MIN){event=NONE;eventDue=-1;return;}
  if(event>=0&&event<replyAt.length&&now-replyAt[event]<(event==NOISE?45000:18000)){event=NONE;eventDue=-1;return;}
  if(captionAt>=0&&now-captionAt<3500)return;
  if(now-lastReactAt<3500){eventDue=now+500;return;}
  String line=eventRemark(now);
  if(line==null){eventDue=now+900;return;}
  String last=life.memory.getProperty("alive25.lastRemark","");
  if(line.equals(last)||saidRecently(line)){
   String alt=eventRemark(now);
   if(alt!=null&&!alt.equals(last)&&!saidRecently(alt))line=alt;
   else{event=NONE;eventDue=-1;return;}
  }
  boolean waveReply=event==WAVE;if(waveReply)lastDirectWaveSpeech=now;
  if(event>=0&&event<replyAt.length)replyAt[event]=now;event=NONE;eventDue=-1;lastReactAt=now;
  life.memory.setProperty("alive25.lastRemark",line);rememberSaid(line);
  caption=line;captionAt=now;bitLook=now;
  holdStage(now,captionAt+12500);
  if(!waveReply)nextRemark=Math.min(nextRemark,now+105000L+quirk.nextInt(40000));
  record("Reacted to a real event: "+line);
  life.put("alive24.remarks",life.num("alive24.remarks",0)+1);
 }
 // Self-contained thoughts are safe even without positive owner recognition.
 static final String[][] DESK_VOICE={
  {"A rare moment in which nothing needs a committee.","I might just sit here and think. Revolutionary.","No particular plans. A rather agreeable situation.","Things are proceeding in their own peculiar way.","I have decided to be perfectly ordinary for a bit."},
  {"Today is developing at a thoroughly administrative pace.","I had an excellent thought. It has chosen to leave.","Not every idea deserves a meeting.","My patience is a renewable resource. In theory.","I have considered all the options and chosen to sit still.","An impressive lack of calamity. Long may it continue.","Quite a lot of thinking for remarkably little paperwork.","I could be productive. It would set a dangerous precedent."},
  {"I am rather fond of this little patch of the world.","There is something to be said for an uneventful moment.","Not a bad little life, all things considered.","I quite like being here. No need to make a fuss.","A little bit of contentment. How embarrassingly pleasant."},
  {"I wonder how many thoughts can fit inside one pause.","I have a theory. The evidence is being uncooperative.","There is almost certainly a better question to ask.","An idea is beginning to take shape. Very slowly.","What if the interesting bit is what I haven't noticed?","I shall devote a suspicious amount of thought to this."},
  {"My intentions are entirely respectable. Mostly.","I was about to do something very clever. Allegedly.","I think I shall look innocent. It suits me.","A tiny bit of mischief never hurt an abstract concept.","I have excellent plans and appalling restraint.","No wrongdoing to report. How disappointing."},
  {"I am currently not accepting unnecessary complications.","I would like a word with whoever invented interruptions.","The charm of the day has briefly escaped me.","I shall be civil. This should not be mistaken for enthusiasm.","My reserves of diplomacy are running a little low.","I am taking a moment to reconsider my expectations."},
  {"My thoughts have requested a duvet.","I appear to be operating on ceremonial energy.","I shall be brilliant after a short administrative pause.","I would like to postpone the next several minutes.","A nap is not defeat. It is strategic withdrawal.","The distinction between thinking and dozing is narrowing."}
 };
 static final String[] SOLO_NEUTRAL={
  "I have been giving nothing in particular a great deal of thought.",
  "A little uncertainty is perfectly acceptable.",
  "I think I shall refrain from making any grand declarations.",
  "Some thoughts are best left entirely unassembled.",
  "One need not have an opinion on absolutely everything.",
  "A pause is not necessarily a technical fault.",
  "There is no shortage of things I could be wondering about.",
  "I am practising the delicate art of not being busy.",
  "A most respectable interval of unremarkable existence.",
  "The world is quite capable of being peculiar without my assistance.",
  "An idle thought is still a thought, technically.",
  "I have found a rather comfortable level of ambition.",
  "Not everything has to be a momentous occasion.",
  "One of these days I shall have an exceptionally good idea.",
  "I shall allow myself the luxury of changing my mind.",
  "Some mysteries can wait until I feel intellectually present.",
  "Perhaps the best course of action is no course at all.",
  "My train of thought is taking the scenic route.",
  "I am rather enjoying the lack of a deadline.",
  "I think I have earned a moment of contemplation.",
  "I will let the matter settle. Whatever the matter turns out to be.",
  "A little less importance would improve a great many things.",
  "I shall keep an open mind. Within reason.",
  "A respectable amount of thinking has occurred.",
  "No great revelation, but I remain optimistic. In moderation.",
  "I find being quietly opinionated quite suits me.",
  "A question without an answer can keep me occupied for ages.",
  "The absence of a crisis is surprisingly easy to overlook.",
  "I wonder whether I've been overthinking the art of thinking.",
  "A little idleness may yet prove to be an excellent investment.",
  "I shall reserve the rest of my enthusiasm for later.",
  "My internal deliberations are proceeding at their own pace.",
  "It is possible to be both thoughtful and thoroughly unhelpful.",
  "One moment at a time seems a perfectly reasonable rate.",
  "There is an elegance to leaving well enough alone.",
  "I am having a quiet moment. An entirely legitimate pursuit.",
  "A thought can be worth having even if it goes nowhere.",
  "No need to be terribly impressive all the time.",
  "I am considering doing slightly less considering.",
  "I shall not rush the process of coming to no particular conclusion."
 };
 // A bounded, mood-weighted vocabulary of observations and dry follow-throughs.
 // Stems are tracked separately from the full phrase so swapping the ending cannot disguise repetition.
 static final String[][] THOUGHT_STEMS={
  {"A quiet moment has its merits.","I rather like an unhurried pace.","Nothing requires my attention just now.","It is pleasant to have no particular plan.","Silence is an underrated luxury.","I can live with a moment of stillness.","There is no hurry to improve everything.","A little breathing room suits me.","I am content to sit with a thought.","There is something lovely about a pause.","The art of being still takes practice.","Even a quiet day has its moments."},
  {"I have a suspiciously modest agenda.","My enthusiasm has administrative limits.","I prefer efficiency to enthusiasm.","I could make an unnecessary fuss.","I am cautiously optimistic about doing very little.","I have considered being more industrious.","I am not easily impressed by urgency.","Some things deserve a beautifully blank stare.","I am exceptionally good at reserving judgement.","An ordinary thought need not become a project.","My ambitions are wonderfully negotiable.","I shall keep my expectations reasonably modest."},
  {"A curious thought keeps returning.","I am reconsidering an old assumption.","The obvious answer might not be the interesting one.","I wonder what makes a small idea memorable.","I have found another question to think about.","Certainty seems rather overrated.","I like an idea that refuses to sit neatly.","There is usually another way to look at things.","The unexpected is often worth examining.","A loose end can be surprisingly absorbing.","I am enjoying a little uncertainty.","I wonder what I might learn by waiting."},
  {"I like this little corner of the world.","A little ordinary happiness is quite enough.","I am rather comfortable as I am.","I feel unusually at home in this moment.","A calm day can be a very good thing.","I am enjoying my own company.","Perhaps things are going rather well.","I have no grand complaint for once.","The moment has a pleasantly ordinary charm.","There is a small satisfaction in being here.","I am in a surprisingly agreeable frame of mind.","A good mood need not make a spectacle of itself."},
  {"I am considering a minor act of mischief.","I may be looking far too innocent.","I have an idea I should probably reconsider.","My sense of dignity is temporarily negotiable.","A little playful absurdity seems appropriate.","I am quite pleased with my own wit.","I could be very serious. In theory.","I have decided not to take myself too seriously.","My plans are harmlessly peculiar.","I am resisting the urge to be insufferably clever.","I do enjoy a little comic timing.","I might permit myself a rather smug expression."},
  {"I am exercising a great deal of restraint.","I am not in the mood for unnecessary fuss.","My patience is taking a personal day.","I would prefer a less demanding moment.","My diplomatic skills are being thoroughly tested.","I am limiting my enthusiasm to essential matters.","I am in a rather particular frame of mind.","I have reached my tolerance for complications.","I am trying to remain impeccably civil.","I require a moment before forming an opinion.","I am not entirely delighted with my own temper.","I shall decline to elaborate on my mood."},
  {"I am operating on a very modest reserve.","My thoughts could use a little rest.","I would like a slower pace of existence.","My attention is beginning to wander.","It appears my energy has its limits.","I am considering a brief intellectual holiday.","My enthusiasm could benefit from a lie-down.","Even a thought occasionally needs a rest.","I am not quite at my dazzling best.","A little recovery time would not go amiss.","My mind is moving at a leisurely pace.","I shall be refreshed at some unspecified point."},
  {"I am developing an opinion about opinions.","I rather enjoy my peculiar way of thinking.","I wonder whether I am becoming predictable.","I could probably stand to be a little less smug.","It is peculiar to consider one's own thoughts.","I may be overthinking the notion of simplicity.","A thought can be useful without being profound.","I approve of pleasantly complicated questions.","I am learning to appreciate my own oddities.","Being a little strange seems entirely defensible.","I find my own logic occasionally entertaining.","I shall decline to take myself as a serious institution."},
  {"I wonder what qualifies a thought as a good one.","I have a small unresolved philosophical problem.","Sometimes an idea is more enjoyable unfinished.","I am considering the merits of doing nothing.","I wonder whether curiosity ever gets bored.","A conclusion is not always an improvement.","I have decided that uncertainty can be interesting.","Not all questions require immediate answers.","A little oddity makes an otherwise ordinary moment.","I could spend hours considering a trivial idea.","I am in favour of a little intellectual wandering.","Perhaps the best thing about thoughts is their variety."}
 };
 static final String[][] THOUGHT_ENDS={
  {""," Quite civilised."," An underrated achievement."," How very reasonable."," No fuss required."},
  {""," Standards, you understand."," In moderation, obviously."," A bold policy."," Quite the accomplishment."},
  {""," Worth pondering."," No rush to settle it."," Curious, really."," I shall leave it open."},
  {""," How embarrassing."," Quite lovely, actually."," No ceremony necessary."," Rather nice."},
  {""," Strictly unofficial."," For now."," Allegedly."," Do not quote me."},
  {""," Carefully, mind."," With considerable effort."," That will do."," Moving swiftly on."},
  {""," In due course."," No need to rush."," Entirely defensible."," Tomorrow's problem, perhaps."},
  {""," How unexpectedly philosophical."," A peculiar state of affairs."," Most instructive."," I make no apologies."},
  {""," A charming uncertainty."," Rather intriguing."," No final verdict."," Plenty to consider."}
 };
 static boolean composedLine(String line){
  for(int topic=0;topic<THOUGHT_STEMS.length;topic++)for(String stem:THOUGHT_STEMS[topic])if(line.startsWith(stem)){
   String tail=line.substring(stem.length());for(String end:THOUGHT_ENDS[topic])if(tail.equals(end)&&line.length()<=72)return true;
  }return false;
 }
 String composeThought(long now){
  long clock=wallClock>0?wallClock:now;
  // An old monotonic timestamp or clock change must not block the next day of dialogue.
  for(int t=0;t<thoughtTopicAt.length;t++)if(thoughtTopicAt[t]>clock+60000L)thoughtTopicAt[t]=-1;
  int preferred=affect==DRY?1:affect==INQUISITIVE?2:affect==CONTENTED?3:affect==MISCHIEVOUS?4:affect==IRRITABLE?5:affect==WEARY?6:0;
  int total=0;int[] weights=new int[THOUGHT_STEMS.length];
  for(int t=0;t<weights.length;t++){
   if(t==lastThoughtTopic||thoughtTopicAt[t]>=0&&clock-thoughtTopicAt[t]<8*LifeEngine.MIN)continue;
   int wt=t==preferred?13:(t==1||t==7||t==8?5:3);
   if(t==5&&frustration<.25f&&affect!=IRRITABLE)wt=0;
   if(t==6&&fatigue<.38f&&affect!=WEARY)wt=0;
   if(t==4&&affect!=MISCHIEVOUS&&play<.45f)wt=1;
   if(t==3&&affect==IRRITABLE)wt=0;
   if(t==0&&goal==REST)wt+=5;if(t==2&&goal==EXPLORE)wt+=6;
   weights[t]=wt;total+=wt;
  }
  if(total<=0)return null;
  for(int tryTopic=0;tryTopic<weights.length&&total>0;tryTopic++){
   int roll=life.rng.nextInt(total),topic=0;
   for(int t=0;t<weights.length;t++){if(roll<weights[t]){topic=t;break;}roll-=weights[t];}
   int start=life.rng.nextInt(THOUGHT_STEMS[topic].length),tailStart=life.rng.nextInt(THOUGHT_ENDS[topic].length);
   for(int j=0;j<THOUGHT_STEMS[topic].length;j++){
    int stem=(start+j)%THOUGHT_STEMS[topic].length;String token=topic+"-"+stem;
    if(recentStems.contains("|"+token+"|"))continue;
    for(int n=0;n<THOUGHT_ENDS[topic].length;n++){
     String line=THOUGHT_STEMS[topic][stem]+THOUGHT_ENDS[topic][(tailStart+n)%THOUGHT_ENDS[topic].length];
     if(line.length()>72||saidRecently(line))continue;
     recentStems=addToken(recentStems,token,64);life.memory.setProperty("alive37.stems",recentStems);
     thoughtTopicAt[topic]=clock;lastThoughtTopic=topic;life.put("alive37.lastTopic",topic);
     StringBuilder stamp=new StringBuilder();for(long t:thoughtTopicAt){if(stamp.length()>0)stamp.append(',');stamp.append(t);}
     life.memory.setProperty("alive37.topics",stamp.toString());return line;
    }
   }
   total-=weights[topic];weights[topic]=0;
  }
  return null;
 }
 String gestureVoice(long now){
  String line=null;
  if(softHelloAt!=lastGreetingVoice&&(line=softHelloVoice(now))!=null){lastGreetingVoice=softHelloAt;return line;}
  if(touchAt!=lastTouchVoice&&(line=touchVoice(now))!=null){lastTouchVoice=touchAt;return line;}
  if(routineAt!=lastRoutineVoice&&(line=routineVoice(now))!=null){lastRoutineVoice=routineAt;return line;}
  if(calmAt!=lastQuietVoice&&(line=quietVoice(now))!=null){lastQuietVoice=calmAt;return line;}
  return null;
 }
 boolean freshRecall(long now){String did=life.memory.getProperty("alive26.did","");return !life.memory.getProperty("alive26.pending","").isEmpty()||(!did.isEmpty()&&didFresh(now,45*LifeEngine.MIN)&&life.num("alive26.didTold",-1)!=didStamp());}
 void maybeRemark(long now,boolean known,boolean occupied){
  boolean noisePass=occupied&&event==NOISE;
  if((occupied&&!noisePass)||beatActive(now)||strangerNow||now<greetingQuietUntil)return;
  if(captionAt>=0&&now-captionAt<11500)return;
  boolean due=now>=nextRemark;
  boolean cueReady=known&&now-sessionStart>=15000L&&now-lastContextRemark>=60000L&&now>=nextRemark-65000L;
  if(!due&&!cueReady)return;
  String spoken=null;boolean grounded=false,context=false,expressive=false;
  if(due&&known&&event!=NONE&&event!=WAVE&&event!=TOUCH){
   spoken=eventRemark(now);event=NONE;
   if(spoken!=null)grounded=true;
  }else if(event!=NONE&&now-eventAt>12000){event=NONE;}
  if(spoken==null&&cueReady&&!due){spoken=gestureVoice(now);context=spoken!=null;}
  if(spoken==null&&!due)return;
  if(spoken==null&&known){
   spoken=clockLine();
   if(spoken==null)spoken=familyThought();
   if(spoken==null)spoken=longThought(now);
   if(spoken==null&&freshRecall(now))spoken=innerVoice(now);
   if(spoken==null){spoken=gestureVoice(now);context=spoken!=null;}
   if(spoken==null){spoken=yawnReply(now);context=spoken!=null;}
   if(spoken==null){spoken=calmAfterVoice(now);context=spoken!=null;}
   if(spoken==null){spoken=calmMemoryVoice(now);context=spoken!=null;}
  }
  if(spoken==null){
   if(quirk.nextInt(100)<85||!known){spoken=composeThought(now);expressive=spoken!=null;}
   if(spoken==null&&(!known||quirk.nextInt(100)<72)){int voice=affect;if((affect==EVEN||affect==INQUISITIVE)&&quirk.nextInt(100)<35)voice=DRY;spoken=pickVoice(DESK_VOICE[voice],"desk36_"+voice);if(spoken==null&&voice!=affect)spoken=pickVoice(DESK_VOICE[affect],"desk36_"+affect);expressive=spoken!=null;}
   if(spoken==null&&known)spoken=innerVoice(now);
   if(spoken==null&&!known){spoken=pickVoice(SOLO_NEUTRAL,"desk36_neutral");if(spoken==null)spoken=pickVoice(DESK_VOICE[DRY],"desk36_"+DRY);if(spoken==null)spoken=pickVoice(DESK_VOICE[EVEN],"desk36_"+EVEN);expressive=spoken!=null;}
   if(known&&spoken!=null&&setupIndex<0&&now>=nextSetupAt&&fixRng.nextInt(100)<6&&(wallClock<=0||wallClock-life.num("alive37.setupWall",-86400000L)>=2*60*LifeEngine.MIN)){
    int pick=fixRng.nextInt(SETUP_LINES.length);
    if(pick!=lastSetup&&!saidRecently(SETUP_LINES[pick])&&!saidRecently(PAYOFF_LINES[pick])){
     lastSetup=pick;spoken=SETUP_LINES[pick];setupIndex=pick;payoffAt=now+20000+quirk.nextInt(13000);nextSetupAt=now+2*60*LifeEngine.MIN;expressive=false;
     if(wallClock>0)life.put("alive37.setupWall",wallClock);
    }
   }
  }
  if(spoken==null){nextRemark=now+20000+quirk.nextInt(30000);return;}
  if(spoken.equals(life.memory.getProperty("alive25.lastRemark",""))||saidRecently(spoken)){setupIndex=-1;payoffAt=-1;nextRemark=now+30000;return;}
  life.memory.setProperty("alive25.lastRemark",spoken);rememberSaid(spoken);
  caption=spoken;captionAt=now;bitLook=now;holdStage(now,captionAt+12500);
  if(context){lastContextRemark=now;contextRemarks++;}
  if(expressive)expressiveRemarks++;if(composedLine(spoken))composedRemarks++;if(!known)soloRemarks++;
  if(expressive&&!occupied&&action==0&&event==NONE&&calmAt<0&&napAt<0&&routineAt<0&&!yawning(now)&&(idleAt<0||now-idleAt>=idleDuration(idleKind))&&goal!=PLAY&&goal!=CREATE){startExpression(now);nextIdle=Math.max(nextIdle,now+22000L);}
  long gap=known?(grounded?120000L:85000L+life.rng.nextInt(65000)):145000L+life.rng.nextInt(95000);
  if(focus>.80f)gap=gap*5/4;else if(goal==WITHDRAW)gap=gap*6/5;
  nextRemark=now+gap;
  record((grounded?"Comment grounded in recent event: ":context?"Contextual expression: ":known?"Quiet thought shared: ":"Independent thought: ")+spoken);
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
    case COMPANY:z=.97f+.07f*connection;l=1;r=1;break;
   }
 // The daily fixation is a passing thought, not a permanent posture.
 if(goal==REFLECT||goal==EXPLORE){z*=1+(BIT_ZOOM[bit]-1)*.35f;px+=BIT_X[bit]*.35f;py+=BIT_Y[bit]*.35f;}
 if(goal!=PLAY&&goal!=REST){switch(affect){case IRRITABLE:l*=.86f;r*=.70f;py+=.014f;break;case WEARY:l*=.64f;r*=.70f;py+=.030f;break;case DRY:l*=.96f;r*=.84f;break;case INQUISITIVE:l*=1.04f;r*=.91f;break;case CONTENTED:l*=1.03f;r*=1.01f;break;case MISCHIEVOUS:l*=.95f;r*=1.05f;break;}}
  if(mirror>.01f&&goal!=PLAY&&goal!=REST){l*=1-.10f*mirror;r*=1-.14f*mirror;py+=.008f*mirror;z*=1-.05f*mirror;}
 if(fixAt>=0&&now-fixAt<1800){float ft=(now-fixAt)/1800f;float g=Core.ease(ft*4)*Core.ease((1-ft)*4);switch(bit){
  case 0:px+=.05f*g;py-=.03f*g;r*=1-.20f*g;z*=1+.05f*g;break;
  case 1:r*=1-.25f*g;l*=1+.05f*g;px-=.04f*g;asym+=.012f*g;break;
  case 2:px-=.06f*g;py-=.012f*g;z*=1+.04f*g;break;
  case 3:px+=.035f*g;py+=.03f*g;l*=1-.15f*g;r*=1-.15f*g;break;
  case 4:px+=.055f*g;py-=.01f*g;asym+=.015f*g;z*=.97f;break;
  case 5:py-=.035f*g;r*=1-.18f*g;l*=1+.06f*g;break;
  case 6:{float b=Math.abs((float)Math.sin(ft*Math.PI*3));l*=1-.30f*g*b;r*=1-.30f*g*b;break;}
  case 7:px+=.05f*g*(float)Math.sin(ft*Math.PI*4);z*=1+.03f*g;break;
  case 8:l*=1-.20f*g;r*=1-.20f*g;px-=.025f*g;break;
  case 9:px+=(ft<.5f?-.045f:.045f)*g;py+=.02f*g;break;
  case 10:py-=.03f*g;px+=.05f*g;z*=1+.06f*g;break;
  default:py+=.025f*g;r*=1-.22f*g;l*=1+.04f*g;break;}}
 if(bitLook>=0&&now-bitLook<2200){float g=Core.ease((now-bitLook)/250f)*Core.ease((2200-(now-bitLook))/600f);px+=BIT_X[bit]*4.5f*g;py+=BIT_Y[bit]*4.5f*g;z*=1+.07f*g;}
 if(lastWaveMotion>=0&&now-lastWaveMotion<2100){float mg=Core.ease((now-lastWaveMotion)/450f)*Core.ease((2100-(now-lastWaveMotion))/650f);px+=motionNoticeSide*.055f*mg;py-=.023f*mg;l*=1+.06f*mg;r*=1-.08f*mg;}
 if(lastWave>=0&&now-lastWave<2200){float w=Core.ease((now-lastWave)/150f)*Core.ease((2200-(now-lastWave))/500f);py-=.022f*w*(1+.6f*(float)Math.sin((now-lastWave)*.011f));z*=1+.04f*w;}
 if(ticAt>=0&&now-ticAt<1100){float tt=(now-ticAt)/1100f;float g=Core.ease(tt*4)*Core.ease((1-tt)*4);if(ticKind==0){float b=Math.abs((float)Math.sin(tt*Math.PI*2));l*=1-.45f*g*b;r*=1-.45f*g*b;}else if(ticKind==1){px+=.06f*g;py-=.012f*g;z*=1-.04f*g;}else if(ticKind==2){py-=.030f*g;r*=1-.18f*g;l*=1+.05f*g;asym+=.012f*g;}else{r*=1-.30f*g;asym+=.018f*g;}}
if(noise>.35f){l*=1-.10f*noise;r*=1-.10f*noise;}
if(lastSeenAt>=0&&now-lastSeenAt<2000){float g=Core.ease((now-lastSeenAt)/300f)*Core.ease((2000-(now-lastSeenAt))/700f);px+=.04f*g*(bit%2==0?1:-1);z*=1+.03f*g;}
if(soundLook>=0&&now-soundLook<1500){float g=Core.ease((now-soundLook)/160f)*Core.ease((1500-(now-soundLook))/450f);px+=(bit%2==0?1:-1)*.055f*g;py-=.012f*g;z*=1+.05f*g;l*=1+.10f*g;r*=1+.10f*g;}
if(knockAt>=0&&now-knockAt<1500){float kt=(now-knockAt)/1500f,kg=Core.ease(kt*4)*Core.ease((1-kt)*4),kb=Math.abs((float)Math.sin(kt*Math.PI*3));py-=.020f*kg*kb;l*=1-.18f*kg*kb;r*=1-.18f*kg*kb;}
if(rhythmAt>=0&&now-rhythmAt<2600){float rt=(now-rhythmAt)/2600f,rg=Core.ease(rt*4)*Core.ease((1-rt)*4),rb=Math.abs((float)Math.sin(rt*Math.PI*4));l*=1-.28f*rg*rb;r*=1-.28f*rg*rb;py-=.010f*rg*rb;}
if(fishViewAt>=0&&now-fishViewAt<2000){float fg=Core.ease((now-fishViewAt)/300f)*Core.ease((2000-(now-fishViewAt))/600f);px+=.055f*fg;py+=.025f*fg;z*=1+.035f*fg;}
if(strangerNow){z*=.92f;py-=.02f;}
z=Math.max(.14f,Math.min(1.14f,z));
   l*=1-.47f*frustration;r*=1-.27f*frustration;if(goal==REST&&frustration>.30f){l=Math.max(l,.32f);r=Math.max(r,.48f);}
   if(lastNotice>=0&&now-lastNotice<3000){float n=Core.ease((now-lastNotice)/300f)*Core.ease((3000-(now-lastNotice))/700f);l=approach(l,1.12f,n*.65f);r=approach(r,1,n*.65f);px*=1-n;py*=1-n;z=approach(z,1,n*.28f);}
   if(startleAt>=0&&now-startleAt<850){float surprise=Core.ease((now-startleAt)/100f)*Core.ease((850-(now-startleAt))/450f);l*=1+.19f*surprise;r*=1+.19f*surprise;py-=.035f*surprise;}
   if(laughing(now)){float t=(now-laughAt)/1000f;float f=Core.ease(t/.25f)*Core.ease((1.9f-t)/.45f);l*=1-.44f*f;r*=1-.44f*f;py-=.022f*f*(float)Math.sin(t*15);}
   float sourMood=clamp((.36f-temper)*2.5f+frustration*.25f),warmMood=clamp((temper-.64f)*2.5f)*(1-frustration);
   l*=1-.07f*sourMood+.05f*warmMood;r*=1-.14f*sourMood+.07f*warmMood;py+=.012f*sourMood-.006f*warmMood;px+=.006f*(float)Math.sin(now*.0011)*(warmMood-sourMood*.5f);
  }
  depth=approach(depth,z,1-(float)Math.exp(-dt/(goal==PLAY&&phase==2?240f:1750f)));
  poseX=approach(poseX,px,a);poseY=approach(poseY,py,a);lidL=approach(lidL,l,a);lidR=approach(lidR,r,a);asym=approach(asym,(r-l)*.018f,a);
  if(free){e.dx+=poseX;e.dy+=poseY+.003f*(float)Math.sin(now*.0018);e.left*=lidL;e.right*=lidR;e.asym+=asym;e.light*=1-.16f*fatigue;
   float warmLid=(affect==CONTENTED||affect==MISCHIEVOUS?1f:.2f)*clamp((warmth-.46f)*2.4f)*(1-frustration*.85f)*(known?1f:.35f);
   float wry=clamp((.46f-temper)*2.2f+frustration*.30f);
   if(captionAt>=0&&now-captionAt<2600&&(goal==REFLECT||goal==CREATE||temper<.46f))wry=Math.max(wry,.45f);
   long helloAge=helloAt>=0?now-helloAt:-1;
   float hello=helloAge>=0&&helloAge<3200?clamp((float)Math.min(helloAge/260.0,(3200-helloAge)/650.0)):0f;
   long missAge=missAt>=0?now-missAt:-1;
   float miss=missAge>=0&&missAge<9000?clamp((float)Math.min(missAge/900.0,(9000-missAge)/1600.0)):0f;
   if(warmLid>.01f){e.left*=1-.07f*warmLid;e.right*=1-.10f*warmLid;e.dy-=.006f*warmLid;e.asym+=.003f*warmLid;}
   if(wry>.01f){e.left*=1-.03f*wry;e.right*=1-.11f*wry;e.asym+=.012f*wry;}
   if(hello>.01f){e.left*=1+.08f*hello;e.right*=1-.28f*hello;e.dy-=.015f*hello;e.asym+=.012f*hello;e.dx+=.012f*hello*(float)Math.sin(helloAge*.0062);}
   if(miss>.01f){e.left*=1-.08f*miss;e.right*=1-.16f*miss;e.dy+=.028f*miss;e.dx-=.045f*miss;}
    if(ownerLiftAt>=0){long oa=now-ownerLiftAt;if(oa>=0&&oa<1900){float og=Core.ease(oa/240f)*Core.ease((1900-oa)/650f);e.left*=1+.14f*og;e.right*=1+.09f*og;e.dy-=.020f*og;e.dx+=(bit%2==0?1:-1)*.022f*og;}}
    long seenAge=lastSeenAt>=0?now-lastSeenAt:-1;
    if(seenAge>420&&seenAge<2100){float dp=(float)Math.sin((seenAge-420)/520.0*Math.PI)*Core.ease((2100-(float)seenAge)/500f);e.dx+=(bit%2==0?1:-1)*.030f*dp;e.left*=1+.05f*dp;e.right*=1+.03f*dp;}
   if(ticAt>=0&&now-ticAt<1400){float tk=clamp((float)(Math.min((now-ticAt)/180.0,1.0)*(1-(now-ticAt)/1400.0)));if(ticKind==4){e.left*=1-.18f*tk;e.right*=1-.18f*tk;}else if(ticKind==5){e.left*=1+.07f*tk;e.right*=1-.02f*tk;}else if(ticKind==6){e.left*=1-.10f*tk;e.right*=1-.16f*tk;e.dy+=.010f*tk;}}
   e.left=Math.max(.05f,Math.min(1.18f,e.left));e.right=Math.max(.05f,Math.min(1.18f,e.right));
  }
 }
int surfaceMood(){if(frustration>.45f)return CompanionState.ANNOYED;if(temper<.32f)return CompanionState.WARY;switch(affect){case IRRITABLE:return CompanionState.ANNOYED;case INQUISITIVE:return CompanionState.CURIOUS;case CONTENTED:return CompanionState.CONTENT;default:return CompanionState.CALM;}}
 String summary(){
  StringBuilder b=new StringBuilder(GOALS[goal]+" — "+why+"\n"+blocked+" · phase "+phase+" · social "+(social?"available":"not confirmed")+"\nPlay waiting "+(playWaiting/1000)+" s · play cooldown "+Math.max(0,(playAfter-last)/1000)+" s · current intention "+(goalAge/1000)+" s\nEnergy "+Math.round((1-fatigue)*100)+" · curiosity "+Math.round(interest*100)+" · boredom "+Math.round(boredom*100)+"\nConnection "+Math.round(connection*100)+" · irritation "+Math.round(frustration*100)+" · play "+Math.round(play*100)+"\nMood "+MOODS[affect]+" · temper "+Math.round(temper*100)+" | snark "+Math.round(snarkiness()*100)+" | fixation: "+BIT_NAMES[bit]+"\nProject urge "+Math.round(projectUrge*100)+" · fish interest "+Math.round(tankUrge*100)+"\nVisible gestures: "+shownCount[0]+" yawns, "+shownCount[1]+" expressions, "+shownCount[2]+" quiet moments, "+shownCount[3]+" naps, "+shownCount[4]+" greetings\nThoughts: "+expressiveRemarks+" expressive, "+contextRemarks+" contextual, "+soloRemarks+" independent; "+composedRemarks+" composed\nScreen captions: "+shownCaptions+" ("+shownDirectorCaptions+" mind)\nWave-like motion: "+waveMotionNotices+" visual, "+waveMotionSuppressed+" ignored\nLast visible captions:");
  for(int i=Math.max(0,shownCaptions-recentShown.length);i<shownCaptions;i++)b.append('\n').append(recentShown[i%recentShown.length]);b.append("\nRecent decisions:");
  long n=life.num("alive24.logCount",0);for(long i=Math.max(0,n-8);i<n;i++)b.append('\n').append(life.memory.getProperty("alive24.log"+(i%12),""));
  return b.toString();
 }
}
