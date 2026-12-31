import pathlib

def rep(path, old, new):
    p = pathlib.Path(path)
    s = p.read_text()
    if s.count(old) != 1:
        raise SystemExit('PATTERN COUNT %d in %s: %r' % (s.count(old), path, old[:80]))
    p.write_text(s.replace(old, new))
    print('patched ' + path)

AL = 'app/src/main/java/com/deepthought/g4/ArtificialLife.java'
FE = 'app/src/main/java/com/deepthought/g4/FaceExpression.java'
VM = 'app/src/main/java/com/deepthought/g4/VirtualMouth.java'
MA = 'app/src/main/java/com/deepthought/g4/MainActivity.java'

rep(AL, 'final long[] replyAt=new long[32];', 'final long[] replyAt=new long[32];int yawnKind;long calmAt=-1,calmUntil=-1,nextCalm=-1;')
rep(AL, 'java.util.Arrays.fill(replyAt,-600000L);nextYawn=now+90000L+quirk.nextInt(300000);', 'java.util.Arrays.fill(replyAt,-600000L);nextYawn=now+90000L+quirk.nextInt(300000);nextCalm=now+180000L+quirk.nextInt(240000);')
rep(AL, 'void pause(){ownerLiftAt=-1;yawnAt=-1;yawnReplyDue=-1;workSince=-1;', 'void pause(){ownerLiftAt=-1;yawnAt=-1;yawnKind=0;yawnReplyDue=-1;workSince=-1;calmAt=-1;calmUntil=-1;')
rep(AL, 'lastLoudAt=now;tRough++;lastCue=kind;lastCueAt=now;}', 'lastLoudAt=now;tRough++;lastCue=kind;lastCueAt=now;calmAt=-1;calmUntil=-1;}')
rep(AL, 'lastContact=now;lastNotice=now;tRough++;lastCue=kind;lastCueAt=now;}', 'lastContact=now;lastNotice=now;tRough++;lastCue=kind;lastCueAt=now;calmAt=-1;calmUntil=-1;}')
rested = 'if(rested){rested=false;goal=REFLECT;goalAge=0;fatigue=Math.max(fatigue,morning?.55f:.25f);record("Woke from overnight rest; regaining focus");startYawn(now);nextYawn=now+90000L+quirk.nextInt(180000);}'
calm = rested + '\n   if(calmAt>=0&&(now>=calmUntil||occupied||action!=0||event!=NONE||frustration>.38f||noise>.40f||(goal!=REFLECT&&goal!=COMPANY))){calmAt=-1;calmUntil=-1;nextCalm=now+8*LifeEngine.MIN+quirk.nextInt((int)(8*LifeEngine.MIN));}\n   if(calmAt<0&&now>=nextCalm&&known&&!occupied&&action==0&&event==NONE&&(goal==REFLECT||goal==COMPANY)&&fatigue<.72f&&frustration<.25f&&noise<.38f){calmAt=now;calmUntil=now+45000L+quirk.nextInt(35000);nextCalm=calmUntil+8*LifeEngine.MIN+quirk.nextInt((int)(8*LifeEngine.MIN));record("Took a quiet moment");}'
rep(AL, rested, calm)
rep(AL, ' void startYawn(long now){yawnAt=now;if(quirk.nextInt(100)<50)yawnReplyDue=now+1700L+quirk.nextInt(2800);}\n boolean yawning(long now){return yawnAt>=0&&now-yawnAt<1700;}', ' static final String[] QUIET_LINES={"Quiet company is good company.","No need to talk. I will just sit here for a while.","Let us breathe slowly and watch the glass.","A small rest for the mind. Nothing more.","Sitting quietly. The fish seem to agree."};\n void startYawn(long now){int r=quirk.nextInt(100);yawnKind=r<30?0:r<70?1:2;yawnAt=now;if(quirk.nextInt(100)<60)yawnReplyDue=now+yawnDuration()+quirk.nextInt(3600);}\n long yawnDuration(){return yawnKind==2?3400L:yawnKind==1?3000L:2200L;}\n boolean yawning(long now){return yawnAt>=0&&now-yawnAt<yawnDuration();}\n boolean quietCompany(long now){return calmAt>=0&&now>=calmAt&&now<calmUntil;}\n float calmLevel(long now){if(!quietCompany(now))return 0;long t=now-calmAt,d=calmUntil-calmAt;float a=Math.min(1,t/3000f);float b=Math.min(1,(d-t)/3500f);return Math.min(a,b);}\n String quietVoice(long now){if(!quietCompany(now))return null;return pickVoice(QUIET_LINES,"quiet");}')
rep(AL, 'if(!familyNews&&spoken==null)spoken=yawnReply(now);', 'if(!familyNews&&spoken==null)spoken=quietVoice(now);if(!familyNews&&spoken==null)spoken=yawnReply(now);')

