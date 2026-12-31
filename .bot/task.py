import os
def patch(path, pairs):
    s = open(path, encoding='utf-8').read()
    for old, new, cnt in pairs:
        n = s.count(old)
        assert n == cnt, (path, n, cnt, old[:80])
        s = s.replace(old, new)
    open(path, 'w', encoding='utf-8', newline='').write(s)
A = 'app/src/main/java/com/deepthought/g4/ArtificialLife.java'
F = 'app/src/main/java/com/deepthought/g4/FaceExpression.java'
V = 'app/src/main/java/com/deepthought/g4/VirtualMouth.java'
M = 'app/src/main/java/com/deepthought/g4/MainActivity.java'
TA = 'tests/com/deepthought/g4/V26CompanionRegression.java'
TF = 'tools/test_face_rendering.py'
patch(A, [
 ('long ownerLiftAt=-1,lastTypingAt=-1;float mirror;final long[] replyAt=new long[32];', 'long ownerLiftAt=-1,lastTypingAt=-1;float mirror;long yawnAt=-1,nextYawn=-1;final long[] replyAt=new long[32];', 1),
 ('java.util.Arrays.fill(replyAt,-600000L);', 'java.util.Arrays.fill(replyAt,-600000L);nextYawn=now+90000L+quirk.nextInt(300000);', 1),
 ('void pause(){ownerLiftAt=-1;mirror=0;', 'void pause(){ownerLiftAt=-1;yawnAt=-1;mirror=0;', 1),
 ('if(firstAwake){firstAwake=false;if(morning){fatigue=Math.max(fatigue,.48f);frustration=Math.max(frustration,.12f+.22f*(float)(1-life.patience));}}', 'if(firstAwake){firstAwake=false;if(morning){fatigue=Math.max(fatigue,.56f);frustration=Math.max(frustration,.04f+.10f*(float)(1-life.patience));yawnAt=now;nextYawn=now+90000L+quirk.nextInt(180000);}}', 1),
 ('  morningResidue=Math.max(0,morningResidue-dt/(30*60f));', '  morningResidue=Math.max(0,morningResidue-dt/(30*60f));\n  if(nextYawn<0)nextYawn=now+90000L+quirk.nextInt(300000);\n  if(now>=nextYawn){yawnAt=now;nextYawn=now+(affect==WEARY?45000L+quirk.nextInt(45000):120000L+quirk.nextInt(420000));}\n  else if(affect==WEARY&&nextYawn>now+110000L)nextYawn=now+45000L+quirk.nextInt(45000);', 1),
 ('  if(frustration>.43f||noise>.58f||morningResidue>.55f)wished=IRRITABLE;\n  else if(fatigue>.70f)wished=WEARY;', '  if(frustration>.43f||noise>.58f)wished=IRRITABLE;\n  else if(fatigue>.70f||morningResidue>.35f)wished=WEARY;', 1),
 ('  boolean urgent=wished==IRRITABLE&&(frustration>.48f||noise>.64f||morningResidue>.55f);', '  boolean urgent=(wished==IRRITABLE&&(frustration>.48f||noise>.64f))||(wished==WEARY&&morningResidue>.55f);', 1),
 ('  boolean urgent=(wished==IRRITABLE&&(frustration>.48f||noise>.64f))||(wished==WEARY&&morningResidue>.55f);\n  if(wished!=affect&&(urgent||held>=150000)){', '  boolean urgent=(wished==IRRITABLE&&(frustration>.48f||noise>.64f))||(wished==WEARY&&morningResidue>.55f);\n  if(wished!=affect&&(urgent||held>=150000)){', 1),
 ('case WEARY:l*=.72f;r*=.78f;py+=.022f;break;', 'case WEARY:l*=.64f;r*=.70f;py+=.030f;break;', 1),
 ('\n int tone(){', '\n boolean yawning(long now){return yawnAt>=0&&now-yawnAt<1700;}\n int tone(){', 1),
])
patch(F, [
 ('static final int NONE=0,SMILE=1,GRIN=2,ROUND=3,FLAT=4,SMIRK=5,SIGH=6;', 'static final int NONE=0,SMILE=1,GRIN=2,ROUND=3,FLAT=4,SMIRK=5,SIGH=6,YAWN=7;', 1),
 ('int restShape=NONE;float restAmount;long nextAccent;', 'int restShape=NONE;float restAmount;long yawnAt=-1,yawnUntil=-1;long nextAccent;', 1),
 ('break;}\n }\n void update(long now', 'break;}\n }\n void yawn(long at){\n  if(at>=0&&at!=yawnAt){yawnAt=at;yawnUntil=at+1700;}\n }\n void update(long now', 1),
 ('  if(desired==NONE)amount=0;', '  long yLeft=yawnUntil-now;\n  if(yawnUntil>0&&yLeft>0&&!demo&&!suppressed&&!resting&&mouthOn&&(state==BASE||state==JOY||state==CURIOUS)){desired=YAWN;amount=ease((1700-yLeft)/220f)*ease(yLeft/480f);}\n  if(desired==NONE)amount=0;', 1),
])
patch(V, [
 ('path.reset();boolean round=face.shape==FaceExpression.ROUND||face.shape==FaceExpression.SIGH;', 'path.reset();boolean yawn=face.shape==FaceExpression.YAWN;boolean round=face.shape==FaceExpression.ROUND||face.shape==FaceExpression.SIGH||yawn;', 1),
 ('if(round)c.drawOval(cx-ry*.8f,cy-ry,cx+ry*.8f,cy+ry,p);else c.drawPath(path,p);', 'if(round){float ox=ry*(yawn?.62f:.8f),oy=ry*(yawn?2.05f:1);c.drawOval(cx-ox,cy-oy,cx+ox,cy+oy,p);}else c.drawPath(path,p);', 2),
])
patch(M, [
 ('blinkMood==ArtificialLife.WEARY?1400+random.nextInt(2600):', 'blinkMood==ArtificialLife.WEARY?3000+random.nextInt(4200):', 1),
 ('blinkMood==ArtificialLife.WEARY?360:', 'blinkMood==ArtificialLife.WEARY?520:', 1),
 ('presence.pose(act,director,now,dt,intentionFree,safeScene,personalityVisible,stranger);', 'presence.pose(act,director,now,dt,intentionFree,safeScene,personalityVisible,stranger);\n    if(intentionFree&&director.yawning(now)){float yt=(now-director.yawnAt)/1700f;float yg=Core.ease(yt*5)*Core.ease((1-yt)*4);act.left*=1-.58f*yg;act.right*=1-.58f*yg;act.dy+=.020f*yg;}', 1),
 ('faceExpression.moodRest(intentionFree?director.affect:-1);faceExpression.update(', 'faceExpression.moodRest(intentionFree?director.affect:-1);faceExpression.yawn(intentionFree?director.yawnAt:-1);faceExpression.update(', 1),
])
patch(TA, [
 ('   check(a.affect==ArtificialLife.IRRITABLE&&a.surfaceMood()==CompanionState.ANNOYED,"morning mood lasts minutes even with owner present");', '   check(a.affect==ArtificialLife.WEARY&&a.surfaceMood()!=CompanionState.ANNOYED&&a.yawnAt>=0,"morning mood is tired, not angry, and lasts minutes with owner present");', 1),
])
patch(TF, [
 ('for(int shape=1;shape<=6;shape++)', 'for(int shape=1;shape<=7;shape++)', 1),
])
os.remove('.bot/task.py')
print('PATCHED')
