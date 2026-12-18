#!/usr/bin/env python3
"""Headless drawing-contract checks. Does not validate pixels or phone frame rate."""
from pathlib import Path
import subprocess,tempfile
root=Path(__file__).resolve().parents[1]
stubs={
"Matrix":'public class Matrix {public float sx=1,sy=1;public void setScale(float x,float y){sx=x;sy=y;}}',
"Shader":'public class Shader {public void setLocalMatrix(Matrix m){} public enum TileMode {CLAMP} public static int created; }',
"LinearGradient":'public class LinearGradient extends Shader { public LinearGradient(float a,float b,float c,float d,int[] colors,float[] stops,TileMode mode){created++;} }',
"Paint":'public class Paint { public enum Style {FILL,STROKE} public int alpha=255; public Shader shader; public Style style=Style.FILL; public Paint(int flags){} public void setShader(Shader s){shader=s;} public void setColor(int c){alpha=c>>>24;} public void setStyle(Style s){style=s;} public void setStrokeWidth(float f){Canvas.valid(f);} public void setAlpha(int a){if(a<0||a>255)throw new AssertionError("alpha "+a);alpha=a;} }',
"Path":'public class Path {public boolean pixelSized;public void transform(Matrix m,Path dst){dst.pixelSized=true;}public void reset(){pixelSized=false;} public void moveTo(float x,float y){Canvas.valid(x,y);} public void lineTo(float x,float y){Canvas.valid(x,y);} public void quadTo(float a,float b,float c,float d){Canvas.valid(a,b,c,d);} public void cubicTo(float a,float b,float c,float d,float e,float f){Canvas.valid(a,b,c,d,e,f);} public void close(){} }',
"Canvas":'public class Canvas { public boolean legacyGuard;public int stack,draws,bodyAlpha=-1; public float minScale=Float.MAX_VALUE; public static void valid(float... a){for(float v:a)if(!Float.isFinite(v)||Math.abs(v)>100000)throw new AssertionError("coordinate "+v);} public int save(){return ++stack;} public void restore(){if(--stack<0)throw new AssertionError("restore");} public void translate(float a,float b){valid(a,b);} public void scale(float a,float b){if(legacyGuard&&(Math.abs(a)>1.01f||Math.abs(b)>1.01f))throw new AssertionError("legacy GPU path upscaling");valid(a,b);minScale=Math.min(minScale,Math.min(Math.abs(a),Math.abs(b)));} public void drawRect(float a,float b,float c,float d,Paint p){valid(a,b,c,d);draws++;} public void drawOval(float a,float b,float c,float d,Paint p){valid(a,b,c,d);draws++;} public void drawCircle(float x,float y,float r,Paint p){valid(x,y,r);if(r<0)throw new AssertionError("radius");draws++;} public void drawPath(Path path,Paint p){if(legacyGuard&&!path.pixelSized)throw new AssertionError("fish path was not transformed to pixel coordinates");draws++;if(p.shader!=null&&p.style==Paint.Style.FILL)bodyAlpha=p.alpha;} public void drawLine(float a,float b,float c,float d,Paint p){valid(a,b,c,d);draws++;} }'
}
harness=r'''
package com.deepthought.g4;
import android.graphics.*;
public class WorldDrawingRegression {
 public static void main(String[] args){
  WorldArt art=new WorldArt();LifeEngine life=new LifeEngine(0,new java.util.Random(1),"");AquariumLife tank=new AquariumLife(0,new java.util.Random(1));Canvas canvas=new Canvas();int frames=0;
  for(int width:new int[]{960,1280,1920}){int height=width*9/16;tank.start(life,10000,1800000000000L,true,true);
   for(int tick=0;tick<300;tick++){long now=10000+tick*90;tank.tick(life,now,1800000000000L+tick*90,false);if(tick%19==0)tank.tap((tick%100)/100f,.4f,now);float fade=tank.fade(now);
    art.back(canvas,width,height,fade,.8f,-.6f,tick*.09f);art.front(canvas,width,height,now,tank,.8f,-.6f);
    if(canvas.stack!=0)throw new AssertionError("unbalanced canvas");frames++;
   }
  }
  // Seed a translucent paint state, as water plants, bubbles and ripples do.
  for(int kind=0;kind<3;kind++)for(float facing:new float[]{-1,-.2f,-.001f,0,.001f,.2f,1}){
   canvas.legacyGuard=true;art.p.setColor(0x22447788);art.p.setAlpha(55);canvas.bodyAlpha=-1;canvas.minScale=Float.MAX_VALUE;
   art.drawFish(canvas,300,200,24,facing,kind,4,1);
   if(canvas.bodyAlpha!=255)throw new AssertionError("fish body must occlude bright eyes, alpha="+canvas.bodyAlpha);
   if(canvas.minScale<24||canvas.stack!=0)throw new AssertionError("collapsed turn or unbalanced fish canvas");
   if(art.p.alpha!=255||art.p.shader!=null||art.p.style!=Paint.Style.FILL)throw new AssertionError("fish paint leaked");
   art.drawFish(canvas,300,200,24,facing,kind,4,.5f);
   if(canvas.bodyAlpha!=128)throw new AssertionError("only transition fade may reduce opacity");
  }
  canvas.legacyGuard=true;
  for(float facing:new float[]{-1,0,1}){art.freshwater.angel(canvas,300,200,30,facing,2,1,0);art.freshwater.angel(canvas,300,200,30,facing,2,1,1);art.freshwater.tetra(canvas,300,200,25,facing,2,1);art.freshwater.cory(canvas,300,200,25,facing,2,1);}
  canvas.legacyGuard=false;for(int stage=0;stage<=7;stage++){tank.familyStage=stage;art.front(canvas,960,540,24000,tank,0,0);if(canvas.stack!=0)throw new AssertionError("family canvas leak");}
  for(int kind=1;kind<=3;kind++){tank.play.preview(kind,30000);for(long now=30000;now<38000;now+=90){tank.play.tick(now,false,false);art.front(canvas,960,540,now,tank,0,0);if(canvas.stack!=0)throw new AssertionError("play canvas leak");}}
  int shaders=Shader.created;if(shaders!=7)throw new AssertionError("shader recreation "+shaders);
  TouchPlay touch=new TouchPlay();touch.down(.8f,.5f,0);for(int t=0;t<1600;t+=90){touch.move(.8f,.5f,t>500?2:1,t);art.contact(canvas,960,540,touch,t);}touch.up(1700,false);art.contact(canvas,960,540,touch,1800);
  RhythmPlay game=new RhythmPlay(0,"");game.tap(100);game.tap(500);for(int t=1800;t<5000;t+=90){game.tick(t);art.rhythm(canvas,960,540,game,t);}
  if(Shader.created!=shaders||canvas.stack!=0)throw new AssertionError("contact allocations or canvas state");
  System.out.println("PASS "+frames+" aquarium draw contracts at three resolutions, opaque fish bodies, native-size path drawing for legacy GPUs, head-on turns, shader reuse and contact canvas balance (not pixel validation)");
 }
}
'''
with tempfile.TemporaryDirectory() as directory:
 work=Path(directory);graphics=work/"android/graphics";graphics.mkdir(parents=True);files=[]
 for name,body in stubs.items():
  path=graphics/(name+".java");path.write_text("package android.graphics;\n"+body);files.append(str(path))
 test=work/"WorldDrawingRegression.java";test.write_text(harness)
 sources=root/"app/src/main/java/com/deepthought/g4"
 names=["WorldArt","FreshwaterFish","AquariumFamily","AquariumPlay","AquariumLife","LifeEngine","SurpriseEngine","HandMotion","TouchPlay","RhythmPlay"]
 subprocess.run(["javac","--release","8","-d",str(work),*files,str(test),*[str(sources/(name+".java")) for name in names]],check=True)
 subprocess.run(["java","-cp",str(work),"com.deepthought.g4.WorldDrawingRegression"],check=True)
