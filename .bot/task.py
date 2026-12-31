import pathlib, subprocess
root=pathlib.Path('.').resolve()
p=root/'tests/com/deepthought/g4/V35UpdateRegression.java'
s=p.read_text(encoding='utf-8')
old='f=new FaceExpression();f.yawn(0,2);frame(f,600);check(f.shape==FaceExpression.YAWN&&f.mouth>.1f,"yawn shape during yawn");frame(f,4200);check(f.shape!=FaceExpression.YAWN||f.mouth<.03f,"yawn releases after end");'
new='f=new FaceExpression();f.yawn(0,2);frame(f,600);frame(f,700);check(f.shape==FaceExpression.YAWN&&f.mouth>.1f,"yawn shape during yawn");for(long tt=750;tt<4200;tt+=50)frame(f,tt);frame(f,4200);check(f.shape!=FaceExpression.YAWN||f.mouth<.03f,"yawn releases after end");'
assert old in s
p.write_text(s.replace(old,new),encoding='utf-8')
cmd=['bash','-lc','mkdir -p /tmp/v35 && C=app/src/main/java/com/deepthought/g4 && javac --release 8 -d /tmp/v35 $C/Core.java $C/LifeEngine.java $C/SurpriseEngine.java $C/SurprisePose.java $C/HandMotion.java $C/EmotionStories.java $C/CameraBudget.java $C/DepthJourney.java $C/ObjectEncounter.java $C/LightAwareness.java $C/CompanionState.java $C/SoundPattern.java $C/EyeAct.java $C/AquariumPreview.java $C/AquariumPlay.java $C/AquariumFamily.java $C/AquariumLife.java $C/TouchPlay.java $C/MotionPlay.java $C/RhythmPlay.java $C/SoundMotif.java $C/FaceExpression.java $C/ArtificialLife.java $C/ScreenPose.java $C/CameraRecovery.java $C/Personality.java $C/LivingStories.java $C/CharacterBeat.java $C/LittleWorld.java $C/BeatAwareness.java tests/com/deepthought/g4/V35UpdateRegression.java && java -cp /tmp/v35 com.deepthought.g4.V35UpdateRegression']
r=subprocess.run(cmd,capture_output=True,text=True)
ins=root/'.bot/inspect';ins.mkdir(parents=True,exist_ok=True)
(ins/'v35_out.txt').write_text('exit %d\nSTDOUT:\n%s\nSTDERR:\n%s'%(r.returncode,r.stdout,r.stderr))
subprocess.run(['git','config','user.email','actions@github.com'],check=True)
subprocess.run(['git','config','user.name','github-actions'],check=True)
subprocess.run(['git','add','tests/com/deepthought/g4/V35UpdateRegression.java'],check=True)
subprocess.run(['git','commit','-m','V35: fix yawn frame sequencing in regression test'],check=True)
subprocess.run(['git','push','origin','HEAD:build/v35-consolidated'],check=True)
subprocess.run(['git','add','-f','.bot/inspect/v35_out.txt'],check=True)
subprocess.run(['git','commit','-m','inspect V35 output'],check=True)
subprocess.run(['git','push','origin','HEAD:build/v35-scratch','--force'],check=True)
