package com.deepthought.g4;
import android.graphics.*;
/** Reused paths and shaders; no mesh sorting or bitmap capture on the draw thread. */
final class WorldArt {
 final Paint p=new Paint(3);final Path path=new Path();final float[] fishPose=new float[4],fishFrames=new float[24];final int[] order=new int[6];
 final Shader[] fishShaders=new Shader[3];Shader water;int width,height;float followX=.5f,followY=.5f;long lastFrame=-1;
 WorldArt(){
  int[][] colors={{0xffffd08c,0xffd67c43,0xff663c2c},{0xffb9edf1,0xff659cbd,0xff2a4c6e},{0xffe3c5ef,0xff9b78bd,0xff473951}};
  for(int i=0;i<3;i++)fishShaders[i]=new LinearGradient(-1,-.5f,1,.5f,colors[i],null,Shader.TileMode.CLAMP);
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
  float eating=feed>=1&&feed<9?HandMotion.ease((feed-1)/1.5f)*HandMotion.ease((9-feed)/2):0;
  float dt=lastFrame<0?16:Math.max(1,Math.min(100,now-lastFrame));lastFrame=now;float ease=1-(float)Math.exp(-dt/450);followX+=(tank.touchX-followX)*ease;followY+=(tank.touchY-followY)*ease;float targetX=followX+(.48f-followX)*eating,targetY=followY+(.20f-followY)*eating;
  for(int i=0;i<6;i++){AquariumLife.fish(t,i,Math.max(touch*.65f,eating),targetX,targetY,fishPose);System.arraycopy(fishPose,0,fishFrames,i*4,4);order[i]=i;}
  for(int i=1;i<6;i++){int id=order[i],j=i-1;while(j>=0&&fishFrames[order[j]*4+2]>fishFrames[id*4+2]){order[j+1]=order[j];j--;}order[j+1]=id;}
  for(int n=0;n<6;n++){int i=order[n];System.arraycopy(fishFrames,i*4,fishPose,0,4);
   float z=fishPose[2],size=h*(.018f+.045f*z),x=w*fishPose[0]+tiltX*w*.025f*z,y=h*fishPose[1]+tiltY*h*.022f*z;
   c.save();c.translate(x,y);float facing=fishPose[3];c.scale(size*(facing>=0?1:-1)*(.25f+.75f*Math.abs(facing)),size);
   p.setAlpha((int)(fade*(155+90*z)));p.setShader(fishShaders[i%3]);
   path.reset();path.moveTo(-.7f,0);path.cubicTo(-.4f,-.75f,.65f,-.58f,1.1f,0);path.cubicTo(.65f,.58f,-.4f,.75f,-.7f,0);c.drawPath(path,p);
   float tail=.18f*(float)Math.sin(t*(5+i*.3f)+i);
   path.reset();path.moveTo(-.58f,0);path.lineTo(-1.35f,-.55f+tail);path.quadTo(-1.08f,tail,-1.35f,.55f+tail);path.close();c.drawPath(path,p);
   p.setShader(null);p.setColor(0x55e3f1e4);p.setAlpha((int)(fade*70));path.reset();path.moveTo(.05f,-.05f);path.lineTo(-.35f,-.9f);path.lineTo(.45f,-.45f);path.close();c.drawPath(path,p);
   color(0xff12222c);p.setAlpha((int)(fade*230));c.drawCircle(.65f,-.11f,.075f,p);color(0xffd9eff2);p.setAlpha((int)(fade*170));c.drawCircle(.67f,-.13f,.025f,p);c.restore();
  }
  if(feed>=0&&feed<11){
   float reach=HandMotion.ease(feed/1.4f)*HandMotion.ease((7-feed)/1.8f),hx=w*(.48f+.035f*(float)Math.sin(feed*1.6f)),hy=h*(-.08f+.22f*reach);
   hand(c,hx,hy,h*.022f,fade);hand(c,hx+h*.065f,hy-h*.035f+HandMotion.adjust(feed*4,0)*h*.08f,h*.018f,fade);
   for(int i=0;i<10;i++){float age=feed-1.6f-i*.17f;if(age>=0&&age<5){float yy=h*(.13f+age*.075f),xx=w*(.48f+(i%3-1)*.013f+.013f*(float)Math.sin(age+i));color(0xffc6ac7a);p.setAlpha((int)(fade*220*HandMotion.ease((5-age)/1.5f)));c.drawOval(xx-h*.002f,yy-h*.003f,xx+h*.002f,yy+h*.003f,p);}}
  }
  for(int i=0;i<5;i++){float age=(t*.045f+i*.19f)%1,x=w*(.10f+i*.19f)+tiltX*w*.02f;float y=h*(1-age);color(0x5588c1d0);p.setAlpha((int)(fade*55));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,h*.001f));c.drawCircle(x,y,h*(.003f+(i%2)*.002f),p);p.setStyle(Paint.Style.FILL);}
  if(now-tank.rippleAt<1200)ripple(c,w*tank.touchX,h*tank.touchY,h*.10f,(now-tank.rippleAt)/1200f,fade);
  p.setAlpha(255);p.setShader(null);
  if(tank.manual){color(0x779bb7bf);p.setStrokeWidth(h*.003f);c.drawLine(w-h*.075f,h*.035f,w-h*.035f,h*.075f,p);c.drawLine(w-h*.035f,h*.035f,w-h*.075f,h*.075f,p);}
 }
 void hand(Canvas c,float x,float y,float r,float alpha){
  p.setShader(fishShaders[1]);p.setAlpha((int)(255*alpha));c.save();c.translate(x,y);c.scale(r,r);c.drawOval(-1,-1,1,1,p);c.restore();p.setShader(null);p.setAlpha(255);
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
