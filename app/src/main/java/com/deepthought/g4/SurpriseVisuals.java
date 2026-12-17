package com.deepthought.g4;
import android.graphics.*;
final class SurpriseVisuals {
 final Paint p=new Paint(3);
 void draw(Canvas c,float w,float h,int id,float t){
  if(id!=105||t<2||t>9.5f)return;
  float u=Math.max(0,Math.min(1,(t-2)/7.5f)),arc=(float)Math.sin(u*Math.PI);
  float z=.4f+4.5f*arc,x=w*(.53f+.22f*(float)Math.sin(u*Math.PI)),y=h*(.68f-.42f*arc),r=h*.035f/(1+z);
  p.setShader(new RadialGradient(x-r*.3f,y-r*.3f,Math.max(1,r*1.5f),new int[]{0xffe8edbd,0xff9c9972,0xff313e40},null,Shader.TileMode.CLAMP));c.drawCircle(x,y,r,p);p.setShader(null);
 }
}
