rep(''' if(lastLoudAt>0&&now-lastLoudAt<15*LifeEngine.MIN&&now-lastLoudAt>8000&&quirk.nextInt(100)<24){
 String s=pickVoice(SOUND_MEMORY,"rsound");
 if(s!=null)return s;
 }
 if(lastSeenAt>0&&now-lastSeenAt<12*LifeEngine.MIN&&now-lastSeenAt>8000&&quirk.nextInt(100)<22){
 String s=pickVoice(SIGHT_MEMORY,"rsight");
 if(s!=null)return s;
 }
 return null;
 }''',''' return null;
 }''')
