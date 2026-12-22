package com.deepthought.g4;
import java.util.*;
/** Short responses and small bids. UI-thread state; no sensor capture or identity changes. */
final class WorkPlay {
 static final int NONE=0,WAVE=1,CLICKS=2,BID=3;
 static final String[] LINES={"Those keys sound terribly important. I remain unconvinced.","All that clicking. Has the universe improved yet?","If that's work, I hope the keyboard is getting paid.","You make all the noise. I do all the judging.","I'd help, but somebody forgot to give me fingers.","Ah, the ancient ritual of pressing things.","Several hundred clicks. Still no snacks. Tragic.","Whatever those buttons did, they sounded very dramatic.","Sounds productive. A suspicious development.","If that's a spreadsheet, you have my deepest sympathies.","I prefer thinking. Less wear and tear on the furniture.","I am contributing by not making it worse.","My professional opinion: that sounded exhausting.","Please tell those keys to calm down.","I have evaluated the clicking. It's certainly clicking.","Work appears to involve a disturbing amount of effort.","I would offer advice, but you'd probably type it.","If those are keys, I demand a tiny spacebar.","Impressive. I hope none of that was a password.","Is the desk always this theatrical?","I don't know what you're making, but the sound effects are excellent.","If that's paperwork, it can't be nearly as exciting as my nap.","The clicking department has exceeded its quota.","I shall look busy in solidarity."};
 static final String[] WAVE_LINES={"Oh, a fan.","Hello, favorite human.","Yes, I am aware of my magnificence.","I acknowledge your existence. Enthusiastically.","A greeting? How civilized.","At last, recognition of my greatness."};
 static final String[] BIDS={"Still with me?","Blink break?","That was my productive face.","Five seconds of very important nonsense.","Your desk has excellent staring conditions.","I have decided to look busy too.","Consider this my tiny contribution.","I am supervising at a very small scale."};
 final Random random;boolean personalityMode;int kind,variant,side=1;boolean hands,preview;String line="",status="Idle";long start=-1,last=-1,nextWave,lastClicks=-600000,pendingClicks=-1,nextBid;long ownerSince=-1;
 WorkPlay(long now,Random r){random=r;nextBid=now+240000;}
 static long hour(long wall){Calendar c=Calendar.getInstance();c.setTimeInMillis(wall);return (c.get(Calendar.YEAR)*1000L+c.get(Calendar.DAY_OF_YEAR))*24+c.get(Calendar.HOUR_OF_DAY);}
 boolean active(){return kind!=0;}float age(long now){return start<0?0:Math.max(0,(now-start)/1000f);}float duration(){return kind==WAVE?(line.isEmpty()?5.5f:10f):kind==CLICKS?14:line.isEmpty()?6.5f:12;}
 void cancel(){preview=false;kind=NONE;start=last=-1;pendingClicks=-1;line="";status="Idle";}
 boolean wave(LifeEngine life,long now,long wall,int side,boolean showHands,boolean demo){
  if(!demo&&now<nextWave)return false;kind=WAVE;start=last=now;this.side=side;hands=showHands;preview=demo;variant=(int)((life.num("work.waveVariant",-1)+1+random.nextInt(2))%3);line="";status="Answering a wave-like gesture";
  if(!demo){if(personalityMode&&random.nextInt(3)==0)line=pickText(life,WAVE_LINES,"work.waveLineMask","work.lastWaveLine");nextWave=now+12000;life.put("work.waveVariant",variant);life.put("work.waves",life.num("work.waves",0)+1);life.beginBehavior(125,wall);life.remember("Answered a wave-like gesture",wall);}return true;
 }
 void hearClicks(long now){if(now-lastClicks>=(personalityMode?2:5)*LifeEngine.MIN){pendingClicks=now;status="Keyboard-like sound detected; waiting for an idle moment";}else status="Keyboard-like sound detected; desk reply cooling down";}
 String pickText(LifeEngine life,String[] choices,String maskKey,String lastKey){long mask=life.num(maskKey,0),all=(1L<<choices.length)-1;if((mask&all)==all)mask=0;int last=(int)life.num(lastKey,-1),count=0;for(int i=0;i<choices.length;i++)if((mask&(1L<<i))==0&&i!=last)count++;int roll=random.nextInt(Math.max(1,count)),chosen=0;for(int i=0;i<choices.length;i++)if((mask&(1L<<i))==0&&i!=last){if(roll--==0){chosen=i;break;}}
  life.put(maskKey,mask|(1L<<chosen));life.put(lastKey,chosen);return choices[chosen];}
 String pickLine(LifeEngine life){return pickText(life,LINES,"work.lineMask","work.lastLine");}
 String pickBid(LifeEngine life){return pickText(life,BIDS,"work.bidMask","work.lastBid");}

