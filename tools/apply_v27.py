#!/usr/bin/env python3
# Apply the V27 aquarium scene, fish art and swimming update.
from pathlib import Path
root=Path(__file__).resolve().parents[1]
src=root/'app/src/main/java/com/deepthought/g4'

def cut(text,start,end,new):
    i=text.index(start);j=text.index(end,i)
    return text[:i]+new+text[j:]

def once(text,old,new):
    assert text.count(old)==1,('anchor count',text.count(old),old[:70])
    return text.replace(old,new)

LIFE_POSE=r''' static float turn(float velocity,float gain){return Math.max(-1f,Math.min(1f,velocity*gain));}
 void pose(float t,int i,float attraction,float targetX,float targetY,float[] out){
  fish(t,i,attraction,targetX,targetY,out);
  if(i<2){
   // A slow angelfish pair glides in soft arcs and small linked turns.
   float phase=t*.095f+i*(familyStage>=1?.30f:4.6f),drift=(float)Math.cos(t*.21f+i*1.3f);
   float vx=.27f*.095f*(float)Math.cos(phase)+.05f*.21f*drift;
   float x=.50f+.27f*(float)Math.sin(phase)+.05f*(float)Math.sin(t*.21f+i*1.3f);
   float y=.405f+(i==0?-.07f:.08f)+.04f*(float)Math.sin(t*.165f+i*1.2f)+.015f*(float)Math.sin(t*.43f+i);
   float facing=turn(vx,26f);
   if(familyStage>=2&&familyStage<=5){x=.20f+(i==0?-.055f:.075f)+.03f*(float)Math.sin(t*.22f+i);y=.52f+(i==0?-.09f:.08f);facing=familyStage>=2&&familyStage<=4?(i==0?1:-1):(float)Math.cos(t*.095f+i*.30f);if(familyStage==2)x+=(i==0?1:-1)*.025f*(.5f+.5f*(float)Math.sin(t*.45f));}
   float approach=(familyStage==3||familyStage==4)&&i==0?0:attraction;out[0]=x+(targetX-x)*approach*.58f;out[1]=y+(targetY-y)*approach*.62f;out[2]=.65f+.14f*(float)Math.sin(t*.09f+i*.4f);out[3]=facing;
  }else if(i==4){
   // A corydoras makes short darts along the sand, then rests.
   float swing=(float)Math.sin(t*.043f),x=.50f+.33f*(float)Math.sin(t*.11f+.8f*swing)+.05f*(float)Math.sin(t*.31f+1.7f);
   float vx=.33f*(.11f+.8f*.043f*(float)Math.cos(t*.043f))*(float)Math.cos(t*.11f+.8f*swing)+.05f*.31f*(float)Math.cos(t*.31f+1.7f);
   out[0]=x+(targetX-x)*attraction*.45f;out[1]=.835f+.02f*(float)Math.sin(t*.33f+.3f)+.012f*(float)Math.sin(t*.31f+.7f)+(targetY-.835f)*attraction*.5f;out[2]=.72f+.09f*(float)Math.sin(t*.07f+1.1f);out[3]=turn(vx,15f);
  }
 }'''

