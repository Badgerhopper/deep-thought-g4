from lib import edit
P='app/src/main/java/com/deepthought/g4/CompanionFeedback.java'
def run():
 edit(P,[
 (r''' void cue(int kind,boolean vibrate){''',
  r''' void haptic(int kind){
  long now=SystemClock.uptimeMillis();if(paused||closed||!haptics)return;
  long gap=kind==1?180:kind==2?5000:kind==3?450:kind==0?100:350;
  if(now-lastVibrate<gap)return;lastVibrate=now;
  try{Vibrator v=(Vibrator)context.getSystemService(Context.VIBRATOR_SERVICE);if(v==null||!v.hasVibrator())return;
   if(kind==0)v.vibrate(12);
   else if(kind==1)v.vibrate(new long[]{0,10,55,10},-1);
   else if(kind==2)v.vibrate(42);
   else if(kind==3)v.vibrate(new long[]{0,14,50,14,50,20},-1);
   else v.vibrate(22);
  }catch(Exception ignored){}
 }
 void cue(int kind,boolean vibrate){'''),
 (r'''  if(vibrate&&haptics&&now-lastVibrate>4000){lastVibrate=now;suppressUntil=Math.max(suppressUntil,now+500);try{Vibrator v=(Vibrator)context.getSystemService(Context.VIBRATOR_SERVICE);if(v!=null&&v.hasVibrator())v.vibrate(kind==5?18:12);}catch(Exception ignored){}}''',
  r'''  if(vibrate&&haptics){haptic(kind==5||kind==6?3:kind==2||kind==3?1:0);suppressUntil=Math.max(suppressUntil,now+500);}'''),
 ])
