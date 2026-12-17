package com.deepthought.g4;
import android.graphics.*;
final class BookMesh {
 static final class Face {final float[] v=new float[12];float depth;int color,id;}
 final Face[] faces=new Face[40];final Paint paint=new Paint(3);final Path path=new Path();int count;float yaw,pitch;
 BookMesh(){for(int i=0;i<faces.length;i++)faces[i]=new Face();}
 void face(int color,float x0,float y0,float z0,float x1,float y1,float z1,float x2,float y2,float z2,float x3,float y3,float z3){
  Face f=faces[count];f.id=count++;float[] v=f.v;v[0]=x0;v[1]=y0;v[2]=z0;v[3]=x1;v[4]=y1;v[5]=z1;v[6]=x2;v[7]=y2;v[8]=z2;v[9]=x3;v[10]=y3;v[11]=z3;f.color=color;
 }
 void panel(float sign,float angle){
  float x=sign*1.35f*(float)Math.cos(angle),z=.15f+1.35f*(float)Math.sin(angle),thick=.10f;
  face(0xff537879,0,-.8f,0,x,-.8f,z,x,.8f,z,0,.8f,0);
  face(0xff223e4a,0,-.8f,thick,x,-.8f,z+thick,x,.8f,z+thick,0,.8f,thick);
  face(0xffb1a578,0,-.8f,0,x,-.8f,z,x,-.8f,z+thick,0,-.8f,thick);
  face(0xff314c55,x,-.8f,z,x,.8f,z,x,.8f,z+thick,x,-.8f,z+thick);
  // Page block sits on the far (reader-facing) side of each cover.
  float px=x*.94f,pz=z*.94f;
  face(0xffeee6cd,.04f*sign,-.75f,.12f,px,-.75f,pz+.12f,px,-.75f,pz+.21f,.04f*sign,-.75f,.21f);
  face(0xffc8c0aa,px,-.75f,pz+.12f,px,.75f,pz+.12f,px,.75f,pz+.21f,px,-.75f,pz+.21f);
 }
 void draw(Canvas c,float size,float q){
  count=0;yaw=.30f*(float)Math.sin(q*.065f);pitch=-.28f+.06f*(float)Math.sin(q*.09f);
  float hinge=.27f+.025f*(float)Math.sin(q*.15);
  panel(-1,hinge);panel(1,hinge);
  face(0xff1c3039,-.06f,-.82f,-.025f,.06f,-.82f,-.025f,.06f,.82f,-.025f,-.06f,.82f,-.025f);
  if(q>27&&q<39){
   float turn=(q-27)/12,angle=turn*(float)Math.PI;
   // A curved leaf is a strip mesh, with each segment occupying real depth.
   for(int i=0;i<8;i++){float u=i/8f,v=(i+1)/8f;
    float xa=1.22f*u*(float)Math.cos(angle),xb=1.22f*v*(float)Math.cos(angle);
    float za=.22f+1.22f*u*(float)Math.sin(angle),zb=.22f+1.22f*v*(float)Math.sin(angle);
    float ya=-.75f-.25f*(float)Math.sin(u*Math.PI)*(float)Math.sin(angle),yb=-.75f-.25f*(float)Math.sin(v*Math.PI)*(float)Math.sin(angle);
    face(0xfff0e9d4,xa,ya,za,xb,yb,zb,xb,.74f,zb,xa,.74f,za);
   }
  }
  float cy=(float)Math.cos(yaw),sy=(float)Math.sin(yaw),cx=(float)Math.cos(pitch),sx=(float)Math.sin(pitch);
  for(int n=0;n<count;n++){Face f=faces[n];f.depth=0;for(int i=0;i<12;i+=3){float x=f.v[i],y=f.v[i+1],z=f.v[i+2],xx=x*cy+z*sy,zz=-x*sy+z*cy;f.v[i]=xx;f.v[i+1]=y*cx-zz*sx;f.v[i+2]=y*sx+zz*cx;f.depth+=f.v[i+2];}}
  for(int i=1;i<count;i++){int j=i;while(j>0&&(faces[j-1].depth<faces[j].depth-.002f||(Math.abs(faces[j-1].depth-faces[j].depth)<=.002f&&faces[j-1].id>faces[j].id))){Face temp=faces[j-1];faces[j-1]=faces[j];faces[j]=temp;j--;}}
  c.save();c.translate(0,-size*.75f);
  for(int n=0;n<count;n++){Face f=faces[n];float[] v=f.v;
   float ax=v[3]-v[0],ay=v[4]-v[1],az=v[5]-v[2],bx=v[6]-v[0],by=v[7]-v[1],bz=v[8]-v[2];
   float nx=ay*bz-az*by,ny=az*bx-ax*bz,nz=ax*by-ay*bx,len=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);
   float light=.38f+.60f*Math.abs((nx*.3f-ny*.55f-nz*.78f)/Math.max(.001f,len));
   paint.setColor(Color.rgb((int)(Color.red(f.color)*light),(int)(Color.green(f.color)*light),(int)(Color.blue(f.color)*light)));
   path.reset();for(int i=0;i<12;i+=3){float perspective=5/(5+v[i+2]),x=v[i]*size*perspective,y=v[i+1]*size*perspective;if(i==0)path.moveTo(x,y);else path.lineTo(x,y);}path.close();c.drawPath(path,paint);
  }
  float turn=Math.max(0,Math.min(1,(q-27)/12)),reach=Math.min(1,Math.max(0,(q-23)/5))*Math.min(1,Math.max(0,(43-q)/5));
  hand(c,size,-1.30f*(float)Math.cos(hinge)-HandMotion.gap(HandMotion.reach(q,3,72)),.40f+HandMotion.adjust(q,0),.05f+1.30f*(float)Math.sin(hinge));
  hand(c,size,1.30f*(float)Math.cos(hinge)-reach*turn*2.6f+HandMotion.gap(HandMotion.reach(q,5,70)),.40f-reach*1.22f+HandMotion.adjust(q,2),.05f+1.30f*(float)Math.sin(hinge)+reach*(float)Math.sin(turn*Math.PI)*1.0f);
  c.restore();
 }

 void hand(Canvas c,float size,float x,float y,float z){
  float xx=x*(float)Math.cos(yaw)+z*(float)Math.sin(yaw),zz=-x*(float)Math.sin(yaw)+z*(float)Math.cos(yaw);
  float yy=y*(float)Math.cos(pitch)-zz*(float)Math.sin(pitch);zz=y*(float)Math.sin(pitch)+zz*(float)Math.cos(pitch);
  float projection=5/(5+zz),px=xx*size*projection,py=yy*size*projection,r=size*.18f*projection;
  paint.setShader(new RadialGradient(px-r*.3f,py-r*.3f,r*1.5f,new int[]{0xfff0fff5,0xffa5dccf,0xff375f6c},null,Shader.TileMode.CLAMP));
  c.drawCircle(px,py,r,paint);paint.setShader(null);
 }
}
