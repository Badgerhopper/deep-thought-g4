package com.deepthought.g4;
import android.graphics.Canvas;import android.graphics.Paint;
final class TelescopeMesh {
 final PropMesh mesh=new PropMesh();final Paint starPaint=new Paint(3);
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
  if(adjust>0)mesh.sphere(0xffbde6d6,.51f+(1-adjust)*.7f,-1.04f+.045f*(float)Math.sin(q*.45f)*adjust,.10f-.04f*(float)Math.cos(q*.45f)*adjust,.16f);
  mesh.draw(c,size,yaw(q),-.23f);
 }

 static float yaw(float q){return -.50f+.20f*(float)Math.sin(q*.055f);}
 static float look(float q){return Math.max(0,Math.min(1,(q-12)/9))*Math.max(0,Math.min(1,(66-q)/8));}
 static float eyeX(float q){float z=.87f,xx=z*(float)Math.sin(yaw(q)),zz=z*(float)Math.cos(yaw(q));float depth=-1.05f*(float)Math.sin(-.23f)+zz*(float)Math.cos(-.23f);return xx*5/(5+depth);}
 static float eyeY(float q){float zz=.87f*(float)Math.cos(yaw(q)),y=-1.05f*(float)Math.cos(-.23f)-zz*(float)Math.sin(-.23f),depth=-1.05f*(float)Math.sin(-.23f)+zz*(float)Math.cos(-.23f);return y*5/(5+depth);}
 void stars(Canvas c,float w,float h,float q){
  float fade=look(q);
  for(int i=0;i<22;i++){
   float x=w*(.06f+(i*37%97)/97f*.88f),y=h*(.08f+(i*53%89)/89f*.47f),depth=.65f+(i%4)*.12f;
   float twinkle=.5f+.5f*(float)Math.sin(q*.14f+i),radius=Math.max(1.5f,h*.004f*depth);
   int alpha=(int)(fade*(155+85*twinkle)*depth);
   starPaint.setColor(((int)(alpha*.18f)<<24)|0x9bcfe8);c.drawCircle(x,y,radius*2.5f,starPaint);
   starPaint.setColor((alpha<<24)|0xe5f5ff);c.drawCircle(x,y,radius,starPaint);
  }
 }
}
