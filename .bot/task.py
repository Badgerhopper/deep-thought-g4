import pathlib, subprocess, sys, re
root=pathlib.Path('.').resolve()
if (root/'.bot/done_v2').exists():
    print('already applied'); sys.exit(0)
def rd(p): return (root/p).read_text(encoding='utf-8')
def wr(p,s): (root/p).write_text(s,encoding='utf-8')
def rep(s,old,new,count=1):
    assert old in s, old[:120]
    return s.replace(old,new,count)

# ---------- MainActivity: yawn eye-height clamp and gesture conflict gating ----------
MA='app/src/main/java/com/deepthought/g4/MainActivity.java'
ma=rd(MA)
ma=rep(ma,'float shut=.78f*yg*yk;','float shut=director.yawnEyeShut(yg,director.yawnKind);')
ma=rep(ma,'if(director.wakeStretch(now)>0){','if(!director.yawning(now)&&director.calmLevel(now)<=0&&director.napLevel(now)<=0&&director.wakeStretch(now)>0){')
ma=rep(ma,'if(director.softHello(now)>0){','if(!director.yawning(now)&&director.calmLevel(now)<=0&&director.napLevel(now)<=0&&director.wakeStretch(now)<=0&&director.softHello(now)>0){')
ma=rep(ma,'if(director.softBye(now)>0){','if(!director.yawning(now)&&director.calmLevel(now)<=0&&director.napLevel(now)<=0&&director.wakeStretch(now)<=0&&director.softHello(now)<=0&&director.softBye(now)>0){')
ma=rep(ma,'if(director.routineLevel(now)>0){','if(!director.yawning(now)&&director.calmLevel(now)<=0&&director.napLevel(now)<=0&&director.wakeStretch(now)<=0&&director.softHello(now)<=0&&director.softBye(now)<=0&&director.routineLevel(now)>0){')
idle_old=next(l for l in ma.split('\n') if l.strip().startswith('if(director.idleLevel(now)>0){'))
touch_old=next(l for l in ma.split('\n') if l.strip().startswith('if(director.touchPose(now)>0){'))
base='!director.yawning(now)&&director.calmLevel(now)<=0&&director.napLevel(now)<=0&&director.wakeStretch(now)<=0&&director.softHello(now)<=0&&director.softBye(now)<=0&&director.routineLevel(now)<=0'
touch_new=touch_old.replace('if(director.touchPose(now)>0){','if('+base+'&&director.touchPose(now)>0){')
idle_new=idle_old.replace('if(director.idleLevel(now)>0){','if('+base+'&&director.touchPose(now)<=0&&director.idleLevel(now)>0){')
lines=ma.split('\n')
lines[lines.index(idle_old)]=touch_new
lines[lines.index(touch_old)]=idle_new
ma='\n'.join(lines)
wr(MA,ma)

# ---------- VirtualMouth: yawn oval opens and closes with the yawn envelope ----------
VM='app/src/main/java/com/deepthought/g4/VirtualMouth.java'
vm=rd(VM)
old="   float k=face.yawnKind==2?1.5f:face.yawnKind==1?1.25f:1f;\n   float ox=ry*1.55f*k,oy=ry*2.85f*k,my=cy+oy*.30f;\n   p.setStyle(Paint.Style.FILL);\n   p.setColor(((int)(opacity*215)<<24)|0x211016);\n   c.drawOval(cx-ox,my-oy,cx+ox,my+oy,p);\n   p.setColor(((int)(opacity*125)<<24)|0x9d4b5a);\n   c.drawOval(cx-ox*.54f,my+oy*.34f,cx+ox*.54f,my+oy*.86f,p);\n   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(stroke*2.6f);\n   p.setColor(((int)(opacity*210)<<24)|rgb);"
new="   float k=face.yawnKind==2?1.5f:face.yawnKind==1?1.25f:1f;\n   float open=Math.max(0f,Math.min(1f,face.mouth));\n   float ya=Math.min(1f,opacity*1.9f);\n   float ox=ry*1.55f*k*(.36f+.64f*open),oy=ry*2.85f*k*(.16f+.84f*open),my=cy+oy*.30f;\n   p.setStyle(Paint.Style.FILL);\n   p.setColor(((int)(ya*215)<<24)|0x211016);\n   c.drawOval(cx-ox,my-oy,cx+ox,my+oy,p);\n   p.setColor(((int)(ya*125)<<24)|0x9d4b5a);\n   c.drawOval(cx-ox*.54f,my+oy*.34f,cx+ox*.54f,my+oy*.86f,p);\n   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(stroke*2.6f*(.55f+.45f*open));\n   p.setColor(((int)(ya*210)<<24)|rgb);"
vm=rep(vm,old,new)
wr(VM,vm)

