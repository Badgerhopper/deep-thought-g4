#!/usr/bin/env python3
"""Cached shadow geometry/pixels against a reference gradient on a desktop Canvas adapter."""
from pathlib import Path
import ast,subprocess,tempfile
root=Path(__file__).resolve().parents[1]
tree=ast.parse((root/'tools/test_face_rendering.py').read_text())
stubs=next(ast.literal_eval(n.value) for n in tree.body if isinstance(n,ast.Assign) and any(isinstance(t,ast.Name) and t.id=='stubs' for t in n.targets))
stubs['Matrix']=stubs['Matrix'].replace('public void reset()', 'public void setValues(float[] v){tx.setTransform(v[0],v[3],v[1],v[4],v[2],v[5]);}public void reset()')
stubs['Path']=stubs['Path'].replace('public class Path {','public class Path {public static int created;public Path(){created++;}').replace('public void reset()', 'public void lineTo(float x,float y){shape.lineTo(x,y);}public void reset()')
stubs['RadialGradient']=stubs['RadialGradient'].replace('new java.awt.RadialGradientPaint(x,y,r,f,c)', 'new java.awt.RadialGradientPaint(new java.awt.geom.Point2D.Float(x,y),r,new java.awt.geom.Point2D.Float(x,y),f,c,java.awt.MultipleGradientPaint.CycleMethod.NO_CYCLE,java.awt.MultipleGradientPaint.ColorSpaceType.SRGB,tx)')
harness=r'''package com.deepthought.g4;
import android.graphics.*;
public class EyeShadowRegression {
 public static void main(String[] args){EyeShadow shadow=new EyeShadow();Bitmap b=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);int paths=Path.created,shaders=Shader.created;Canvas.raster=false;for(int i=0;i<6000;i++){float r=1+i%40;shadow.draw(c,64,64,r,r*.8f);shadow.eyelid(c,64,64,r,r*.8f,i%2==0?.4f:-.4f);if(shadow.paint.shader!=null||c.stack.size()!=0||shadow.paint.alpha!=255)throw new AssertionError("shadow drawing state");}if(Path.created!=paths||Shader.created!=shaders)throw new AssertionError("per-frame shadow allocation");Canvas.raster=true;
  for(int i=0;i<20;i++){Bitmap ref=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888),actual=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);Canvas rc=new Canvas(ref),ac=new Canvas(actual);float rx=4+i*2,ry=3+i,cx=64,cy=64;Paint p=new Paint(3);p.setColor(0xffffffff);p.setShader(new RadialGradient(cx+rx*.12f,cy+ry*.4f,Math.max(1,Math.max(rx,ry)*1.6f),new int[]{0x99000000,0x00000000},null,Shader.TileMode.CLAMP));rc.drawOval(cx-rx*1.6f,cy-ry*1.2f,cx+rx*1.8f,cy+ry*1.8f,p);shadow.draw(ac,cx,cy,rx,ry);for(int y=0;y<128;y++)for(int x=0;x<128;x++){int a=ref.image.getRGB(x,y)>>>24,bb=actual.image.getRGB(x,y)>>>24;if(Math.abs(a-bb)>3)throw new AssertionError("cached shadow changed reference falloff");}}
  System.out.println("PASS 6000 cached shadow/lid frames without shader/path creation and 20 desktop reference falloff comparisons (not GPU timing)");
 }
}'''
with tempfile.TemporaryDirectory() as directory:
 work=Path(directory);g=work/'android/graphics';g.mkdir(parents=True);files=[]
 for name,body in stubs.items():
  p=g/(name+'.java');p.write_text('package android.graphics;\n'+body);files.append(str(p))
 p=work/'EyeShadowRegression.java';p.write_text(harness)
 subprocess.run(['javac','--release','8','-d',str(work),*files,str(p),str(root/'app/src/main/java/com/deepthought/g4/EyeShadow.java')],check=True)
 subprocess.run(['java','-Djava.awt.headless=true','-cp',str(work),'com.deepthought.g4.EyeShadowRegression'],check=True)
