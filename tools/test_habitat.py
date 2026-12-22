#!/usr/bin/env python3
"""Perspective, plane continuity, empty idle foreground and native draw contracts."""
from pathlib import Path
import ast,subprocess,tempfile
root=Path(__file__).resolve().parents[1]
tree=ast.parse((root/'tools/test_interactive_world.py').read_text())
stubs=next(ast.literal_eval(n.value) for n in tree.body if isinstance(n,ast.Assign) and any(isinstance(t,ast.Name) and t.id=='stubs' for t in n.targets))
stubs['Matrix']=stubs['Matrix'].replace('public void setScale','public void setValues(float[] v){Canvas.valid(v);}public void setScale')
stubs['Canvas']=stubs['Canvas'].replace('public void translate','public void rotate(float a){valid(a);}public void translate')
harness=r'''package com.deepthought.g4;
import android.graphics.*;
public class HabitatDrawingRegression {
 public static void main(String[] args){Canvas c=new Canvas();LittleWorldArt painter=new LittleWorldArt();LivingStoryArt story=new LivingStoryArt();HabitatArt art=new HabitatArt();LifeEngine l=new LifeEngine(0,new java.util.Random(1),"");int frames=0;
  LivingStories s=new LivingStories(0,new java.util.Random(1));l.put("story.towerTouched",1);l.put("story.paperAttempts",8);l.put("story.finds",8);int before=c.draws;story.background(c,960,540,s,l,0,painter,true);if(c.draws!=before)throw new AssertionError("saved props reappeared while idle");
  for(int width:new int[]{960,1280,1920})for(int mode=134;mode<=138;mode++){BuddyWorld b=new BuddyWorld(0,new java.util.Random(1));b.start(l,mode,0,1800000000000L,true);for(long n=0;n<=BuddyWorld.duration(mode)*1000;n+=75){b.tick(l,n,1800000000000L+n,true,false);art.back(c,width,width*9/16,b.x,b.z,b.mode==BuddyWorld.TEND?LittleWorld.hold(b.age(n),4,13):0,true,n,painter);art.hands(c,width,width*9/16,b,n,painter);if(c.stack!=0||art.p.alpha!=255||painter.p.alpha!=255)throw new AssertionError("habitat drawing state");frames++;}}
  for(int variant=0;variant<3;variant++){s.start(l,LivingStories.PAPER,0,1800000000000L,true);s.outcome=variant;float x=0,y=0,z=0;for(long n=11000;n<=21000;n+=10){story.flight(s,n);if(story.flyX<0||story.flyX>1||story.flyY<0||story.flyY>1||story.flyZ<=0||story.flyZ>1.1f)throw new AssertionError("plane outside world");if(n>11000&&(Math.abs(story.flyX-x)>.025f||Math.abs(story.flyY-y)>.025f||Math.abs(story.flyZ-z)>.025f))throw new AssertionError("plane teleported between layers");x=story.flyX;y=story.flyY;z=story.flyZ;}}
  if(Shader.created!=2)throw new AssertionError("habitat allocated shaders");System.out.println("PASS "+frames+" habitat frames, continuous plane paths, no parked footer props and reused drawing state (not Android GPU validation)");
 }
}'''
main=(root/'app/src/main/java/com/deepthought/g4/MainActivity.java').read_text()
for text in ['livingHabitat21','habitat.tick(brain,now,wallTime','habitat.choose(brain,now,wallTime,busy,known)','busy||homeMode,known','BuddyWorld.stageEyes(act,storyArt.stage)','if(stories.active()||habitat.active())depth=desired','habitatArt.back(c,w,h','habitatArt.hands(c,w,h','face.habitat.signal(now)','i>=66&&i<=70']:
 assert text in main,text
with tempfile.TemporaryDirectory() as directory:
 work=Path(directory);g=work/'android/graphics';g.mkdir(parents=True);files=[]
 for name,body in stubs.items():
  path=g/(name+'.java');path.write_text('package android.graphics;\n'+body);files.append(str(path))
 test=work/'HabitatDrawingRegression.java';test.write_text(harness)
 sources=root/'app/src/main/java/com/deepthought/g4'
 names=['HabitatArt','BuddyWorld','WorldStage','LivingStoryArt','LivingStories','LittleWorldArt','LittleWorld','BeatAwareness','LifeEngine','EyeAct','EmotionStories','Core']
 subprocess.run(['javac','--release','8','-d',str(work),*files,str(test),*[str(sources/(n+'.java')) for n in names]],check=True)
 subprocess.run(['java','-cp',str(work),'com.deepthought.g4.HabitatDrawingRegression'],check=True)
