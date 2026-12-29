rep('''  if(goal==REST)return null;
  String live=contextVoice(now);if(live!=null)return live;
  live=callbackVoice(now);if(live!=null&&quirk.nextInt(100)<30)return live;
  live=fishVoice(now);if(live!=null)return live;
  live=unfinishedVoice(now);if(live!=null)return live;
  float sn=snarkiness();
  boolean sour=frustration>.28f||temper<.32f;
  boolean warm=temper>.70f&&frustration<.15f&&warmth>.50f;
  int roll=quirk.nextInt(100);
  if(roll<Math.round(38+48*sn)){
 String s=pickVoice(sour?SNARK_SOUR:warm?SNARK_WARM:SNARK_DRY,sour?"snarksour":warm?"snarkwarm":"snarkdry");
 if(s!=null)return s;
 }''','''  if(goal==REST)return null;
  String live=contextVoice(now);if(live!=null)return live;
  boolean soundFresh=lastLoudAt>0&&now-lastLoudAt<15*LifeEngine.MIN&&now-lastLoudAt>8000;
  boolean sightFresh=lastSeenAt>0&&now-lastSeenAt<12*LifeEngine.MIN&&now-lastSeenAt>8000;
  syncActionDay(now);
  String unf=life.memory.getProperty("alive26.unfinished","");long ua=life.num("alive26.unfinishedAt",0);
  boolean unfFresh=!unf.isEmpty()&&ua>0&&now>=ua&&now-ua<45*LifeEngine.MIN;
  boolean invite=known&&social&&play>.60f&&frustration<.22f&&goal!=WITHDRAW&&fatigue<.75f;
  float sn=snarkiness();
  int wNotice=(soundFresh?22:0)+(sightFresh?20:0)+(tankOn?10:0);
  int wRemember=((wavesToday>0||pokesToday>0||noisesToday>0)?16:0)+(unfFresh?18:0);
  int wInvite=invite?Math.round(6+20*playfulness+16*bond):0;
  int wJoke=goal==WITHDRAW?42:Math.round(38+48*sn)+((goal==REFLECT||goal==COMPANY)?22:16);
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
  boolean sour=frustration>.28f||temper<.32f;
  boolean warm=temper>.70f&&frustration<.15f&&warmth>.50f;
  int roll=quirk.nextInt(100);
  if(roll<Math.round(38+48*sn)){
 String s=pickVoice(sour?SNARK_SOUR:warm?SNARK_WARM:SNARK_DRY,sour?"snarksour":warm?"snarkwarm":"snarkdry");
 if(s!=null)return s;
 }''')
