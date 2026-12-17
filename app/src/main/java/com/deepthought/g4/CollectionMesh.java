package com.deepthought.g4;
import android.graphics.Canvas;
final class CollectionMesh {
 final PropMesh mesh=new PropMesh();static final int[] COLORS={0xffa8cfb0,0xff8ebfce,0xffd7b67b,0xffb89bcf,0xffc78e7d};
 float ease(float t){t=Math.max(0,Math.min(1,t));return t*t*(3-2*t);}
 void box(int color,float x,float y,float z,float w,float h,float d){
  float a=x-w/2,b=x+w/2,c=y-h/2,e=y+h/2,f=z-d/2,g=z+d/2;
  mesh.quad(color,a,c,f,b,c,f,b,e,f,a,e,f);mesh.quad(color,b,c,g,a,c,g,a,e,g,b,e,g);
  mesh.quad(color,a,c,g,a,c,f,a,e,f,a,e,g);mesh.quad(color,b,c,f,b,c,g,b,e,g,b,e,f);
  mesh.quad(color,a,c,g,b,c,g,b,c,f,a,c,f);mesh.quad(color,a,e,f,b,e,f,b,e,g,a,e,g);
 }
 void gem(int color,float x,float y,float z,float yaw){
  for(int n=0;n<6;n++){double a=yaw+n*Math.PI/3,b=yaw+(n+1)*Math.PI/3;
   float ax=x+.24f*(float)Math.cos(a),az=z+.24f*(float)Math.sin(a),bx=x+.24f*(float)Math.cos(b),bz=z+.24f*(float)Math.sin(b);
   mesh.quad(color,x,y-.38f,z,ax,y-.08f,az,bx,y-.08f,bz,x,y-.38f,z);
   mesh.quad(color,x,y+.15f,z,bx,y-.08f,bz,ax,y-.08f,az,x,y+.15f,z);
  }
 }
 void draw(Canvas c,float size,float q,int collected){
  mesh.begin();
  box(0xff536b71,0,.15f,0,3.3f,.16f,1.05f);
  box(0xffa2a88d,0,.015f,.51f,3.3f,.14f,.09f);
  box(0xff839b99,0,.015f,-.51f,3.3f,.14f,.09f);
  box(0xff839b99,-1.61f,.015f,0,.09f,.14f,1.05f);
  box(0xff839b99,1.61f,.015f,0,.09f,.14f,1.05f);
  int count=Math.min(5,Math.max(1,collected+1)),selected=(int)(Math.max(0,collected)%count);
  float lift=ease((q-12)/12)*ease((67-q)/14),inspect=ease((q-27)/22);
  for(int i=0;i<count;i++){
   float x=-1.15f+i*.57f,y=-.13f,z=(i%2==0?.13f:-.13f);
   if(i==selected){x=x*(1-lift);y-=lift*1.25f;z-=lift*.25f;}
   gem(COLORS[i],x,y,z,i*.6f+(i==selected?inspect*2.7f:0));
  }
  if(lift>0){
   float originalX=-1.15f+selected*.57f,objectX=originalX*(1-lift),objectY=-.13f-lift*1.25f,z=(selected%2==0?.13f:-.13f)-lift*.25f;
   mesh.sphere(0xffbce9d7,objectX-.28f-HandMotion.gap(HandMotion.reach(q,10,62)),objectY+.02f+HandMotion.adjust(q,0),z-.1f,.15f);
   mesh.sphere(0xffbce9d7,objectX+.28f+HandMotion.gap(HandMotion.reach(q,12,65)),objectY+.02f+HandMotion.adjust(q,2),z-.1f,.15f);
  }
  mesh.draw(c,size,-.20f+.10f*(float)Math.sin(q*.055f),.31f);
 }
}
