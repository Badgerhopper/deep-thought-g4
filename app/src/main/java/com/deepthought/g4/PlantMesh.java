package com.deepthought.g4;
import android.graphics.Canvas;
final class PlantMesh {
 final PropMesh mesh=new PropMesh();
 float ease(float x){x=Math.max(0,Math.min(1,x));return x*x*(3-2*x);}
 void tube(int color,float ax,float ay,float az,float bx,float by,float bz,float ra,float rb,int count){
  float dx=bx-ax,dy=by-ay,dz=bz-az,len=(float)Math.sqrt(dx*dx+dy*dy+dz*dz);if(len<.001f)return;dx/=len;dy/=len;dz/=len;
  float ux=Math.abs(dy)>.9f?0:-dz,uy=Math.abs(dy)>.9f?-dz:0,uz=Math.abs(dy)>.9f?dy:dx;
  float un=(float)Math.sqrt(ux*ux+uy*uy+uz*uz);ux/=un;uy/=un;uz/=un;
  float vx=dy*uz-dz*uy,vy=dz*ux-dx*uz,vz=dx*uy-dy*ux;
  for(int i=0;i<count;i++){double a=i*Math.PI*2/count,b=(i+1)*Math.PI*2/count;
   float u=(float)Math.cos(a),v=(float)Math.sin(a),uu=(float)Math.cos(b),vv=(float)Math.sin(b);
   float x=ux*u+vx*v,y=uy*u+vy*v,z=uz*u+vz*v,xx=ux*uu+vx*vv,yy=uy*uu+vy*vv,zz=uz*uu+vz*vv;
   mesh.quad(color,ax+x*ra,ay+y*ra,az+z*ra,ax+xx*ra,ay+yy*ra,az+zz*ra,bx+xx*rb,by+yy*rb,bz+zz*rb,bx+x*rb,by+y*rb,bz+z*rb);
  }
 }
 void draw(Canvas c,float size,float q,int days){
  mesh.begin();tube(0xffbd895e,0,.75f,0,0,0,0,.56f,.82f,20);
  tube(0xffdfaa7b,0,.02f,0,0,-.11f,0,.89f,.89f,20);
  for(int i=0;i<16;i++){double a=i*Math.PI/8,b=(i+1)*Math.PI/8;
   mesh.quad(0xff463b2b,0,-.04f,0,.81f*(float)Math.cos(a),-.04f,.81f*(float)Math.sin(a),.81f*(float)Math.cos(b),-.04f,.81f*(float)Math.sin(b),0,-.04f,0);
  }
  float height=Math.min(2.05f,.65f+Math.max(0,days)*.12f),sway=.045f*(float)Math.sin(q*.13);
  tube(0xff608b50,0,-.04f,0,sway,-height,0,.035f,.018f,8);
  int leaves=Math.min(7,Math.max(2,days+2));
  for(int i=0;i<leaves;i++){float y=-height*(i+1)/(leaves+1),dir=i%2==0?-1:1,tip=sway+dir*.65f,z=(i%3-1)*.22f;
   mesh.quad(0xff86b862,sway,y,0,sway+dir*.3f,y-.25f,z-.12f,tip,y-.20f,z,sway+dir*.28f,y+.04f,z+.12f);
   mesh.quad(0xff467646,sway,y,0,sway+dir*.28f,y+.04f,z+.12f,tip,y-.20f,z,sway+dir*.3f,y-.08f,z-.05f);
  }
  if(days>=7)for(int i=0;i<5;i++){double a=i*Math.PI*2/5;float x=sway+.24f*(float)Math.cos(a),z=.24f*(float)Math.sin(a);
   mesh.quad(0xffedbe77,sway,-height,0,x-.1f,-height-.13f,z,x,-height-.22f,z,x+.1f,-height-.10f,z);
  }
  float pouring=ease((q-10)/8)*ease((48-q)/9);
  if(pouring>0){float x=-1.35f-(1-pouring)*1.2f,y=-1.8f-(1-pouring)*.6f;
   tube(0xff8fb8b8,x,y,0,x+.10f,y-.55f,0,.32f,.29f,12);
   tube(0xffa9d0ca,x+.2f,y-.14f,0,-.35f,y-.05f,0,.12f,.06f,8);
   mesh.sphere(0xffb9e7d5,x-.32f-HandMotion.gap(pouring)*.4f,y-.20f+HandMotion.adjust(q,1),-.1f,.17f);
   for(int i=0;i<3;i++){float fall=(q*.10f+i/3f)%1;mesh.sphere(0xff91d3dd,-.35f+fall*.25f,y-.05f+fall*(-y-.05f),.04f+i*.045f,.035f);}
  }
  mesh.draw(c,size,-.22f+.08f*(float)Math.sin(q*.05),.23f);
 }
}
