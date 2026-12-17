package com.deepthought.g4;
import android.graphics.Canvas;
final class MugMesh {
 final PropMesh mesh=new PropMesh();
 float ease(float t){t=Math.max(0,Math.min(1,t));return t*t*(3-2*t);}
 void draw(Canvas c,float size,float seconds){
  mesh.begin();float sip=(float)Math.sin(Math.max(0,Math.min(1,(seconds-3)/4))*Math.PI),pitch=.22f+.12f*sip,yaw=-.25f+.40f*sip;
  for(int n=0;n<24;n++){
   double a=n*Math.PI/12,b=(n+1)*Math.PI/12;float x=(float)Math.cos(a),z=(float)Math.sin(a),xx=(float)Math.cos(b),zz=(float)Math.sin(b);
   mesh.quad(0xffbed2cb,x*.72f,.8f,z*.72f,xx*.72f,.8f,zz*.72f,xx*.82f,-.8f,zz*.82f,x*.82f,-.8f,z*.82f);
   mesh.quad(0xffe1e8d8,x*.82f,-.8f,z*.82f,xx*.82f,-.8f,zz*.82f,xx*.69f,-.8f,zz*.69f,x*.69f,-.8f,z*.69f);
   mesh.quad(0xff7c958d,x*.69f,-.8f,z*.69f,xx*.69f,-.8f,zz*.69f,xx*.65f,-.42f,zz*.65f,x*.65f,-.42f,z*.65f);
   mesh.quad(n%4==0?0xff684a32:0xff493126,0,-.55f,0,x*.67f,-.55f+z*.67f*(float)Math.tan(pitch),z*.67f,xx*.67f,-.55f+zz*.67f*(float)Math.tan(pitch),zz*.67f,0,-.55f,0);
  }
  for(int n=0;n<16;n++)for(int k=0;k<6;k++){
   double a=n*Math.PI*2/16,b=(n+1)*Math.PI*2/16,u=k*Math.PI/3,v=(k+1)*Math.PI/3;
   float ra=.39f+.10f*(float)Math.cos(u),rb=.39f+.10f*(float)Math.cos(v),za=.10f*(float)Math.sin(u),zb=.10f*(float)Math.sin(v);
   mesh.quad(0xffa9c6bf,1.01f+ra*(float)Math.cos(a),ra*1.35f*(float)Math.sin(a),za,1.01f+ra*(float)Math.cos(b),ra*1.35f*(float)Math.sin(b),za,1.01f+rb*(float)Math.cos(b),rb*1.35f*(float)Math.sin(b),zb,1.01f+rb*(float)Math.cos(a),rb*1.35f*(float)Math.sin(a),zb);
  }
  float reach=ease((seconds-.4f)/1.1f)*ease((9.6f-seconds)/1.2f),adjust=ease((seconds-3)/.4f)*ease((5-seconds)/.5f);
  mesh.sphere(0xffe1fff0,-.90f-(1-reach)*.8f,.26f+.035f*(float)Math.sin(seconds*2),-.25f-.05f*adjust,.18f);
  mesh.sphere(0xffe1fff0,1.50f+(1-reach)*.8f,.13f-.10f*adjust,-.05f+.035f*(float)Math.cos(seconds*2.3f),.18f);
  mesh.draw(c,size,yaw,pitch);
 }
}
