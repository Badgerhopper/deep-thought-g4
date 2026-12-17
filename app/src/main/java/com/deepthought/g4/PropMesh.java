package com.deepthought.g4;
import android.graphics.*;
final class PropMesh {
 static final class Face {final float[] v=new float[12];float depth;int color,id;}
 final Face[] faces=new Face[384];final Paint paint=new Paint(3);final Path path=new Path();int count;
 PropMesh(){for(int i=0;i<faces.length;i++)faces[i]=new Face();}
 void begin(){count=0;}
 void quad(int color,float a,float b,float c,float d,float e,float f,float g,float h,float i,float j,float k,float l){
  if(count>=faces.length)throw new IllegalStateException("Mesh capacity");
  Face face=faces[count];face.id=count++;face.color=color;float[] v=face.v;v[0]=a;v[1]=b;v[2]=c;v[3]=d;v[4]=e;v[5]=f;v[6]=g;v[7]=h;v[8]=i;v[9]=j;v[10]=k;v[11]=l;
 }
 void sphere(int color,float x,float y,float z,float radius){
  for(int row=0;row<4;row++)for(int col=0;col<8;col++){
   double a=-Math.PI/2+row*Math.PI/4,b=a+Math.PI/4,u=col*Math.PI/4,v=u+Math.PI/4;
   quad(color,x+radius*(float)(Math.cos(a)*Math.cos(u)),y+radius*(float)Math.sin(a),z+radius*(float)(Math.cos(a)*Math.sin(u)),
    x+radius*(float)(Math.cos(a)*Math.cos(v)),y+radius*(float)Math.sin(a),z+radius*(float)(Math.cos(a)*Math.sin(v)),
    x+radius*(float)(Math.cos(b)*Math.cos(v)),y+radius*(float)Math.sin(b),z+radius*(float)(Math.cos(b)*Math.sin(v)),
    x+radius*(float)(Math.cos(b)*Math.cos(u)),y+radius*(float)Math.sin(b),z+radius*(float)(Math.cos(b)*Math.sin(u)));
  }
 }
 void draw(Canvas canvas,float scale,float yaw,float pitch){
  float cy=(float)Math.cos(yaw),sy=(float)Math.sin(yaw),cx=(float)Math.cos(pitch),sx=(float)Math.sin(pitch);
  for(int n=0;n<count;n++){Face f=faces[n];f.depth=0;for(int i=0;i<12;i+=3){float x=f.v[i],y=f.v[i+1],z=f.v[i+2],xx=x*cy+z*sy,zz=-x*sy+z*cy;f.v[i]=xx;f.v[i+1]=y*cx-zz*sx;f.v[i+2]=y*sx+zz*cx;f.depth+=f.v[i+2];}}
  for(int i=1;i<count;i++){int j=i;while(j>0&&(faces[j-1].depth<faces[j].depth-.002f||(Math.abs(faces[j-1].depth-faces[j].depth)<=.002f&&faces[j-1].id>faces[j].id))){Face temp=faces[j-1];faces[j-1]=faces[j];faces[j]=temp;j--;}}
  for(int n=0;n<count;n++){Face f=faces[n];float[] v=f.v;
   float ax=v[3]-v[0],ay=v[4]-v[1],az=v[5]-v[2],bx=v[6]-v[0],by=v[7]-v[1],bz=v[8]-v[2],nx=ay*bz-az*by,ny=az*bx-ax*bz,nz=ax*by-ay*bx;
   float len=(float)Math.sqrt(nx*nx+ny*ny+nz*nz),light=.28f+.65f*Math.abs((nx*.4f-ny*.6f-nz*.69f)/Math.max(.001f,len));
   paint.setColor(Color.argb(Color.alpha(f.color),(int)(Color.red(f.color)*light),(int)(Color.green(f.color)*light),(int)(Color.blue(f.color)*light)));
   path.reset();for(int i=0;i<12;i+=3){float perspective=5/Math.max(2,5+v[i+2]),x=v[i]*scale*perspective,y=v[i+1]*scale*perspective;if(i==0)path.moveTo(x,y);else path.lineTo(x,y);}path.close();canvas.drawPath(path,paint);
  }
 }

 void box(int color,float x,float y,float z,float w,float h,float d){
  float a=x-w/2,b=x+w/2,c=y-h/2,e=y+h/2,f=z-d/2,g=z+d/2;
  quad(color,a,c,f,b,c,f,b,e,f,a,e,f);quad(color,b,c,g,a,c,g,a,e,g,b,e,g);
  quad(color,a,c,g,a,c,f,a,e,f,a,e,g);quad(color,b,c,f,b,c,g,b,e,g,b,e,f);
  quad(color,a,c,g,b,c,g,b,c,f,a,c,f);quad(color,a,e,f,b,e,f,b,e,g,a,e,g);
 }
}