# ---------- ArtificialLife: shared yawn eye clamp, varied idle, softer routine ----------
AL='app/src/main/java/com/deepthought/g4/ArtificialLife.java'
al=rd(AL)
al=rep(al,'int yawnKind,calmKind,idleKind,routineKind;','int yawnKind,calmKind,idleKind,routineKind,lastIdleKind=-1;')
al=rep(al,'idleAt=-1;routineAt=-1;mirror=0;','idleAt=-1;routineAt=-1;lastIdleKind=-1;mirror=0;')
al=rep(al,'long yawnDuration(){return yawnKind==2?3400L:yawnKind==1?3000L:2200L;}','long yawnDuration(){return yawnKind==2?3400L:yawnKind==1?3000L:2200L;}\n  static float yawnEyeShut(float yg,int kind){float yk=kind==2?1.5f:kind==1?1.25f:1f;return Math.min(.90f,Math.max(0f,.78f*Math.max(0f,Math.min(1f,yg))*yk));}')
old_idle='if(now>=nextIdle){nextIdle=now+7000L+quirk.nextInt(13000);if(known&&!occupied&&action==0&&event==NONE&&calmAt<0&&napAt<0&&frustration<.30f&&noise<.40f&&goal!=PLAY&&goal!=CREATE){idleKind=quirk.nextInt(5);idleAt=now;}}'
new_idle='if(now>=nextIdle){nextIdle=now+(quirk.nextInt(100)<28?26000L+quirk.nextInt(34000):7000L+quirk.nextInt(13000));if(known&&!occupied&&action==0&&event==NONE&&calmAt<0&&napAt<0&&routineAt<0&&frustration<.30f&&noise<.40f&&goal!=PLAY&&goal!=CREATE){if(lastIdleKind<0)idleKind=quirk.nextInt(5);else{int ik=quirk.nextInt(4);idleKind=ik>=lastIdleKind?ik+1:ik;}lastIdleKind=idleKind;idleAt=now;}}'
al=rep(al,old_idle,new_idle)
al=rep(al,'nextRoutine=now+4*3600000L;record("Soft daily rhythm");','nextRoutine=now+2*3600000L+quirk.nextInt(3*3600000);record("Soft daily rhythm");')
wr(AL,al)

