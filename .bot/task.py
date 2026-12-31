import pathlib, subprocess
root=pathlib.Path('.').resolve()
res=[]
cmd=['bash','-lc','mkdir -p /tmp/v35 && C=app/src/main/java/com/deepthought/g4 && javac --release 8 -d /tmp/v35 $C/Core.java $C/LifeEngine.java $C/SurpriseEngine.java $C/SurprisePose.java $C/HandMotion.java $C/EmotionStories.java $C/CameraBudget.java $C/DepthJourney.java $C/ObjectEncounter.java $C/LightAwareness.java $C/CompanionState.java $C/SoundPattern.java $C/EyeAct.java $C/AquariumPreview.java $C/AquariumPlay.java $C/AquariumFamily.java $C/AquariumLife.java $C/TouchPlay.java $C/MotionPlay.java $C/RhythmPlay.java $C/SoundMotif.java $C/FaceExpression.java $C/ArtificialLife.java $C/ScreenPose.java $C/CameraRecovery.java $C/Personality.java $C/LivingStories.java $C/CharacterBeat.java tests/com/deepthought/g4/V35UpdateRegression.java && java -cp /tmp/v35 com.deepthought.g4.V35UpdateRegression']
r=subprocess.run(cmd,capture_output=True,text=True)
res.append('exit %d\nSTDOUT:\n%s\nSTDERR:\n%s'%(r.returncode,r.stdout,r.stderr))
ins=root/'.bot/inspect';ins.mkdir(parents=True,exist_ok=True)
(ins/'v35_out.txt').write_text('\n'.join(res),encoding='utf-8')
subprocess.run(['git','config','user.email','actions@github.com'],check=True)
subprocess.run(['git','config','user.name','github-actions'],check=True)
subprocess.run(['git','add','-f','.bot/inspect/v35_out.txt'],check=True)
subprocess.run(['git','commit','-m','inspect V35 test output'],check=True)
subprocess.run(['git','push','origin','HEAD:build/v35-scratch','--force'],check=True)