rep(FE, 'long yawnAt=-1,yawnUntil=-1;', 'int yawnKind;long yawnAt=-1,yawnUntil=-1;')
rep(FE, ' void yawn(long at){\n  if(at>=0&&at!=yawnAt){yawnAt=at;yawnUntil=at+1700;}\n }', ' void yawn(long at){yawn(at,0);}\n void yawn(long at,int kind){\n  if(at>=0&&at!=yawnAt){yawnKind=Math.max(0,Math.min(2,kind));long dur=yawnKind==2?3400L:yawnKind==1?3000L:2200L;yawnAt=at;yawnUntil=at+dur;}\n }')
rep(FE, '  long yLeft=yawnUntil-now;\n  if(yawnUntil>0&&yLeft>0&&!demo&&!suppressed&&!resting&&mouthOn&&(state==BASE||state==JOY||state==CURIOUS)){desired=YAWN;amount=ease((1700-yLeft)/220f)*ease(yLeft/480f);}', '  long yLeft=yawnUntil-now;long yDur=yawnUntil-yawnAt;\n  if(yawnUntil>0&&yLeft>0&&!demo&&!suppressed&&mouthOn){desired=YAWN;amount=ease((yDur-yLeft)/260f)*ease(yLeft/560f);}')

rep(VM, '  if(round){float ox=ry*(yawn?.62f:.8f),oy=ry*(yawn?2.05f:1);c.drawOval(cx-ox,cy-oy,cx+ox,cy+oy,p);}else c.drawPath(path,p);\n  p.setStrokeWidth(stroke);p.setColor(((int)(opacity*205)<<24)|rgb);\n  if(round){float ox=ry*(yawn?.62f:.8f),oy=ry*(yawn?2.05f:1);c.drawOval(cx-ox,cy-oy,cx+ox,cy+oy,p);}else c.drawPath(path,p);', '  if(round){float k=yawn?(face.yawnKind==2?1.45f:face.yawnKind==1?1.25f:1f):1f;float ox=ry*(yawn?.62f*k:.8f),oy=ry*(yawn?2.05f*k:1);if(yawn){p.setStyle(Paint.Style.FILL);p.setColor(((int)(opacity*150)<<24)|0x000000);c.drawOval(cx-ox,cy-oy,cx+ox,cy+oy,p);p.setStyle(Paint.Style.STROKE);p.setColor(((int)(opacity*24)<<24)|rgb);}c.drawOval(cx-ox,cy-oy,cx+ox,cy+oy,p);}else c.drawPath(path,p);\n  p.setStrokeWidth(stroke*1.3f);p.setColor(((int)(opacity*235)<<24)|rgb);\n  if(round){float k=yawn?(face.yawnKind==2?1.45f:face.yawnKind==1?1.25f:1f):1f;float ox=ry*(yawn?.62f*k:.8f),oy=ry*(yawn?2.05f*k:1);c.drawOval(cx-ox,cy-oy,cx+ox,cy+oy,p);}else c.drawPath(path,p);')

rep(MA, '     if(intentionFree&&director.yawning(now)){float yt=(now-director.yawnAt)/1700f;float yg=Core.ease(yt*5)*Core.ease((1-yt)*4);act.left*=1-.58f*yg;act.right*=1-.58f*yg;act.dy+=.040f*yg;act.scale*=1-.018f*yg;}', '     if(intentionFree&&director.yawning(now)){long yd=director.yawnDuration();float yt=(now-director.yawnAt)/(float)yd;float yg=Core.ease(yt*5)*Core.ease((1-yt)*4);float yk=director.yawnKind==2?1.5f:director.yawnKind==1?1.25f:1f;float shut=.78f*yg*yk;act.left*=1-shut;act.right*=1-shut;act.dy+=.058f*yg*yk;act.scale*=1-.034f*yg*yk;if(director.yawnKind==2)act.asym+=.014f*yg;}\n     else if(intentionFree&&director.calmLevel(now)>0){float q=director.calmLevel(now);float breath=(float)Math.sin(now*.00115f);float shut=.74f*q;act.left*=1-shut;act.right*=1-shut;act.scale*=1+.012f*q*breath;act.dy+=.010f*q+.007f*q*breath;}')
rep(MA, 'faceExpression.yawn(intentionFree?director.yawnAt:-1);', 'faceExpression.yawn(intentionFree?director.yawnAt:-1,intentionFree?director.yawnKind:0);')

pathlib.Path('.bot/task.py').unlink()
print('done')
