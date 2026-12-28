from lib import edit
P='app/src/main/java/com/deepthought/g4/ArtificialLife.java'
def run():
 edit(P,[
 (r'''  if(spoken==null){
   if(captionAt>=0&&now-captionAt<11500)return;
   spoken=clockLine();if(spoken==null)spoken=innerVoice(now);if(spoken==null)return;
  }
  if(spoken.equals(life.memory.getProperty("alive25.lastRemark",""))||saidRecently(spoken)){nextRemark=now+90000;return;}''',
  r'''  if(spoken==null){
   if(captionAt>=0&&now-captionAt<11500)return;
   spoken=clockLine();
   if(spoken==null){
    spoken=innerVoice(now);
    if(spoken!=null&&setupIndex<0&&now>=nextSetupAt&&fixRng.nextInt(100)<38){int pick=fixRng.nextInt(SETUP_LINES.length);if(pick==lastSetup)pick=(pick+1)%SETUP_LINES.length;lastSetup=pick;spoken=SETUP_LINES[pick];setupIndex=pick;payoffAt=now+20000+fixRng.nextInt(13000);nextSetupAt=now+15*LifeEngine.MIN;}
   }
   if(spoken==null)return;
  }
  if(spoken.equals(life.memory.getProperty("alive25.lastRemark",""))||saidRecently(spoken)){setupIndex=-1;payoffAt=-1;nextRemark=now+90000;return;}'''),
 (r''' String quirkVoice(long now){
 if(goal==REST)return null;
 float sn=snarkiness();''',
  r''' String quirkVoice(long now){
 if(goal==REST)return null;
 String live=contextVoice(now);if(live!=null)return live;
 live=callbackVoice(now);if(live!=null&&quirk.nextInt(100)<30)return live;
 live=fishVoice(now);if(live!=null)return live;
 live=unfinishedVoice(now);if(live!=null)return live;
 float sn=snarkiness();'''),
 (r'''life.memory.setProperty("alive26.pending",pending);life.put("alive26.pendingAt",now);}''',
  r'''life.memory.setProperty("alive26.pending",pending);life.put("alive26.pendingAt",now);if(action!=FEED&&action!=VISIT){life.memory.setProperty("alive26.unfinished",projectName(action));life.put("alive26.unfinishedAt",now);}}'''),
 ])
