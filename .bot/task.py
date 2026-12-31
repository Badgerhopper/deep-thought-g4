import os
def patch(path, pairs):
    s = open(path, encoding='utf-8').read()
    for old, new, cnt in pairs:
        n = s.count(old)
        assert n == cnt, (path, n, cnt, old[:90])
        s = s.replace(old, new)
    open(path, 'w', encoding='utf-8', newline='').write(s)
A = 'app/src/main/java/com/deepthought/g4/ArtificialLife.java'
M = 'app/src/main/java/com/deepthought/g4/MainActivity.java'
patch(A, [
 ('long ownerLiftAt=-1,lastTypingAt=-1;float mirror;long yawnAt=-1,nextYawn=-1;', 'long ownerLiftAt=-1,lastTypingAt=-1;float mirror;long yawnAt=-1,nextYawn=-1,yawnReplyDue=-1,calmAfterAt=-1,workSince=-1;', 1),
 ('{"Weary. Even my thoughts are sitting down.","Tired. I shall think slowly and with dignity."}', '{"Weary. Even my thoughts are sitting down.","Tired. I shall think slowly and with dignity.","Still waking up. Give me a moment.","Long day. I shall sit quietly."}', 1),
 ('void pause(){ownerLiftAt=-1;yawnAt=-1;mirror=0;', 'void pause(){ownerLiftAt=-1;yawnAt=-1;yawnReplyDue=-1;workSince=-1;mirror=0;', 1),
 ('if(kind==WAVE||kind==TOUCH){if(kind==WAVE)lastWave=now;lastContact=now;if(morningResidue>0){morningResidue=0;dirty=true;}', 'if(kind==WAVE||kind==TOUCH){if(kind==WAVE)lastWave=now;lastContact=now;if(morningResidue>0){morningResidue=0;if(affect==WEARY){affect=EVEN;affectSince=now;}yawnAt=-1;yawnReplyDue=-1;dirty=true;}', 1),
 ('if(firstAwake){firstAwake=false;if(morning){fatigue=Math.max(fatigue,.56f);frustration=Math.max(frustration,.04f+.10f*(float)(1-life.patience));yawnAt=now;nextYawn=now+90000L+quirk.nextInt(180000);}}', 'if(firstAwake){firstAwake=false;if(morning){fatigue=Math.max(fatigue,.56f);frustration=Math.max(frustration,.04f+.10f*(float)(1-life.patience));startYawn(now);nextYawn=now+90000L+quirk.nextInt(180000);}}', 1),
 ('  morningResidue=Math.max(0,morningResidue-dt/(30*60f));\n  if(nextYawn<0)nextYawn=now+90000L+quirk.nextInt(300000);\n  if(now>=nextYawn){yawnAt=now;nextYawn=now+(affect==WEARY?45000L+quirk.nextInt(45000):120000L+quirk.nextInt(420000));}\n  else if(affect==WEARY&&nextYawn>now+110000L)nextYawn=now+45000L+quirk.nextInt(45000);', '  morningResidue=Math.max(0,morningResidue-dt/(30*60f));\n  if(now-lastTypingAt<30000L){if(workSince<0)workSince=now;}else workSince=-1;\n  if(nextYawn<0)nextYawn=now+90000L+quirk.nextInt(300000);\n  if(boredom>.55f&&lastNotice>0&&now-lastNotice>5*LifeEngine.MIN&&nextYawn>now+30000L)nextYawn=now+15000L+quirk.nextInt(20000);\n  if(now>=nextYawn){startYawn(now);nextYawn=now+(affect==WEARY?45000L+quirk.nextInt(45000):120000L+quirk.nextInt(420000));}\n  else if(affect==WEARY&&nextYawn>now+110000L)nextYawn=now+45000L+quirk.nextInt(45000);\n  if(workSince>0&&now-workSince>15*LifeEngine.MIN){startYawn(now);workSince=now;nextYawn=now+120000L+quirk.nextInt(420000);}', 1),
 ('if(rested){rested=false;goal=REFLECT;goalAge=0;fatigue=Math.max(fatigue,morning?.55f:.25f);record("Woke from overnight rest; regaining focus");}', 'if(rested){rested=false;goal=REFLECT;goalAge=0;fatigue=Math.max(fatigue,morning?.55f:.25f);record("Woke from overnight rest; regaining focus");startYawn(now);nextYawn=now+90000L+quirk.nextInt(180000);}', 1),
 ('  else if(fatigue>.70f||morningResidue>.35f)wished=WEARY;', '  else if(fatigue>.70f||morningResidue>.35f||nightTired())wished=WEARY;', 1),
 ('  boolean urgent=(wished==IRRITABLE&&(frustration>.48f||noise>.64f))||(wished==WEARY&&morningResidue>.55f);', '  boolean urgent=(wished==IRRITABLE&&(frustration>.48f||noise>.64f))||(wished==WEARY&&(morningResidue>.55f||nightTired()));', 1),
 ('\n void updateAffect(long now){', '\n boolean nightTired(){if(wallClock<=0)return false;Calendar c=Calendar.getInstance();c.setTimeInMillis(wallClock);int h=c.get(Calendar.HOUR_OF_DAY);return h>=21||h<5;}\n void updateAffect(long now){', 1),
 (' String moodVoice(long now){\n  if(affect==EVEN)return null;\n  if(quirk.nextInt(100)>=34)return null;\n  return pickVoice(MOOD_VOICE[affect],"mood"+affect);\n }', ' static final String[] YAWN_LINES={"Excuse me. That was a long thought.","A yawn. Purely intellectual fatigue.","Do not mind me. I was briefly elsewhere.","Long day. Even my face is sitting down."};\n static final String[] CALM_AFTER_LINES={"I was short earlier. The desk has recovered.","No hard feelings. I was merely being precise.","I may have been grumpy. Do not quote me on that.","Better now. Thank you for your patience."};\n String moodVoice(long now){\n  if(affect==EVEN)return null;\n  if(quirk.nextInt(100)>=34)return null;\n  String line=pickVoice(MOOD_VOICE[affect],"mood"+affect);\n  if(line!=null&&affect==IRRITABLE)calmAfterAt=now+3*LifeEngine.MIN+quirk.nextInt(3*LifeEngine.MIN);\n  return line;\n }', 1),
 ('spoken=familyThought();boolean familyNews=spoken!=null;if(!familyNews)spoken=longThought(now);if(spoken!=null)familyNews=true;if(!familyNews)spoken=innerVoice(now);', 'spoken=familyThought();boolean familyNews=spoken!=null;if(!familyNews)spoken=longThought(now);if(spoken!=null)familyNews=true;if(!familyNews)spoken=innerVoice(now);if(!familyNews&&spoken==null)spoken=yawnReply(now);if(!familyNews&&spoken==null)spoken=calmAfterVoice(now);', 1),
 ('\n boolean yawning(long now){return yawnAt>=0&&now-yawnAt<1700;}', '\n void startYawn(long now){yawnAt=now;if(quirk.nextInt(100)<50)yawnReplyDue=now+1700L+quirk.nextInt(2800);}\n boolean yawning(long now){return yawnAt>=0&&now-yawnAt<1700;}\n String yawnReply(long now){if(yawnReplyDue<=0||now<yawnReplyDue)return null;if(now-yawnReplyDue>90000L){yawnReplyDue=-1;return null;}String s=pickVoice(YAWN_LINES,"yawnreply");if(s!=null)yawnReplyDue=-1;return s;}\n String calmAfterVoice(long now){if(calmAfterAt<0||now<calmAfterAt)return null;if(now-calmAfterAt>10*LifeEngine.MIN){calmAfterAt=-1;return null;}if(frustration>=.30f||noise>=.45f)return null;String s=pickVoice(CALM_AFTER_LINES,"calmafter");if(s!=null)calmAfterAt=-1;return s;}', 1),
])
patch(M, [
 ('act.dy+=.020f*yg;}', 'act.dy+=.040f*yg;act.scale*=1-.018f*yg;}', 1),
])
os.remove('.bot/task.py')
print('PATCHED')