LIFE_FISH=r''' static void fish(float t,int i,float attraction,float targetX,float targetY,float[] out){
  float x,y,z,facing;
  if(i==2||i==3){
   // Two neon tetras keep a loose school around one drifting centre.
   float sway=(float)Math.sin(t*.047f),centerX=.50f+.30f*(float)Math.sin(t*.125f+.65f*sway),centerY=.47f+.085f*(float)Math.sin(t*.073f+1.1f);
   float own=(i==2?-.045f:.050f),weave=(float)Math.sin(t*.43f+i*1.9f);
   float vx=.30f*(.125f+.65f*.047f*(float)Math.cos(t*.047f))*(float)Math.cos(t*.125f+.65f*sway)-own*.19f*(float)Math.sin(t*.19f+i*.35f)+.022f*.43f*(float)Math.cos(t*.43f+i*1.9f);
   x=centerX+own*(float)Math.cos(t*.19f+i*.35f)+.022f*weave;y=centerY+(i==2?-.030f:.028f)+.020f*(float)Math.sin(t*.25f+i*1.7f);
   z=.50f+.22f*(float)Math.sin(t*.058f+i*.42f+.9f)+.06f*(float)Math.sin(t*.17f+i*.8f);facing=turn(vx,14f);
  }else if(i==4){
   float swing=(float)Math.sin(t*.043f);
   float vx=.33f*(.11f+.8f*.043f*(float)Math.cos(t*.043f))*(float)Math.cos(t*.11f+.8f*swing)+.05f*.31f*(float)Math.cos(t*.31f+1.7f);
   x=.50f+.33f*(float)Math.sin(t*.11f+.8f*swing)+.05f*(float)Math.sin(t*.31f+1.7f);y=.835f+.02f*(float)Math.sin(t*.33f+.3f)+.012f*(float)Math.sin(t*.31f+.7f);
   z=.72f+.09f*(float)Math.sin(t*.07f+1.1f);facing=turn(vx,15f);
  }else{
   // The lone swimmer and the angelfish base path: broad lazy figure curves.
   float vx=.37f*.105f*(float)Math.cos(t*.105f+i*.9f+1.3f)+.06f*.27f*(float)Math.cos(t*.27f+i*1.4f+.5f);
   x=.5f+.37f*(float)Math.sin(t*.105f+i*.9f+1.3f)+.06f*(float)Math.sin(t*.27f+i*1.4f+.5f);
   y=.50f+(i==0?-.09f:i==1?.06f:.02f)+.14f*(float)Math.sin(t*.071f+i*1.1f+.4f)+.04f*(float)Math.sin(t*.21f+i*2f);
   z=.55f+.28f*(float)Math.sin(t*.052f+i*.6f+2.2f)+.07f*(float)Math.sin(t*.13f+i);facing=turn(vx,16f);
  }
  out[0]=x+(targetX-x)*attraction*.65f;out[1]=y+(targetY-y)*attraction*.55f;out[2]=z;out[3]=facing;
 }'''

HELPERS=r''' int a255(float value){return Math.max(0,Math.min(255,Math.round(value)));}
 void tint(int rgb,int alpha){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor((alpha<<24)|(rgb&0xffffff));}
 void weed(Canvas c,float w,float h,float x,float baseY,float height,float lean,float sway,float thick,int rgb,int opacity,float fade,float t,int seed){
  float tipX=x+lean+sway,tipY=baseY-height;
  tint(rgb,a255(fade*opacity));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,h*thick));
  path.reset();path.moveTo(x,baseY);path.cubicTo(x+lean*.15f,baseY-height*.38f,x+lean*.55f+sway*.35f,baseY-height*.72f,tipX,tipY);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);
  for(int i=0;i<4;i++){
   float f=.30f+i*.18f,flut=(float)Math.sin(t*1.1f+seed+i*1.7f);
   float lx=x+lean*f*f+.86f*sway*f*f,ly=baseY-height*f,side=((i+seed)&1)==0?1:-1,len=height*(.22f-.028f*i)*(1+.08f*flut),wid=Math.max(h*.004f,len*.22f);
   path.reset();path.moveTo(lx,ly);path.quadTo(lx+side*len*.55f,ly-len*.50f-flut*wid*.4f,lx+side*len,ly-len*.72f-flut*wid);path.quadTo(lx+side*len*.42f,ly-len*.26f,lx,ly);path.close();
   tint(rgb,a255(fade*opacity*(.80f+.10f*(i%2))));c.drawPath(path,p);
  }
 }'''

