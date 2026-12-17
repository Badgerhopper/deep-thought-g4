package com.deepthought.g4;
import android.graphics.*;
/** Aquarium-only soft focus. Two tiny reused eye buffers, never a full-screen blur. */
final class AquariumOptics {
 static final int SIZE=64,PAD=4,SPAN=SIZE-PAD*2;
 final Bitmap[] frames=new Bitmap[2];final Canvas[] canvases=new Canvas[2];
 final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
 final RectF destination=new RectF();
 final PorterDuffColorFilter waterTint=new PorterDuffColorFilter(0x145b9aa9,PorterDuff.Mode.SRC_ATOP);
 void draw(Canvas target,EyeSurface surface,float cx,float cy,float rx,float ry,float radius,int color,long now,int index,float amount){
  if(rx<1||ry<1)return;
  amount=Math.max(0,Math.min(1,amount));
  if(amount==0){surface.draw(target,cx,cy,rx,ry,radius,color,now,index);return;}
  int slot=index&1;if(frames[slot]==null){frames[slot]=Bitmap.createBitmap(SIZE,SIZE,Bitmap.Config.ARGB_8888);canvases[slot]=new Canvas(frames[slot]);}
  Canvas eye=canvases[slot];eye.drawColor(Color.TRANSPARENT,PorterDuff.Mode.CLEAR);
  eye.save();eye.translate(PAD,PAD);eye.scale(SPAN/(2*rx),SPAN/(2*ry));
  surface.draw(eye,rx,ry,rx,ry,radius,color,now,index);eye.restore();
  float marginX=PAD*2*rx/SPAN,marginY=PAD*2*ry/SPAN;
  destination.set(cx-rx-marginX,cy-ry-marginY,cx+rx+marginX,cy+ry+marginY);
  paint.setColorFilter(waterTint);paint.setAlpha(Math.round(255-10*amount));
  target.drawBitmap(frames[slot],null,destination,paint);
  paint.setColorFilter(null);paint.setAlpha(255);
 }
}