# ---------- V35 regression test ----------
TEST='tests/com/deepthought/g4/V35UpdateRegression.java'
wr(TEST,'''package com.deepthought.g4;
import java.util.*;
public class V35UpdateRegression {
 static int checks;static void check(boolean b,String why){checks++;if(!b)throw new AssertionError(why);}
 static ArtificialLife fresh(){return new ArtificialLife(new LifeEngine(0,new Random(11),""),0);}
 static void tick(ArtificialLife a,long n,boolean owner,boolean busy,float pressure){a.update(n,true,owner,owner,false,busy,false,true,pressure,false,false,70);a.pose(new EyeAct(),n,33,!busy,owner);}
 static void frame(FaceExpression f,long now){f.update(now,0xff77cfff,CompanionState.CALM,true,false,0,-1,0,false,false,false,true,true,true);}
 public static void main(String[] args){
  // Yawn styles, eye-height clamp and mouth open/close envelope.
  for(int kind=0;kind<3;kind++)for(float yg=0;yg<=1.0001f;yg+=.05f){float shut=ArtificialLife.yawnEyeShut(yg,kind);check(shut>=0&&shut<=.90f,"yawn eye shut bounded "+kind+" "+yg);check(1-shut>=.10f,"eye height stays positive "+kind);}
  check(ArtificialLife.yawnEyeShut(.64f,2)<=.90f,"largest yawn eye-height is clamped");
  ArtificialLife y=fresh();Set<Integer> kinds=new HashSet<>();
  for(int i=0;i<300;i++){long n=1000+i*5000;y.startYawn(n);kinds.add(y.yawnKind);long d=y.yawnDuration();check(d==(y.yawnKind==2?3400L:y.yawnKind==1?3000L:2200L),"yawn duration by kind");check(y.yawning(n)&&y.yawning(n+d-1)&&!y.yawning(n+d),"yawn envelope bounds");}
  check(kinds.size()==3,"all three yawn styles occur");
  FaceExpression f=new FaceExpression();f.yawn(0,2);long yd=3400;float peak=0,prev=0;int rising=0,falling=0;
  for(long t=0;t<yd;t+=50){frame(f,t);float m=f.mouth;if(m>peak)peak=m;if(m>prev)rising++;if(m<prev)falling++;prev=m;}
  check(peak>.5f&&rising>3&&falling>3,"yawn mouth opens and closes over time");
  f=new FaceExpression();f.yawn(0,2);frame(f,600);check(f.shape==FaceExpression.YAWN&&f.mouth>.1f,"yawn shape during yawn");frame(f,4200);check(f.shape!=FaceExpression.YAWN||f.mouth<.03f,"yawn releases after end");
  // Napping: starts when tired at rest, cancels on a gentle wave, ends with a wake stretch.
  ArtificialLife n=fresh();long t=1000;n.fatigue=.9f;n.interest=.02f;n.play=.02f;n.goalAge=30000;n.nextNap=0;n.nextCalm=Long.MAX_VALUE/4;
  for(int i=0;i<60&&n.napAt<0;i++){t+=500;tick(n,t,true,false,0);}
  check(n.napAt>=0,"tired companion takes a short nap at rest");
  check(n.napLevel(n.napAt)>0f&&n.napLevel(n.napAt+3000)>0f,"nap level rises smoothly");
  long napAt=n.napAt;n.signal(ArtificialLife.WAVE,napAt+5000);check(n.napAt<0&&n.napUntil<0&&n.wakeAt>0,"gentle wave wakes from nap");
  check(n.wakeStretch(n.wakeAt+100)>0&&n.wakeStretch(n.wakeAt+5000)==0,"wake stretch pulse bounded");
  ArtificialLife n2=fresh();long w=100000;n2.napAt=w;n2.napUntil=w+20000;n2.nextNap=w+3600000;n2.fatigue=.9f;n2.interest=.02f;n2.play=.02f;n2.goalAge=30000;n2.nextCalm=Long.MAX_VALUE/4;
  for(int i=0;i<40&&n2.wakeAt<0;i++){w+=500;tick(n2,w,true,false,0);}
  check(n2.napAt<0&&n2.wakeAt>0&&n2.yawning(n2.wakeAt),"nap ends with wake stretch and yawn");
  // Morning mood eases gradually from friendly interactions, never in one instant.
  ArtificialLife m=fresh();m.morningResidue=.8f;m.lastGentleMoodAt=-600000;long mt=1000;m.signal(ArtificialLife.WAVE,mt);float r1=m.morningResidue;
  check(r1<.8f&&r1>.6f,"one friendly wave eases morning mood slightly");
  m.signal(ArtificialLife.WAVE,mt+1000);check(m.morningResidue==r1,"repeated wave does not instantly reset mood");
  for(int i=1;i<=6;i++){mt+=50000;m.signal(ArtificialLife.WAVE,mt);check(m.morningResidue<=r1+1e-5f,"morning residue only eases");}
  check(m.morningResidue<r1,"gentle interactions over time improve mood");
  // Idle movements vary and avoid consecutive repeats.
  ArtificialLife d=fresh();long dt=100000;int prevIdle=-1;Set<Integer> idles=new HashSet<>();int idleHits=0;
  for(int i=0;i<80;i++){dt+=700;d.known=true;d.occupied=false;d.action=0;d.event=ArtificialLife.NONE;d.goal=ArtificialLife.REFLECT;d.goalAge=0;d.calmAt=-1;d.napAt=-1;d.routineAt=-1;d.touchAt=-1;d.wakeAt=-1;d.softHelloAt=-1;d.softByeAt=-1;d.frustration=0;d.noise=0;d.fatigue=.2f;d.nextIdle=dt;d.nextCalm=Long.MAX_VALUE/4;tick(d,dt,true,false,0);if(d.idleAt==dt){idleHits++;if(prevIdle>=0)check(d.idleKind!=prevIdle,"idle gesture does not repeat consecutively");prevIdle=d.idleKind;idles.add(d.idleKind);}}
  check(idleHits>40&&idles.size()>=3,"idle movements are varied, not a fixed routine");
  // Memories stay grounded: calm memories require a real quiet moment; a calm record follows an actual calm.
  ArtificialLife g=fresh();check(g.calmMemoryVoice(1000)==null&&g.life.num("alive32.calmCount",0)==0,"no fabricated calm memory before any quiet moment");
  long gt=1000;g.known=true;g.occupied=false;g.action=0;g.event=ArtificialLife.NONE;g.goal=ArtificialLife.REFLECT;g.goalAge=0;g.fatigue=.2f;g.frustration=0;g.noise=0;g.calmAt=-1;g.napAt=-1;g.routineAt=-1;g.nextCalm=0;g.nextIdle=Long.MAX_VALUE/4;g.nextRoutine=Long.MAX_VALUE/4;g.nextNap=Long.MAX_VALUE/4;
  for(int i=0;i<40&&g.calmAt<0;i++){gt+=500;tick(g,gt,true,false,0);}
  check(g.calmAt>=0&&g.life.num("alive32.calmCount",0)>=1,"quiet moment is recorded as a real event");
  boolean logged=false;for(Object k:g.life.memory.keySet())if(k.toString().startsWith("alive24.log")&&"Took a quiet moment".equals(g.life.memory.getProperty(k.toString())))logged=true;
  check(logged,"calm memory is grounded in the recorded event");
  System.out.println("PASS V35 update "+checks+" checks: yawn styles, eye-height clamp, mouth envelope, naps, gradual mood, varied idle, grounded memories");
 }
}
''')