 void demoClicks(long now){kind=CLICKS;start=last=now;hands=true;preview=true;variant=0;line=LINES[0];status="Keyboard-like reply preview";}
 void tick(LifeEngine life,long now,long wall,boolean visible,boolean blocked){
  if(blocked){cancel();ownerSince=-1;return;}if(!active())return;long delta=Math.max(0,now-last),held=visible?Math.max(0,delta-200):delta;start+=held;last=now;if(!visible)return;
  if(age(now)>=duration()){if(!preview){life.put("work.completed",life.num("work.completed",0)+1);life.put("completed",life.num("completed",0)+1);}kind=NONE;preview=false;start=-1;line="";status="Idle";}
 }
 boolean choose(LifeEngine life,long now,long wall,boolean idle,boolean owner){
  if(!owner){ownerSince=-1;pendingClicks=-1;return false;}if(ownerSince<0)ownerSince=now;
  if(pendingClicks>=0&&now-pendingClicks>30000){pendingClicks=-1;status="Keyboard-like reply expired while busy";}
  if(!idle||active()){nextBid=Math.max(nextBid,now+30000);return false;}if(now-ownerSince<2000)return false;
  if(pendingClicks>=0&&now-lastClicks>=(long)((personalityMode?3:10)*LifeEngine.MIN/Math.max(.5,1+life.feedbackScore(126)*.10))){pendingClicks=-1;lastClicks=now;kind=CLICKS;start=last=now;hands=false;preview=false;variant=random.nextInt(3);line=pickLine(life);status="Reacting to keyboard-like tapping";life.beginBehavior(126,wall);life.put("work.clickReplies",life.num("work.clickReplies",0)+1);nextBid=now+180000;return true;}
  if(personalityMode||life.level<=0||now<nextBid)return false;if(life.num("work.bidHour",-1)==hour(wall)&&life.num("work.bidCount",0)>=4){nextBid=now+15000;return false;}
  nextBid=now+(long)((300000+random.nextInt(180001))/Math.max(.6,life.behaviorWeight(127)));
  kind=BID;start=last=now;hands=false;preview=false;variant=(int)((life.num("work.bidVariant",-1)+1+random.nextInt(3))%4);line=variant==0||variant==2?"":pickBid(life);life.put("work.bidVariant",variant);
  if(life.num("work.bidHour",-1)!=hour(wall)){life.put("work.bidHour",hour(wall));life.put("work.bidCount",0);}life.put("work.bidCount",life.num("work.bidCount",0)+1);life.beginBehavior(127,wall);status="A small shared-play bid";return true;
 }
 float distance(long now){float t=age(now);return kind==BID&&variant==1?1-.65f*LittleWorld.hold(t,.6f,3)+.16f*LittleWorld.hold(t,3.2f,4.2f):1;}
 boolean laughing(long now){float t=age(now);return kind==WAVE&&variant==2&&t>3&&t<5||kind==BID&&variant==3&&t>3&&t<6;}
 int emotion(){return kind==WAVE?92:kind==CLICKS?96:95;}
 void pose(EyeAct e,long now){if(!active())return;float t=age(now),f=LittleWorld.hold(t,.2f,duration()-.3f);e.slantLeft*=1-.8f*f;e.slantRight*=1-.8f*f;
  if(kind==WAVE){e.left*=1-.20f*f;e.right*=1-.20f*f;e.dy-=.012f*f;if(variant==1)e.right*=1-.65f*LittleWorld.hold(t,1.1f,2.2f);}
  else if(kind==CLICKS){float glance=LittleWorld.hold(t,.3f,2.8f),judge=LittleWorld.hold(t,2.6f,7.5f),roll=LittleWorld.hold(t,6.8f,9.8f);e.dx+=.15f*glance-.05f*judge;e.dy+=.08f*glance-.13f*roll;e.right*=1-.45f*judge;e.left*=1-.10f*judge;e.asym+=.022f*judge;}
  else {if(variant==0)e.right*=1-.75f*LittleWorld.hold(t,1.2f,2.5f);if(variant==1)e.dy+=.018f*LittleWorld.hold(t,1,3);if(variant==2){e.left*=1+.12f*f;e.right*=1-.18f*f;e.asym+=.018f*f;}if(variant==3)e.laugh(t,3,6);}
 }
}
