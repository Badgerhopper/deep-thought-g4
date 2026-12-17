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
  float tool=ease((q-7)/5)*ease((57-q)/6);if(tool>0){c.save();c.translate(1.25f,-2.8f+(1-tool)*-1.5f);c.rotate((float)Math.sin(q*.8)*18);color(0xffb48953);c.drawRoundRect(-.04f,0,.04f,.8f,.03f,.03f,p);color(0xffa7b6b9);c.drawRoundRect(-.32f,-.12f,.28f,.1f,.04f,.04f,p);color(0xffe2eeee);c.drawRect(-.28f,-.12f,.22f,-.07f,p);grip(c,0,.55f,.12f);c.restore();}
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

 void garden(Canvas c,float s,float q,int days){
  c.save();c.scale(s,s);
  p.setShader(new LinearGradient(-1,0,1,0,new int[]{0xff68412e,0xffd49669,0xff925736},null,Shader.TileMode.CLAMP));c.drawRoundRect(-.9f,0,.9f,.85f,.13f,.13f,p);
  color(0xffd7a17b);c.drawOval(-1,-.16f,1,.16f,p);color(0xff3a2b26);c.drawOval(-.86f,-.11f,.86f,.1f,p);
  float height=Math.min(2.1f,.55f+days*.12f),sway=(float)Math.sin(q*.17)*.04f;
  path.reset();path.moveTo(0,0);path.cubicTo(.1f,-height*.35f,sway,-height*.7f,sway,-height);
  color(0xff658652);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.065f);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);
  for(int i=0;i<Math.min(7,2+days);i++){float y=-height*(i+1)/8,dir=i%2==0?-1:1;c.save();c.translate(sway,y);c.rotate(dir*(25+3*(float)Math.sin(q*.17+i)));p.setShader(new LinearGradient(0,0,dir*.65f,-.3f,0xff467448,0xffa6c87a,Shader.TileMode.CLAMP));c.drawOval(dir<0?-.7f:0,-.22f,dir<0?0:.7f,.02f,p);color(0x6680ae6a);p.setStrokeWidth(.015f);c.drawLine(0,0,dir*.6f,-.13f,p);c.restore();}
  if(days>=7){color(0xffe9bc78);for(int i=0;i<5;i++){double a=i*Math.PI*2/5;c.drawCircle(sway+(float)Math.cos(a)*.16f,-height+(float)Math.sin(a)*.16f,.12f,p);}color(0xff88623a);c.drawCircle(sway,-height,.1f,p);}
  float pour=ease((q-10)/8)*ease((45-q)/8);
  if(pour>0){c.save();c.translate(-1.1f,-2.3f-(1-pour));c.rotate(20*pour);p.setShader(new LinearGradient(-.4f,0,.4f,0,0xff466a73,0xffbed3cd,Shader.TileMode.CLAMP));c.drawRoundRect(-.4f,-.3f,.4f,.25f,.07f,.07f,p);polygon(c,0xff91b3b5,.35f,-.12f,.9f,.05f,.9f,.17f,.3f,.08f);grip(c,-.38f,0,.12f);c.restore();color(0xff8dd3df);for(int i=0;i<7;i++){float fall=(q*.12f+i*.16f)%1;c.drawOval(-.25f+fall*.2f,-2+fall*1.9f,-.20f+fall*.2f,-1.90f+fall*1.9f,p);}}
  if(q>48&&q<62){float t=(q-48)/14;color(0x6696cbd0);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.015f);c.drawOval(-.4f-t*.4f,-.06f,.4f+t*.4f,.06f,p);p.setStyle(Paint.Style.FILL);}
  c.restore();
 }
 void experiment(Canvas c,float s,float q,int attempts){
  c.save();c.scale(s,s);
  path.reset();path.moveTo(-.22f,-2.1f);path.lineTo(.22f,-2.1f);path.lineTo(.22f,-1.35f);path.lineTo(.95f,-.1f);path.quadTo(1,.08f,.7f,.08f);path.lineTo(-.7f,.08f);path.quadTo(-1,.08f,-.95f,-.1f);path.lineTo(-.22f,-1.35f);path.close();
  p.setShader(new LinearGradient(-1,0,1,0,new int[]{0x554b8a99,0x8885bac2,0x335b8894},null,Shader.TileMode.CLAMP));c.drawPath(path,p);
  c.save();c.clipPath(path);int liquid=attempts%3==0?0xff79b9a1:attempts%3==1?0xffb89ac8:0xffd3af70;
  float fizz=ease((q-18)/12)*ease((62-q)/10);
  p.setShader(new LinearGradient(0,-1,0,0,liquid,blendDark(liquid),Shader.TileMode.CLAMP));c.drawRect(-1,-.55f-fizz*.22f,1,.1f,p);
  color(0x99e6fff0);for(int i=0;i<9;i++){float f=(q*.04f+i*.13f)%1;c.drawCircle(-.65f+i*.16f,-f*(.5f+fizz*.65f),.025f+.025f*fizz,p);}c.restore();
  color(0x88e3ffff);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.025f);c.drawPath(path,p);c.drawLine(-.62f,-.65f,-.3f,-1.22f,p);p.setStyle(Paint.Style.FILL);
  // A measured drop precedes fizz; outcome differs between projects.
  if(q>8&&q<22){float fall=ease((q-8)/14);color(0xffb6e1cb);c.drawOval(-.04f,-2.7f+fall*1.3f,.04f,-2.55f+fall*1.3f,p);}
  if(q>40&&q<60){float puff=ease((q-40)/6)*ease((60-q)/8);for(int i=0;i<4;i++){float x=(i-1.5f)*.18f,y=-2.2f-(q-40)*.025f-i%2*.12f;float r=.13f*puff;p.setShader(new RadialGradient(x,y,Math.max(.001f,r),new int[]{attempts%3==1?0x88d4b3df:0x88d3f3dc,0x00ffffff},null,Shader.TileMode.CLAMP));c.drawCircle(x,y,r,p);}}
  p.setShader(null);c.restore();
 }
 int blendDark(int color){return Color.rgb(Color.red(color)*2/3,Color.green(color)*2/3,Color.blue(color)*2/3);}

 void grip(Canvas c,float x,float y,float r){
  color(0x44000000);c.drawOval(x-r*1.3f,y+r*.3f,x+r*1.3f,y+r*1.3f,p);
  p.setShader(new RadialGradient(x-r*.3f,y-r*.35f,r*1.5f,new int[]{0xfff0fff8,0xff9ee9d5,0xff456e76},new float[]{0,.5f,1},Shader.TileMode.CLAMP));c.drawCircle(x,y,r,p);p.setShader(null);
 }
 void book(Canvas c,float s,float q,int sessions){
  c.save();c.scale(s,s);float breathe=(float)Math.sin(q*.15)*.025f;
  c.translate(0,breathe);c.rotate(-5+2*(float)Math.sin(q*.08));
  // The reader is behind the book: viewers see two exterior cover panels and spine.
  p.setShader(new LinearGradient(-1.35f,-1.5f,1.35f,0,new int[]{0xff334b53,0xff708b88,0xff1e323b},null,Shader.TileMode.CLAMP));
  path.reset();path.moveTo(-1.4f,-1.5f);path.lineTo(-.05f,-1.27f);path.lineTo(1.28f,-1.64f);path.lineTo(1.38f,-.05f);path.lineTo(0,.18f);path.lineTo(-1.33f,-.14f);path.close();c.drawPath(path,p);
  polygon(c,0xffd5cfb3,-1.35f,-1.54f,-.05f,-1.32f,1.25f,-1.69f,1.28f,-1.60f,-.05f,-1.22f,-1.4f,-1.44f);
  p.setStrokeWidth(.018f);color(0xfff1ead2);c.drawLine(-1.3f,-1.5f,-.05f,-1.28f,p);c.drawLine(-.05f,-1.28f,1.2f,-1.61f,p);
  polygon(c,0xff1c3038,-.10f,-1.26f,.025f,-1.28f,.07f,.17f,-.04f,.17f);
  color(0xffbfaa73);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.018f);
  path.reset();path.moveTo(.19f,-1.18f);path.lineTo(1.08f,-1.43f);path.lineTo(1.15f,-.25f);path.lineTo(.24f,-.06f);path.close();c.drawPath(path,p);p.setStyle(Paint.Style.FILL);
  color(0x338dd5c3);c.drawOval(.48f,-1.02f,.86f,-.59f,p);
  float turn=ease((q-27)/12),arch=(float)Math.sin(turn*Math.PI);
  if(q>27&&q<39){
   // Only the curling upper edge is visible from this side of the book.
   color(0xffeee7cd);path.reset();path.moveTo(-.03f,-1.3f);path.cubicTo(.8f*(1-turn),-1.4f-arch*.8f,1.1f-turn*2.1f,-1.65f-arch*.7f,1.2f-turn*2.45f,-1.58f);path.lineTo(-.03f,-1.23f);path.close();c.drawPath(path,p);
  }
  grip(c,-1.36f,-.42f,.20f);
  float handX=1.31f,handY=-.5f;
  if(q>23&&q<43){float reach=ease((q-23)/5)*ease((43-q)/5);handY-=reach*(.9f+arch*.45f);handX-=reach*turn*2.4f;}
  grip(c,handX,handY,.20f);
  c.restore();
 }

 void fly(Canvas c,float w,float h,float t){
  float z=1.6f+1.05f*(float)Math.sin(t*.85f-.8f)+3*ease((t-8)/2),projection=1/z;
  float x=w*.5f+(float)Math.sin(t*1.65f)*w*.20f*projection;
  float y=h*.38f+(float)Math.cos(t*2.1f)*h*.12f*projection;
  float r=h*.024f*projection,near=Math.min(1,projection);
  c.save();c.translate(x,y);c.rotate((float)Math.cos(t*1.65f)*30);c.scale(r,r);
  int wingAlpha=(int)(45+100*near);color(Color.argb(wingAlpha,186,220,226));
  float flap=.3f+.7f*Math.abs((float)Math.sin(t*61));
  c.save();c.rotate(-24);c.drawOval(-2.4f,-.8f-flap,-.1f,.2f,p);c.restore();
  c.save();c.rotate(24);c.drawOval(.1f,-.8f-flap,2.4f,.2f,p);c.restore();
  p.setShader(new RadialGradient(-.3f,-.4f,1.6f,new int[]{Color.rgb((int)(45+85*near),(int)(65+90*near),(int)(65+85*near)),0xff0c171c},null,Shader.TileMode.CLAMP));c.drawOval(-.75f,-.7f,.75f,1.15f,p);
  color(0xff26373a);c.drawOval(-.65f,-1.25f,.65f,-.25f,p);
  color(Color.argb((int)(80+160*near),173,102,78));c.drawCircle(-.39f,-.92f,.28f,p);c.drawCircle(.39f,-.92f,.28f,p);
  p.setStrokeWidth(.09f);color(0xff6b8785);
  for(int leg=0;leg<3;leg++){float y0=-.2f+leg*.45f,kick=(float)Math.sin(t*18+leg)*.22f;c.drawLine(-.5f,y0,-1.18f,y0+.3f+kick,p);c.drawLine(.5f,y0,1.18f,y0+.3f-kick,p);}
  p.setShader(null);c.restore();
 }
}
