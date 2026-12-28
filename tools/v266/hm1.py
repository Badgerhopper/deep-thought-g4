from lib import edit
P='app/src/main/java/com/deepthought/g4/MainActivity.java'
def run():
 edit(P,[
 (r'''void feedbackSettings(){if(feedback!=null)feedback.settings(getPreferences(0).getBoolean("characterSounds",false),getPreferences(0).getBoolean("characterHaptics",false),''',
  r'''void feedbackSettings(){if(feedback!=null)feedback.settings(getPreferences(0).getBoolean("characterSounds",false),getPreferences(0).getBoolean("characterHaptics",true),'''),
 (r'''boolean[] defaults={false,false,false,true,true,true,true,true,true,true,false},checked=new boolean[11];''',
  r'''boolean[] defaults={false,true,false,true,true,true,true,true,true,true,false},checked=new boolean[11];'''),
 (r'''feedback.cue(1,kind==TouchPlay.HIGH_FIVE);''',
  r'''if(feedback!=null&&!quiet)feedback.haptic(kind==TouchPlay.HIGH_FIVE?3:kind==TouchPlay.TICKLE?1:0);feedback.cue(1,false);'''),
 (r'''companion.touch(now,false);
    if(!living()){''',
  r'''companion.touch(now,false);if(feedback!=null&&!quiet)feedback.haptic(pokes>=3?2:1);
    if(!living()){'''),
 (r'''brain.put("glassTaps",brain.num("glassTaps",0)+1);int gesture=glassInvitation.tap(''',
  r'''brain.put("glassTaps",brain.num("glassTaps",0)+1);if(feedback!=null&&!quiet)feedback.haptic(0);int gesture=glassInvitation.tap('''),
 (r'''brain.put("aquarium.taps",brain.num("aquarium.taps",0)+1);if(aquarium.greet(''',
  r'''brain.put("aquarium.taps",brain.num("aquarium.taps",0)+1);if(feedback!=null&&!quiet)feedback.haptic(1);if(aquarium.greet('''),
 (r'''else{rhythm.tap(now);feedback.cue(6,false);}''',
  r'''else{rhythm.tap(now);feedback.cue(6,false);if(feedback!=null&&!quiet)feedback.haptic(0);}'''),
 (r'''if(Math.hypot(e.getX()-bx*getWidth(),e.getY()-by*h)<h*.10f){score++;''',
  r'''if(Math.hypot(e.getX()-bx*getWidth(),e.getY()-by*h)<h*.10f){if(feedback!=null&&!quiet)feedback.haptic(0);score++;'''),
 (r'''long lastComedyCue=-10000;boolean lastLaughing;''',
  r'''long lastComedyCue=-10000,lastAnnoyedHaptic;boolean lastLaughing;'''),
 (r'''  if(living)director.pose(act,now,dt,intentionFree,known);else{''',
  r'''  if(living&&personalityVisible&&!stranger&&!quiet&&director.frustration>.52f&&now-lastAnnoyedHaptic>9000){lastAnnoyedHaptic=now;if(feedback!=null)feedback.haptic(2);}
  if(living)director.pose(act,now,dt,intentionFree,known);else{'''),
 ])
