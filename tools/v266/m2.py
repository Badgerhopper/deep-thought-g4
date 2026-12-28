from lib import edit
P='app/src/main/java/com/deepthought/g4/MainActivity.java'
def run():
 edit(P,[
 (r''' public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(active&&g.length>0&&g[0]==0){if(r==2)startSound();else start();}}''',
  r''' public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(active&&g.length>0&&g[0]==0){if(r==2){startSound();if(pendingSoundTest){pendingSoundTest=false;ui.postDelayed(this::micTest,1600);}}else start();}else if(r==2){pendingSoundTest=false;getPreferences(0).edit().putBoolean("sound19",false).putBoolean("soundPrompt26",true).apply();Toast.makeText(this,"Microphone permission is needed for sound awareness.",Toast.LENGTH_LONG).show();}}'''),
 (r'''face.startFrames();ui.postDelayed(watchdog,2000);}''',
  r'''face.startFrames();ui.postDelayed(watchdog,2000);ui.postDelayed(this::offerEars,1400);}'''),
 (r'''   if(kind==3){if(getPreferences(0).getBoolean("keyboardReplies19",true))face.director.signal(ArtificialLife.TYPING,now);}
    else{face.emotional.impact();if(feedback!=null&&!face.quiet)feedback.cue(kind==2?3:2,false);face.director.signal(ArtificialLife.NOISE,now);face.brain.put("soundReactions",face.brain.num("soundReactions",0)+1);face.brain.memory.setProperty("lastSound",kind==2?"Repeated loud sounds":"Sudden loud sound");}''',
  r'''   if(kind==3){if(getPreferences(0).getBoolean("keyboardReplies19",true)){face.director.signal(ArtificialLife.TYPING,now);face.director.soundPattern(3,now);if(feedback!=null&&!face.quiet)feedback.haptic(0);}}
    else{face.emotional.impact();if(feedback!=null&&!face.quiet){feedback.cue(kind==2?3:2,false);feedback.haptic(kind==2?2:1);}face.director.signal(ArtificialLife.NOISE,now);face.director.soundPattern(kind,now);face.brain.put("soundReactions",face.brain.num("soundReactions",0)+1);face.brain.memory.setProperty("lastSound",kind==2?"Repeated loud sounds":"Sudden loud sound");}'''),
 (r'''   director.clock(wallTime);director.optionalHobbies=getPreferences(0).getBoolean("quietHobbies25",false);''',
  r'''   director.cameraUp=cam!=null&&!nightSleeping;director.clock(wallTime);director.optionalHobbies=getPreferences(0).getBoolean("quietHobbies25",false);'''),
 ])
