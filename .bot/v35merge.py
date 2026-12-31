import subprocess, sys, re

def run(cmd, check=True):
    print('+', cmd, flush=True)
    p = subprocess.run(cmd, shell=True, text=True, capture_output=True)
    print(p.stdout, flush=True)
    if p.stderr:
        print(p.stderr, flush=True)
    if check and p.returncode != 0:
        sys.exit(p.returncode)
    return p

run('git config user.name "github-actions"')
run('git config user.email "github-actions@users.noreply.github.com"')
run('git fetch origin build/v31-polish build/v31-life-refinement')
p = run('git merge --no-ff --no-commit origin/build/v31-polish', check=False)
print('Merge exit:', p.returncode, flush=True)

BLOCK = re.compile(r'<<<<<<< [^\n]*\n(.*?)=======\n(.*?)>>>>>>> [^\n]*\n', re.S)

def resolve(path, repls):
    s = open(path, encoding='utf-8').read()
    blocks = list(BLOCK.finditer(s))
    if len(blocks) != len(repls):
        raise SystemExit('expected %d blocks in %s, got %d' % (len(repls), path, len(blocks)))
    out = []
    pos = 0
    for m, r in zip(blocks, repls):
        out.append(s[pos:m.start()])
        out.append(m.group(1) if r == 'OURS' else m.group(2) if r == 'THEIRS' else r)
        pos = m.end()
    out.append(s[pos:])
    open(path, 'w', encoding='utf-8').write(''.join(out))
    print('resolved', path, flush=True)

AL = 'app/src/main/java/com/deepthought/g4/ArtificialLife.java'
FE = 'app/src/main/java/com/deepthought/g4/FaceExpression.java'
MA = 'app/src/main/java/com/deepthought/g4/MainActivity.java'

al1 = r'''  {"Nothing urgent, for once.","We can leave things as they are.","A perfectly acceptable stretch of silence.","No objection from this corner."},
  {"Well. That was an interesting use of time.","I shall give that the consideration it deserves.","A small pause in proceedings. An improvement.","I have no notes. That is unusual.","The desk seems determined to remain a desk.","Perhaps that was the intention. One hopes."},
  {"This will do rather nicely.","Not every moment needs improving.","There is something to be said for good company.","I could stay like this for a while.","The quiet is rather pleasant, actually.","We seem to be doing all right."},
  {"There is more to that than meets the eye.","I might have been looking at that all wrong.","Something about this merits a second look.","I wonder what I have overlooked.","A thought has occurred. I shall investigate.","The ordinary things are usually the interesting ones."},
  {"I have an idea. Do not look so concerned.","No, absolutely nothing is being planned.","I shall behave impeccably. For the time being.","Let us see if you are paying attention.","A very small experiment. Probably harmless.","There is no reason to suspect me. Yet."},
  {"I preferred the previous arrangement.","I was having a perfectly adequate morning.","I shall reserve judgement. With some effort.","I had almost attained a state of peace.","I am exercising considerable restraint.","If we could all be a little less necessary.","A moment's peace would be quite extravagant."},
  {"Even my thoughts are sitting down.","I shall return to the matter in due course.","The world can manage without me for a moment.","I think that is quite enough exertion.","A brief pause seems entirely defensible.","My ambitions are having a little lie down."}};
 int affect=DRY;long affectSince;float morningResidue;long lastMorningDay=-1;
 long ownerLiftAt=-1,ownerStableSince=-1,lastTypingAt=-1,lastGentleMoodAt=-600000L;
 boolean ownerLiftArmed=true;float mirror;long yawnAt=-1,nextYawn=-1,yawnReplyDue=-1,calmAfterAt=-1,workSince=-1;final long[] replyAt=new long[32];int yawnKind,calmKind,idleKind,routineKind;long calmAt=-1,calmUntil=-1,nextCalm=-1,softHelloAt=-1,softByeAt=-1,napAt=-1,napUntil=-1,wakeAt=-1,nextNap=-1,touchAt=-1,idleAt=-1,nextIdle=-1,routineAt=-1,nextRoutine=-1,lastCalmMemoryAt=-1;
'''

al2 = r''' void pause(){ownerLiftAt=-1;ownerStableSince=-1;ownerLiftArmed=lastOwner<0;yawnAt=-1;yawnKind=0;yawnReplyDue=-1;workSince=-1;calmAt=-1;calmUntil=-1;napAt=-1;napUntil=-1;wakeAt=-1;touchAt=-1;softHelloAt=-1;softByeAt=-1;idleAt=-1;routineAt=-1;mirror=0;poseFree=false;playVisible=0;wasOwner=false;ownerSeenFrom=-1;last=-1;captionAt=-1;caption="";event=NONE;eventDue=-1;lastReactAt=-10000;ticAt=-1;fixAt=-1;soundLook=-1;rhythmAt=-1;knockAt=-1;fishViewAt=-1;payoffAt=-1;setupIndex=-1;projectMutterNext=-1;eligible=eligibleCare=false;lastNotice=-1;returnGap=0;}
'''

