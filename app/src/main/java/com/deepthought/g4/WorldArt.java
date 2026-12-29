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
 int a255(float value){return Math.max(0,Math.min(255,Math.round(value)));}
 void tint(int rgb,int alpha){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor((alpha<<24)|(rgb&0xffffff));}
 void weedInto(Path stems,Path leaves,float w,float h,float x,float baseY,float height,float lean,float sway,float t,int seed){
  stems.moveTo(x,baseY);stems.cubicTo(x+lean*.15f,baseY-height*.38f,x+lean*.55f+sway*.35f,baseY-height*.72f,x+lean+sway,baseY-height);
  for(int i=0;i<4;i++){
   float f=.30f+i*.18f,flut=(float)Math.sin(t*1.1f+seed+i*1.7f);
   float lx=x+lean*f*f+.86f*sway*f*f,ly=baseY-height*f,side=((i+seed)&1)==0?1:-1,len=height*(.22f-.028f*i)*(1+.08f*flut),wid=Math.max(h*.004f,len*.25f);
   leaves.moveTo(lx,ly);leaves.quadTo(lx+side*len*.55f,ly-len*.50f-flut*wid*.4f,lx+side*len,ly-len*.72f-flut*wid);leaves.quadTo(lx+side*len*.42f,ly-len*.26f,lx,ly);leaves.close();
  }
 }
 void back(Canvas c,float w,float h,float fade,float tiltX,float tiltY,float t){
  if(width!=(int)w||height!=(int)h){width=(int)w;height=(int)h;water=new LinearGradient(0,0,0,h,new int[]{0xff11475e,0xff0a3044,0xff071d29,0xff050f16},null,Shader.TileMode.CLAMP);}
  p.setShader(water);p.setAlpha(a255(fade*255));c.drawRect(0,0,w,h,p);p.setShader(null);
  // Soft moving surface bands near the top.
  for(int i=0;i<2;i++){float sx=w*(.27f+i*.36f+.08f*(float)Math.sin(t*.13f+i*2.1f))+tiltX*w*.01f;tint(0x9fe2f2,a255(fade*(11-i*2)));c.drawOval(sx-w*.20f,h*(.012f+i*.014f),sx+w*.20f,h*(.034f+i*.018f),p);}
  // Broad light shafts bend gently in the water.
  path.reset();for(int i=0;i<4;i++){float top=w*(.12f+i*.235f)+tiltX*w*.012f,sway=w*.045f*(float)Math.sin(t*.11f+i*1.7f),shaft=w*(.045f+i*.008f),endY=h*(.72f+.05f*(i%2));path.moveTo(top,0);path.lineTo(top+shaft,0);path.lineTo(top+sway+shaft*2.6f,endY);path.lineTo(top+sway+shaft*.6f,endY);path.close();}tint(0x8fd9ee,a255(fade*9));c.drawPath(path,p);
  // A distant rock shelf sits behind the plants.
  path.reset();path.moveTo(w*.50f,h*.905f);path.cubicTo(w*.58f,h*.74f,w*.70f,h*.70f,w*.80f,h*.77f);path.cubicTo(w*.87f,h*.82f,w*.92f,h*.86f,w*.97f,h*.905f);path.close();tint(0x0c2932,a255(fade*150));c.drawPath(path,p);
    // Back row of soft plants, then a brighter middle row. Each row is two path draws.
  path.reset();pixelPath.reset();
  for(int i=0;i<5;i++){float x=w*(.07f+i*.215f),height=h*(.34f+.045f*(i%3)),lean=w*.035f*(float)Math.sin(i*2.2f+.5f),sway=w*.028f*(float)Math.sin(t*.55f+i*1.3f);weedInto(path,pixelPath,w,h,x,h*.905f,height,lean,sway,t,i);}
  tint(0x2a6b66,a255(fade*70));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,h*.008f));c.drawPath(path,p);p.setStyle(Paint.Style.FILL);tint(0x2a6b66,a255(fade*62));c.drawPath(pixelPath,p);
  path.reset();pixelPath.reset();
  for(int i=0;i<4;i++){float x=w*(.16f+i*.235f),height=h*(.26f+.05f*(i%2)),lean=w*.03f*(float)Math.sin(i*1.9f+1.2f),sway=w*.03f*(float)Math.sin(t*.62f+i*1.7f+.63f);weedInto(path,pixelPath,w,h,x,h*.915f,height,lean,sway,t,i+5);}
  tint(0x3d8a70,a255(fade*120));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,h*.007f));c.drawPath(path,p);p.setStyle(Paint.Style.FILL);tint(0x3d8a70,a255(fade*106));c.drawPath(pixelPath,p);
