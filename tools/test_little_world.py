#!/usr/bin/env python3
"""Real scene drawing against strict Canvas contracts; no assertion of Android GPU appearance."""
import ast,subprocess,tempfile
from pathlib import Path
root=Path(__file__).resolve().parents[1]
tree=ast.parse((root/'tools/test_interactive_world.py').read_text())
stubs=next(ast.literal_eval(n.value) for n in tree.body if isinstance(n,ast.Assign) and any(isinstance(t,ast.Name) and t.id=='stubs' for t in n.targets))
stubs['Matrix']=stubs['Matrix'].replace('public void setScale', 'public void setValues(float[] v){Canvas.valid(v);if(v.length!=9)throw new AssertionError("matrix");}public void setScale')
harness=r'''package com.deepthought.g4;
import android.graphics.*;
public class LittleWorldDrawingRegression {
 public static void main(String[] args){LittleWorldArt art=new LittleWorldArt();Canvas canvas=new Canvas();LifeEngine life=new LifeEngine(0,new java.util.Random(1),"");int frames=0;
 for(int width:new int[]{960,1280,1920})for(int id=111;id<=124;id++)for(int stage=0;stage<6;stage++){
  LittleWorld world=new LittleWorld(0,new java.util.Random(1));life.put("world.stage",stage);world.request(id,true,0);world.tick(life,0,0,true,false);world.tick(life,500,0,true,false);
  for(int ms=0;ms<LittleWorld.duration(id)*1000;ms+=90){art.back(canvas,width,width*9/16,world,500+ms);art.front(canvas,width,width*9/16,world,500+ms);if(canvas.stack!=0||art.p.shader!=null||art.p.style!=Paint.Style.FILL||art.p.alpha!=255)throw new AssertionError("canvas state "+id);frames++;}
  if(world.actionFrames<100)throw new AssertionError("no action frames "+id);
 }
 int shaders=Shader.created;for(int i=0;i<8;i++)art.token(canvas,300,200,45,i);if(Shader.created!=shaders||shaders!=2)throw new AssertionError("per-frame shader allocations");
 System.out.println("PASS "+frames+" little-world drawing frames at three resolutions, six construction stages, native-size paths, eight keepsakes, reusable shaders and balanced canvas (not phone pixel validation)");
 }}'''
main=(root/'app/src/main/java/com/deepthought/g4/MainActivity.java').read_text()
for text in ['LittleWorld.studioKind(i)','face.startLittleWorld(worldPreview,true)','littleWorld.tick(brain,now,wallTime','littleWorld.choose(brain,now,wallTime,busy,known)','littleArt.front(c,w,h,littleWorld,now)','littleWorld.catchEye(hit,now)','!littleWorld.busy()']:
 assert text in main,text
for text in ['glassInvitation.tap(downX/h,downY/h,now,glassTapEligible)','if(kind!=TouchPlay.TAP)glassInvitation.cancel()','hit=true;glassInvitation.cancel()','fingers==0&&glassInvitation.singleDue(now)','face.showSomething()','face.aquarium.feedingStatus(']:
 assert text in main,text
assert main.index('if(aquarium.shouldVisit(')<main.index('int worldChoice='), 'feeding should take the first idle opportunity'

with tempfile.TemporaryDirectory() as directory:
 work=Path(directory);graphics=work/'android/graphics';graphics.mkdir(parents=True);files=[]
 for name,body in stubs.items():
  path=graphics/(name+'.java');path.write_text('package android.graphics;\n'+body);files.append(str(path))
 test=work/'LittleWorldDrawingRegression.java';test.write_text(harness)
 names=['LittleWorldArt','LittleWorld','BeatAwareness','EyeAct','EmotionStories','Core','LifeEngine']
 sources=root/'app/src/main/java/com/deepthought/g4'
 subprocess.run(['javac','--release','8','-d',str(work),*files,str(test),*[str(sources/(name+'.java')) for name in names]],check=True)
 subprocess.run(['java','-cp',str(work),'com.deepthought.g4.LittleWorldDrawingRegression'],check=True)