ART_BACK=r''' void back(Canvas c,float w,float h,float fade,float tiltX,float tiltY,float t){
  if(width!=(int)w||height!=(int)h){width=(int)w;height=(int)h;water=new LinearGradient(0,0,0,h,new int[]{0xff11475e,0xff0a3044,0xff071d29,0xff050f16},null,Shader.TileMode.CLAMP);}
  p.setShader(water);p.setAlpha(a255(fade*255));c.drawRect(0,0,w,h,p);p.setShader(null);
  // Soft moving surface bands near the top.
  for(int i=0;i<3;i++){float sx=w*(.24f+i*.27f+.07f*(float)Math.sin(t*.13f+i*2.1f))+tiltX*w*.01f;tint(0x9fe2f2,a255(fade*(11-i*2)));c.drawOval(sx-w*.20f,h*(.012f+i*.014f),sx+w*.20f,h*(.034f+i*.018f),p);}
  // Broad light shafts bend gently in the water.
  for(int i=0;i<4;i++){float top=w*(.12f+i*.235f)+tiltX*w*.012f,sway=w*.045f*(float)Math.sin(t*.11f+i*1.7f),shaft=w*(.045f+i*.008f),endY=h*(.72f+.05f*(i%2));path.reset();path.moveTo(top,0);path.lineTo(top+shaft,0);path.lineTo(top+sway+shaft*2.6f,endY);path.lineTo(top+sway+shaft*.6f,endY);path.close();tint(0x8fd9ee,a255(fade*(7+(i%2)*3)));c.drawPath(path,p);}
  // A distant rock shelf sits behind the plants.
  path.reset();path.moveTo(w*.50f,h*.905f);path.cubicTo(w*.58f,h*.74f,w*.70f,h*.70f,w*.80f,h*.77f);path.cubicTo(w*.87f,h*.82f,w*.92f,h*.86f,w*.97f,h*.905f);path.close();tint(0x0c2932,a255(fade*150));c.drawPath(path,p);
  // Back row of soft plants, then a brighter middle row.
  for(int i=0;i<5;i++){float x=w*(.07f+i*.215f),height=h*(.34f+.045f*(i%3)),lean=w*.035f*(float)Math.sin(i*2.2f+.5f),sway=w*.028f*(float)Math.sin(t*.55f+i*1.3f);weed(c,w,h,x,h*.905f,height,lean,sway,.008f,0x2a6b66,70,fade,t,i);}
  for(int i=0;i<4;i++){float x=w*(.16f+i*.235f),height=h*(.26f+.05f*(i%2)),lean=w*.03f*(float)Math.sin(i*1.9f+1.2f),sway=w*.03f*(float)Math.sin(t*.62f+i*1.7f+.6f);weed(c,w,h,x,h*.915f,height,lean,sway,.007f,0x3d8a70,120,fade,t,i+5);}
  // Sandy bed with a lit rim and soft shade.
  path.reset();path.moveTo(0,h);path.lineTo(0,h*.912f);path.cubicTo(w*.18f,h*.884f,w*.34f,h*.906f,w*.52f,h*.918f);path.cubicTo(w*.70f,h*.928f,w*.86f,h*.886f,w,h*.902f);path.lineTo(w,h);path.close();tint(0x273b3c,a255(fade*242));c.drawPath(path,p);
  path.reset();path.moveTo(0,h*.912f);path.cubicTo(w*.18f,h*.884f,w*.34f,h*.906f,w*.52f,h*.918f);path.cubicTo(w*.70f,h*.928f,w*.86f,h*.886f,w,h*.902f);tint(0x7d9b88,a255(fade*72));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,h*.0035f));c.drawPath(path,p);p.setStyle(Paint.Style.FILL);
  tint(0x16272b,a255(fade*120));c.drawOval(-w*.10f,h*.955f,w*.60f,h*1.08f,p);c.drawOval(w*.42f,h*.965f,w*1.12f,h*1.09f,p);
  // Caustic glints drift across the sand.
  for(int i=0;i<4;i++){float cx=w*(.14f+i*.23f+.03f*(float)Math.sin(t*.27f+i*2.2f));tint(0xbfe9ef,a255(fade*(9+(i%2)*4)));c.drawOval(cx,h*.896f+h*.014f*(i%2),cx+w*.11f,h*.905f+h*.014f*(i%2),p);}
  // Two smooth river stones resting on the sand.
  tint(0x1d343c,a255(fade*236));c.drawOval(w*.06f,h*.838f,w*.205f,h*.918f,p);tint(0x3f6069,a255(fade*80));c.drawOval(w*.075f,h*.846f,w*.165f,h*.884f,p);
  tint(0x213b42,a255(fade*236));c.drawOval(w*.80f,h*.850f,w*.955f,h*.925f,p);tint(0x456972,a255(fade*75));c.drawOval(w*.815f,h*.858f,w*.905f,h*.892f,p);
  // Scattered pebbles.
  for(int i=0;i<12;i++){float px=w*(.05f+i*.079f+.014f*(float)Math.sin(i*2.7f+1f)),py=h*(.918f+.024f*(i%4)*.33f+.012f*(float)Math.sin(i*1.9f)+.012f*(i%2)),rx=h*(.0052f+.0022f*(i%3)),ry=rx*(.55f+.1f*(i%2));tint(i%2==0?0x7e978d:0x5a7570,a255(fade*(50+12*(i%3))));c.drawOval(px-rx,py-ry,px+rx,py+ry,p);}
  // Soft dark edges frame the glass.
  for(int i=0;i<3;i++){tint(0x020a0e,a255(fade*(12-i*3)));c.drawRect(0,0,w*(.045f-i*.013f),h,p);c.drawRect(w*(1-.045f+i*.013f),0,w,h,p);}
  p.setAlpha(255);p.setShader(null);p.setStyle(Paint.Style.FILL);
 }'''

