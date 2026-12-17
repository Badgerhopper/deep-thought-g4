package com.deepthought.g4;
import android.graphics.*;
final class PaintingMesh {
 final PropMesh frame=new PropMesh(),tool=new PropMesh();final HobbyArt art=new HobbyArt();
 Bitmap picture=Bitmap.createBitmap(192,160,Bitmap.Config.ARGB_8888);Canvas textureCanvas=new Canvas(picture);
 final Matrix mapping=new Matrix();final Paint paint=new Paint(3);final float[] src={0,0,192,0,192,160,0,160},dst=new float[8];int cachedSession=-1,cachedPhase=-1;
 void point(int index,float x,float y,float z,float size,float yaw,float pitch){
  float xx=x*(float)Math.cos(yaw)+z*(float)Math.sin(yaw),zz=-x*(float)Math.sin(yaw)+z*(float)Math.cos(yaw),yy=y*(float)Math.cos(pitch)-zz*(float)Math.sin(pitch);zz=y*(float)Math.sin(pitch)+zz*(float)Math.cos(pitch);float perspective=5/(5+zz);dst[index]=xx*size*perspective;dst[index+1]=yy*size*perspective;
 }
 void draw(Canvas c,float size,float q,int sessions){
  int phase=(int)(q/8);
  if(sessions!=cachedSession||phase!=cachedPhase){
   cachedSession=sessions;cachedPhase=phase;picture=Bitmap.createBitmap(192,160,Bitmap.Config.ARGB_8888);textureCanvas=new Canvas(picture);textureCanvas.drawColor(Color.TRANSPARENT,PorterDuff.Mode.CLEAR);textureCanvas.save();textureCanvas.translate(96,160);art.painting(textureCanvas,80,q,sessions);textureCanvas.restore();
  }
  float yaw=-.30f+.07f*(float)Math.sin(q*.05f),pitch=.05f;
  frame.begin();frame.box(0xff8b6544,-1.18f,-.75f,.1f,.12f,2.8f,.14f);frame.box(0xff8b6544,1.18f,-.75f,.1f,.12f,2.8f,.14f);
  frame.box(0xffbd9967,0,-1.04f,0,2.55f,2.2f,.12f);frame.box(0xffa78452,0,.08f,-.07f,2.7f,.12f,.24f);
  frame.draw(c,size,yaw,pitch);
  point(0,-1.2f,-2.04f,-.075f,size,yaw,pitch);point(2,1.2f,-2.04f,-.075f,size,yaw,pitch);point(4,1.2f,-.04f,-.075f,size,yaw,pitch);point(6,-1.2f,-.04f,-.075f,size,yaw,pitch);
  mapping.reset();if(mapping.setPolyToPoly(src,0,dst,0,4))c.drawBitmap(picture,mapping,paint);
  float working=Math.max(0,Math.min(1,(q-6)/7))*Math.max(0,Math.min(1,(66-q)/8));
  if(working>0){float x=.8f*(float)Math.sin(q*.19f),y=-1.0f+.55f*(float)Math.cos(q*.27f);
   tool.begin();tool.box(0xffb58c50,x,y+.30f,-.25f,.06f,.65f,.07f);tool.box(0xffb4c7bd,x,y-.03f,-.25f,.10f,.16f,.09f);tool.box(0xff7da6a1,x,y-.15f,-.23f,.10f,.12f,.07f);tool.sphere(0xffc1e9d8,x+HandMotion.gap(working)*.5f,y+.43f+HandMotion.adjust(q,3),-.30f,.15f);
   tool.draw(c,size,yaw,pitch);
  }
 }
}