# ---------- Workflow: run the V35 test in Life regression ----------
WF='.github/workflows/life-regression.yml'
wf=rd(WF)
marker='      - name: Check V30 sensor integration and camera budgets'
assert marker in wf
step='''      - name: Check V35 yawning, napping, mood transitions and grounding
        run: |
          C=app/src/main/java/com/deepthought/g4
          javac --release 8 -d /tmp/life-tests $C/Core.java $C/LifeEngine.java $C/SurpriseEngine.java $C/SurprisePose.java $C/HandMotion.java $C/EmotionStories.java $C/CameraBudget.java $C/DepthJourney.java $C/ObjectEncounter.java $C/LightAwareness.java $C/CompanionState.java $C/SoundPattern.java $C/EyeAct.java $C/AquariumPreview.java $C/AquariumPlay.java $C/AquariumFamily.java $C/AquariumLife.java $C/TouchPlay.java $C/MotionPlay.java $C/RhythmPlay.java $C/SoundMotif.java $C/FaceExpression.java $C/ArtificialLife.java $C/ScreenPose.java $C/CameraRecovery.java $C/Personality.java $C/LivingStories.java $C/CharacterBeat.java tests/com/deepthought/g4/V35UpdateRegression.java
          java -cp /tmp/life-tests com.deepthought.g4.V35UpdateRegression

'''
wf=rep(wf,marker,step+marker)
wr(WF,wf)

# ---------- Face rendering test: animation conflict and mouth contracts ----------
FR='tools/test_face_rendering.py'
fr=rd(FR)
old_fr="assert main.index('mouthArt.draw(c,faceExpression')<main.index('worldArt.glass(c,w,h'), 'mouth belongs behind aquarium glass and fish'"
new_fr=old_fr+"\nfor guard in ['if(intentionFree&&director.yawning(now))','float shut=director.yawnEyeShut(yg,director.yawnKind);','!director.yawning(now)&&director.calmLevel(now)<=0&&director.napLevel(now)<=0&&director.wakeStretch(now)>0','director.touchPose(now)<=0&&director.idleLevel(now)>0']:\n assert guard in main,guard\nvm=(root/'app/src/main/java/com/deepthought/g4/VirtualMouth.java').read_text()\nassert 'float open=Math.max(0f,Math.min(1f,face.mouth));' in vm,'yawn mouth open/close envelope'\nassert 'oy=ry*2.85f*k*(.16f+.84f*open)' in vm,'yawn oval grows and shrinks'\nassert main.index('float shut=director.yawnEyeShut')<main.index('if(director.calmLevel(now)>0)'),'yawn has priority over other face poses'"
fr=rep(fr,old_fr,new_fr)
wr(FR,fr)

# ---------- Inspect dumps for aquarium migration tests ----------
ins=root/'.bot/inspect';ins.mkdir(parents=True,exist_ok=True)
v26=rd('tests/com/deepthought/g4/V26CompanionRegression.java').split('\n')
for i in range(0,len(v26),160):
    (ins/('v26_p%d.txt'%(i//160+1))).write_text('\n'.join('%d: %s'%(j+1,v26[j]) for j in range(i,min(len(v26),i+160))),encoding='utf-8')
for name in ['AquariumFamily','AquariumLife']:
    src=rd('app/src/main/java/com/deepthought/g4/%s.java'%name).split('\n')
    (ins/(name+'_sig.txt')).write_text('\n'.join('%d: %s'%(j+1,src[j]) for j in range(len(src)) if re.search(r'\b(static|public|void|boolean|int|long|float|String)\b.*\(',src[j]) or 'MIGR' in src[j] or 'migrate' in src[j]),encoding='utf-8')
(ins/'v26_aqua.txt').write_text('\n'.join('%d: %s'%(j+1,v26[j]) for j in range(len(v26)) if 'Aquarium' in v26[j] or 'aquarium' in v26[j] or 'legacy' in v26[j].lower() or 'migrat' in v26[j].lower()),encoding='utf-8')

(root/'.bot/done_v2').write_text('ok')
subprocess.run(['git','config','user.email','github-actions@users.noreply.github.com'],check=True)
subprocess.run(['git','config','user.name','github-actions'],check=True)
subprocess.run(['git','add','-A'],check=True)
subprocess.run(['git','commit','-m','[skip ci] V35 animation, gesture gating, tests and inspect'],check=True)
subprocess.run(['git','push','origin','HEAD:build/v35-consolidated'],check=True)
subprocess.run(['git','push','origin','HEAD:build/v35-scratch','--force'],check=True)
print('done')