ART_FRONT=r''' void front(Canvas c,float w,float h,long now,AquariumLife tank,float tiltX,float tiltY){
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
  for(int i=0;i<9;i++){
   float rise=(t*(.035f+.010f*(i%3))+i*.137f)%1f;if(rise<0)rise+=1;
   float bx=w*(.06f+i*.108f)+tiltX*w*.018f+w*.011f*(float)Math.sin(rise*12f+i*1.9f+t*.6f),by=h*(.985f-rise*.90f),br=h*(.0032f+.0015f*(i%3));
   int base=a255(fade*(62+18*(float)Math.sin(i*2.1f+t*.5f)));
   tint(0xa8dcea,base);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,h*.0011f));c.drawCircle(bx,by,br,p);
   p.setStyle(Paint.Style.FILL);tint(0xe4f7fb,a255(fade*(95+20*(i%2))));c.drawCircle(bx-br*.34f,by-br*.34f,br*.32f,p);
  }
  // Slow drifting specks.
  for(int i=0;i<10;i++){
   float fx=w*((i*.173f+t*.007f*(1+(i%3)*.35f))%1f),fy=h*(.14f+.74f*(.5f+.5f*(float)Math.sin(t*.09f+i*1.31f)));
   tint(0xc4e9f1,a255(fade*(20+9*(float)Math.sin(t*.5f+i*1.9f))));c.drawCircle(fx+tiltX*w*.012f,fy,h*(.0011f+.0005f*(i%2)),p);
  }
  if(now-tank.rippleAt<1200)ripple(c,w*tank.touchX,h*tank.touchY,h*.10f,(now-tank.rippleAt)/1200f,fade);
  p.setAlpha(255);p.setShader(null);p.setStyle(Paint.Style.FILL);
  if(tank.manual){color(0x779bb7bf);p.setStrokeWidth(h*.003f);c.drawLine(w-h*.075f,h*.035f,w-h*.035f,h*.075f,p);c.drawLine(w-h*.035f,h*.035f,w-h*.075f,h*.075f,p);}
 }'''

ART_FISH=r''' void drawFish(Canvas c,float x,float y,float size,float facing,int kind,float t,float fade){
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
 }'''

