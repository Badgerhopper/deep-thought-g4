from lib import edit
P='app/src/main/java/com/deepthought/g4/ArtificialLife.java'
def run():
 edit(P,[
 (r'''  float dt=last<0?0:Math.max(0,Math.min(1000,now-last))/1000f;last=now;''',
  r'''  float dt=last<0?0:Math.max(0,Math.min(1000,now-last))/1000f;last=now;tankOn=tankEnabled;'''),
 (r'''  if(known){if(!wasOwner&&lastOwner>=0&&now-lastOwner>=12000){long gap=now-lastOwner;signal(RETURN,now);returnGap=gap;}lastOwner=now;}wasOwner=known;
boolean visitor=present&&stranger;''',
  r'''  if(known){
   if(!wasOwner){ownerSeenFrom=now;if(lastOwner>=0&&now-lastOwner>=12000){long gap=now-lastOwner;signal(RETURN,now);returnGap=gap;if(gap>=30000&&event==RETURN)eventDue=now+350;}}
   lastOwner=now;
  }
  if(cameraUp&&!known&&lastOwner>0&&!wasOwner&&now-lastOwner>=6000&&ownerSeenFrom>0&&lastOwner-ownerSeenFrom>=20000&&now-lastLeave>180000&&(event==NONE||now-eventAt>12000)){event=LEAVE;eventAt=now;eventGoal=goal;eventAction=action;eventDue=now+400;lastLeave=now;ownerSeenFrom=-1;}
  wasOwner=known;
boolean visitor=present&&stranger;'''),
 (r'''   publish(now);
   reactNow(now,known);
   if(nextTic<0)nextTic=now+22000+quirk.nextInt(26000);
   if(now>=nextTic){ticAt=now;ticKind=quirk.nextInt(4);nextTic=now+30000+quirk.nextInt(45000);}''',
  r'''   publish(now);
   reactNow(now,known);
   deliverPayoff(now);
   if(nextTic<0)nextTic=now+22000+quirk.nextInt(26000);
   if(now>=nextTic){ticAt=now;ticKind=quirk.nextInt(4);nextTic=now+30000+quirk.nextInt(45000);}
   if(nextFix<0)nextFix=now+16000+fixRng.nextInt(22000);
   if(now>=nextFix){fixAt=now;nextFix=now+32000+fixRng.nextInt(36000);}'''),
 (r'''  if(occupied||action!=0){blocked="Occupied by a real scene";if(action>=19&&action<=26&&event==NOISE)maybeRemark(now,social,true);return;}''',
  r'''  if(occupied||action!=0){blocked="Occupied by a real scene";
   if(action>=19&&action<=27&&now-activeStart>=9000&&(projectMutterNext<0||now>=projectMutterNext)&&(captionAt<0||now-captionAt>=12000)){
    projectMutterNext=now+24000+fixRng.nextInt(20000);String m=pickVoice(PROJECT_MUTTER_LINES,"pmutter");
    if(m!=null){life.memory.setProperty("alive25.lastRemark",m);rememberSaid(m);caption=m;captionAt=now;bitLook=now;holdStage(now,captionAt+12500);record("Muttered over a project: "+m);life.put("alive24.remarks",life.num("alive24.remarks",0)+1);}
   }
   if(action>=19&&action<=26&&event==NOISE)maybeRemark(now,social,true);return;}'''),
 (r'''  if(eventDue<0)return;
  if(event==NONE||event==RETURN||event==TOUCH||event==TYPING||event==POWER){eventDue=-1;return;}
  if(now<eventDue||!known)return;''',
  r'''  if(eventDue<0)return;
  if(event==NONE||event==TOUCH||event==TYPING||event==POWER||event==RETURN&&returnGap<30000){eventDue=-1;return;}
  if(now<eventDue||(!known&&event!=LEAVE))return;'''),
 (r'''    else if(connection>.55f)spoken=warmth>.55f?"Ah, you're back.":"The desk appears to have survived.";
    break;}''',
  r'''    else if(returnGap>=30000){spoken=pickVoice(ARRIVE_LINES,"rarrive");if(spoken==null)spoken="There you are. I was getting bored.";returnGap=0;}
    else if(connection>.55f)spoken=warmth>.55f?"Ah, you're back.":"The desk appears to have survived.";
    break;}'''),
 (r'''case FACE:spoken=pickVoice(FACE_LINES,"rface");if(spoken==null)spoken="A new face. I will be watching. Politely.";break;
  }
  return spoken;''',
  r'''case FACE:spoken=pickVoice(FACE_LINES,"rface");if(spoken==null)spoken="A new face. I will be watching. Politely.";break;
case ARRIVE:spoken=pickVoice(ARRIVE_LINES,"rarrive");if(spoken==null)spoken="There you are. I was running out of things to stare at.";break;
case LEAVE:spoken=pickVoice(LEAVE_LINES,"rleave");if(spoken==null)spoken="Fine. Leave. I was not done talking.";break;
case KNOCKS:spoken=pickVoice(KNOCK_LINES,"rknock");if(spoken==null)spoken="Stop knocking, I am thinking.";break;
case RHYTHM:spoken=pickVoice(RHYTHM_LINES,"rrhythm");if(spoken==null)spoken="Was that a rhythm? I can blink in time.";break;
  }
  return spoken;'''),
 ])
