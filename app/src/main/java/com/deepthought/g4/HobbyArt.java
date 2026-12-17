package com.deepthought.g4;
import android.graphics.*;
final class HobbyArt {
 final Paint p=new Paint(3);final Path path=new Path();
 void color(int color){p.setShader(null);p.setColor(color);}
 float ease(float t){t=Math.max(0,Math.min(1,t));return t*t*(3-2*t);}
 void polygon(Canvas c,int color,float... points){color(color);path.reset();path.moveTo(points[0],points[1]);for(int i=2;i<points.length;i+=2)path.lineTo(points[i],points[i+1]);path.close();c.drawPath(path,p);}
 void building(Canvas c,float s,float q,int sessions){
  c.save();c.scale(s,s);
  color(0xff6b5947);c.drawRoundRect(-1.65f,0,1.65f,.16f,.06f,.06f,p);
  color(0xffa79472);c.drawRect(-1.6f,0,1.6f,.035f,p);
  int prior=sessions%6;float progress=Math.min(6,prior+ease((q-5)/48));
  // Each session adds one recognizable stage to the same model.
  float settle=1-ease((q-5)/14);
  c.save();c.translate(0,-settle*.65f);
  polygon(c,0xff795337,-1.1f,0,1.0f,0,1.35f,-.2f,-.75f,-.2f);
  color(0xffd8b475);c.drawRect(-1.1f,-.18f,1.0f,0,p);c.restore();
  if(progress>1){
   float rise=ease((progress-1)*3);
   p.setStrokeWidth(.08f);color(0xffb9915b);
   for(int i=0;i<4;i++){float x=-.95f+i*.6f;c.drawLine(x,-.18f,x,-.18f-1.35f*rise,p);}
   c.drawLine(-1,-.18f-1.35f*rise,.9f,-.18f-1.35f*rise,p);
  }
  if(progress>2){float rise=ease((progress-2)*3);
   polygon(c,0xffe0c99b,-1,-.18f,.9f,-.18f,.9f,-.18f-1.32f*rise,-1,-.18f-1.32f*rise);
   polygon(c,0xff8f7955,.9f,-.18f,1.25f,-.4f,1.25f,-1.7f*rise,.9f,-1.5f*rise);
   color(0x22815736);for(int i=0;i<6;i++)c.drawRect(-1,-.32f-i*.19f,.9f,-.30f-i*.19f,p);
  }
  if(progress>3){float drop=(1-ease((progress-3)*3))*.7f;c.save();c.translate(0,-drop);
   polygon(c,0xffa7664d,-1.2f,-1.48f,-.05f,-2.25f,1.1f,-1.48f);
   polygon(c,0xff603f38,-.05f,-2.25f,.3f,-2.43f,1.48f,-1.68f,1.1f,-1.48f);
   p.setStrokeWidth(.025f);color(0xffd9956d);c.drawLine(-1.2f,-1.48f,-.05f,-2.25f,p);c.restore();
  }
  if(progress>4){color(0xff624c39);c.drawRoundRect(-.22f,-.97f,.22f,-.18f,.04f,.04f,p);
   color(0xffd1b66e);c.drawCircle(.12f,-.58f,.035f,p);
   for(int i=0;i<2;i++){float x=i==0?-.81f:.4f;color(0xff344c55);c.drawRect(x,-1.2f,x+.4f,-.7f,p);color(0xff92c4cc);c.drawRect(x+.04f,-1.16f,x+.36f,-.74f,p);color(0xffead9b3);c.drawRect(x+.18f,-1.2f,x+.22f,-.7f,p);c.drawRect(x,-.97f,x+.4f,-.93f,p);}
  }
  if(progress>5){color(0xff54785a);c.drawOval(-1.3f,-.35f,-.85f,-.05f,p);c.drawOval(.8f,-.35f,1.3f,-.05f,p);}
  // Tool enters, taps twice, then withdraws before the reveal.
  float tool=ease((q-7)/5)*ease((57-q)/6);if(tool>0){c.save();c.translate(1.25f,-2.8f+(1-tool)*-1.5f);c.rotate((float)Math.sin(q*.8)*18);color(0xffb48953);c.drawRoundRect(-.04f,0,.04f,.8f,.03f,.03f,p);color(0xffa7b6b9);c.drawRoundRect(-.32f,-.12f,.28f,.1f,.04f,.04f,p);color(0xffe2eeee);c.drawRect(-.28f,-.12f,.22f,-.07f,p);c.restore();}
  c.restore();
 }
 void painting(Canvas c,float s,float q,int sessions){
  c.save();c.scale(s,s);path.reset();path.addRect(-1.16f,-1.96f,1.16f,-.04f,Path.Direction.CW);c.clipPath(path);
  float reveal=Math.min(1,(sessions%8+ease(q/55))/8f);
  p.setShader(new LinearGradient(0,-2,0,0,new int[]{0xff8eafbc,0xffead6ac,0xff889d8b},null,Shader.TileMode.CLAMP));c.drawRect(-1.2f,-2,1.2f,0,p);
  color(0xfff3ddb0);c.drawCircle(.62f,-1.6f,.19f,p);
  polygon(c,0xff7e939a,-1.2f,-.8f,-.65f,-1.55f,-.13f,-.95f,.4f,-1.4f,1.2f,-.65f,1.2f,0,-1.2f,0);
  if(reveal>.2f)polygon(c,0xff526f72,-1.2f,-.3f,-.5f,-1.13f,.18f,-.55f,.68f,-1.04f,1.2f,-.5f,1.2f,0,-1.2f,0);
  if(reveal>.4f){p.setShader(new LinearGradient(0,-.6f,0,0,0xffadc0b9,0xff6e9796,Shader.TileMode.CLAMP));c.drawRect(-1.2f,-.55f,1.2f,0,p);p.setShader(null);p.setStrokeWidth(.018f);color(0x779bd2cf);for(int i=0;i<10;i++){float y=-.5f+i*.045f;c.drawLine(-.8f+i%3*.17f,y,.8f-i%4*.1f,y,p);}}
  if(reveal>.65f){for(int i=0;i<5;i++){float x=-1.05f+i*.15f;polygon(c,0xff314f47,x-.15f,0,x,-.8f-i%2*.2f,x+.15f,0);}}
  // Unfinished canvas remains visible until subsequent sessions add detail.
  float edge=-1.2f+2.4f*Math.min(1,reveal+.22f);color(0xffe5dbc7);c.drawRect(edge,-2,1.2f,0,p);c.restore();
 }
}