al3 = r'''  if(kind==NOISE){startleAt=now;frustration=clamp(frustration+.12f*res(calm));noise=clamp(noise+.14f*res(calm));lastSound=now;focus=clamp(focus-.12f*res(calm));lastLoudAt=now;tRough++;lastCue=kind;lastCueAt=now;calmAt=-1;calmUntil=-1;napAt=-1;napUntil=-1;}
  else if(kind==WAVE||kind==TOUCH){if(kind==WAVE)lastWave=now;else touchAt=now;lastContact=now;if(napAt>=0||napUntil>=0){napAt=-1;napUntil=-1;wakeAt=now;}if(morningResidue>0&&now-lastGentleMoodAt>=45000){morningResidue=Math.max(0,morningResidue-(kind==WAVE?.08f:.13f));lastGentleMoodAt=now;dirty=true;}lastNotice=now;connection=clamp(connection-.22f*tf(sociability));warmth=clamp(warmth+.09f*tf(sociability));frustration=clamp(frustration-.08f*tf(calm));play=clamp(play+.10f*tf(playfulness));bond=clamp(bond+.0015f*tf(sociability));tGentle++;lastCue=kind;lastCueAt=now;}
  else if(kind==POKE){startleAt=now;frustration=clamp(frustration+(.15f+.14f*(float)(1-life.patience))*res(calm));warmth=clamp(warmth-.04f);lastContact=now;lastNotice=now;tRough++;lastCue=kind;lastCueAt=now;calmAt=-1;calmUntil=-1;napAt=-1;napUntil=-1;}
'''

al4 = r'''  if(!eligible){ownerStableSince=-1;captionAt=-1;blocked="Quiet, hidden, or unfamiliar";poseFree=false;if((!visible||quiet)&&goal==PLAY&&phase<3&&action==0){goal=COMPANY;goalAge=0;phase=0;playVisible=playWaiting=0;playAfter=Math.max(playAfter,now+120000);why=reason(COMPANY,false);}return;}
  if(firstAwake){firstAwake=false;if(morning){fatigue=Math.max(fatigue,.48f);frustration=Math.max(frustration,.12f+.22f*(float)(1-life.patience));startYawn(now);nextYawn=now+90000L+quirk.nextInt(180000);}}
'''

al5 = r'''   if(lastOwner<0||now-lastOwner>=30000)ownerLiftArmed=true;
   if(ownerStableSince<0)ownerStableSince=now;
   if(ownerLiftArmed&&now-ownerStableSince>=900){ownerLiftAt=now;ownerLiftArmed=false;softHelloAt=now;}
   if(!wasOwner){ownerSeenFrom=now;if(lastOwner>=0&&now-lastOwner>=3*LifeEngine.MIN){long gap=now-lastOwner;signal(RETURN,now);returnGap=gap;nextRemark=Math.max(nextRemark,now+20000+quirk.nextInt(10000));}}
'''

al6 = r'''  if(quirk.nextInt(100)>=(affect==EVEN?14:30))return null;
  String line=pickVoice(MOOD_VOICE[affect],"moodRefine"+affect);
  if(line!=null&&affect==IRRITABLE)calmAfterAt=now+3*LifeEngine.MIN+quirk.nextInt((int)(3*LifeEngine.MIN));
  return line;
'''

resolve(AL, [al1, al2, al3, al4, al5, al6])

s = open(AL, encoding='utf-8').read()
old = 'if(wasOwner&&!known)softByeAt=now;wasOwner=known;'
if s.count(old) != 1:
    raise SystemExit('softBye line count %d' % s.count(old))
s = s.replace(old, 'wasOwner=known;')
old2 = '{missAt=now;lastLeave=now;ownerSeenFrom=-1;}'
if s.count(old2) != 1:
    raise SystemExit('missAt line count %d' % s.count(old2))
s = s.replace(old2, '{missAt=now;lastLeave=now;ownerSeenFrom=-1;softByeAt=now;}')
open(AL, 'w', encoding='utf-8').write(s)

fe1 = r''' int state=BASE,shape=NONE,color=0xff76f5c7;float mouth,r,g,b;boolean initialized,ownerLatched,previewRequested,previewFinished;boolean steadyColors,companionPalette;int restShape=NONE,lastRestAffect=-1;long restCueAt=-1;float restAmount;int yawnKind;long yawnAt=-1,yawnUntil=-1;long nextAccent;int accent=BASE;
'''

fe2 = r'''  if(desired==NONE&&!demo&&!suppressed&&!resting&&mouthOn&&(state==BASE||state==JOY||state==CURIOUS)&&restShape!=NONE&&restAmount>.001f){desired=restShape;amount=restAmount;}
  long yLeft=yawnUntil-now;long yDur=yawnUntil-yawnAt;
  if(yawnUntil>0&&yLeft>0&&!demo&&!suppressed&&mouthOn){desired=YAWN;amount=ease((yDur-yLeft)/260f)*ease(yLeft/560f);}
'''

resolve(FE, [fe1, fe2])

ma2 = r'''   faceExpression.moodRest(intentionFree?director.affect:-1,now);faceExpression.yawn(intentionFree?director.yawnAt:-1,intentionFree?director.yawnKind:0);faceExpression.update(now,eye,intentionFree?director.surfaceMood():companion.mood,known,stranger,living?Math.max(irritation,director.frustration):irritation,faceEmotion,faceAge,laughing,restingFace,quiet||enrolling||game!=0,mouthEnabled,moodColorsEnabled,active&&hasWindowFocus()&&!menuOpen);
'''

resolve(MA, ['OURS', ma2])

left = run('git grep -n "^<<<<<<<\\|^=======$\\|^>>>>>>>" || true', check=False)
if left.stdout.strip():
    raise SystemExit('conflict markers remain')

run('git add -A')
run('git commit -m "V35: consolidate V32-V34 work onto the V31 refinement foundation"')
run('git push origin HEAD:refs/heads/build/v35-consolidated')
print('V35 merge pushed.', flush=True)
