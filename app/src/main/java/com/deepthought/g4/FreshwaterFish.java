package com.deepthought.g4;
import android.graphics.*;
/** Distinct freshwater silhouettes; every path is transformed to pixels before drawing (Android 6). */
final class FreshwaterFish {
 final Paint p=new Paint(3);final Path path=new Path(),pixels=new Path();final Matrix matrix=new Matrix();
 final Shader pearl=new LinearGradient(-.45f,-1,.5f,1,new int[]{0xfff3e4b1,0xffc2bd9e,0xff687b81},null,Shader.TileMode.CLAMP);
 final Shader silver=new LinearGradient(-.45f,-1,.5f,1,new int[]{0xfff1f1db,0xffa8bdc4,0xff526878},null,Shader.TileMode.CLAMP);
 float size;int alpha;
 void color(int c){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(c);p.setAlpha(alpha);} void oval(Path q,float x,float y,float rx,float ry){float kx=rx*.55228475f,ky=ry*.55228475f;q.moveTo(x+rx,y);q.cubicTo(x+rx,y+ky,x+kx,y+ry,x,y+ry);q.cubicTo(x-kx,y+ry,x-rx,y+ky,x-rx,y);q.cubicTo(x-rx,y-ky,x-kx,y-ry,x,y-ry);q.cubicTo(x+kx,y-ry,x+rx,y-ky,x+rx,y);q.close();}
 void shade(int c,float opacity){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(c);p.setAlpha(Math.max(0,Math.min(255,Math.round(alpha*opacity))));}
 void emit(Canvas c){path.transform(matrix,pixels);c.drawPath(pixels,p);}
 void begin(Canvas c,float x,float y,float size,float fade){this.size=size;alpha=Math.round(Math.max(0,Math.min(1,fade))*255);matrix.setScale(size,size);c.save();c.translate(x,y);}
 void end(Canvas c){silver.setLocalMatrix(null);p.setShader(null);p.setStyle(Paint.Style.FILL);p.setAlpha(255);c.restore();}
 void angel(Canvas c,float x,float y,float size,float facing,float t,float fade,int member){begin(c,x,y,size,fade);float dir=facing/(float)Math.sqrt(facing*facing+.025f),bw=.42f+.58f*Math.abs(facing),hd=(dir<0?-1f:1f)*bw,wave=.09f*(float)Math.sin(t*2.1f+member*1.2f),flutter=.06f*(float)Math.sin(t*3.3f+member);angelFins(c,hd,bw,wave,flutter,member);if(Math.abs(facing)<.13f){color(0xffb4c5c6);path.reset();oval(path,0,0,.20f,.66f);emit(c);color(0xff455662);c.drawCircle(-.12f*size,-.12f*size,.048f*size,p);c.drawCircle(.12f*size,-.12f*size,.048f*size,p);}else{angelMarks(c,hd,bw,member);angelEye(c,hd);}end(c);}
 void tetra(Canvas c,float x,float y,float size,float facing,float t,float fade){
 begin(c,x,y,size,fade);float dir=facing/(float)Math.sqrt(facing*facing+.025f),w=.35f+.65f*Math.abs(facing),tail=.10f*(float)Math.sin(t*7.5f);
 shade(0xff8aa6b2,.78f);path.reset();path.moveTo(-dir*w*.92f,0);path.lineTo(-dir*w*1.58f,-.44f+tail);path.quadTo(-dir*w*1.34f,tail*.35f,-dir*w*1.60f,.42f+tail);path.quadTo(-dir*w*1.22f,.08f,-dir*w*.92f,0);path.close();path.moveTo(-dir*w*.04f,-.28f);path.quadTo(dir*w*.14f,-.62f,dir*w*.34f,-.50f);path.quadTo(dir*w*.22f,-.30f,dir*w*.30f,-.16f);path.close();path.moveTo(-dir*w*.10f,.26f);path.quadTo(-dir*w*.20f,.58f+tail*.4f,dir*w*.06f,.46f);path.quadTo(dir*w*.04f,.30f,dir*w*.06f,.20f);path.close();emit(c);
 shade(0xff8fa9ab,1f);path.reset();path.moveTo(-w*1.15f,0);path.cubicTo(-w*.8f,-.38f,w*.8f,-.35f,w*1.18f,0);path.cubicTo(w*.8f,.30f,-w*.8f,.32f,-w*1.15f,0);path.close();emit(c);
 shade(0xff67eef7,.92f);path.reset();path.moveTo(-w*.93f,-.11f);path.quadTo(0,-.15f,w*.94f,-.09f);path.lineTo(w*.94f,-.01f);path.quadTo(0,-.05f,-w*.93f,.00f);path.close();emit(c);
 shade(0xffd95c54,.94f);path.reset();path.moveTo(-dir*w*.86f,.05f);path.lineTo(dir*w*.06f,.04f);path.lineTo(dir*w*.06f,.23f);path.lineTo(-dir*w*.80f,.18f);path.close();emit(c);
 float eyeX=dir*w*.90f;color(0xffd7eef0);c.drawCircle(eyeX*size,-.07f*size,.092f*size,p);color(0xff0f222c);c.drawCircle(eyeX*size,-.07f*size,.062f*size,p);end(c);
}
 void cory(Canvas c,float x,float y,float size,float facing,float t,float fade){begin(c,x,y,size,fade);float dir=facing/(float)Math.sqrt(facing*facing+.025f),w=.5f+.5f*Math.abs(facing),tail=.08f*(float)Math.sin(t*4.6f),bend=.05f*(float)Math.sin(t*2.4f);coryFins(c,dir,w,tail,bend);coryBody(c,dir,w,bend);coryEye(c,dir,w);end(c);}
 void habitat(Canvas c,float w,float h,int stage,float t,float fade){
 if(stage<2)return;float x=w*.20f,y=h*.58f;alpha=Math.round(255*fade);color(0xff315f50);
 path.reset();path.moveTo(x-h*.035f,y+h*.26f);path.cubicTo(x-h*.09f,y-h*.05f,x-h*.06f,y-h*.26f,x+h*.025f,y-h*.29f);path.cubicTo(x+h*.095f,y-h*.12f,x+h*.055f,y+h*.10f,x-h*.035f,y+h*.26f);path.close();c.drawPath(path,p);
 color(0xff73947a);p.setStrokeWidth(Math.max(1,h*.002f));c.drawLine(x-h*.03f,y+h*.24f,x+h*.015f,y-h*.25f,p);
 if(stage==3||stage==4){shade(0xffe6d2a7,1);path.reset();for(int i=0;i<12;i++){float ex=x+h*((i%3-1)*.008f),ey=y-h*.12f+(i/3)*h*.025f;oval(path,ex,ey,Math.max(1.5f,h*.0028f),Math.max(1.5f,h*.0028f));}c.drawPath(path,p);if(stage==4){shade(0xff314550,.9f);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,h*.0015f));path.reset();for(int i=0;i<12;i++){float ex=x+h*((i%3-1)*.008f),ey=y-h*.12f+(i/3)*h*.025f;path.moveTo(ex,ey);path.lineTo(ex+h*.003f*(float)Math.sin(t*4+i),ey+h*.012f);}c.drawPath(path,p);p.setStyle(Paint.Style.FILL);}}
 p.setAlpha(255);p.setShader(null);p.setStyle(Paint.Style.FILL);
}
 void offspring(Canvas c,float w,float h,int stage,float t,float fade){
  if(stage<5)return;for(int i=0;i<2;i++){float phase=t*.23f+i*2,base=stage==5?.20f:.50f,range=stage==5?.035f:.25f,x=w*(base+range*(float)Math.sin(phase)),y=h*((stage==5?.66f:.60f)+.06f*(float)Math.sin(t*.3f+i));
   angel(c,x,y,h*(stage==5?.006f:stage==6?.020f:.040f),(float)Math.cos(phase),t,fade,i);}
 }
