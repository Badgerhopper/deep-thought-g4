from lib import edit
P='app/src/main/java/com/deepthought/g4/ArtificialLife.java'
def run():
 edit(P,[
 (r''' void update(long now,boolean visible,boolean known,boolean present,boolean stranger,boolean occupied,
             boolean feedingDue,boolean tankEnabled,float pressure,boolean morning,boolean quiet,int level){''',
  r''' void syncActionDay(long now){int day=(int)(wallClock>0?SurpriseEngine.day(wallClock):(now/86400000L));if(actionDay!=day){actionDay=day;wavesToday=pokesToday=noisesToday=0;lastWaveWall=lastPokeWall=lastNoiseWall=0;life.put("alive26.actionDay",day);life.put("alive26.waves",0);life.put("alive26.pokes",0);life.put("alive26.noises",0);}}
 String timeOfDay(long wall){if(wall<=0)return" earlier";Calendar c=Calendar.getInstance();c.setTimeInMillis(wall);int h=c.get(Calendar.HOUR_OF_DAY);return h>=5&&h<11?" this morning":h>=11&&h<14?" at lunch":h>=14&&h<18?" this afternoon":h>=18&&h<22?" this evening":" last night";}
 String callbackVoice(long now){
  syncActionDay(now);String[] c=new String[7];int n=0;
  if(wavesToday>0)c[n++]=wavesToday>=3?"You waved "+wavesToday+" times. Is that a code?":"You waved at me. I am still thinking about it.";
  if(pokesToday>0)c[n++]="You poked me"+timeOfDay(lastPokeWall)+". I remember.";
  if(pokesToday>=2)c[n++]="Poke count: "+pokesToday+". I am keeping score.";
  if(noisesToday>0)c[n++]=noisesToday==1?"One loud noise earlier. I made a note.":noisesToday+" loud noises. Bold choice.";
  if(wavesToday>=2)c[n++]="Waving again? I saw the first one too.";
  if(pokesToday>0&&noisesToday>0)c[n++]="Pokes and bangs. Someone is in a mood.";
  if(n==0)return null;int roll=quirk.nextInt(n);for(int i=0;i<n;i++){String s=c[(roll+i)%n];if(s!=null&&!saidRecently(s))return s;}return null;
 }
 String unfinishedVoice(long now){
  String u=life.memory.getProperty("alive26.unfinished","");long at=life.num("alive26.unfinishedAt",0);
  if(u.isEmpty()||at<=0||now<at||now-at<4*LifeEngine.MIN||now-at>=45*LifeEngine.MIN)return null;
  if(quirk.nextInt(100)>=26)return null;
  for(int i=0;i<4;i++){String s=UNFINISHED_LINES[quirk.nextInt(UNFINISHED_LINES.length)];if(!saidRecently(s)){life.memory.setProperty("alive26.unfinished","");life.put("alive26.unfinishedAt",0);return s;}}return null;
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
 void update(long now,boolean visible,boolean known,boolean present,boolean stranger,boolean occupied,
             boolean feedingDue,boolean tankEnabled,float pressure,boolean morning,boolean quiet,int level){'''),
 ])
