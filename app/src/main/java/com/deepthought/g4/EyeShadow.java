package com.deepthought.g4;
import android.graphics.*;
/** One normalized gradient and one reusable eyelid path for both moving eyes. */
final class EyeShadow {
 final Paint paint=new Paint(3);final Matrix matrix=new Matrix();final float[] values=new float[9];final Path lid=new Path();
 final Shader shader=new RadialGradient(0,0,1,new int[]{0x99000000,0x00000000},null,Shader.TileMode.CLAMP);
 void draw(Canvas c,float cx,float cy,float rx,float ry){float r=Math.max(1,Math.max(rx,ry)*1.6f);values[0]=values[4]=r;values[1]=values[3]=values[6]=values[7]=0;values[2]=cx+rx*.12f;values[5]=cy+ry*.4f;values[8]=1;matrix.setValues(values);shader.setLocalMatrix(matrix);paint.setShader(shader);paint.setColor(0xffffffff);c.drawOval(cx-rx*1.6f,cy-ry*1.2f,cx+rx*1.8f,cy+ry*1.8f,paint);paint.setShader(null);}
 void eyelid(Canvas c,float cx,float cy,float rx,float ry,float slope){if(Math.abs(slope)<=.001f)return;paint.setColor(0xff080d10);lid.reset();lid.moveTo(cx-rx-1,cy-ry-1);lid.lineTo(cx+rx+1,cy-ry-1);lid.lineTo(cx+rx+1,cy-ry+Math.max(0,slope)*ry);lid.lineTo(cx-rx-1,cy-ry+Math.max(0,-slope)*ry);lid.close();c.drawPath(lid,paint);}
}
