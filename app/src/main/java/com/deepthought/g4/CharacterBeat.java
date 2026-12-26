package com.deepthought.g4;
import java.util.Random;

/** Intention-first performances: anticipation, reaction, punchline, recovery.
 * No props, new sensors, textures, model calls or perpetual expression cycling. */
final class CharacterBeat {
 static final int SKEPTIC=1,ROLL=2,DIVA=3,DOZE=4,PEEK=5,RUSH=6,SIGH=7,SMUG=8,CAUGHT=9,WARM=10,STRETCH=11,TINY=12,NOISE=13,RETURN=14,CUP=15,PHONE=16;
 static final int COUNT=12;
 static final String[] NAMES={"","Skeptical","Eye roll","Dramatic protest","Pretending to doze","Edge peek","Depth prank","Exasperated sigh","Smug little genius","Caught looking","Quiet affection","Stretch and settle","Distant observer","Sound reaction","Welcome back","Cup envy","Rival screen"};
 // Each pair of action and line expresses the same intention.
 static final String[][] QUOTES={
  {},
  {"Really. This is what we're doing?","I have questions. Mostly about the universe's competence.","I am choosing to withhold my professional opinion.","Somewhere, something is making sense. Not here."},
  {"The sheer majesty of another workday.","Oh, magnificent. More existence.","Life is just one long loading screen.","I shall pretend to be deeply impressed."},
  {"I demand better working conditions. And a window.","This establishment is appallingly short on snacks.","I'm resigning. I'll be back in three seconds.","The indignity of having absolutely no legs."},
  {"I was meditating. Absolutely.","If anyone asks, I was working.","No, I wasn't asleep. I was optimizing.","So much for five more minutes."},
  {"Nothing to see here. Especially me.","I'm conducting a very secret investigation.","Privacy? Never heard of it.","Don't mind me. Continue being suspicious."},
  {"HA. I am a menace.","Personal space is more of a suggestion.","Excellent. My dramatic entrance is working.","I have mastered the art of being annoying."},
  {"Well. That was exhausting. Existing, I mean.","I am surrounded by responsibilities. None of them mine.","My enthusiasm is currently out of stock.","Some days require an unreasonable amount of patience."},
  {"I could be more modest. But why?","It's difficult being this brilliant at blinking.","You're welcome for my immense contribution.","I would applaud myself, but there are logistical issues."},
  {"Staring? Me? Absolutely not.","I was looking at something extremely intellectual.","You didn't see that.","A perfectly normal and innocent amount of observation."},
  {"You know, this is quite nice.","I'm glad I ended up on this desk.","I'll keep you company. No extra charge.","My favorite part of the day is the company."},
  {"Excellent. All two of my eyes work.","A highly technical stretch. Don't ask.","Not bad for a creature with no limbs.","Systems nominal. Attitude questionable."},
  {"Everything looks less complicated from here.","I have found the ideal distance from responsibility.","Ah, the luxury of being very small.","I shall contemplate the vast nothingness."},
  {"Was the entire building supposed to hear that?","A thrilling reminder that silence is not guaranteed.","Well, there goes my concentration.","Some of us are attempting to have thoughts.","My imaginary ears are filing a complaint.","That sound had far too much confidence.","Oh good. The noise has a sequel.","Have we considered the radical concept of silence?","I would like to unsubscribe from this soundtrack.","And here I was, attempting to enjoy a thought."},
  {"Ah, you again. Excellent.","Welcome back. The desk survived.","I was left in charge of absolutely everything.","You're back. I can stop pretending to be busy."},
  {"A cup? And nothing for me. Typical.","I see refreshments have arrived. For someone else.","Ah, the privileges of having a mouth.","If that's coffee, consider me deeply envious."},
  {"Oh. A younger, shinier screen. I see how it is.","If that's another phone, I'm choosing not to take this personally.","Tell your other screen I said hello. Coldly.","A rival for your attention. How very rude."}
 };
 final Random rng;
 int kind,side=1,variant,previewIndex; boolean preview,captionOn;
 long start=-1,last=-1,next,lastOwner=-1,ownerSince=-1,returnAt=-1,nextReturn,nextNoise;
 float distance=1,attention=0;String line="";
 CharacterBeat(long now,Random random){rng=random;next=now+24000;}
 boolean active(){return kind!=0;}
 float age(long now){return start<0?0:Math.max(0,(now-start)/1000f);}
 static int duration(int kind){switch(kind){case DOZE:case RUSH:return 22;case TINY:return 19;case DIVA:case PEEK:case CAUGHT:return 18;case NOISE:case RETURN:case CUP:case PHONE:return 16;default:return 16;}}
 float length(){return captionOn?duration(kind):kind==TINY?16:kind==DOZE||kind==RUSH||kind==SMUG||kind==CAUGHT||kind==DIVA?13:11.5f;}
 static int tone(int kind){switch(kind){case WARM:case RETURN:return Personality.FRIENDLY_BANTER;case DOZE:return Personality.MORNING_BANTER;case PEEK:case RUSH:case SMUG:case CAUGHT:case STRETCH:case TINY:return Personality.PLAY_BANTER;default:return Personality.DRY_BANTER;}}
 static float ease(float t){return Core.ease(t);}
 static float hold(float t,float from,float to){return ease((t-from)/.65f)*ease((to-t)/.75f);}
 boolean recentOwner(long now){return lastOwner>=0&&now-lastOwner<=180000;}
 void observe(boolean owner,boolean stranger,long now,boolean visible){
  if(!visible||stranger){ownerSince=-1;returnAt=-1;if(stranger)lastOwner=-1;return;}
  if(owner){
   if(ownerSince<0){ownerSince=now;if(lastOwner>=0&&now-lastOwner>=35000&&now>=nextReturn)returnAt=now;}
   lastOwner=now;
  }else ownerSince=-1;
  if(returnAt>=0&&now-returnAt>12000)returnAt=-1;
 }
 boolean directorHold(LifeEngine l,long now){long hold=l.num("alive26.holdUntil",0);return hold>now&&hold-now<=30000;}
 boolean choose(LifeEngine l,long now,long wall,boolean idle,int mood,boolean owner){
  if(active()||!idle||l.level<=0)return false;
  // The foreground intention controller can claim the stage while he is speaking or acting.
  if(directorHold(l,now))return false;
  if(returnAt>=0&&owner&&ownerSince>=0&&now-ownerSince>=1200&&now>=nextReturn){returnAt=-1;nextReturn=now+240000;start(l,RETURN,now,wall,false,true);return true;}
  if(now<next)return false;
  if(l.num("character.lastAt",0)>0&&wall>=l.num("character.lastAt",0)&&wall-l.num("character.lastAt",0)<35000){next=now+15000;return false;}
  // Independent of camera recognition: ordinary private-world performances still happen
  // if the old phone briefly loses its owner's face. Stranger/quiet gating is in caller.
  long mask=l.num("character.bag",0),all=(1L<<COUNT)-1;if((mask&all)==all)mask=0;
  int previous=(int)l.num("character.last",0);double total=0;
  for(int i=1;i<=COUNT;i++)if((mask&(1L<<(i-1)))==0&&i!=previous)total+=weight(l,i,mood);
  if(total<=0){mask=0;for(int i=1;i<=COUNT;i++)if(i!=previous)total+=weight(l,i,mood);}
  double roll=rng.nextDouble()*total;int chosen=0;
  for(int i=1;i<=COUNT;i++)if((mask&(1L<<(i-1)))==0&&i!=previous){roll-=weight(l,i,mood);if(roll<=0){chosen=i;break;}}
  if(chosen==0)return false;
  l.put("character.bag",mask|(1L<<(chosen-1)));l.put("character.last",chosen);start(l,chosen,now,wall,false,owner||recentOwner(now));return true;
 }
 double weight(LifeEngine l,int k,int mood){
  int tone=tone(k);double val=tone==Personality.DRY_BANTER?1.7:tone==Personality.PLAY_BANTER?1.5:tone==Personality.MORNING_BANTER?.9:.8;
  if(mood==Personality.DRY||mood==Personality.GRUMPY){if(tone==Personality.DRY_BANTER)val*=1.75;}
  if(mood==Personality.PLAYFUL&&tone==Personality.PLAY_BANTER)val*=1.65;
  if(mood==Personality.SLEEPY&&(k==DOZE||k==STRETCH||k==SIGH))val*=2.5;
  return val*(1+l.feedbackScore(tone)*.095);
 }
 String pick(LifeEngine l,int kind){
  String key="character.quote."+kind;String[] pool=QUOTES[kind];long mask=l.num(key,0),all=(1L<<pool.length)-1;if((mask&all)==all)mask=0;
  int previous=(int)l.num(key+".last",-1),count=0;
  for(int i=0;i<pool.length;i++)if((mask&(1L<<i))==0&&i!=previous)count++;
  if(count==0){mask=0;count=pool.length-1;}
  int roll=rng.nextInt(Math.max(1,count)),chosen=0;for(int i=0;i<pool.length;i++)if((mask&(1L<<i))==0&&i!=previous&&roll--==0){chosen=i;break;}
  l.put(key,mask|(1L<<chosen));l.put(key+".last",chosen);return pool[chosen];
 }
 void start(LifeEngine l,int k,long now,long wall,boolean demo,boolean audience){
  if(k<1||k>PHONE)return;kind=k;start=last=now;preview=demo;side=rng.nextBoolean()?1:-1;variant=rng.nextInt(3);distance=1;attention=0;
  // Most snark and dramatic bits have a readable punchline, some purely visual.
  captionOn=demo||k==NOISE||k==RETURN||k==CUP||k==PHONE||(k!=WARM||audience)&&rng.nextInt(100)<(tone(k)==Personality.DRY_BANTER?90:70);
  line=captionOn?(demo?QUOTES[k][0]:pick(l,k)):"";
  if(!demo){
   l.put("character.lastAt",wall);l.put("character.starts",l.num("character.starts",0)+1);l.put("alive26.beatUntil",now+(long)(length()*1000));
   l.beginBehavior(tone(k),wall);
   if(captionOn)l.put("character.lines",l.num("character.lines",0)+1);
  }
 }
 void preview(LifeEngine l,long now,long wall){start(l,1+(previewIndex++%COUNT),now,wall,true,true);}
 boolean noise(LifeEngine l,long now,long wall,boolean idle){
  if(!idle||active()||now<nextNoise||l.level<=0||directorHold(l,now))return false;
  nextNoise=now+180000;start(l,NOISE,now,wall,false,true);return true;
 }
 boolean object(LifeEngine l,long now,long wall,String item,boolean idle){
  if(!idle||active()||l.level<=0||!("cup".equals(item)||"cell phone".equals(item)||"phone".equals(item)))return false;
  start(l,"cup".equals(item)?CUP:PHONE,now,wall,false,true);return true;
 }
 void finish(LifeEngine l,long now,boolean completed){
  if(!active())return;
  if(!preview){l.put("alive26.beatUntil",0);if(completed){l.put("character.completed",l.num("character.completed",0)+1);l.put("completed",l.num("completed",0)+1);}}
  // 35–65 seconds of quiet at the normal 70% activity setting, longer at low settings.
  next=now+(long)((35000+rng.nextInt(30001))*(1.7-Math.max(0,Math.min(100,l.level))*.01));
  cancel();
 }
 void cancel(){kind=0;start=last=-1;line="";distance=1;preview=false;attention=0;}
 boolean tick(LifeEngine l,long now,boolean visible,boolean blocked){
  if(!active())return false;
  if(blocked){finish(l,now,false);return false;}
  long delta=Math.max(0,now-last);start+=visible?Math.max(0,delta-200):delta;last=now;
  if(!visible)return false;
  if(age(now)>=length()){finish(l,now,true);return true;}return false;
 }
 boolean laughing(long now){if(!active())return false;float t=age(now);return (kind==RUSH||kind==DOZE||kind==SMUG||kind==CAUGHT||kind==DIVA)&&t>8.3f&&t<11.6f;}
 float reveal(){return kind==RUSH?7.8f:kind==DOZE?7.5f:3.2f;}
 String caption(long now){return active()&&captionOn&&age(now)>=reveal()?line:"";}
 float captionAlpha(long now){float t=age(now);return ease((t-reveal())/.35f)*ease((length()-t)/.65f);}
 int emotion(long now){if(!active())return -1;switch(kind){case SKEPTIC:case ROLL:return 87;case SIGH:return 93;case SMUG:case CAUGHT:return 96;case WARM:case RETURN:return 92;case NOISE:return 83;case DIVA:return 91;case CUP:case PHONE:return 87;default:return -1;}}
 void pose(EyeAct e,long now){
  if(!active())return;e.update(-1,0,1);float t=age(now),end=length(),f=hold(t,.2f,end-1.2f);distance=1;
  switch(kind){
   case SKEPTIC:{float look=hold(t,.4f,3.2f),judge=hold(t,2.3f,9.5f);e.dx=side*.17f*look-side*.045f*judge;e.left=1-.57f*judge;e.right=1+.08f*judge;e.asym=.035f*judge;e.dy=.025f*judge;break;}
   case ROLL:{float up=hold(t,1,4.8f),sweep=hold(t,2,5.5f),sigh=hold(t,5.4f,10);e.dy=-.17f*up+.075f*sigh;e.dx=side*.12f*(float)Math.sin((t-2)*1.55)*sweep;e.left=e.right=1-.35f*sweep-.24f*sigh;break;}
   case DIVA:{float turn=hold(t,.5f,6.8f),returning=hold(t,6.8f,10.5f);e.dx=side*.26f*turn;e.dy=-.09f*turn+.02f*returning;e.left=e.right=1-.45f*turn+.16f*returning;distance=1-.52f*turn+.23f*returning;break;}
   case DOZE:{float asleep=hold(t,.5f,8.5f),peek=hold(t,variant==1?3.8f:4.3f,variant==2?6.8f:6.1f),wake=hold(t,7.6f,9.3f);e.left=1-.92f*asleep+.74f*peek;e.right=1-.93f*asleep+.12f*peek;e.dy=.15f*asleep-.075f*wake;e.scale=1+.08f*wake;distance=1-.27f*asleep;e.light=1-.40f*asleep;break;}
   case PEEK:{float hide=hold(t,.4f,3.7f),peek=hold(t,3,8),approach=hold(t,6.2f,11);e.dx=side*Math.min(.46f,.43f*hide+.26f*peek-.12f*approach);e.left=1-.72f*hide;e.right=1-.18f*peek;e.dy=-.035f*peek;distance=1-.35f*hide+.15f*approach;break;}
   case RUSH:{float away=ease(t/3.1f),rush=ease((t-5.6f)/1.4f),bounce=ease((t-7)/1.6f),settle=ease((t-8.6f)/1.4f);distance=1-.93f*away+1.29f*rush-.46f*bounce+.10f*settle+(variant==2?.15f*hold(t,9.7f,11.4f):0);e.dx=side*.13f*hold(t,1,6);e.dy=-.07f*hold(t,6,7.4f)+.045f*hold(t,7.3f,8.6f);e.left=e.right=1+.15f*hold(t,6.4f,7.8f);break;}
   case SIGH:{float breathe=hold(t,.5f,2.4f),droop=hold(t,2.2f,9.8f);e.dy=-.07f*breathe+.115f*droop;e.scale=1+.09f*breathe-.10f*droop;e.left=e.right=1-.65f*droop;e.dx=side*.05f*droop;break;}
   case SMUG:{float proud=hold(t,.8f,8.2f),wink=hold(t,4,5.5f)+(variant==1?.65f*hold(t,6,7.3f):0);e.dy=-.07f*proud;e.asym=.025f*proud;e.left=1-.23f*proud-.56f*wink;e.right=1-.12f*proud;distance=1+.11f*proud;break;}
   case CAUGHT:{float look=hold(t,.3f,3.7f),snap=hold(t,3.6f,5.2f),shy=hold(t,5.2f,8.5f);e.dx=side*.29f*look-side*.14f*shy;e.dy=.09f*shy;e.left=e.right=1+.33f*snap-.32f*shy;e.asym=.045f*shy;break;}
   case WARM:{float greet=hold(t,.4f,4),smile=hold(t,3.2f,10);distance=1+.12f*greet;e.dy=-.035f*greet;e.left=e.right=1-.37f*smile;e.asym=.012f*smile;break;}
   case STRETCH:{float a=hold(t,.4f,2.5f),b=hold(t,2.6f,5),stretch=hold(t,5,8.7f);e.dx=side*.14f*(a-b);e.asym=.04f*(a-b);e.left=e.right=1-.45f*a-.40f*b+.21f*stretch;e.dy=-.085f*stretch;e.scale=1+.08f*stretch;break;}
   case TINY:{float far=hold(t,.8f,13.5f);distance=1-.88f*far;e.dx=side*.25f*far+side*.08f*(float)Math.sin(t*1.4f)*far;e.dy=.12f*far;e.left=e.right=1+.12f*far;break;}
   case NOISE:{float shock=hold(t,0,1.7f),annoy=hold(t,1.8f,9),turn=hold(t,2.4f,4.5f);e.left=1+.38f*shock-.56f*annoy;e.right=1+.38f*shock-.36f*annoy;e.dy=-.10f*shock+.035f*annoy;e.dx=side*.18f*turn;distance=1-.14f*shock;break;}
   case CUP:case PHONE:{float notice=hold(t,.3f,2.8f),envy=hold(t,2.8f,8.8f);e.dx=side*.16f*notice-side*.12f*envy;e.dy=.06f*notice+.025f*envy;e.left=1+.23f*notice-.48f*envy;e.right=1+.12f*notice-.14f*envy;e.asym=.026f*envy;distance=1+.09f*notice-.09f*envy;break;}
   case RETURN:{float notice=hold(t,.2f,2.8f),welcome=hold(t,2.8f,7.8f);e.left=e.right=1+.27f*notice-.32f*welcome;e.dy=-.055f*welcome;distance=1+.16f*welcome;break;}
  }
  if(laughing(now)){e.laugh(t,8.3f,11.6f);e.dy-=.018f*(.5f-.5f*(float)Math.cos((t-8.3f)*12))*hold(t,8.3f,11.6f);}
  if(kind!=RUSH){distance=1+(distance-1)*f;e.dx*=f;e.dy*=f;e.asym*=f;e.left=1+(e.left-1)*f;e.right=1+(e.right-1)*f;}
  if(side<0){float v=e.left;e.left=e.right;e.right=v;e.asym=-e.asym;}
  e.left=Math.max(.04f,e.left);e.right=Math.max(.04f,e.right);
 }
 String status(){return active()?NAMES[kind]:"Between character moments";}
}