void angelFins(Canvas c,float hd,float bw,float wave,float flutter,int member){
 shade(0xff8ba6af,.88f);path.reset();
 path.moveTo(hd*.34f,-.34f);path.quadTo(hd*.10f,-1.08f,-hd*.54f+flutter,-1.86f-wave);path.quadTo(-hd*.36f,-1.06f,-hd*.34f,-.40f);path.close();
 path.moveTo(hd*.30f,.34f);path.quadTo(hd*.08f,1.06f,-hd*.46f+flutter,1.72f+wave);path.quadTo(-hd*.32f,1.00f,-hd*.30f,.42f);path.close();
 path.moveTo(-hd*.44f,0);path.quadTo(-hd*.88f,-.10f,-hd*1.12f,-.46f+wave);path.quadTo(-hd*.98f,0,-hd*1.12f,.46f+wave);path.quadTo(-hd*.88f,.10f,-hd*.44f,0);path.close();
 path.moveTo(hd*.16f,.06f);path.quadTo(hd*(.02f+.06f*flutter),.34f+flutter,hd*.04f,.56f+flutter);path.quadTo(hd*.24f,.36f,hd*.26f,.10f);path.close();
 for(int i=0;i<2;i++){float vx=hd*(.26f-i*.07f),tx=hd*(-.02f-i*.08f)+flutter,ey=1.92f+(member==1?.18f:0);path.moveTo(vx,.50f);path.quadTo(vx-hd*.06f+wave,1.15f,tx,ey);path.lineTo(tx+hd*.025f,ey);path.quadTo(vx-hd*.06f+wave+hd*.03f,1.15f,vx+hd*.035f,.50f);path.close();}
 emit(c);
}
void angelMarks(Canvas c,float hd,float bw,int member){
 color(0xffffffff);Shader body=member==1?pearl:silver;body.setLocalMatrix(matrix);p.setShader(body);path.reset();path.moveTo(-hd*.52f,.02f);path.cubicTo(-hd*.42f,-.80f,hd*.12f,-1.04f,hd*.58f,-.18f);path.cubicTo(hd*.72f,.10f,hd*.34f,.92f,-hd*.44f,.58f);path.close();emit(c);body.setLocalMatrix(null);
 color(0xff314650);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,size*.032f));path.reset();path.moveTo(-hd*.52f,.02f);path.cubicTo(-hd*.42f,-.80f,hd*.12f,-1.04f,hd*.58f,-.18f);path.cubicTo(hd*.72f,.10f,hd*.34f,.92f,-hd*.44f,.58f);path.close();path.moveTo(hd*.34f,-.28f);path.quadTo(hd*.20f,0,hd*.32f,.28f);emit(c);p.setStyle(Paint.Style.FILL);
 color(0xff314650);path.reset();for(int i=0;i<3;i++){float bx=(-.34f+i*.28f)*bw;path.moveTo(bx-bw*.05f,-.52f);path.quadTo(bx+bw*.07f,0,bx-bw*.015f,.54f);path.lineTo(bx+bw*.07f,.48f);path.quadTo(bx+bw*.15f,0,bx+bw*.05f,-.56f);path.close();}emit(c);
}
void angelEye(Canvas c,float hd){float eyeX=hd*.45f;color(0xff2a3942);c.drawCircle(eyeX*size,-.12f*size,.086f*size,p);color(0xffd8c591);c.drawCircle(eyeX*size,-.12f*size,.062f*size,p);color(0xff0f181e);c.drawCircle(eyeX*size,-.12f*size,.042f*size,p);}
void coryFins(Canvas c,float dir,float w,float tail,float bend){
 shade(0xff8c7f66,.85f);path.reset();path.moveTo(-dir*w*.62f,0);path.lineTo(-dir*w*1.30f,-.38f+tail);path.quadTo(-dir*w*1.10f,tail*.3f,-dir*w*1.30f,.32f+tail);path.close();path.moveTo(-dir*w*.10f,-.55f);path.quadTo(dir*w*.10f,-.86f,dir*w*.34f,-.60f);path.quadTo(dir*w*.10f,-.55f,dir*w*.26f,-.40f);path.close();path.moveTo(dir*w*.26f,.12f);path.quadTo(dir*w*.10f+bend*w,.32f+tail*.4f,dir*w*.22f+bend*w,.50f);path.quadTo(dir*w*.40f,.30f,dir*w*.36f,.12f);path.close();emit(c);
}
void coryBody(Canvas c,float dir,float w,float bend){
 shade(0xff96886c,1);path.reset();path.moveTo(-w*.78f,0);path.cubicTo(-w*.45f,-.65f,w*.65f,-.62f,w*.9f,.02f);path.lineTo(w*.55f,.25f);path.lineTo(-w*.6f,.23f);path.close();emit(c);
 shade(0xffd8c8a4,.95f);path.reset();path.moveTo(-w*.6f,.10f);path.lineTo(w*.7f,.10f);path.lineTo(w*.5f,.25f);path.lineTo(-w*.55f,.23f);path.close();emit(c);
 shade(0xff3d4240,.95f);path.reset();oval(path,-w*.40f,-.15f,.075f,.075f);oval(path,-w*.08f,-.15f,.075f,.075f);oval(path,w*.24f,-.15f,.075f,.075f);emit(c);
 shade(0xff5a5548,.9f);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,size*.022f));path.reset();for(int i=0;i<3;i++){path.moveTo(dir*w*.82f,.09f);path.quadTo(dir*w*(1.1f+i*.04f),.16f+bend*(i+1)*.4f,dir*w*(1.18f+i*.07f),.30f+i*.13f+bend);}emit(c);p.setStyle(Paint.Style.FILL);
}
void coryEye(Canvas c,float dir,float w){float eyeX=dir*w*.65f;color(0xffc9bf9e);c.drawCircle(eyeX*size,-.17f*size,.095f*size,p);color(0xff131b1e);c.drawCircle(eyeX*size,-.17f*size,.064f*size,p);}
}
