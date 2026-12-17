package com.deepthought.g4;
/** Echo a short rhythm, then invite a repeat. All times use uptime. */
final class RhythmPlay {
 static final int INPUT=0,ECHO=1,REPEAT=2,WON=3,RETRY=4;
 int mode=INPUT,count,index,repeats;long started,lastTap=-1,lastInput=-1,echoStart,firstRepeat=-1,beatAt=-10000;final long[] beats=new long[5],attempt=new long[5];
 RhythmPlay(long now,String saved){started=now;try{String[] parts=saved.split(",");if(parts.length>=2&&parts.length<=5){for(String p:parts){long t=Long.parseLong(p);if(t<0||t>4500)throw new IllegalArgumentException();beats[count++]=t;}for(int i=1;i<count;i++)if(beats[i]<=beats[i-1])throw new IllegalArgumentException();if(beats[0]!=0)throw new IllegalArgumentException();echo(now);}}catch(Exception ex){mode=INPUT;count=0;}}
 void tap(long now){
  if(mode==INPUT){if(lastInput>=0&&now-lastInput<140)return;lastInput=now;if(count==0)lastTap=now;beats[count++]=count==1?0:now-lastTap;beatAt=now;if(count==5)echo(now+500);}
  else if(mode==REPEAT){if(repeats>0&&now-attempt[repeats-1]-firstRepeat<140)return;if(firstRepeat<0)firstRepeat=now;attempt[repeats++]=now-firstRepeat;beatAt=now;if(repeats==count){boolean okay=true;for(int i=1;i<count;i++)okay&=Math.abs(attempt[i]-beats[i])<=Math.max(180,beats[i]*.18);mode=okay?WON:RETRY;}}
 }
 void echo(long now){mode=ECHO;index=0;echoStart=now+800;}
 boolean tick(long now){
  if(mode==INPUT&&count>=2&&now-lastTap-beats[count-1]>1400)echo(now);
  if(mode==ECHO&&index<count&&now>=echoStart+beats[index]){index++;beatAt=now;return true;}
  if(mode==ECHO&&index==count&&now-echoStart-beats[count-1]>600){mode=REPEAT;firstRepeat=-1;repeats=0;}
  if(now-started>20000&&mode< WON)mode=RETRY;return false;
 }
 String save(){if(count<2)return "";StringBuilder b=new StringBuilder();for(int i=0;i<count;i++){if(i>0)b.append(',');b.append(beats[i]);}return b.toString();}
 String prompt(){return mode==INPUT?"Tap 2–5 beats":mode==ECHO?"My turn":mode==REPEAT?"Your turn":mode==WON?"We got it!":"Another try?";}
}
