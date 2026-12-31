import pathlib, subprocess
root=pathlib.Path('.').resolve()
p=root/'tests/com/deepthought/g4/V35UpdateRegression.java'
s=p.read_text(encoding='utf-8')
old='if(i%3600==0){if(memBase<0)memBase=sim.life.memory.size();check(sim.life.memory.size()<400&&sim.life.memory.size()<=memBase+80,"saved state stays bounded over days ("+sim.life.memory.size()+" vs "+memBase+")");}}'
new='if(i==8*3600)memBase=sim.life.memory.size();if(i%3600==0)check(sim.life.memory.size()<400&&(memBase<0||sim.life.memory.size()<=memBase+40),"saved state stays bounded over days ("+sim.life.memory.size()+" vs "+memBase+")");}'
assert old in s
s=s.replace(old,new)
old2='check(sim.life.memory.size()<400&&sim.life.memory.size()<=memBase+80,"extended run keeps bounded memory ("+sim.life.memory.size()+" vs "+memBase+")");'
new2='check(sim.life.memory.size()<400&&sim.life.memory.size()<=memBase+40,"extended run keeps bounded memory ("+sim.life.memory.size()+" vs "+memBase+")");'
assert old2 in s
p.write_text(s.replace(old2,new2),encoding='utf-8')
cmd=['bash','-lc','mkdir -p /tmp/v35 && C=app/src/main/java/com/deepthought/g4 && javac --release 8 -d /tmp/v35 $C/Core.java $C/LifeEngine.java $C/SurpriseEngine.java $C/SurprisePose.java $C/HandMotion.java $C/EmotionStories.java $C/CameraBudget.java $C/DepthJourney.java $C/ObjectEncounter.java $C/LightAwareness.java $C/CompanionState.java $C/SoundPattern.java $C/EyeAct.java $C/AquariumPreview.java $C/AquariumPlay.java $C/AquariumFamily.java $C/AquariumLife.java $C/TouchPlay.java $C/MotionPlay.java $C/RhythmPlay.java $C/SoundMotif.java $C/FaceExpression.java $C/ArtificialLife.java $C/ScreenPose.java $C/CameraRecovery.java $C/Personality.java $C/LivingStories.java $C/CharacterBeat.java $C/LittleWorld.java $C/BeatAwareness.java tests/com/deepthought/g4/V35UpdateRegression.java && java -cp /tmp/v35 com.deepthought.g4.V35UpdateRegression']
r=subprocess.run(cmd,capture_output=True,text=True)
blink='\n'.join('%d: %s'%(i+1,l) for i,l in enumerate((root/'app/src/main/java/com/deepthought/g4/MainActivity.java').read_text(encoding='utf-8').split('\n')) if 'blink' in l.lower() or 'Blink' in l)
ins=root/'.bot/inspect';ins.mkdir(parents=True,exist_ok=True)
(ins/'v35_out.txt').write_text('exit %d\nSTDOUT:\n%s\nSTDERR:\n%s\nBLINK:\n%s'%(r.returncode,r.stdout,r.stderr,blink))
subprocess.run(['git','config','user.email','actions@github.com'],check=True)
subprocess.run(['git','config','user.name','github-actions'],check=True)
subprocess.run(['git','add','tests/com/deepthought/g4/V35UpdateRegression.java'],check=True)
subprocess.run(['git','commit','-m','V35: measure memory accumulation after first day'],check=True)
subprocess.run(['git','push','origin','HEAD:build/v35-consolidated'],check=True)
subprocess.run(['git','add','-f','.bot/inspect/v35_out.txt'],check=True)
subprocess.run(['git','commit','-m','inspect V35 output'],check=True)
subprocess.run(['git','push','origin','HEAD:build/v35-scratch','--force'],check=True)
