package com.deepthought.g4;
import android.graphics.*;
/** Eye-only water refraction; foreground fish never enter these buffers. */
final class AquariumOptics {
 static final int SIZE=128,PAD=4,SPAN=SIZE-PAD*2,COLS=4,ROWS=16;
 final Bitmap[] frames=new Bitmap[2];final Canvas[] canvases=new Canvas[2];
 final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG),glass=new Paint(3);
 final RectF destination=new RectF();final float[] vertices=new float[(COLS+1)*(ROWS+1)*2];final Path reflection=new Path();
 final PorterDuffColorFilter waterTint=new PorterDuffColorFilter(0x285b9aa9,PorterDuff.Mode.SRC_ATOP);
 void draw(Canvas target,EyeSurface surface,float cx,float cy,float rx,float ry,float radius,int color,long now,int index,float amount){
  if(rx<1||ry<1)return;amount=Math.max(0,Math.min(1,amount));
  if(amount==0){surface.draw(target,cx,cy,rx,ry,radius,color,now,index);return;}
  int slot=index&1;if(frames[slot]==null){frames[slot]=Bitmap.createBitmap(SIZE,SIZE,Bitmap.Config.ARGB_8888);canvases[slot]=new Canvas(frames[slot]);}
  Canvas eye=canvases[slot];eye.drawColor(Color.TRANSPARENT,PorterDuff.Mode.CLEAR);
  eye.save();eye.translate(PAD,PAD);eye.scale(SPAN/(2*rx),SPAN/(2*ry));surface.draw(eye,rx,ry,rx,ry,radius,color,now,index);eye.restore();
  float marginX=PAD*2*rx/SPAN,marginY=PAD*2*ry/SPAN;
  destination.set(cx-rx-marginX,cy-ry-marginY,cx+rx+marginX,cy+ry+marginY);
  float time=now*.0007f,amplitude=Math.max(1.2f,rx*.045f)*amount;int at=0;
  for(int row=0;row<=ROWS;row++){float v=row/(float)ROWS,wave=(float)Math.sin(v*8+time+index*.35f)*amplitude;
   for(int col=0;col<=COLS;col++){float u=col/(float)COLS;vertices[at++]=destination.left+u*(destination.right-destination.left)+wave;vertices[at++]=destination.top+v*(destination.bottom-destination.top);}
  }
  paint.setColorFilter(waterTint);paint.setAlpha(255);target.drawBitmapMesh(frames[slot],COLS,ROWS,vertices,0,null,0,paint);paint.setColorFilter(null);
  // A moving broad light band bends with the water, rather than blurring the whole tank.
  target.save();reflection.reset();reflection.moveTo(cx-rx*.7f,cy-ry*.2f);reflection.cubicTo(cx-rx*.25f,cy-ry*.55f,cx+rx*.25f,cy+ry*.2f,cx+rx*.75f,cy-ry*.05f);
  glass.setColor(0xffb9e4eb);glass.setAlpha(Math.round(19*amount));glass.setStyle(Paint.Style.STROKE);glass.setStrokeWidth(Math.max(1,ry*.10f));target.drawPath(reflection,glass);glass.setStyle(Paint.Style.FILL);target.restore();glass.setAlpha(255);
 }
}
