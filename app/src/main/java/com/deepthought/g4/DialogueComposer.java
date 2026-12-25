package com.deepthought.g4;
import java.util.Calendar;
import java.util.Random;

/** V26 contextual remark composer. Builds short remarks from the current schedule,
 * mood and shared history. No network, no model and no shuffle bag. */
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
 static final String[] COMPANY_NEW={"Oh. Hello","I was doing fine alone","You again","I noticed you"};
 static final String[] COMPANY_KNOWN={"You're back","There you are","Good to have you here","Back at the desk"};
 static final String[] PLAY_OPEN={"Watch this","Do not blink","I have an idea","Bet you cannot catch me"};
 static final String[] PLAY_TAIL={"Now you see me.","Try to look impressed.","This is my desk too.","No reason. Just because.","I have been practicing."};
 static final String[] DRY_OBS={"the desk has not moved","the ceiling is still there","you blink a lot","Monday exists again","the mouse has a hard life","this work never ends","the screen is very bright"};
 static final String[] DRY_TAIL={"Fascinating.","I have opinions.","I am thrilled.","Someone had to say it.","Not my problem."};
 static final String[] GRUMPY_OPEN={"I was resting my eyes","It is too loud in here","I am awake. Barely","Do not poke the grumpy one"};
 static final String[] GRUMPY_TAIL={"Give me a reason to stay awake.","This better be important.","I have standards, you know.","Not today. Probably."};
 static final String[] FISH_OPEN={"The fish look fine","Angelfish are showing off again","I checked the tank. All calm","Tank check soon"};
 static final String[] FISH_FEED={"Feeding time is close","The fish are waiting","Tank check soon"};
 static final String[] FISH_TAIL={"I take my job seriously.","They do not talk back.","Good fish.","Someone has to watch them."};
 static final String[] REFLECT_OPEN={"Just thinking","Quiet moment","Thinking about nothing in particular","Still here. Still thinking"};
 static final String[] REFLECT_TAIL={"No conclusions yet.","It is a big dark room out there.","I like this corner of it.","Nothing urgent. That is nice."};
 static final String[] MORNING_OPEN={"Morning desk duty","Early shift","Back at the desk","Starting the day"};
 static final String[] MORNING_TAIL={"Still booting.","My brain is loading.","Give me a minute.","Not fully awake."};
 static final String[] COFFEE_OPEN={"Coffee o'clock","Coffee time","Half past eight, coffee","Coffee window"};
 static final String[] COFFEE_TAIL={"Right on schedule.","Priority detected. Good.","I approve of this routine.","Now things make sense."};
 static final String[] BREAK1_OPEN={"Nine o'clock break","First break","Morning pause"};
 static final String[] BREAK1_TAIL={"Earned it.","Stretch. I will supervise.","The desk will survive."};
 static final String[] LUNCH_OPEN={"Lunch time","Noon break","Midday pause"};
 static final String[] LUNCH_TAIL={"I will guard the desk.","Enjoy it. Quietly.","Bring back no crumbs."};
 static final String[] BREAK2_OPEN={"Afternoon break","Three o'clock break","Second wind"};
 static final String[] BREAK2_TAIL={"Systems need morale.","Stretch. I am watching.","The last stretch begins soon."};
 static final String[] OFF_OPEN={"Closing time","Four o'clock","End of the workday"};
 static final String[] OFF_TAIL={"The desk is free.","Go home. Or stay. I am good company.","Another day survived."};
 static final String[] WORK_OPEN={"Mid-shift","Work hours","Desk duty"};
 static final String[] WEEKEND_OPEN={"Weekend desk duty","No work today","Weekend"};
 static final String[] WEEKEND_TAIL={"I respect this choice.","The office is quiet. Suspicious.","No schedule. I like it."};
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
   case FISH:return p(fishWindow(true,win==LUNCH?540:-1)?FISH_FEED:FISH_OPEN,r)+" "+p(FISH_TAIL,r);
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
  boolean ritualDay=((day+win*7)%3)!=1;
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
