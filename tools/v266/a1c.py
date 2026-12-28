from lib import edit
P='app/src/main/java/com/deepthought/g4/ArtificialLife.java'
def run():
 edit(P,[
 (r''' void update(long now,boolean visible,boolean known,boolean present,boolean stranger,boolean occupied,
             boolean feedingDue,boolean tankEnabled,float pressure,boolean morning,boolean quiet,int level){''',
  r''' void deliverPayoff(long now){
  if(setupIndex<0)return;
  if(now<payoffAt)return;if(now-payoffAt>5*LifeEngine.MIN){setupIndex=-1;payoffAt=-1;return;}
  if(captionAt>=0&&now-captionAt<11500)return;if(beatActive(now))return;
  if(event!=NONE&&event!=RETURN&&event!=TOUCH)return;
  int idx=setupIndex;setupIndex=-1;payoffAt=-1;String line=PAYOFF_LINES[idx%PAYOFF_LINES.length];
  if(line.equals(life.memory.getProperty("alive25.lastRemark",""))||saidRecently(line))return;
  life.memory.setProperty("alive25.lastRemark",line);rememberSaid(line);caption=line;captionAt=now;bitLook=now;holdStage(now,captionAt+12500);record("Paid off a two-part thought: "+line);life.put("alive24.remarks",life.num("alive24.remarks",0)+1);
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
             boolean feedingDue,boolean tankEnabled,float pressure,boolean morning,boolean quiet,int level){'''),
 ])
