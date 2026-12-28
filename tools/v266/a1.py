from lib import edit
P='app/src/main/java/com/deepthought/g4/ArtificialLife.java'
def run():
 edit(P,[
 (r'''static final int NONE=0,NOISE=1,WAVE=2,TYPING=3,CUP=4,PHONE=5,RETURN=6,TOUCH=7,POKE=8,LIGHT=9,POWER=10,FACE=11;''',
  r'''static final int NONE=0,NOISE=1,WAVE=2,TYPING=3,CUP=4,PHONE=5,RETURN=6,TOUCH=7,POKE=8,LIGHT=9,POWER=10,FACE=11,ARRIVE=12,LEAVE=13,KNOCKS=14,RHYTHM=15;'''),
 (r''' long eventDue=-1,lastReactAt=-10000,bitLook=-1,ticAt=-1,nextTic=-1;int ticKind;''',
  r''' long eventDue=-1,lastReactAt=-10000,bitLook=-1,ticAt=-1,nextTic=-1;int ticKind;
 long fixAt=-1,nextFix=-1,soundLook=-1,rhythmAt=-1,knockAt=-1,fishViewAt=-1;
 long payoffAt=-1,nextSetupAt=-1,projectMutterNext=-1,ownerSeenFrom=-1,lastLeave=-1000000;
 int setupIndex=-1,lastSetup=-1,patternCount,actionDay=-1,wavesToday,pokesToday,noisesToday;long patternLastAt=-1,lastWaveWall,lastPokeWall,lastNoiseWall;
 boolean tankOn,cameraUp;
 final java.util.Random fixRng=new java.util.Random(0x51F7C0DEL);'''),
 (r'''refreshBit(now);nextTic=now+22000+quirk.nextInt(26000);
 }''',
  r'''refreshBit(now);nextTic=now+22000+quirk.nextInt(26000);
  nextFix=now+16000+fixRng.nextInt(22000);nextSetupAt=now+45000;
  actionDay=(int)life.num("alive26.actionDay",-1);wavesToday=(int)life.num("alive26.waves",0);pokesToday=(int)life.num("alive26.pokes",0);noisesToday=(int)life.num("alive26.noises",0);lastWaveWall=life.num("alive26.waveWall",0);lastPokeWall=life.num("alive26.pokeWall",0);lastNoiseWall=life.num("alive26.noiseWall",0);
 }'''),
 (r''' void pause(){poseFree=false;playVisible=0;wasOwner=false;last=-1;captionAt=-1;caption="";event=NONE;eventDue=-1;lastReactAt=-10000;ticAt=-1;eligible=eligibleCare=false;lastNotice=-1;returnGap=0;}''',
  r''' void pause(){poseFree=false;playVisible=0;wasOwner=false;ownerSeenFrom=-1;last=-1;captionAt=-1;caption="";event=NONE;eventDue=-1;lastReactAt=-10000;ticAt=-1;fixAt=-1;soundLook=-1;rhythmAt=-1;knockAt=-1;fishViewAt=-1;payoffAt=-1;setupIndex=-1;projectMutterNext=-1;eligible=eligibleCare=false;lastNotice=-1;returnGap=0;}'''),
 (r'''  else if(kind==RETURN){lastNotice=now;connection=clamp(connection+.16f);warmth=clamp(warmth+.05f);}
  // A real interruption can be acknowledged without canceling the current project.''',
  r'''  else if(kind==RETURN){lastNotice=now;connection=clamp(connection+.16f);warmth=clamp(warmth+.05f);}
  if(kind==NOISE||kind==WAVE||kind==POKE){
   syncActionDay(now);
   if(kind==WAVE){wavesToday++;lastWaveWall=wallClock;}else if(kind==POKE){pokesToday++;lastPokeWall=wallClock;}else{noisesToday++;lastNoiseWall=wallClock;}
   life.put("alive26.waves",wavesToday);life.put("alive26.pokes",pokesToday);life.put("alive26.noises",noisesToday);
   life.put("alive26.waveWall",lastWaveWall);life.put("alive26.pokeWall",lastPokeWall);life.put("alive26.noiseWall",lastNoiseWall);dirty=true;
  }
  if(kind==NOISE)soundLook=now;
  // A real interruption can be acknowledged without canceling the current project.'''),
 ])
