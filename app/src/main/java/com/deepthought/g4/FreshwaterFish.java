package com.deepthought.g4;
import android.graphics.*;
/** Distinct freshwater silhouettes; every path is transformed to pixels before drawing (Android 6). */
final class FreshwaterFish {
 final Paint p=new Paint(3);final Path path=new Path(),pixels=new Path();final Matrix matrix=new Matrix();
 final Shader silver=new LinearGradient(-.45f,-1,.5f,1,new int[]{0xfff1f1db,0xffa8bdc4,0xff526878},null,Shader.TileMode.CLAMP);
 float size;int alpha;
 void color(int c){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(c);p.setAlpha(alpha);}
 void emit(Canvas c){path.transform(matrix,pixels);c.drawPath(pixels,p);}
 void begin(Canvas c,float x,float y,float size,float fade){this.size=size;alpha=Math.round(Math.max(0,Math.min(1,fade))*255);matrix.setScale(size,size);c.save();c.translate(x,y);}
 void end(Canvas c){silver.setLocalMatrix(null);p.setShader(null);p.setStyle(Paint.Style.FILL);p.setAlpha(255);c.restore();}
 void angel(Canvas c,float x,float y,float size,float facing,float t,float fade,int member){
  begin(c,x,y,size,fade);float dir=facing/(float)Math.sqrt(facing*facing+.025f),wide=.42f+.58f*Math.abs(facing),wave=.08f*(float)Math.sin(t*2+member);
  color(member==0?0xff7c919d:0xff8d9da2);
  path.reset();path.moveTo(-dir*wide*.40f,-.40f);path.quadTo(-dir*wide*.20f,-1.70f-wave,dir*wide*.20f,-1.80f-wave);path.quadTo(dir*wide*.22f,-.85f,dir*wide*.40f,-.40f);path.close();emit(c);
  path.reset();path.moveTo(-dir*wide*.35f,.35f);path.quadTo(-dir*wide*.15f,1.55f+wave,dir*wide*.12f,1.60f+wave);path.lineTo(dir*wide*.42f,.42f);path.close();emit(c);
  path.reset();path.moveTo(-dir*wide*.40f,0);path.lineTo(-dir*wide*1.12f,-.42f+wave);path.quadTo(-dir*wide*.95f,0,-dir*wide*1.12f,.42f+wave);path.close();emit(c);
  path.reset();path.moveTo(-wide*.58f,0);path.cubicTo(-wide*.55f,-.70f,wide*.1f,-1.02f,wide*.58f,-.10f);path.cubicTo(wide*.66f,.35f,wide*.05f,.95f,-wide*.40f,.63f);path.close();
  color(0xffffffff);silver.setLocalMatrix(matrix);p.setShader(silver);emit(c);silver.setLocalMatrix(null);
  color(0xff314650);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,size*.035f));emit(c);p.setStyle(Paint.Style.FILL);
  // Three tapered vertical bars: recognizably freshwater angelfish, not a recolored round fish.
  for(int i=0;i<3;i++){float bx=(-.32f+i*.31f)*wide;
   path.reset();path.moveTo(bx-wide*.055f,-.50f);path.quadTo(bx+wide*.08f,0,bx-wide*.015f,.55f);path.lineTo(bx+wide*.08f,.50f);path.quadTo(bx+wide*.16f,0,bx+wide*.055f,-.55f);path.close();emit(c);
  }
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,size*.024f));
  for(int i=0;i<2;i++){float vx=dir*wide*(.20f+i*.13f);path.reset();path.moveTo(vx,.56f);path.quadTo(vx+wave,1.10f,vx+wave*2+(i==0?-.08f:.08f),1.95f+(member==1?.18f:0));emit(c);}p.setStyle(Paint.Style.FILL);
  float eyeX=dir*wide*.43f;color(0xff111e24);c.drawCircle(eyeX*size,-.12f*size,.075f*size,p);color(0xfff3e4bd);c.drawCircle((eyeX+.015f)*size,-.143f*size,.022f*size,p);end(c);
 }
 void tetra(Canvas c,float x,float y,float size,float facing,float t,float fade){
  begin(c,x,y,size,fade);float dir=facing/(float)Math.sqrt(facing*facing+.025f),w=.35f+.65f*Math.abs(facing),tail=.08f*(float)Math.sin(t*7);
  color(0xff426b89);path.reset();path.moveTo(-dir*w*.95f,0);path.lineTo(-dir*w*1.55f,-.38f+tail);path.lineTo(-dir*w*1.55f,.38f+tail);path.close();emit(c);
  color(0xff536f7d);path.reset();path.moveTo(-w*1.15f,0);path.cubicTo(-w*.8f,-.38f,w*.8f,-.35f,w*1.18f,0);path.cubicTo(w*.8f,.30f,-w*.8f,.32f,-w*1.15f,0);path.close();emit(c);
  color(0xff48d3e3);path.reset();path.moveTo(-w*.93f,-.13f);path.lineTo(w*.94f,-.12f);path.lineTo(w*.95f,.01f);path.lineTo(-w*.95f,.03f);path.close();emit(c);
  color(0xffcb6b65);path.reset();path.moveTo(-dir*w*.85f,.06f);path.lineTo(dir*w*.08f,.05f);path.lineTo(dir*w*.08f,.23f);path.lineTo(-dir*w*.78f,.18f);path.close();emit(c);
  color(0xff10222c);c.drawCircle(dir*w*.88f*size,-.08f*size,.068f*size,p);end(c);
 }
 void cory(Canvas c,float x,float y,float size,float facing,float t,float fade){
  begin(c,x,y,size,fade);float dir=facing/(float)Math.sqrt(facing*facing+.025f),w=.5f+.5f*Math.abs(facing);
  color(0xff95886c);path.reset();path.moveTo(-dir*w*.6f,0);path.lineTo(-dir*w*1.25f,-.35f);path.lineTo(-dir*w*1.25f,.30f);path.close();emit(c);
  path.reset();path.moveTo(-w*.78f,0);path.cubicTo(-w*.45f,-.65f,w*.65f,-.62f,w*.9f,.02f);path.lineTo(w*.55f,.25f);path.lineTo(-w*.6f,.23f);path.close();emit(c);
  color(0xffd6c5a0);path.reset();path.moveTo(-w*.6f,.10f);path.lineTo(w*.7f,.10f);path.lineTo(w*.5f,.24f);path.lineTo(-w*.55f,.23f);path.close();emit(c);
  color(0xff3d4240);for(int i=0;i<3;i++)c.drawCircle((-w*.40f+i*w*.32f)*size,-.15f*size,.075f*size,p);
  c.drawCircle(dir*w*.65f*size,-.18f*size,.08f*size,p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,size*.02f));
  for(int i=0;i<2;i++){path.reset();path.moveTo(dir*w*.82f,.09f);path.quadTo(dir*w*1.1f,.18f,dir*w*1.15f,.30f+i*.12f);emit(c);}p.setStyle(Paint.Style.FILL);end(c);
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
