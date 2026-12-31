#!/usr/bin/env python3
"""Actual eye/mouth drawing on a desktop adapter; allocation contracts, not Android GPU validation."""
from pathlib import Path
import subprocess,tempfile,sys
root=Path(__file__).resolve().parents[1]
stubs={
'Matrix':r'''public class Matrix {java.awt.geom.AffineTransform tx=new java.awt.geom.AffineTransform();public void reset(){tx.setToIdentity();}public void setScale(float x,float y){tx.setToScale(x,y);}public void postTranslate(float x,float y){tx.preConcatenate(java.awt.geom.AffineTransform.getTranslateInstance(x,y));}}''',
'Shader':r'''public class Shader {public enum TileMode{CLAMP}public static int created;java.awt.geom.AffineTransform tx=new java.awt.geom.AffineTransform();public void setLocalMatrix(Matrix m){tx=new java.awt.geom.AffineTransform(m.tx);}java.awt.Paint awt(){return java.awt.Color.WHITE;}}''',
'LinearGradient':r'''public class LinearGradient extends Shader {float x,y,xx,yy;int[] colors;float[] stops;public LinearGradient(float x,float y,float xx,float yy,int[] c,float[] s,TileMode m){created++;this.x=x;this.y=y;this.xx=xx;this.yy=yy;colors=c;stops=s;}java.awt.Paint awt(){java.awt.Color[] c=new java.awt.Color[colors.length];float[] f=new float[c.length];for(int i=0;i<c.length;i++){c[i]=new java.awt.Color(colors[i],true);f[i]=stops==null?i/(c.length-1f):stops[i];}return new java.awt.LinearGradientPaint(x,y,xx,yy,f,c);}}''',
'RadialGradient':r'''public class RadialGradient extends Shader {float x,y,r;int[] colors;public RadialGradient(float x,float y,float r,int[] c,float[] s,TileMode m){created++;this.x=x;this.y=y;this.r=r;colors=c;}java.awt.Paint awt(){java.awt.Color[] c=new java.awt.Color[colors.length];float[] f=new float[c.length];for(int i=0;i<c.length;i++){c[i]=new java.awt.Color(colors[i],true);f[i]=i/(c.length-1f);}return new java.awt.RadialGradientPaint(x,y,r,f,c);}}''',
'BitmapShader':r'''public class BitmapShader extends Shader {Bitmap bitmap;public BitmapShader(Bitmap b,TileMode a,TileMode c){created++;bitmap=b;}}''',
'Bitmap':r'''public class Bitmap {public enum Config{ARGB_8888}public static int created;public java.awt.image.BufferedImage image;public static Bitmap createBitmap(int w,int h,Config c){created++;Bitmap b=new Bitmap();b.image=new java.awt.image.BufferedImage(w,h,2);return b;}}''',
'Color':r'''public class Color {public static final int WHITE=0xffffffff,BLACK=0xff000000;public static int rgb(int r,int g,int b){return argb(255,r,g,b);}public static int argb(int a,int r,int g,int b){return a<<24|r<<16|g<<8|b;}public static int red(int c){return c>>>16&255;}public static int green(int c){return c>>>8&255;}public static int blue(int c){return c&255;}}''',
'PorterDuff':r'''public class PorterDuff {public enum Mode{MULTIPLY}}''',
'PorterDuffColorFilter':r'''public class PorterDuffColorFilter {public int color;public PorterDuffColorFilter(int c,PorterDuff.Mode m){color=c;}}''',
'RectF':r'''public class RectF {float left,top,right,bottom;public void set(float a,float b,float c,float d){left=a;top=b;right=c;bottom=d;}}''',
'Paint':r'''public class Paint {public enum Style{FILL,STROKE}public enum Cap{ROUND}public int color=0xffffff,alpha=255;public float stroke=1;public Style style=Style.FILL;public Shader shader;public PorterDuffColorFilter filter;public Paint(int f){}public void setColor(int c){color=c&0xffffff;alpha=c>>>24;}public void setAlpha(int a){if(a<0||a>255)throw new AssertionError("alpha");alpha=a;}public void setShader(Shader s){shader=s;}public void setColorFilter(PorterDuffColorFilter f){filter=f;}public void setStyle(Style s){style=s;}public void setStrokeWidth(float f){if(!Float.isFinite(f)||f<0)throw new AssertionError("stroke");stroke=f;}public void setStrokeCap(Cap c){}}''',
'Path':r'''public class Path {public enum Direction{CW}java.awt.geom.Path2D.Float shape=new java.awt.geom.Path2D.Float();public void reset(){shape.reset();}public void moveTo(float x,float y){shape.moveTo(x,y);}public void cubicTo(float a,float b,float c,float d,float e,float f){shape.curveTo(a,b,c,d,e,f);}public void close(){shape.closePath();}public void addRoundRect(RectF r,float x,float y,Direction d){shape.append(new java.awt.geom.RoundRectangle2D.Float(r.left,r.top,r.right-r.left,r.bottom-r.top,x*2,y*2),false);}}''',
'Canvas':r'''public class Canvas {
 public static boolean raster=true;public int draws;public java.awt.Graphics2D g;public java.util.ArrayDeque<java.awt.Graphics2D> stack=new java.util.ArrayDeque<>();
 public Canvas(Bitmap b){g=b.image.createGraphics();g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);}
 public void save(){stack.push(g);g=(java.awt.Graphics2D)g.create();}public void restore(){g.dispose();g=stack.pop();}public void clipPath(Path p){g.clip(p.shape);}
 void draw(java.awt.Shape shape,Paint p){draws++;java.awt.geom.Rectangle2D bounds=shape.getBounds2D();if(!Double.isFinite(bounds.getX())||!Double.isFinite(bounds.getY())||bounds.getWidth()>100000||bounds.getHeight()>100000)throw new AssertionError("bounds");if(!raster)return;
  g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER,p.alpha/255f));g.setStroke(new java.awt.BasicStroke(Math.max(.01f,p.stroke),1,1));
  if(p.shader instanceof BitmapShader){BitmapShader s=(BitmapShader)p.shader;java.awt.image.BufferedImage image=s.bitmap.image;
   if(p.filter!=null){java.awt.image.BufferedImage tint=new java.awt.image.BufferedImage(image.getWidth(),image.getHeight(),2);int col=p.filter.color;for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++){int c=image.getRGB(x,y);tint.setRGB(x,y,(c&0xff000000)|(((c>>>16&255)*(col>>>16&255)/255)<<16)|(((c>>>8&255)*(col>>>8&255)/255)<<8)|((c&255)*(col&255)/255));}image=tint;}
   java.awt.Graphics2D part=(java.awt.Graphics2D)g.create();part.clip(shape);part.drawImage(image,s.tx,null);part.dispose();return;
  }
  g.setPaint(p.shader==null?new java.awt.Color(p.color):p.shader.awt());if(p.style==Paint.Style.STROKE)g.draw(shape);else g.fill(shape);
 }
 public void drawRect(float a,float b,float c,float d,Paint p){draw(new java.awt.geom.Rectangle2D.Float(a,b,c-a,d-b),p);}public void drawRect(RectF r,Paint p){drawRect(r.left,r.top,r.right,r.bottom,p);}
 public void drawOval(float a,float b,float c,float d,Paint p){draw(new java.awt.geom.Ellipse2D.Float(a,b,c-a,d-b),p);}public void drawCircle(float x,float y,float r,Paint p){if(r<0)throw new AssertionError("radius");drawOval(x-r,y-r,x+r,y+r,p);}
 public void drawRoundRect(float a,float b,float c,float d,float rx,float ry,Paint p){draw(new java.awt.geom.RoundRectangle2D.Float(a,b,c-a,d-b,rx*2,ry*2),p);}public void drawRoundRect(RectF r,float rx,float ry,Paint p){drawRoundRect(r.left,r.top,r.right,r.bottom,rx,ry,p);}public void drawPath(Path path,Paint p){draw(path.shape,p);}
}'''
}
harness=r'''package com.deepthought.g4;
import android.graphics.*;
public class FaceRenderingRegression {
 static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
 public static void main(String[] args)throws Exception {
  Bitmap output=Bitmap.createBitmap(960,1080,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(output);canvas.g.setColor(new java.awt.Color(0x080d10));canvas.g.fillRect(0,0,960,1080);
  EyeSurface surface=new EyeSurface();VirtualMouth mouth=new VirtualMouth();FaceExpression face=new FaceExpression();surface.dynamicTint=true;
  surface.draw(canvas,240,127,48,40,24,0xff83ed99,0,0);int buffers=Bitmap.created,shaders=Shader.created;Canvas.raster=false;
  for(int i=0;i<2000;i++){int color=0xff000000|((i*41%256)<<16)|((i*17%256)<<8)|(i*13%256);surface.draw(canvas,168,127,48,40,24,color,i*25,i&1);check(surface.paint.filter==null&&surface.paint.shader==null&&canvas.stack.isEmpty(),"eye paint and canvas restored");}
  check(Bitmap.created==buffers&&Shader.created==shaders,"mood tint must not rebuild textures");
  for(int shape=1;shape<=7;shape++)for(float depth:new float[]{.1f,.2f,.5f,1,1.4f}){face.shape=shape;face.mouth=.8f;face.color=0xff83ed99;int before=canvas.draws;mouth.draw(canvas,face,240,190,480,270,depth,1,1000,0);if(depth<.16f)check(canvas.draws==before,"far tiny mouth hidden");mouth.draw(canvas,face,240,190,480,270,depth,1,1000,1);check(mouth.p.alpha==255&&mouth.p.style==Paint.Style.FILL&&canvas.stack.isEmpty(),"mouth draw state");}
  for(float eyeH:new float[]{.06f,.16f,.26f})for(float op:new float[]{.1f,.85f,1.2f})for(float lid:new float[]{.2f,1,1.4f})check(VirtualMouth.offset(540,1,1,eyeH,op,1,lid)>540*eyeH*op*Math.max(1,lid),"mouth stays below custom-height eyes");
  check(Bitmap.created==buffers&&Shader.created==shaders,"mouth uses no bitmap or shader allocation");
  Canvas.raster=true;
  for(int kind=0;kind<3;kind++)for(float opening:new float[]{.35f,.7f,1f}){
   Bitmap yawn=Bitmap.createBitmap(480,270,Bitmap.Config.ARGB_8888);Canvas yc=new Canvas(yawn);yc.g.setColor(new java.awt.Color(0x080d10));yc.g.fillRect(0,0,480,270);
   face.shape=FaceExpression.YAWN;face.color=0xff83ed99;face.mouth=opening;face.yawnKind=kind;mouth.draw(yc,face,240,190,480,270,1,1,1000,0);
   int x0=480,y0=270,x1=0,y1=0,pixels=0;
   for(int y=150;y<230;y++)for(int x=190;x<290;x++){int color=yawn.image.getRGB(x,y);if((color>>>8&255)>30){x0=Math.min(x0,x);x1=Math.max(x1,x);y0=Math.min(y0,y);y1=Math.max(y1,y);pixels++;check((color>>>8&255)>(color>>>16&255),"yawn uses eye-color only");}}
   check(pixels>10&&(x1-x0)>1.45f*(y1-y0),"yawn aperture is broad, not a vertical oval");
  }

  Canvas.raster=true;canvas.g.setColor(new java.awt.Color(0x080d10));canvas.g.fillRect(0,0,960,1080);
  for(int k=0;k<FaceExpression.DEMO.length;k++){int id=FaceExpression.DEMO[k],ox=k%2*480,oy=k/2*270;face.state=id;face.shape=FaceExpression.mouthFor(id);face.mouth=.90f;face.color=FaceExpression.PALETTE[id];face.previewStart=0;EyeAct act=new EyeAct();face.applyPreview(act,1200);
   float x=ox+240+act.dx*480,y=oy+127+act.dy*270;surface.distance=1;surface.draw(canvas,x-72,y,48,43*act.left,24,face.color,1200,0);surface.draw(canvas,x+72,y,48,43*act.right,24,face.color,1200,1);mouth.draw(canvas,face,x,y+270*.22f,480,270,1,act.scale,1200,0);
   canvas.g.setColor(new java.awt.Color(0xc9e5e4));canvas.g.setFont(new java.awt.Font("SansSerif",0,12));canvas.g.drawString(FaceExpression.NAMES[id],ox+24,oy+244);
  }
  int green=output.image.getRGB(168,139),red=output.image.getRGB(648,139);check((green>>>8&255)>(green>>>16&255),"owner tint visible in raster");check((red>>>16&255)>(red>>>8&255),"annoyance tint visible in raster");
  if(args.length>0)javax.imageio.ImageIO.write(output.image,"png",new java.io.File(args[0]));
  surface.dynamicTint=false;surface.draw(canvas,240,127,48,40,24,0xffff9ed7,0,0);int oldModeBuffers=Bitmap.created;for(int i=0;i<100;i++)surface.draw(canvas,240,127,48,40,24,0xffff9ed7,i,0);check(Bitmap.created==oldModeBuffers,"base color mode also reuses its texture");
  check(surface.paint.filter==null&&surface.paint.shader==null&&surface.paint.style==Paint.Style.FILL,"surface tint never leaks into highlights or next draws");
  System.out.println("PASS actual EyeSurface and VirtualMouth: 2000 tint frames without texture rebuild, seven mouth curves, wide eye-color yawn raster, depth/water drawing contracts, readable owner/red colors and base-color fallback (desktop raster, not Android GPU validation)");
 }
}'''
main=(root/'app/src/main/java/com/deepthought/g4/MainActivity.java').read_text()
for text in ['faceExpression.update(now,eye,intentionFree?director.surfaceMood():companion.mood,known,stranger','surface.dynamicTint=','rr,eyeTint,now,i','mouthArt.draw(c,faceExpression','getBoolean("virtualMouth19",true)','getBoolean("moodColors19",true)','if(i==57){face.startFacePreview();return;}','faceExpression.cancelPreview();glassInvitation.cancel()']:
 assert text in main,text
