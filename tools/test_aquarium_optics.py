#!/usr/bin/env python3
"""Desktop raster check of the aquarium eye resampling path, not Android GPU validation."""
from pathlib import Path
import subprocess,tempfile
root=Path(__file__).resolve().parents[1]
stubs={
"Bitmap":r'public class Bitmap {public enum Config {ARGB_8888} public static int created;public final java.awt.image.BufferedImage image;private Bitmap(int w,int h){image=new java.awt.image.BufferedImage(w,h,java.awt.image.BufferedImage.TYPE_INT_ARGB);}public static Bitmap createBitmap(int w,int h,Config config){created++;return new Bitmap(w,h);}}',
"Path":r'public class Path {java.awt.geom.Path2D.Float shape=new java.awt.geom.Path2D.Float();public void reset(){shape.reset();}public void moveTo(float x,float y){shape.moveTo(x,y);}public void lineTo(float x,float y){shape.lineTo(x,y);}public void cubicTo(float a,float b,float c,float d,float e,float f){shape.curveTo(a,b,c,d,e,f);}public void close(){shape.closePath();}}',
"RectF":r'public class RectF {public float left,top,right,bottom;public void set(float l,float t,float r,float b){left=l;top=t;right=r;bottom=b;}}',
"Color":r'public class Color {public static final int TRANSPARENT=0;}',
"PorterDuff":r'public class PorterDuff {public enum Mode {CLEAR,SRC_ATOP}}',
"PorterDuffColorFilter":r'public class PorterDuffColorFilter {public PorterDuffColorFilter(int c,PorterDuff.Mode m){}}',
"Paint":r'public class Paint {public static final int ANTI_ALIAS_FLAG=1,FILTER_BITMAP_FLAG=2;public enum Style{FILL,STROKE} public float width=1;public int alpha=255;public Object tint;public boolean filtered;public Paint(int flags){filtered=(flags&FILTER_BITMAP_FLAG)!=0;}public void setColor(int c){alpha=c>>>24;}public void setStyle(Style s){}public void setStrokeWidth(float f){width=f;}public void setColorFilter(PorterDuffColorFilter f){tint=f;}public void setAlpha(int a){alpha=a;}}',
"Canvas":r'''public class Canvas {
 java.awt.Graphics2D g;final java.awt.image.BufferedImage image;public java.util.ArrayDeque<java.awt.Graphics2D> stack=new java.util.ArrayDeque<>();
 public Canvas(Bitmap b){image=b.image;g=image.createGraphics();}
 public void drawColor(int c,PorterDuff.Mode mode){g.setComposite(java.awt.AlphaComposite.Clear);g.fillRect(0,0,image.getWidth(),image.getHeight());g.setComposite(java.awt.AlphaComposite.SrcOver);}
 public void save(){stack.push(g);g=(java.awt.Graphics2D)g.create();}
 public void restore(){g.dispose();g=stack.pop();}
 public void translate(float a,float b){g.translate(a,b);}
 public void scale(float a,float b){g.scale(a,b);}
 public void eye(float left,float top,float right,float bottom){g.setComposite(java.awt.AlphaComposite.SrcOver);g.setColor(java.awt.Color.WHITE);g.fill(new java.awt.geom.Rectangle2D.Float(left,top,right-left,bottom-top));}
 public int meshes;public float rowShiftRange;
 public void drawPath(Path p,Paint paint){} 
 public void drawBitmapMesh(Bitmap b,int cols,int rows,float[] verts,int offset,int[] colors,int co,Paint paint){
  meshes++;float min=Float.MAX_VALUE,max=-Float.MAX_VALUE;
  for(int row=0;row<=rows;row++){float shift=verts[row*(cols+1)*2];min=Math.min(min,shift);max=Math.max(max,shift);}
  rowShiftRange=max-min;for(float v:verts)if(!Float.isFinite(v))throw new AssertionError("invalid refraction mesh");
  g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER,paint.alpha/255f));g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  float dx=b.image.getWidth()/(float)cols,dy=b.image.getHeight()/(float)rows;
  for(int y=0;y<rows;y++)for(int x=0;x<cols;x++){
   int a=(y*(cols+1)+x)*2,bb=a+2,d=a+(cols+1)*2,c=d+2;
   triangle(b,x*dx,y*dy,dx,dy,verts,a,bb,c,false);triangle(b,x*dx,y*dy,dx,dy,verts,a,c,d,true);
  }
 }
 void triangle(Bitmap b,float sx,float sy,float dx,float dy,float[] v,int a,int bidx,int c,boolean lower){
  double ax=v[a],ay=v[a+1],bx=v[bidx],by=v[bidx+1],cx=v[c],cy=v[c+1];
  double xx=lower?(bx-cx)/dx:(bx-ax)/dx,yx=lower?(by-cy)/dx:(by-ay)/dx,xy=lower?(cx-ax)/dy:(cx-bx)/dy,yy=lower?(cy-ay)/dy:(cy-by)/dy;
  java.awt.geom.AffineTransform map=new java.awt.geom.AffineTransform(xx,yx,xy,yy,ax-xx*sx-xy*sy,ay-yx*sx-yy*sy);
  java.awt.geom.Path2D.Float clip=new java.awt.geom.Path2D.Float();clip.moveTo(ax,ay);clip.lineTo(bx,by);clip.lineTo(cx,cy);clip.closePath();java.awt.Graphics2D part=(java.awt.Graphics2D)g.create();part.clip(clip);part.drawImage(b.image,map,null);part.dispose();
 }
 public void drawBitmap(Bitmap b,Object src,RectF dst,Paint p){
  if(!p.filtered)throw new AssertionError("eye must use filtered upsampling");
  g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER,p.alpha/255f));
  g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
  java.awt.geom.AffineTransform tx=new java.awt.geom.AffineTransform();tx.translate(dst.left,dst.top);tx.scale((dst.right-dst.left)/b.image.getWidth(),(dst.bottom-dst.top)/b.image.getHeight());g.drawImage(b.image,tx,null);
 }
}'''
}
eye=r'''package com.deepthought.g4;
import android.graphics.*;
final class EyeSurface {int calls;void draw(Canvas c,float x,float y,float rx,float ry,float radius,int color,long now,int index){calls++;c.eye(x-rx,y-ry,x+rx,y+ry);}}'''
harness=r'''package com.deepthought.g4;
import android.graphics.*;
public class OpticsRegression {
 static int alpha(Bitmap b,int x,int y){return b.image.getRGB(x,y)>>>24;}
 static void check(boolean okay,String message){if(!okay)throw new AssertionError(message);}
 public static void main(String[] args){
  Bitmap crisp=Bitmap.createBitmap(400,200,Bitmap.Config.ARGB_8888),soft=Bitmap.createBitmap(400,200,Bitmap.Config.ARGB_8888);
  Canvas a=new Canvas(crisp),b=new Canvas(soft);EyeSurface surface=new EyeSurface();AquariumOptics optics=new AquariumOptics();int baseline=Bitmap.created;
  optics.draw(a,surface,200,100,73,42,10,0xffffffff,0,0,0);
  check(Bitmap.created==baseline,"normal mode allocates no optics buffers");
  optics.draw(b,surface,200,100,73,42,10,0xffffffff,0,0,1);
  int crispEdges=0,softEdges=0;for(int x=120;x<138;x++){int ca=alpha(crisp,x,100),sa=alpha(soft,x,100);if(ca>0&&ca<200)crispEdges++;if(sa>0&&sa<200)softEdges++;}
  check(softEdges>crispEdges,"filtered water edge");check(b.meshes==1&&b.rowShiftRange>3,"water visibly bends the eye image");check(alpha(soft,200,100)>=230,"eye center remains readable");check(alpha(soft,100,100)==0,"eye padding stays transparent");
  optics.draw(b,surface,200,100,73,42,10,0xffffffff,0,1,1);
  check(Bitmap.created==baseline+2,"one small buffer per eye");
  for(int i=0;i<300;i++){b.drawColor(0,PorterDuff.Mode.CLEAR);optics.draw(b,surface,200,100,73,42,10,0xffffffff,i,i&1,1);}
  check(Bitmap.created==baseline+2,"steady eye animation does not allocate bitmaps");check(alpha(soft,100,100)==0,"old poses cleared");
  check(optics.paint.alpha==255&&optics.paint.tint==null,"optics paint resets");int calls=surface.calls;
  optics.draw(b,surface,200,100,.5f,.5f,0,0xffffffff,0,0,1);check(surface.calls==calls,"tiny closed eye skipped");
  check(a.stack.isEmpty()&&b.stack.isEmpty(),"canvas state preserved");
  System.out.println("PASS aquarium eye refraction, readable center, sharp fallback, clear padding and two-buffer reuse (desktop raster; not phone GPU)");
 }
}'''
with tempfile.TemporaryDirectory() as directory:
 work=Path(directory);graphics=work/"android/graphics";graphics.mkdir(parents=True);files=[]
 for name,body in stubs.items():
  path=graphics/(name+".java");path.write_text("package android.graphics;\n"+body);files.append(str(path))
 fake=work/"EyeSurface.java";fake.write_text(eye);test=work/"OpticsRegression.java";test.write_text(harness)
 source=root/"app/src/main/java/com/deepthought/g4/AquariumOptics.java"
 subprocess.run(["javac","--release","8","-d",str(work),*files,str(fake),str(test),str(source)],check=True)
 subprocess.run(["java","-Djava.awt.headless=true","-cp",str(work),"com.deepthought.g4.OpticsRegression"],check=True)
