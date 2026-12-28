package com.deepthought.g4;
import java.util.Calendar;

/** V26.8: gentle touch memories, coming/going awareness and day rhythm. Pure Java, no camera or audio capture. */
final class BondAwareness {
 static final int PET=0,TICKLE=1,HIGH_FIVE=2,HOLD=3,WAVE=4,PEEKABOO=5,COLOR=6,OBJECT=7,COUNT=8;
 static final int NONE=0,RETURNED=1,LEFT=2;
 static final String[] RETURN_LINES={"There you are. I kept your spot.","You came back. Good.","Back again? I approve.","I noticed you were gone."};
 static final String[] LEFT_LINES={"Come back soon. I will guard the desk.","I will keep things ready for you.","Away again? I will wait here."};
 static final String[] MORNING_LINES={"Morning. I am awake. Mostly.","Early start? I will keep up.","Morning. The desk is ready."};
 static final String[] EVENING_LINES={"Evening. The desk is yours.","Evening. Time to slow down.","Long day? I am here."};
 static final String[] NIGHT_LINES={"It is late. I will keep things quiet.","Late night. I will use my indoor voice.","Night shift? I will stay calm."};
 static final String[] DARK_LINES={"Lights low. I like the calm.","A dim room. Cozy.","Soft light. Nice."};
 static final String[] CHARGE_LINES={"Charging. Take your time.","Plugged in. No rush.","Charging. Good."};
 static final String[] PEEK_LINES={"Peekaboo! I saw that.","Hey! Where did you go?","There you are! Nice trick."};
 static final String[] OBJECT_LINES={"Oh! A ","Look at that. A ","I see a "};
 static final String[] COLOR_LINES={"I see ","That is very ","A little "};
 static final String[] COLOR_TAILS={". Bold choice.",". I approve.",". Nice."};
 final Calendar clock=Calendar.getInstance();
 String caption="";long captionAt=-10000,nextPresenceAt=-10000,nextEnvCheck=-10000;
 long lastSeenWall=-1,lastPersist=-1;boolean away,pendingReturn;float softness,awayBlend;
 static float ease(float x){x=Math.max(0,Math.min(1,x));return x*x*(3-2*x);}
 void reset(){caption="";captionAt=-10000;nextPresenceAt=-10000;nextEnvCheck=-10000;lastSeenWall=-1;lastPersist=-1;away=false;pendingReturn=false;softness=0;awayBlend=0;}
 void record(LifeEngine b,int kind,long wall){if(b==null||kind<0||kind>=COUNT)return;b.put("bond.n."+kind,b.num("bond.n."+kind,0)+1);b.put("bond.last",wall);}
 void touch(LifeEngine b,int kind,long wall){record(b,kind,wall);softness=Math.min(1f,softness+(kind==HOLD?.55f:kind==PET?.42f:kind==TICKLE?.30f:kind==HIGH_FIVE?.25f:.20f));}
 int favorite(LifeEngine b){if(b==null)return -1;int best=-1;long max=0;for(int k=0;k<COUNT;k++){long n=b.num("bond.n."+k,0);if(n>max){max=n;best=k;}}return max>=2?best:-1;}
 /** Maps the favorite shared moment to one of the three existing play styles, or -1 until learned. */
 int preferredPlay(LifeEngine b){int f=favorite(b);if(f<0)return -1;if(f==PET||f==TICKLE||f==PEEKABOO||f==COLOR)return 1;if(f==HIGH_FIVE||f==HOLD||f==OBJECT)return 2;return 0;}
 void say(String text,long now){if(text==null||text.isEmpty())return;caption=text;captionAt=now;}
 String caption(long now){return captionAt>=0&&now>=captionAt&&now-captionAt<7000?caption:"";}
 float captionAlpha(long now){return captionAt<0?0:ease((now-captionAt)/350f)*ease((7000-(now-captionAt))/700f);}
 String show(LifeEngine b,int kind,long now,long wall){
  int idx=b==null?0:(int)b.num("bond.shows",0);record(b,kind,wall);String text;
  if(kind==ShowAndTell.PEEKABOO)text=PEEK_LINES[idx%PEEK_LINES.length];
  else{String color=ShowAndTell.colorName(kind);text=COLOR_LINES[idx%COLOR_LINES.length]+color+COLOR_TAILS[(idx/COLOR_LINES.length)%COLOR_TAILS.length];}
  say(text,now);if(b!=null)b.put("bond.shows",idx+1);return text;
 }
 String objectShow(LifeEngine b,String item,long now,long wall){
  int idx=b==null?0:(int)b.num("bond.shows",0);record(b,OBJECT,wall);String text=OBJECT_LINES[idx%OBJECT_LINES.length]+item+".";say(text,now);if(b!=null)b.put("bond.shows",idx+1);return text;
 }
 /** Tracks owner presence with wall clock persistence. Camera misses are ignored until two minutes pass. */
 int presence(LifeEngine b,long now,long wall,boolean ownerHere,boolean canNotice){
  if(b==null||wall<=0)return NONE;
  if(lastSeenWall<0){long saved=b.num("bond.seen",-1);lastSeenWall=saved>0&&saved<=wall+60000?Math.min(saved,wall):-1;away=b.num("bond.away",-1)>0;}
  if(lastSeenWall>0&&wall<lastSeenWall-60000){lastSeenWall=wall;away=false;pendingReturn=false;b.put("bond.away",-1);}
  if(ownerHere){
   long gap=lastSeenWall>=0?wall-lastSeenWall:0;
   if(away||gap>=3*60000L){away=false;pendingReturn=true;b.put("bond.away",-1);softness=Math.min(1f,softness+.45f);}
   lastSeenWall=wall;if(lastPersist<0||wall-lastPersist>=10000){b.put("bond.seen",wall);lastPersist=wall;}
   if(pendingReturn&&canNotice&&now>=nextPresenceAt){pendingReturn=false;nextPresenceAt=now+45000;int idx=(int)b.num("bond.returns",0);say(RETURN_LINES[idx%RETURN_LINES.length],now);b.put("bond.returns",idx+1);return RETURNED;}
   return NONE;
  }
  pendingReturn=false;
  if(lastSeenWall>0&&!away&&wall-lastSeenWall>=2*60000L){
   away=true;b.put("bond.away",lastSeenWall);
   if(canNotice&&now>=nextPresenceAt){nextPresenceAt=now+45000;int idx=(int)b.num("bond.lefts",0);say(LEFT_LINES[idx%LEFT_LINES.length],now);b.put("bond.lefts",idx+1);return LEFT;}
  }
  return NONE;
 }
 /** One calm note per time window, plus dim-room and charging notes with long cooldowns. */
 int environment(LifeEngine b,long now,long wall,boolean ownerHere,boolean canGreet,float lux,boolean charging){
  if(b==null||!ownerHere||!canGreet||wall<=0||now<nextEnvCheck)return 0;
  nextEnvCheck=now+20000;
  clock.setTimeInMillis(wall);int minute=clock.get(Calendar.HOUR_OF_DAY)*60+clock.get(Calendar.MINUTE);int day=clock.get(Calendar.YEAR)*1000+clock.get(Calendar.DAY_OF_YEAR);
  String key=null;long cooldown=0;
  if(minute>=22*60+30||minute<5*60){key="night."+day;cooldown=0;}
  else if(minute>=5*60&&minute<10*60){key="morning."+day;cooldown=0;}
  else if(minute>=18*60){key="evening."+day;cooldown=0;}
  else if(lux>=0&&lux<8){key="dark";cooldown=3*3600000L;}
  else if(charging){key="charge";cooldown=4*3600000L;}
  if(key==null)return 0;
  long prev=b.num("bond.env."+key,-1);
  if(prev>=0&&(cooldown==0||wall-prev<cooldown))return 0;
  int idx=(int)b.num("bond.envCount",0);String text;
  if(key.startsWith("night"))text=NIGHT_LINES[idx%NIGHT_LINES.length];
  else if(key.startsWith("morning"))text=MORNING_LINES[idx%MORNING_LINES.length];
  else if(key.startsWith("evening"))text=EVENING_LINES[idx%EVENING_LINES.length];
  else if(key.equals("dark"))text=DARK_LINES[idx%DARK_LINES.length];
  else text=CHARGE_LINES[idx%CHARGE_LINES.length];
  say(text,now);b.put("bond.env."+key,wall);b.put("bond.envCount",idx+1);return 1;
 }
 /** Soft lids after gentle touch; a small droop while you are away. */
 void pose(EyeAct e,long now,float dt){
  float d=Math.max(0,Math.min(100,dt));softness*=(float)Math.exp(-d/14000f);awayBlend+=((away?1:0)-awayBlend)*(1f-(float)Math.exp(-d/1800f));
  if(softness>.005f){e.left*=1-.10f*softness;e.right*=1-.10f*softness;e.dy+=.012f*softness;}
  if(awayBlend>.005f){e.left*=1-.08f*awayBlend;e.right*=1-.18f*awayBlend;e.dy+=.045f*awayBlend;e.asym+=.008f*awayBlend;}
 }
}
