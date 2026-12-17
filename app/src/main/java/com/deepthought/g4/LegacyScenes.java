package com.deepthought.g4;
import android.graphics.*;
final class LegacyScenes {
 final Paint p=new Paint(3);final RectF dst=new RectF();final PropMesh camera=new PropMesh();Bitmap bubble;
 float ease(float t){t=Math.max(0,Math.min(1,t));return t*t*(3-2*t);}
 float tap(float t,float at){return ease((t-at)/.06f)*ease((at+.28f-t)/.16f);}
 void bubbleTexture(){
  if(bubble!=null)return;bubble=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(bubble);
  p.setShader(new RadialGradient(52,43,67,new int[]{0x087ed6e4,0x117eaaca,0x559bddc8},new float[]{0,.72f,1},Shader.TileMode.CLAMP));c.drawCircle(64,64,60,p);
  p.setShader(new SweepGradient(64,64,new int[]{0x99d5a9eb,0x99a9e9d4,0x99e8c994,0x99d5a9eb},null));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);c.drawCircle(64,64,60,p);p.setShader(null);p.setColor(0xbbf3fff9);p.setStrokeWidth(3);c.drawArc(20,18,108,108,205,65,false,p);p.setStyle(Paint.Style.FILL);
 }
 void draw(Canvas c,float w,float h,float t,int id){
  p.setShader(null);p.setAlpha(255);
  if(id==2){
   float approach=ease((t-.5f)/1.3f)*ease((7.6f-t)/1.3f),hit=tap(t,2.2f)+tap(t,3.1f)+tap(t,4.0f);
   float x=w*.70f,y=h*(1.13f-.57f*approach),r=h*(.032f+.023f*approach+.008f*hit);
   p.setShader(new RadialGradient(x-r*.3f,y-r*.3f,r*1.5f,new int[]{0xfff2fff5,0xffabd8ce,0xff395e67},null,Shader.TileMode.CLAMP));c.drawCircle(x,y,r,p);p.setShader(null);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(h*.002f);
   for(int i=0;i<3;i++){float age=t-(2.2f+i*.9f);if(age>=0&&age<.5f){p.setColor(((int)(90*(1-age/.5f))<<24)|0xbddde0);c.drawCircle(x,y,h*(.05f+age*.15f),p);}}
   p.setStyle(Paint.Style.FILL);
  }else if(id==9){
   bubbleTexture();
   for(int i=0;i<4;i++){
    float z=1.1f+.35f*(float)Math.sin(t*.55f+i),r=h*(.035f+i*.007f)/z;
    float x=w*(.15f+i*.22f+.04f*(float)Math.sin(t*.7f+i)),y=h*(.88f-t*.075f+i*.035f);
    if(i==0){float focus=ease((t-3)/2);x+=(w*.63f-x)*focus;y+=(h*.44f-y)*focus;if(t>=6){if(t<6.45f){float burst=(t-6)/.45f;p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(h*.002f);p.setColor(((int)(150*(1-burst))<<24)|0xc3e4de);c.drawCircle(x,y,r*(1+burst*.8f),p);p.setStyle(Paint.Style.FILL);for(int n=0;n<6;n++){double angle=n*Math.PI/3;p.setColor(((int)(180*(1-burst))<<24)|0xc3e4de);c.drawCircle(x+(float)Math.cos(angle)*r*burst*2,y+(float)Math.sin(angle)*r*burst*2,h*.003f,p);}}continue;}}
    p.setColor(Color.WHITE);p.setAlpha((int)(210*ease(t/.8f)*ease((10-t)/1.2f)));dst.set(x-r,y-r,x+r,y+r);c.drawBitmap(bubble,null,dst,p);
   }p.setAlpha(255);
  }else if(id==11){
   float enter=ease(t/1.3f)*ease((10-t)/1.5f);camera.begin();
   camera.box(0xff526c75,0,0,0,1.6f,.95f,.50f);camera.box(0xff7b969a,-.34f,-.55f,0,.52f,.22f,.4f);
   camera.box(0xffd5e1d0,.5f,-.26f,-.28f,.28f,.18f,.06f);
   for(int n=0;n<20;n++){double a=n*Math.PI/10,b=(n+1)*Math.PI/10;float x=.36f*(float)Math.cos(a),y=.36f*(float)Math.sin(a),xx=.36f*(float)Math.cos(b),yy=.36f*(float)Math.sin(b);
    camera.quad(0xff2e424f,x,y,-.26f,xx,yy,-.26f,xx,yy,-.65f,x,y,-.65f);camera.quad(0xff37677b,0,0,-.66f,x,y,-.66f,xx,yy,-.66f,0,0,-.66f);
   }
   c.save();c.translate(w*.73f,h*(1.14f-.38f*enter));camera.draw(c,h*.13f,-.20f,.08f);c.restore();
   float flash=tap(t,6.3f);if(flash>0){float x=w*.78f,y=h*.71f;p.setShader(new RadialGradient(x,y,h*.30f,new int[]{((int)(flash*170)<<24)|0xf7fff3,0x00ffffff},null,Shader.TileMode.CLAMP));c.drawCircle(x,y,h*.30f,p);p.setShader(null);}
  }
 }
}