assert main.index('mouthArt.draw(c,faceExpression')<main.index('worldArt.glass(c,w,h'), 'mouth belongs behind aquarium glass and fish'
for guard in ['if(intentionFree&&director.yawning(now))','float shut=director.yawnEyeShut(yg,director.yawnKind);','!director.yawning(now)&&director.calmLevel(now)<=0&&director.napLevel(now)<=0&&director.wakeStretch(now)>0','director.touchPose(now)<=0&&director.idleLevel(now)>0']:
 assert guard in main,guard
vm=(root/'app/src/main/java/com/deepthought/g4/VirtualMouth.java').read_text()
assert 'float open=Math.max(0f,Math.min(1f,face.mouth));' in vm,'yawn mouth open/close envelope'
assert 'oy=Math.min(ox*.57f,ry*1.75f*k)*open' in vm,'wide stylized yawn opens and closes'
assert '0x9d4b5a' not in vm and '0x211016' not in vm,'no flesh-toned tongue or lip detail'
assert main.index('float shut=director.yawnEyeShut')<main.index('if(director.calmLevel(now)>0)'),'yawn has priority over other face poses'
with tempfile.TemporaryDirectory() as directory:
 work=Path(directory);graphics=work/'android/graphics';graphics.mkdir(parents=True);files=[]
 for name,body in stubs.items():
  path=graphics/(name+'.java');path.write_text('package android.graphics;\n'+body);files.append(str(path))
 test=work/'FaceRenderingRegression.java';test.write_text(harness)
 names=['EyeSurface','VirtualMouth','FaceExpression','CompanionState','EyeAct','EmotionStories','Core']
 sources=root/'app/src/main/java/com/deepthought/g4'
 subprocess.run(['javac','--release','8','-d',str(work),*files,str(test),*[str(sources/(name+'.java')) for name in names]],check=True)
 subprocess.run(['java','-Djava.awt.headless=true','-cp',str(work),'com.deepthought.g4.FaceRenderingRegression',*sys.argv[1:]],check=True)