FRESHWATER=r'''package com.deepthought.g4;
import android.graphics.*;
/** Distinct freshwater silhouettes; every path is transformed to pixels before drawing (Android 6). */
final class FreshwaterFish {
 final Paint p=new Paint(3);final Path path=new Path(),pixels=new Path();final Matrix matrix=new Matrix();
 final Shader silver=new LinearGradient(-.45f,-1,.5f,1,new int[]{0xfff1f1db,0xffa8bdc4,0xff526878},null,Shader.TileMode.CLAMP);
 float size;int alpha;
 void color(int c){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(c);p.setAlpha(alpha);}
 void shade(int c,float opacity){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(c);p.setAlpha(Math.max(0,Math.min(255,Math.round(alpha*opacity))));}
 void emit(Canvas c){path.transform(matrix,pixels);c.drawPath(pixels,p);}
 void begin(Canvas c,float x,float y,float size,float fade){this.size=size;alpha=Math.round(Math.max(0,Math.min(1,fade))*255);matrix.setScale(size,size);c.save();c.translate(x,y);}
 void end(Canvas c){silver.setLocalMatrix(null);p.setShader(null);p.setStyle(Paint.Style.FILL);p.setAlpha(255);c.restore();}
 void angel(Canvas c,float x,float y,float size,float facing,float t,float fade,int member){
  begin(c,x,y,size,fade);float dir=facing/(float)Math.sqrt(facing*facing+.025f),wide=.42f+.58f*Math.abs(facing),wave=.09f*(float)Math.sin(t*2.1f+member*1.2f),flutter=.06f*(float)Math.sin(t*3.3f+member);
  // Translucent dorsal sail and trailing anal fin.
  shade(0xff8ba6af,.82f);
  path.reset();path.moveTo(-dir*wide*.34f,-.42f);path.quadTo(-dir*wide*.10f,-1.42f-wave,dir*wide*.34f+flutter,-1.86f-wave);path.quadTo(dir*wide*.24f,-1.05f,dir*wide*.44f,-.40f);path.close();emit(c);
  path.reset();path.moveTo(-dir*wide*.32f,.38f);path.quadTo(-dir*wide*.06f,1.30f-wave,dir*wide*.30f+flutter,1.76f+wave);path.quadTo(dir*wide*.30f,.95f,dir*wide*.44f,.40f);path.close();emit(c);
  // Forked tail.
  shade(member==0?0xff7f97a2:0xff91a3a8,.92f);
  path.reset();path.moveTo(-dir*wide*.38f,0);path.quadTo(-dir*wide*.86f,-.10f,-dir*wide*1.16f,-.46f+wave);path.quadTo(-dir*wide*.99f,0,-dir*wide*1.16f,.46f+wave);path.quadTo(-dir*wide*.86f,.10f,-dir*wide*.38f,0);path.close();emit(c);
  // Far pectoral fin, behind the body.
  shade(0xff718b95,.75f);
  path.reset();path.moveTo(dir*wide*.26f,.06f);path.quadTo(dir*wide*.06f,.30f+flutter,dir*wide*.02f,.52f+flutter);path.quadTo(dir*wide*.22f,.34f,dir*wide*.34f,.12f);path.close();emit(c);
  // Body with a silver sheen and crisp edge.
  color(0xffffffff);silver.setLocalMatrix(matrix);p.setShader(silver);path.reset();path.moveTo(-wide*.58f,0);path.cubicTo(-wide*.55f,-.70f,wide*.1f,-1.02f,wide*.58f,-.10f);path.cubicTo(wide*.66f,.35f,wide*.05f,.95f,-wide*.40f,.63f);path.close();emit(c);silver.setLocalMatrix(null);
  color(0xff314650);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,size*.035f));emit(c);p.setStyle(Paint.Style.FILL);
  // Three tapered bars: recognizably freshwater angelfish, not a recolored round fish.
  color(0xff314650);
  for(int i=0;i<3;i++){float bx=(-.32f+i*.31f)*wide;path.reset();path.moveTo(bx-wide*.055f,-.50f);path.quadTo(bx+wide*.08f,0,bx-wide*.015f,.55f);path.lineTo(bx+wide*.08f,.50f);path.quadTo(bx+wide*.16f,0,bx+wide*.055f,-.55f);path.close();emit(c);}
  // Gill line and a fluttering near pectoral fin.
  shade(0xff7f98a3,.55f);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,size*.022f));
  path.reset();path.moveTo(dir*wide*.34f,-.28f);path.quadTo(dir*wide*.20f,0,dir*wide*.32f,.28f);emit(c);
  shade(0xffa9c0c6,.72f);p.setStyle(Paint.Style.FILL);
  path.reset();path.moveTo(dir*wide*.16f,.06f);path.quadTo(dir*wide*(.02f+.06f*flutter),.34f+flutter,dir*wide*.12f,.58f+flutter);path.quadTo(dir*wide*.30f,.36f,dir*wide*.24f,.10f);path.close();emit(c);
  // Long pelvic filaments.
  shade(0xff4d646e,.9f);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,size*.024f));
  for(int i=0;i<2;i++){float vx=dir*wide*(.20f+i*.13f);path.reset();path.moveTo(vx,.56f);path.quadTo(vx+wave,1.10f,vx+wave*2+(i==0?-.08f:.08f)+flutter*.5f,1.95f+(member==1?.18f:0));emit(c);}p.setStyle(Paint.Style.FILL);
  // Ringed eye.
  float eyeX=dir*wide*.43f;color(0xff2a3942);c.drawCircle(eyeX*size,-.12f*size,.086f*size,p);color(0xffd8c591);c.drawCircle(eyeX*size,-.12f*size,.064f*size,p);color(0xff0f181e);c.drawCircle(eyeX*size,-.12f*size,.044f*size,p);color(0xfff6f0dd);c.drawCircle((eyeX+.018f)*size,-.145f*size,.02f*size,p);end(c);
 }
 void tetra(Canvas c,float x,float y,float size,float facing,float t,float fade){
  begin(c,x,y,size,fade);float dir=facing/(float)Math.sqrt(facing*facing+.025f),w=.35f+.65f*Math.abs(facing),tail=.10f*(float)Math.sin(t*7.5f);
  // Translucent fins.
  shade(0xff8aa6b2,.78f);
  path.reset();path.moveTo(-dir*w*.92f,0);path.lineTo(-dir*w*1.58f,-.44f+tail);path.quadTo(-dir*w*1.34f,tail*.35f,-dir*w*1.60f,.42f+tail);path.quadTo(-dir*w*1.22f,.08f,-dir*w*.92f,0);path.close();emit(c);
  path.reset();path.moveTo(-dir*w*.04f,-.28f);path.quadTo(dir*w*.14f,-.62f,dir*w*.34f,-.50f);path.quadTo(dir*w*.22f,-.30f,dir*w*.30f,-.16f);path.close();emit(c);
  path.reset();path.moveTo(-dir*w*.10f,.26f);path.quadTo(-dir*w*.20f,.58f+tail*.4f,dir*w*.06f,.46f);path.quadTo(dir*w*.04f,.30f,dir*w*.06f,.20f);path.close();emit(c);
  // Slender body with a pale back and glowing neon stripe.
  shade(0xff8fa9ab,.95f);
  path.reset();path.moveTo(-w*1.15f,0);path.cubicTo(-w*.8f,-.38f,w*.8f,-.35f,w*1.18f,0);path.cubicTo(w*.8f,.30f,-w*.8f,.32f,-w*1.15f,0);path.close();emit(c);
  shade(0xffc6d9d6,.55f);
  path.reset();path.moveTo(-w*.85f,-.10f);path.cubicTo(-w*.4f,-.32f,w*.5f,-.30f,w*.92f,-.06f);path.quadTo(w*.2f,-.14f,-w*.85f,-.10f);path.close();emit(c);
  shade(0xff46cfe6,.42f);
  path.reset();path.moveTo(-w*.95f,-.16f);path.lineTo(w*.97f,-.13f);path.lineTo(w*.98f,.06f);path.lineTo(-w*.95f,.08f);path.close();emit(c);
  shade(0xff67eef7,.96f);
  path.reset();path.moveTo(-w*.93f,-.11f);path.quadTo(0,-.15f,w*.94f,-.09f);path.lineTo(w*.94f,-.01f);path.quadTo(0,-.05f,-w*.93f,.00f);path.close();emit(c);
  shade(0xffd95c54,.94f);
  path.reset();path.moveTo(-dir*w*.86f,.05f);path.lineTo(dir*w*.06f,.04f);path.lineTo(dir*w*.06f,.23f);path.lineTo(-dir*w*.80f,.18f);path.close();emit(c);
  // Ringed eye.
  float eyeX=dir*w*.90f;color(0xffd7eef0);c.drawCircle(eyeX*size,-.07f*size,.092f*size,p);color(0xff0f222c);c.drawCircle(eyeX*size,-.07f*size,.066f*size,p);color(0xffe8f6f7);c.drawCircle((eyeX+.02f)*size,-.095f*size,.02f*size,p);end(c);
 }
 void cory(Canvas c,float x,float y,float size,float facing,float t,float fade){
  begin(c,x,y,size,fade);float dir=facing/(float)Math.sqrt(facing*facing+.025f),w=.5f+.5f*Math.abs(facing),tail=.08f*(float)Math.sin(t*4.6f),bend=.05f*(float)Math.sin(t*2.4f);
  // Tail and small dorsal fin.
  shade(0xff8c7f66,.85f);
  path.reset();path.moveTo(-dir*w*.62f,0);path.lineTo(-dir*w*1.30f,-.38f+tail);path.quadTo(-dir*w*1.10f,tail*.3f,-dir*w*1.30f,.32f+tail);path.close();emit(c);
  path.reset();path.moveTo(-dir*w*.10f,-.55f);path.quadTo(dir*w*.10f,-.86f,dir*w*.34f,-.60f);path.quadTo(dir*w*.10f,-.55f,dir*w*.26f,-.40f);path.close();emit(c);
  // Rounded body with pale belly and back sheen.
  shade(0xff96886c,1);
  path.reset();path.moveTo(-w*.78f,0);path.cubicTo(-w*.45f,-.65f,w*.65f,-.62f,w*.9f,.02f);path.lineTo(w*.55f,.25f);path.lineTo(-w*.6f,.23f);path.close();emit(c);
  shade(0xffd8c8a4,.95f);
  path.reset();path.moveTo(-w*.6f,.10f);path.lineTo(w*.7f,.10f);path.lineTo(w*.5f,.25f);path.lineTo(-w*.55f,.23f);path.close();emit(c);
  shade(0xffb3a381,.55f);
  path.reset();path.moveTo(-w*.5f,-.22f);path.quadTo(0,-.48f,w*.62f,-.26f);path.quadTo(0,-.36f,-w*.5f,-.22f);path.close();emit(c);
  // Dark spots and moving pectoral fin.
  color(0xff3d4240);
  for(int i=0;i<3;i++)c.drawCircle((-w*.40f+i*w*.32f)*size,-.15f*size,.075f*size,p);
  shade(0xff7e715a,.9f);
  path.reset();path.moveTo(dir*w*.26f,.12f);path.quadTo(dir*w*.10f+bend*w,.32f+tail*.4f,dir*w*.22f+bend*w,.50f);path.quadTo(dir*w*.40f,.30f,dir*w*.36f,.12f);path.close();emit(c);
  // Ringed eye and barbels.
  float eyeX=dir*w*.65f;color(0xffc9bf9e);c.drawCircle(eyeX*size,-.17f*size,.095f*size,p);color(0xff131b1e);c.drawCircle(eyeX*size,-.17f*size,.068f*size,p);color(0xffeef0e2);c.drawCircle((eyeX+.018f)*size,-.193f*size,.022f*size,p);
  shade(0xff5a5548,.9f);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,size*.022f));
  for(int i=0;i<3;i++){path.reset();path.moveTo(dir*w*.82f,.09f);path.quadTo(dir*w*(1.1f+i*.04f),.16f+bend*(i+1)*.4f,dir*w*(1.18f+i*.07f),.30f+i*.13f+bend);emit(c);}p.setStyle(Paint.Style.FILL);end(c);
 }
 void habitat(Canvas c,float w,float h,int stage,float t,float fade){
  if(stage<2)return;float x=w*.20f,y=h*.58f;alpha=Math.round(255*fade);color(0xff315f50);
  path.reset();path.moveTo(x-h*.035f,y+h*.26f);path.cubicTo(x-h*.09f,y-h*.05f,x-h*.06f,y-h*.26f,x+h*.025f,y-h*.29f);path.cubicTo(x+h*.095f,y-h*.12f,x+h*.055f,y+h*.10f,x-h*.035f,y+h*.26f);path.close();c.drawPath(path,p);
  color(0xff73947a);p.setStrokeWidth(Math.max(1,h*.002f));c.drawLine(x-h*.03f,y+h*.24f,x+h*.015f,y-h*.25f,p);
  if(stage==3||stage==4)for(int i=0;i<12;i++){float ex=x+h*((i%3-1)*.008f),ey=y-h*.12f+(i/3)*h*.025f;color(0xffe6d2a7);c.drawCircle(ex,ey,Math.max(1.5f,h*.0028f),p);if(stage==4){color(0xff314550);p.setStrokeWidth(Math.max(1,h*.0015f));c.drawLine(ex,ey,ex+h*.003f*(float)Math.sin(t*4+i),ey+h*.012f,p);}}
  p.setAlpha(255);
 }
 void offspring(Canvas c,float w,float h,int stage,float t,float fade){
  if(stage<5)return;for(int i=0;i<2;i++){float phase=t*.23f+i*2,base=stage==5?.20f:.50f,range=stage==5?.035f:.25f,x=w*(base+range*(float)Math.sin(phase)),y=h*((stage==5?.66f:.60f)+.06f*(float)Math.sin(t*.3f+i));
   angel(c,x,y,h*(stage==5?.006f:stage==6?.020f:.040f),(float)Math.cos(phase),t,fade,i);}
 }
}
'''

