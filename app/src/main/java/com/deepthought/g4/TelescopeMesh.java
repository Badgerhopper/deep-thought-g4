package com.deepthought.g4;
import android.graphics.Canvas;
final class TelescopeMesh {
 final PropMesh mesh=new PropMesh();
 void tube(int color,float y,float z0,float z1,float radius,int steps){
  for(int i=0;i<steps;i++){double a=i*Math.PI*2/steps,b=(i+1)*Math.PI*2/steps;
   float x=radius*(float)Math.cos(a),yy=y+radius*(float)Math.sin(a),xx=radius*(float)Math.cos(b),yyy=y+radius*(float)Math.sin(b);
   mesh.quad(color,x,yy,z0,xx,yyy,z0,xx,yyy,z1,x,yy,z1);
  }
 }
 void draw(Canvas c,float size,float q,int sessions){
  mesh.begin();float adjust=Math.max(0,Math.min(1,(q-10)/8))*Math.max(0,Math.min(1,(57-q)/8));
  tube(0xff8eaba8,-1.05f,-1.05f,.55f,.31f,20);
  tube(0xff455d68,-1.05f,-1.14f,-.92f,.36f,20);
  tube(0xff657e84,-1.05f,.55f,.85f,.15f,12);
  for(int i=0;i<16;i++){double a=i*Math.PI/8,b=(i+1)*Math.PI/8;
   mesh.quad(0xff3b7286,0,-1.05f,-1.145f,.28f*(float)Math.cos(a),-1.05f+.28f*(float)Math.sin(a),-1.145f,.28f*(float)Math.cos(b),-1.05f+.28f*(float)Math.sin(b),-1.145f,0,-1.05f,-1.145f);
  }
  mesh.box(0xff526a71,0,-.42f,0,.13f,.8f,.13f);
  mesh.box(0xff566d6b,0,.02f,0,1.5f,.12f,.65f);
  mesh.box(0xffb0a47a,.38f,-1.04f,.10f,.16f,.20f,.17f);
  if(adjust>0)mesh.sphere(0xffbde6d6,.51f+(1-adjust)*.7f,-1.04f,.10f,.16f);
  mesh.draw(c,size,-.50f+.20f*(float)Math.sin(q*.055f),-.23f);
 }
}
