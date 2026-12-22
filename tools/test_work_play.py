#!/usr/bin/env python3
"""Work responses against strict Canvas contracts; not real-camera/microphone or Android GPU validation."""
from pathlib import Path
import ast,subprocess,tempfile
root=Path(__file__).resolve().parents[1]
tree=ast.parse((root/'tools/test_interactive_world.py').read_text())
stubs=next(ast.literal_eval(n.value) for n in tree.body if isinstance(n,ast.Assign) and any(isinstance(t,ast.Name) and t.id=='stubs' for t in n.targets))
stubs['Matrix']=stubs['Matrix'].replace('public void setScale', 'public void setValues(float[] v){Canvas.valid(v);}public void setScale')
harness=r'''package com.deepthought.g4;
import android.graphics.*;
public class WorkDrawingRegression {
 public static void main(String[] args){Canvas c=new Canvas();LittleWorldArt hands=new LittleWorldArt();WorkPlayArt art=new WorkPlayArt();LifeEngine life=new LifeEngine(0,new java.util.Random(1),"");int frames=0;
  for(int width:new int[]{960,1280,1920})for(int kind=1;kind<=3;kind++)for(int variant=0;variant<4;variant++)for(boolean showHands:new boolean[]{false,true}){
   WorkPlay play=new WorkPlay(0,new java.util.Random(1));play.kind=kind;play.variant=variant;play.hands=showHands;play.side=variant%2==0?-1:1;play.start=0;play.line=kind==1?"":WorkPlay.LINES[variant];EyeAct eye=new EyeAct();
   for(long now=0;now<play.duration()*1000;now+=90){eye.update(-1,0,1);play.pose(eye,now);art.draw(c,width,width*9/16,play,hands,now);if(!Float.isFinite(eye.dx)||!Float.isFinite(eye.dy)||eye.left<=0||eye.right<=0||play.distance(now)<=0||play.distance(now)>1.5f||c.stack!=0||art.p.alpha!=255||hands.p.alpha!=255)throw new AssertionError("work scene drawing state "+kind);frames++;}
  }
  if(Shader.created!=2)throw new AssertionError("work replies allocated shaders per frame");
  System.out.println("PASS "+frames+" work-response frames: wave variants, independent typing hands, thought bubbles, eye-only busy acknowledgement, reused shading and balanced draw state (not pixel rendering)");
 }
}'''
main=(root/'app/src/main/java/com/deepthought/g4/MainActivity.java').read_text()
for text in ['waveMotion.sample(pixels,dw,dh','!enrolling&&n==1&&r!=null&&identity.equals("Owner")','gen!=generation||angle!=rotation||now-stamp>1200','workPlay.tick(brain,now,wallTime','workPlay.choose(brain,now,wallTime,!busy&&!littleWorld.returnPending,deskOwner)','workArt.draw(c,w,h,workPlay,littleArt,now)','face.workPlay.hearClicks(now)','workPlay.pose(act,now)','workPlay.cancel();faceExpression.cancelPreview()','i==58||i==59']:
 assert text in main,text
sound=(root/'app/src/main/java/com/deepthought/g4/SoundAwareness.java').read_text()
assert 'gate.allowed()' in sound and 'desk.samples(samples,count,now,baseline' in sound and 'listener.sound(3)' in sound
wave_handler=main.split('void answerWave(')[1].split('\n }')[0]
assert 'stopWorld()' not in wave_handler and 'face.quirk==0&&!face.littleWorld.busy()' in wave_handler, 'wave must not cancel hobby progress'
with tempfile.TemporaryDirectory() as directory:
 work=Path(directory);g=work/'android/graphics';g.mkdir(parents=True);files=[]
 for name,body in stubs.items():
  path=g/(name+'.java');path.write_text('package android.graphics;\n'+body);files.append(str(path))
 test=work/'WorkDrawingRegression.java';test.write_text(harness)
 sources=root/'app/src/main/java/com/deepthought/g4'
 names=['WorkPlayArt','WorkPlay','LittleWorldArt','LittleWorld','BeatAwareness','LifeEngine','EyeAct','EmotionStories','Core']
 subprocess.run(['javac','--release','8','-d',str(work),*files,str(test),*[str(sources/(n+'.java')) for n in names]],check=True)
 subprocess.run(['java','-cp',str(work),'com.deepthought.g4.WorkDrawingRegression'],check=True)
