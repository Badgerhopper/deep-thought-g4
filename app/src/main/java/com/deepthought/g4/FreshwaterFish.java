package com.deepthought.g4;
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
