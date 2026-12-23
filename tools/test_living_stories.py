#!/usr/bin/env python3
"""Strict drawing contracts and integration checks, not G4 GPU/camera validation."""
from pathlib import Path
import ast,subprocess,tempfile
root=Path(__file__).resolve().parents[1]
tree=ast.parse((root/'tools/test_interactive_world.py').read_text())
stubs=next(ast.literal_eval(n.value) for n in tree.body if isinstance(n,ast.Assign) and any(isinstance(t,ast.Name) and t.id=='stubs' for t in n.targets))
stubs['Matrix']=stubs['Matrix'].replace('public void setScale','public void setValues(float[] v){Canvas.valid(v);}public void setScale')
stubs['Canvas']=stubs['Canvas'].replace('public void translate', 'public void rotate(float a){valid(a);}public void translate')
harness=r'''package com.deepthought.g4;
import android.graphics.*;
public class StoryDrawingRegression {
 public static void main(String[] args){Canvas c=new Canvas();LittleWorldArt hands=new LittleWorldArt();LivingStoryArt art=new LivingStoryArt();LifeEngine life=new LifeEngine(0,new java.util.Random(1),"");life.put("story.towerTouched",1);life.put("story.paperAttempts",1);life.put("story.finds",1);int frames=0;
  for(int width:new int[]{960,1280,1920})for(int kind:LivingStories.POOL)for(int variant=0;variant<3;variant++)for(int stage=0;stage<6;stage++){
   LivingStories s=new LivingStories(0,new java.util.Random(1));s.id=kind;s.variant=s.outcome=variant;s.stage=stage;s.item=kind==LivingStories.JOKE?(variant==0?LivingStories.PAPER:LivingStories.CAUGHT):variant;s.start=0;s.noticeAge=variant==1?7:-1;s.responded=variant==1;s.preview=variant==2;EyeAct eye=new EyeAct();
   for(long now=0;now<LivingStories.duration(kind)*1000;now+=150){s.pose(eye,now);art.background(c,width,width*9/16,s,life,now,hands,!s.active());art.front(c,width,width*9/16,s,now,hands);if(!Float.isFinite(eye.dx)||eye.left<=0||eye.right<=0||c.stack!=0||art.p.alpha!=255||hands.p.alpha!=255||hands.opacity!=1)throw new AssertionError("story drawing state "+kind);frames++;}
  }
  LivingStories idle=new LivingStories(0,new java.util.Random(1));art.background(c,960,540,idle,life,1000,hands,true);
  if(Shader.created!=2)throw new AssertionError("stories allocated shaders per frame");
  System.out.println("PASS "+frames+" story frames: six story families, three endings, six construction stages, attention, shared jokes and balanced reusable drawing state (not pixel rendering)");
 }
}'''
main=(root/'app/src/main/java/com/deepthought/g4/MainActivity.java').read_text()
for text in ['stories.observe(known,tx,now','stories.tick(brain,now,wallTime','stories.choose(brain,now,wallTime,busy,known)','stories.pose(act,now)','stories.distance(now)','storyArt.front(c,w,h,stories,now,littleArt)','storyArt.background(c,w,h,stories,brain,now,littleArt','face.stories.respond(face.brain','stories.respond(brain,now,System.currentTimeMillis())','stories.cancel("Interrupted; saved props remain")','i>=60&&i<=65','face.stories.summary']:
 assert text in main,text
assert 'identity.equals("Owner")&&seen>0&&now-seen<1800){stories.respond' in main
assert main.index('BuddyWorld.stageEyes(act,storyArt.stage)')<main.index('if(workPlay.active())workPlay.pose'), 'wave overlay must remain visible'
art=(root/'app/src/main/java/com/deepthought/g4/LivingStoryArt.java').read_text()
assert 'float...' not in art and 'new Bitmap' not in art and 'new LinearGradient' not in art, 'no per-frame point buffers, offscreen images or shaders'
with tempfile.TemporaryDirectory() as directory:
 work=Path(directory);g=work/'android/graphics';g.mkdir(parents=True);files=[]
 for name,body in stubs.items():
  path=g/(name+'.java');path.write_text('package android.graphics;\n'+body);files.append(str(path))
 test=work/'StoryDrawingRegression.java';test.write_text(harness)
 sources=root/'app/src/main/java/com/deepthought/g4'
 names=['WorldStage','LivingStoryArt','LivingStories','LittleWorldArt','LittleWorld','BeatAwareness','LifeEngine','EyeAct','EmotionStories','Core']
 subprocess.run(['javac','--release','8','-d',str(work),*files,str(test),*[str(sources/(n+'.java')) for n in names]],check=True)
 subprocess.run(['java','-cp',str(work),'com.deepthought.g4.StoryDrawingRegression'],check=True)