// Sandy bed with a lit rim and soft shade.
  path.reset();path.moveTo(0,h);path.lineTo(0,h*.912f);path.cubicTo(w*.18f,h*.884f,w*.34f,h*.906f,w*.52f,h*.918f);path.cubicTo(w*.70f,h*.928f,w*.86f,h*.886f,w,h*.902f);path.lineTo(w,h);path.close();tint(0x273b3c,a255(fade*242));c.drawPath(path,p);
  path.reset();path.moveTo(0,h*.912f);path.cubicTo(w*.18f,h*.884f,w*.34f,h*.906f,w*.52f,h*.918f);path.cubicTo(w*.70f,h*.928f,w*.86f,h*.886f,w,h*.902f);tint(0x7d9b88,a255(fade*72));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,h*.0035f));c.drawPath(path,p);p.setStyle(Paint.Style.FILL);
  tint(0x16272b,a255(fade*120));c.drawOval(-w*.10f,h*.955f,w*.60f,h*1.08f,p);c.drawOval(w*.42f,h*.965f,w*1.12f,h*1.09f,p);
  // Caustic glints drift across the sand.
  for(int i=0;i<3;i++){float cx=w*(.14f+i*.31f+.03f*(float)Math.sin(t*.27f+i*2.2f));tint(0xbfe9ef,a255(fade*(9+(i%2)*4)));c.drawOval(cx,h*.896f+h*.014f*(i%2),cx+w*.11f,h*.905f+h*.014f*(i%2),p);}
  // Two smooth river stones resting on the sand.
  tint(0x1d343c,a255(fade*236));c.drawOval(w*.06f,h*.838f,w*.205f,h*.918f,p);tint(0x3f6069,a255(fade*80));c.drawOval(w*.075f,h*.846f,w*.165f,h*.884f,p);
  tint(0x213b42,a255(fade*236));c.drawOval(w*.80f,h*.850f,w*.955f,h*.925f,p);tint(0x456972,a255(fade*75));c.drawOval(w*.815f,h*.858f,w*.905f,h*.892f,p);
  // Scattered pebbles.
  for(int i=0;i<6;i++){float px=w*(.08f+i*.155f+.016f*(float)Math.sin(i*2.7f+1f)),py=h*(.918f+.024f*(i%3)*.33f+.012f*(float)Math.sin(i*1.9f)+.012f*(i%2)),rx=h*(.0058f+.0024f*(i%3)),ry=rx*(.55f+.1f*(i%2));tint(i%2==0?0x7e978d:0x5a7570,a255(fade*(50+12*(i%3))));c.drawOval(px-rx,py-ry,px+rx,py+ry,p);}
  // Soft dark edges frame the glass.
  tint(0x020a0e,a255(fade*12));c.drawRect(0,0,w*.045f,h,p);c.drawRect(w*.955f,0,w,h,p);
  p.setAlpha(255);p.setShader(null);p.setStyle(Paint.Style.FILL);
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
   if(i==4){float low=Math.max(0,Math.min(1,(fishPose[1]-.62f)/.20f));tint(0x02080b,a255(fade*42*low));c.drawOval(x-h*.052f,h*.900f-h*.007f,x+h*.052f,h*.900f+h*.007f,p);}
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
  // Rising bubbles with a bright glint.
  for(int i=0;i<5;i++){float rise=(t*(.041f+.013f*(i%3))+i*.21f)%1f;if(rise<0)rise+=1;float bx=w*(.09f+i*.20f)+tiltX*w*.018f+w*.011f*(float)Math.sin(rise*12f+i*1.9f+t*.6f),by=h*(.985f-rise*.90f),br=h*(.0036f+.0015f*(i%3));
   int base=a255(fade*(62+18*(float)Math.sin(i*2.1f+t*.5f)));
   tint(0xa8dcea,base);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,h*.0011f));c.drawCircle(bx,by,br,p);
   p.setStyle(Paint.Style.FILL);tint(0xe4f7fb,a255(fade*(95+20*(i%2))));c.drawCircle(bx-br*.34f,by-br*.34f,br*.32f,p);
  }
  // Slow drifting specks.
  for(int i=0;i<6;i++){float fx=w*((i*.167f+t*.009f*(1+(i%3)*.35f))%1f),fy=h*(.14f+.74f*(.5f+.5f*(float)Math.sin(t*.09f+i*1.31f)));tint(0xc4e9f1,a255(fade*(22+9*(float)Math.sin(t*.5f+i*1.9f))));c.drawCircle(fx+tiltX*w*.012f,fy,h*(.0013f+.0005f*(i%2)),p);
  }
  if(now-tank.rippleAt<1200)ripple(c,w*tank.touchX,h*tank.touchY,h*.10f,(now-tank.rippleAt)/1200f,fade);
  p.setAlpha(255);p.setShader(null);p.setStyle(Paint.Style.FILL);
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
  int glow=kind==0?0xfff0b16a:kind==1?0xff8fd9f2:0xffd2a8f2;
  c.save();c.translate(x,y);fishMatrix.setScale(size,size);
  float tail=.16f*(float)Math.sin(t*5.5f+kind)*Math.abs(dir),root=-dir*breadth*.68f,tip=-dir*breadth*1.50f,flutter=.10f*(float)Math.sin(t*4.4f+kind);
  // Forked tail and swept fins stay behind the body.
  color(fin);p.setAlpha(Math.round(alpha*.86f));path.reset();path.moveTo(root,-.05f);path.quadTo(tip*.72f,-.30f+tail,tip,-.52f+tail);path.quadTo(tip*.84f,tail*.3f,tip,.50f+tail);path.quadTo(tip*.72f,.26f+tail,root,.05f);path.close();fishPath(c);
  color(edge);p.setAlpha(Math.round(alpha*.9f));path.reset();path.moveTo(left*.62f,-.28f);path.quadTo(-dir*breadth*.20f,-.98f+flutter,right*.58f+dir*flutter,-.34f);path.quadTo(0,-.42f,left*.62f,-.28f);path.close();fishPath(c);
  path.reset();path.moveTo(-dir*breadth*.10f,.32f);path.quadTo(-dir*breadth*.35f,.72f+flutter,-dir*breadth*.58f,.86f+flutter);path.quadTo(-dir*breadth*.18f,.62f,right*.30f,.34f);path.close();fishPath(c);
  // Body (shader fill at full fade alpha).
  color(0xffffffff);p.setAlpha(alpha);path.reset();path.moveTo(left,0);path.cubicTo(left*.78f,-.68f,right*.75f,-.64f,right,0);path.cubicTo(right*.75f,.62f,left*.78f,.68f,left,0);path.close();fishShaders[kind].setLocalMatrix(fishMatrix);p.setShader(fishShaders[kind]);fishPath(c);fishShaders[kind].setLocalMatrix(null);
  // Sheen along the back, then crisp edge.
  color(glow);p.setAlpha(Math.round(alpha*.42f));path.reset();path.moveTo(left*.80f,-.10f);path.cubicTo(left*.52f,-.52f,right*.58f,-.52f,right*.86f,-.10f);path.cubicTo(right*.55f,-.30f,left*.45f,-.30f,left*.80f,-.10f);path.close();fishPath(c);
  color(edge);p.setAlpha(alpha);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,size*.04f));path.reset();path.moveTo(left,0);path.cubicTo(left*.78f,-.68f,right*.75f,-.64f,right,0);path.cubicTo(right*.75f,.62f,left*.78f,.68f,left,0);path.close();fishPath(c);p.setStyle(Paint.Style.FILL);
  // Opaque gill line and fins over the companion's bright eyes.
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,size*.035f));float gill=dir*breadth*.38f;
  path.reset();path.moveTo(gill,-.26f);path.quadTo(gill-dir*breadth*.14f,0,gill,.25f);fishPath(c);p.setStyle(Paint.Style.FILL);
  color(fin);p.setAlpha(Math.round(alpha*.92f));float finX=-dir*breadth*.06f;
  path.reset();path.moveTo(finX,-.02f);path.quadTo(finX-dir*breadth*.50f,.18f+flutter,finX-dir*breadth*.26f,.36f);path.quadTo(finX-dir*breadth*.10f,.18f,finX,-.02f);path.close();fishPath(c);
  float headOn=1-Math.abs(dir),eyeX=dir*breadth*.67f+headOn*breadth*.38f;
  color(0xff10212a);p.setAlpha(alpha);c.drawCircle(eyeX*size,-.12f*size,.082f*size,p);
  if(headOn>.1f)c.drawCircle((dir*breadth*.67f-headOn*breadth*.38f)*size,-.12f*size,.082f*headOn*size,p);
  color(glow);p.setAlpha(alpha);c.drawCircle(eyeX*size,-.12f*size,.060f*size,p);
  color(0xff10212a);p.setAlpha(alpha);c.drawCircle(eyeX*size,-.12f*size,.042f*size,p);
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
