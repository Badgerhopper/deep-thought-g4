package com.deepthought.g4;
import android.graphics.*;
/** Reused paths and shaders; no mesh sorting or bitmap capture on the draw thread. */
final class WorldArt {
 final FreshwaterFish freshwater=new FreshwaterFish();final Paint p=new Paint(3);final Path path=new Path(),pixelPath=new Path();final Matrix fishMatrix=new Matrix();final float[] fishPose=new float[4],fishFrames=new float[24];final int[] order=new int[6];
 final Shader[] fishShaders=new Shader[3];Shader water;int width,height;float followX=.5f,followY=.5f;long lastFrame=-1;
 WorldArt(){
  int[][] colors={{0xffffd08c,0xffd67c43,0xff663c2c},{0xffb9edf1,0xff659cbd,0xff2a4c6e},{0xffe3c5ef,0xff9b78bd,0xff473951}};
  for(int i=0;i<3;i++)fishShaders[i]=new LinearGradient(-.3f,-.65f,.25f,.65f,colors[i],null,Shader.TileMode.CLAMP);
 }
 void color(int c){p.setShader(null);p.setColor(c);p.setStyle(Paint.Style.FILL);}
 void back(Canvas c,float w,float h,float fade,float tiltX,float tiltY,float t){
  if(width!=(int)w||height!=(int)h){width=(int)w;height=(int)h;water=new LinearGradient(0,0,0,h,new int[]{0xff0b2532,0xff071923,0xff071014},null,Shader.TileMode.CLAMP);}
  p.setShader(water);p.setAlpha((int)(fade*255));c.drawRect(0,0,w,h,p);p.setShader(null);p.setAlpha(255);
  for(int i=0;i<6;i++){float x=w*(.04f+i*.185f)+tiltX*w*.008f;path.reset();path.moveTo(x,h);path.cubicTo(x-h*.025f,h*.91f,x+h*.04f,h*.85f,x+h*.018f*(float)Math.sin(t*.5f+i),h*(.76f+(i%3)*.055f));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(h*.011f);p.setColor(((int)(fade*60)<<24)|0x447b70);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);}
 }
 void front(Canvas c,float w,float h,long now,AquariumLife tank,float tiltX,float tiltY){
  float fade=tank.fade(now),t=(now-tank.started)/1000f,feed=tank.feed(now);
  float touch=HandMotion.ease((5000-(now-tank.lastContact))/1700f)*HandMotion.ease((now-tank.touchAt)/650f);
  float eating=feed>=3&&feed<12?HandMotion.ease((feed-3)/1.5f)*HandMotion.ease((12-feed)/2):0;
  float dt=lastFrame<0?16:Math.max(1,Math.min(100,now-lastFrame));lastFrame=now;float ease=1-(float)Math.exp(-dt/450);followX+=(tank.touchX-followX)*ease;followY+=(tank.touchY-followY)*ease;float targetX=followX+(.48f-followX)*eating,targetY=followY+(.20f-followY)*eating;
  for(int i=0;i<6;i++){tank.pose(t,i,Math.max(touch*.65f,eating),targetX,targetY,fishPose);tank.play.fish(i,now,fishPose);System.arraycopy(fishPose,0,fishFrames,i*4,4);order[i]=i;}
  for(int i=1;i<6;i++){int id=order[i],j=i-1;while(j>=0&&fishFrames[order[j]*4+2]>fishFrames[id*4+2]){order[j+1]=order[j];j--;}order[j+1]=id;}
  freshwater.habitat(c,w,h,tank.familyStage,t,fade);
  for(int n=0;n<6;n++){int i=order[n];System.arraycopy(fishFrames,i*4,fishPose,0,4);
   float z=fishPose[2],size=h*(.030f+.045f*z),x=w*fishPose[0]+tiltX*w*.025f*z,y=h*fishPose[1]+tiltY*h*.022f*z;
   if(i<2)freshwater.angel(c,x,y,size,fishPose[3],t,fade,i);else if(i==2||i==3)freshwater.tetra(c,x,y,size*.78f,fishPose[3],t,fade);else if(i==4)freshwater.cory(c,x,y,size*.85f,fishPose[3],t,fade);else drawFish(c,x,y,size,fishPose[3],i%3,t,fade);
  }
  freshwater.offspring(c,w,h,tank.familyStage,t,fade);
  if(feed>=0&&feed<14){
   float reach=HandMotion.ease(feed/1.8f)*HandMotion.ease((11-feed)/2),jarX=w*.57f,jarY=h*(.43f-.27f*reach),pinchX=w*(.38f+.10f*reach+.008f*(float)Math.sin(feed*2)),pinchY=h*(.43f-.27f*reach);
   if(reach>0){tank.studioPreview.recordAction();color(0xffb5a074);p.setAlpha(Math.round(fade*255));c.drawRect(jarX-h*.044f,jarY-h*.052f,jarX+h*.044f,jarY+h*.052f,p);color(0xff6b8a82);p.setAlpha(Math.round(fade*255));c.drawRect(jarX-h*.050f,jarY-h*.066f,jarX+h*.050f,jarY-h*.048f,p);color(0xffe4d5a5);p.setAlpha(Math.round(fade*255));c.drawCircle(jarX,jarY,h*.012f,p);
    hand(c,jarX+h*.058f,jarY+h*.020f,h*.032f,fade*reach);hand(c,pinchX,pinchY+HandMotion.adjust(feed*4,0)*h*.1f,h*.030f,fade*reach);}
   for(int i=0;i<10;i++){float age=feed-3.2f-i*.17f;if(age>=0&&age<5){float yy=h*(.17f+age*.075f),xx=w*(.48f+(i%3-1)*.012f+.009f*(float)Math.sin(age+i));color(0xffd9bd83);p.setAlpha(Math.round(fade*240*HandMotion.ease((5-age)/1.5f)));c.drawOval(xx-h*.002f,yy-h*.003f,xx+h*.002f,yy+h*.003f,p);}}
  }
  playArt(c,w,h,now,tank);
  for(int i=0;i<5;i++){float age=(t*.045f+i*.19f)%1,x=w*(.10f+i*.19f)+tiltX*w*.02f;float y=h*(1-age);color(0x5588c1d0);p.setAlpha((int)(fade*55));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,h*.001f));c.drawCircle(x,y,h*(.003f+(i%2)*.002f),p);p.setStyle(Paint.Style.FILL);}
  if(now-tank.rippleAt<1200)ripple(c,w*tank.touchX,h*tank.touchY,h*.10f,(now-tank.rippleAt)/1200f,fade);
  p.setAlpha(255);p.setShader(null);
  if(tank.manual){color(0x779bb7bf);p.setStrokeWidth(h*.003f);c.drawLine(w-h*.075f,h*.035f,w-h*.035f,h*.075f,p);c.drawLine(w-h*.035f,h*.035f,w-h*.075f,h*.075f,p);}
 }
 void playArt(Canvas c,float w,float h,long now,AquariumLife tank){
  AquariumPlay play=tank.play;if(!play.active())return;float t=play.age(now),e=play.envelope(now)*tank.fade(now);
  if(play.kind==AquariumPlay.CURIOUS&&e>0)tank.studioPreview.recordAction();
  if(play.kind==AquariumPlay.TAP){
   float reach=HandMotion.ease(t/1.6f)*HandMotion.ease((8-t)/1.4f),x=w*(.5f+(play.targetX-.5f)*reach),y=h*(.68f+(play.targetY-.68f)*reach);
   float tap=HandMotion.ease((t-2.1f)/.12f)*HandMotion.ease((2.6f-t)/.2f)+HandMotion.ease((t-3.9f)/.12f)*HandMotion.ease((4.4f-t)/.2f);
   if(e>0)tank.studioPreview.recordAction();hand(c,x,y-h*.025f*tap,h*.036f,e);if(t>2.2f&&t<3.2f)ripple(c,w*play.targetX,h*play.targetY,h*.08f,(t-2.2f)/1.0f,e);
   if(t>4.0f&&t<5.0f)ripple(c,w*play.targetX,h*play.targetY,h*.08f,(t-4.0f)/1.0f,e);
  }else if(play.kind==AquariumPlay.CLEAN){
   float reach=HandMotion.ease(t/1.5f)*HandMotion.ease((10-t)/1.5f),sweep=HandMotion.ease((t-1.5f)/6.0f),x=w*(.32f+.36f*sweep),y=h*(.40f+.045f*(float)Math.sin(sweep*Math.PI*4)+.18f*(1-reach)),r=h*.065f;
   for(int i=0;i<3;i++){float gone=HandMotion.ease((t-(3.0f+i*1.3f))/.45f);color(0xff6c8a8c);p.setAlpha(Math.round(e*(1-gone)*100));c.drawOval(w*(.39f+i*.10f)-h*.009f,h*.39f-h*.005f,w*(.44f+i*.065f)+h*.009f,h*.39f+h*.005f,p);}
   if(reach>0){if(e>0)tank.studioPreview.recordAction();color(0xff728d91);p.setAlpha(Math.round(e*220));c.drawOval(x-r,y-r*.65f,x+r,y+r*.65f,p);color(0xffb3c9c8);p.setAlpha(Math.round(e*240));c.drawOval(x-r*.82f,y-r*.54f,x+r*.86f,y+r*.40f,p);
    color(0xff526e75);p.setAlpha(Math.round(e*120));p.setStrokeWidth(Math.max(1,h*.0015f));c.drawLine(x-r*.45f,y-r*.35f,x+r*.55f,y+r*.18f,p);
    hand(c,x-r*.55f+HandMotion.adjust(t*8,0)*h*.08f,y+r*.70f,h*.035f,e*reach);}
  }
  p.setAlpha(255);p.setShader(null);p.setStyle(Paint.Style.FILL);
 }
 // Only scene entry/exit changes opacity. Distance is conveyed by size and layering.
 void glass(Canvas c,float w,float h,float fade){
  // Glass reflections lie over the distant eyes but under the solid foreground fish.
  p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(0xffa5cbd3);p.setAlpha(Math.round(16*fade));
  path.reset();path.moveTo(w*.13f,0);path.lineTo(w*.20f,0);path.lineTo(w*.39f,h);path.lineTo(w*.32f,h);path.close();c.drawPath(path,p);
  p.setAlpha(Math.round(9*fade));path.reset();path.moveTo(w*.70f,0);path.lineTo(w*.72f,0);path.lineTo(w*.91f,h);path.lineTo(w*.89f,h);path.close();c.drawPath(path,p);p.setAlpha(255);
 }
 void drawFish(Canvas c,float x,float y,float size,float facing,int kind,float t,float fade){
  float turn=Math.max(-1,Math.min(1,facing)),side=(float)Math.sqrt(turn*turn+.025f),dir=turn/side;
  float breadth=.52f+.48f*Math.abs(turn),left=-breadth*(.88f-.18f*dir),right=breadth*(.88f+.18f*dir);
  int alpha=Math.max(0,Math.min(255,Math.round(fade*255)));
  int fin=kind==0?0xffb76a38:kind==1?0xff467f9e:0xff82619f;
  int edge=kind==0?0xff704225:kind==1?0xff274e66:0xff49385e;
  c.save();c.translate(x,y);fishMatrix.setScale(size,size);
  // Tail and dorsal fin sit behind the solid body.
  float tail=.14f*(float)Math.sin(t*5.5f+kind)*Math.abs(dir),root=-dir*breadth*.70f,tip=-dir*breadth*1.48f;
  color(fin);p.setAlpha(alpha);path.reset();path.moveTo(root,0);path.lineTo(tip,-.48f+tail);path.quadTo(tip*.82f,tail,tip,.48f+tail);path.close();fishPath(c);
  path.reset();path.moveTo(left*.65f,-.28f);path.quadTo(-dir*breadth*.25f,-.92f,right*.55f,-.35f);path.close();fishPath(c);
  // A broad head-on silhouette replaces the old near-zero horizontal scale.
  path.reset();path.moveTo(left,0);path.cubicTo(left*.78f,-.66f,right*.75f,-.62f,right,0);path.cubicTo(right*.75f,.62f,left*.78f,.66f,left,0);path.close();
  color(0xffffffff);p.setAlpha(alpha);fishShaders[kind].setLocalMatrix(fishMatrix);p.setShader(fishShaders[kind]);fishPath(c);fishShaders[kind].setLocalMatrix(null);
  color(edge);p.setAlpha(alpha);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,size*.04f));fishPath(c);p.setStyle(Paint.Style.FILL);
  // Opaque side fin, gill and eyes remain crisp over the companion's bright eyes.
  color(fin);p.setAlpha(alpha);float finX=-dir*breadth*.08f,finWave=.10f*(float)Math.sin(t*4+kind);
  path.reset();path.moveTo(finX,-.02f);path.quadTo(finX-dir*breadth*.52f,.17f+finWave,finX-dir*breadth*.25f,.33f);path.close();fishPath(c);
  color(edge);p.setAlpha(alpha);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,size*.035f));float gill=dir*breadth*.38f;
  path.reset();path.moveTo(gill,-.26f);path.quadTo(gill-dir*breadth*.14f,0,gill,.25f);fishPath(c);p.setStyle(Paint.Style.FILL);
  float headOn=1-Math.abs(dir),eyeX=dir*breadth*.67f+headOn*breadth*.38f;
  color(0xff10212a);p.setAlpha(alpha);c.drawCircle(eyeX*size,-.12f*size,.077f*size,p);
  if(headOn>.1f)c.drawCircle((dir*breadth*.67f-headOn*breadth*.38f)*size,-.12f*size,.077f*headOn*size,p);
  color(0xffe9f4ee);p.setAlpha(alpha);c.drawCircle((eyeX+.018f)*size,-.143f*size,.024f*size,p);
  c.restore();p.setShader(null);p.setStyle(Paint.Style.FILL);p.setAlpha(255);
 }
 // Android 6 caches paths before Canvas scaling. Transform geometry itself so masks are full resolution.
 void fishPath(Canvas c){path.transform(fishMatrix,pixelPath);c.drawPath(pixelPath,p);}
 void previewCaption(Canvas c,float w,float h,long now,AquariumPreview preview){
  if(!preview.caption(now))return;String caption="Preview: "+AquariumPreview.name(preview.last)+" - "+preview.phase(now);
  color(0xdd112530);c.drawRoundRect(w*.10f,h*.025f,w*.74f,h*.11f,h*.015f,h*.015f,p);
  color(0xffe0f4ef);p.setTextSize(Math.max(14,h*.030f));p.setTextAlign(Paint.Align.CENTER);c.drawText(caption,w*.42f,h*.079f,p);p.setTextAlign(Paint.Align.LEFT);p.setAlpha(255);
 }
 void hand(Canvas c,float x,float y,float r,float alpha){
  if(r<=0||alpha<=0)return;fishMatrix.setScale(r,r);fishShaders[1].setLocalMatrix(fishMatrix);p.setShader(fishShaders[1]);p.setStyle(Paint.Style.FILL);p.setAlpha(Math.round(255*alpha));c.save();c.translate(x,y);c.drawOval(-r,-r,r,r,p);c.restore();fishShaders[1].setLocalMatrix(null);p.setShader(null);p.setAlpha(255);
 }
 void ripple(Canvas c,float x,float y,float radius,float t,float alpha){if(t<0||t>=1)return;color(0xffb5e7e2);p.setAlpha((int)(80*(1-t)*alpha));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.5f);c.drawCircle(x,y,radius*t,p);p.setStyle(Paint.Style.FILL);p.setAlpha(255);}
 void rhythm(Canvas c,float w,float h,RhythmPlay game,long now){
  float pulse=HandMotion.ease((now-game.beatAt)/40f)*HandMotion.ease((300-(now-game.beatAt))/230f);
  for(int i=0;i<game.count;i++){float x=w*.5f+(i-(game.count-1)*.5f)*h*.055f;color(i<(game.mode==RhythmPlay.ECHO?game.index:game.mode==RhythmPlay.REPEAT?game.repeats:0)?0xffa6d8c8:0xff375860);c.drawCircle(x,h*.77f,h*.006f,p);}
  if(game.mode==RhythmPlay.ECHO){hand(c,w*.5f,h*(.68f+.045f*(1-pulse)),h*.025f,.9f);if(now-game.beatAt<350)ripple(c,w*.5f,h*.68f,h*.08f,(now-game.beatAt)/350f,1);}
 }
 void contact(Canvas c,float w,float h,TouchPlay touch,long now){
  if(touch.active()){float amount=HandMotion.ease((now-touch.start)/450f);float x=touch.x*h,y=touch.y*h;
   hand(c,x-h*.015f,y+h*(.17f-.145f*amount),h*.022f,amount*.85f);
   if(touch.pointers>1)hand(c,touch.secondX*h,touch.secondY*h+h*.025f,h*.022f,amount*.85f);
   ripple(c,x,y,h*.08f,((now-touch.start)%1500)/1500f,amount*.4f);
  }else if(now-touch.resultAt<900&&touch.result!=TouchPlay.MENU)ripple(c,touch.x*h,touch.y*h,h*.12f,(now-touch.resultAt)/900f,1);
 }
}