p=src/'AquariumLife.java';s=p.read_text()
s=cut(s,' void pose(float t,int i,float attraction,float targetX,float targetY,float[] out){',' float fade(long now){if(started<0)return 0;',LIFE_POSE+'\n')
i=s.index(' static void fish(float t,int i,float attraction,float targetX,float targetY,float[] out){')
s=s[:i]+LIFE_FISH+'\n}\n'
p.write_text(s)

p=src/'WorldArt.java';s=p.read_text()
s=cut(s,' void back(Canvas c,float w,float h,float fade,float tiltX,float tiltY,float t){',' void front(Canvas c,float w,float h,long now,AquariumLife tank,float tiltX,float tiltY){',ART_BACK+'\n')
s=cut(s,' void front(Canvas c,float w,float h,long now,AquariumLife tank,float tiltX,float tiltY){',' void playArt(Canvas c,float w,float h,long now,AquariumLife tank){',ART_FRONT+'\n')
s=cut(s,' void drawFish(Canvas c,float x,float y,float size,float facing,int kind,float t,float fade){',' // Android 6 caches paths before Canvas scaling. Transform geometry itself so masks are full resolution.',ART_FISH+'\n')
s=once(s,' void back(Canvas c,float w,float h,float fade,float tiltX,float tiltY,float t){',HELPERS+'\n void back(Canvas c,float w,float h,float fade,float tiltX,float tiltY,float t){')
p.write_text(s)

(src/'FreshwaterFish.java').write_text(FRESHWATER)

p=root/'app/build.gradle';s=p.read_text()
s=once(s,"versionCode 45; versionName '0.26.9'","versionCode 46; versionName '0.27.0'")
p.write_text(s)

p=root/'.github/workflows/android.yml';s=p.read_text()
s=once(s,r'''          Adds V26 contextual dialogue: short remarks now come from the current time of day, work schedule, mood and shared history, with cooldowns and recent-wording memory instead of a fixed quote list. Adds V26 regression checks for Workday rhythm, repeated remarks, V25 migration, owner-identity uncertainty, eye bounds and camera thermal limits.''',r'''          V27 aquarium update: a richer tank with a sand bed, river stones, pebbles, layered plants, drifting light shafts, glints on the sand, rising bubbles and floating specks. The fish have finer artwork with moving fins and ringed eyes. The angelfish pair glides in slow arcs, the two neon tetras swim as a loose school, and the corydoras darts along the sand and rests. Includes V26 contextual dialogue and the V26.9 absence fixes.''')
p.write_text(s)
print('V27 aquarium patch applied')
