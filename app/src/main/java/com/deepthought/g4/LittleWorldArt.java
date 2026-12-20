package com.deepthought.g4;
import android.graphics.*;
/** Native-pixel curved props and independent hands. Reused shaders/paths, no offscreen buffers or mesh sorts. */
final class LittleWorldArt {
 float opacity=1;
 final Paint p=new Paint(3);final Path path=new Path();final Matrix matrix=new Matrix();final float[] values=new float[9];
 final Shader metal=new LinearGradient(-1,-1,1,1,new int[]{0xff536675,0xffdce8dc,0xff728c9b,0xff263e50},null,Shader.TileMode.CLAMP);
 final Shader hand=new LinearGradient(-1,-1,.7f,1,new int[]{0xffefffff,0xff9be0df,0xff3b747d},null,Shader.TileMode.CLAMP);
 void color(int color){p.setShader(null);p.setColor((color&0xffffff)|((int)((color>>>24)*opacity)<<24));p.setStyle(Paint.Style.FILL);}
 void shade(Shader shader,float x,float y,float sx,float sy){values[0]=Math.max(.001f,sx);values[1]=0;values[2]=x;values[3]=0;values[4]=Math.max(.001f,sy);values[5]=y;values[6]=values[7]=0;values[8]=1;matrix.setValues(values);shader.setLocalMatrix(matrix);p.setShader(shader);p.setColor(((int)(255*opacity)<<24)|0xffffff);p.setStyle(Paint.Style.FILL);}
 void dot(Canvas c,float x,float y,float r){if(r<=.01f)return;shade(hand,x,y,r,r);c.drawOval(x-r,y-r,x+r,y+r,p);p.setShader(null);color(0x88ffffff);c.drawOval(x-r*.45f,y-r*.63f,x+r*.28f,y-r*.35f,p);}
 void orb(Canvas c,float x,float y,float r,int tint){color(0x55222e38);c.drawOval(x-r*1.1f,y+r*.65f,x+r*1.2f,y+r*1.1f,p);shade(metal,x,y,r,r);c.drawOval(x-r,y-r,x+r,y+r,p);color(tint);c.drawOval(x-r*.55f,y-r*.62f,x+r*.65f,y+r*.40f,p);color(0xaaffffff);c.drawOval(x-r*.4f,y-r*.58f,x+r*.12f,y-r*.3f,p);}
 void line(Canvas c,float x,float y,float xx,float yy,float stroke,int tint){color(tint);p.setStrokeWidth(stroke);c.drawLine(x,y,xx,yy,p);}
 void back(Canvas c,float w,float h,LittleWorld s,long now){
  if(s.id!=LittleWorld.EXPEDITION&&s.id!=LittleWorld.PRANK)return;float t=s.age(now),f=LittleWorld.hold(t,1,13);
  for(int i=0;i<12;i++){float z=.15f+(i%4)*.22f,x=w*(.5f+((i*37%101)/100f-.5f)*z),y=h*(.47f+((i*23%97)/96f-.5f)*z);color(((int)(f*(12+z*40))<<24)|0x71a9bc);c.drawCircle(x,y,h*(.0015f+.002f*z),p);}
  color(((int)(f*24)<<24)|0x87b6c4);float r=h*.045f;c.drawOval(w*.5f-r*2,h*.53f-r*.4f,w*.5f+r*2,h*.53f+r*.4f,p);
 }
 void token(Canvas c,float x,float y,float r,int kind){
  // Distinct keepsake silhouettes: leaf, key, star, cog, shell, marble, feather, bolt.
  shade(metal,x,y,r,r);path.reset();
  switch(kind%8){
   case 0:path.moveTo(x-r,y+r*.7f);path.cubicTo(x-r*1.2f,y-r*.7f,x+r*.2f,y-r*1.3f,x+r,y-r*.8f);path.cubicTo(x+r,y+r*.5f,x-r*.1f,y+r,x-r,y+r*.7f);path.close();c.drawPath(path,p);line(c,x-r*.8f,y+r*.6f,x+r*.7f,y-r*.6f,r*.07f,0xff87ac8a);break;
   case 1:c.drawOval(x-r,y-r,x+r*.1f,y+r*.1f,p);c.drawRoundRect(x-r*.1f,y-r*.2f,x+r,y+r*.2f,r*.1f,r*.1f,p);c.drawRect(x+r*.45f,y,x+r*.7f,y+r*.5f,p);color(0xff0b1720);c.drawOval(x-r*.72f,y-r*.72f,x-r*.18f,y-r*.18f,p);break;
   case 2:for(int i=0;i<10;i++){double a=-Math.PI/2+i*Math.PI/5;float rr=i%2==0?r:r*.43f,xx=x+rr*(float)Math.cos(a),yy=y+rr*(float)Math.sin(a);if(i==0)path.moveTo(xx,yy);else path.lineTo(xx,yy);}path.close();c.drawPath(path,p);line(c,x,y-r*.7f,x+r*.35f,y+r*.45f,r*.05f,0xaafff5c6);break;
   case 3:for(int i=0;i<24;i++){double a=i*Math.PI/12;float rr=i%3==0?r:r*.77f,xx=x+rr*(float)Math.cos(a),yy=y+rr*(float)Math.sin(a);if(i==0)path.moveTo(xx,yy);else path.lineTo(xx,yy);}path.close();c.drawPath(path,p);color(0xff10212b);c.drawCircle(x,y,r*.32f,p);break;
   case 4:path.moveTo(x-r*.25f,y+r*.75f);path.cubicTo(x-r*1.7f,y-r*.9f,x+r*1.3f,y-r*1.4f,x+r*.8f,y+r*.6f);path.close();c.drawPath(path,p);for(int i=0;i<5;i++)line(c,x-r*.2f,y+r*.6f,x+r*(-.65f+i*.3f),y-r*.5f,r*.04f,0xffb08e7e);break;
   case 5:orb(c,x,y,r,0xff5495b7);break;
   case 6:path.moveTo(x-r*.7f,y+r);path.cubicTo(x-r*.9f,y-r*.2f,x+r*.2f,y-r*1.4f,x+r*.6f,y-r);path.cubicTo(x+r,y-r*.1f,x+r*.2f,y+r*.65f,x-r*.7f,y+r);path.close();c.drawPath(path,p);line(c,x-r*.7f,y+r,x+r*.4f,y-r*.8f,r*.05f,0xff657f88);break;
   default:path.moveTo(x-r*.1f,y-r);path.lineTo(x+r*.7f,y-r*.6f);path.lineTo(x+r*.05f,y+r*.1f);path.lineTo(x+r*.5f,y+r*.25f);path.lineTo(x-r*.65f,y+r);path.lineTo(x-r*.1f,y);path.lineTo(x-r*.55f,y-r*.1f);path.close();c.drawPath(path,p);
  }p.setShader(null);
 }
 void project(Canvas c,float x,float y,float r,int stage,float spin){
  shade(metal,x,y,r,r);c.drawRoundRect(x-r*1.3f,y+r*.65f,x+r*1.3f,y+r*.95f,r*.13f,r*.13f,p);
  if(stage>=1)line(c,x-r*.75f,y+r*.65f,x+r*.75f,y+r*.65f,r*.13f,0xffb7ccd0);
  if(stage>=2){orb(c,x-r*.8f,y+r*.7f,r*.28f,0xff497786);orb(c,x+r*.8f,y+r*.7f,r*.28f,0xff497786);}
  if(stage>=3)line(c,x,y+r*.65f,x,y-r*.7f,r*.14f,0xffb4c3b7);
  if(stage>=4){shade(metal,x,y-r*.3f,r,r);c.drawOval(x-r*.5f,y-r*.8f,x+r*.5f,y+r*.15f,p);color(0xff23444f);c.drawCircle(x,y-r*.3f,r*.16f,p);}
  if(stage>=5)for(int i=0;i<3;i++){float a=spin+i*2.094f,xx=x+r*.95f*(float)Math.cos(a),yy=y-r*.3f+r*.95f*(float)Math.sin(a);line(c,x,y-r*.3f,xx,yy,r*.1f,0xffb8ced0);orb(c,xx,yy,r*.16f,0xff98c0a7);}
  if(stage>=6){color(0xffffc87b);c.drawCircle(x,y-r*.3f,r*.13f,p);}
 }
 void front(Canvas c,float w,float h,LittleWorld s,long now){
  if(s.id==0)return;s.actionFrames++;float t=s.age(now),f=LittleWorld.hold(t,.2f,LittleWorld.duration(s.id)-.2f),x=w*.5f,y=h*.73f,r=h*.075f;
  opacity=LittleWorld.ease(t/.4f)*LittleWorld.ease((LittleWorld.duration(s.id)-t)/1.2f);
  c.save();if(s.id==LittleWorld.EXPEDITION||s.id==LittleWorld.PROJECT||s.id==LittleWorld.COLLECTION||s.id==LittleWorld.WELCOME||s.id==LittleWorld.MISHAP||s.id==LittleWorld.PRANK)c.translate(0,h*.30f*(1-s.propExit(now)));
  switch(s.id){
   case LittleWorld.EXPEDITION:if(t>=9){float grow=LittleWorld.ease((t-9)/5);x=w*(.5f+.05f*grow);y=h*(.52f+.20f*grow);r=h*(.006f+.070f*grow);token(c,x,y,r,s.item);dot(c,x-r*1.1f,y+r*.35f,r*.30f);dot(c,x+r*1.1f,y+r*(.3f+.08f*(float)Math.sin(t*3)),r*.30f);}break;
   case LittleWorld.PROJECT:case LittleWorld.WELCOME:{float start=s.id==LittleWorld.WELCOME?Math.max(0,t-2.5f):t;float rise=LittleWorld.ease(start/1.5f)*LittleWorld.ease((LittleWorld.duration(s.id)-t)/1.5f);y=h*(1.18f-.44f*rise);int stage=s.id==LittleWorld.PROJECT?Math.min(6,s.stage+(t>8?1:0)):s.stage;
    if(s.id==LittleWorld.PROJECT||s.welcomeHasProject)project(c,x,y,r,stage,t>10?t*1.7f:0);else if(s.welcomeHasItem)token(c,x,y,r,s.item);
    if(s.id==LittleWorld.PROJECT){float approach=LittleWorld.hold(t,2,12);float hx=x-r*(2.2f-.8f*approach),hy=y-r*(.5f+.35f*(float)Math.sin(t*2));dot(c,hx,hy,r*.3f);dot(c,x+r*(1.9f-.4f*approach),y-r*.2f+r*.12f*(float)Math.sin(t*2+1),r*.29f);if(t>3&&t<8){token(c,hx+r*.3f,hy-r*.2f,r*.35f,3);}}
    else if(s.welcomeHasProject||s.welcomeHasItem){dot(c,x-r*1.55f,y+r*.4f,r*.28f);dot(c,x+r*1.55f,y+r*.4f+r*.10f*(float)Math.sin(t*3),r*.28f);}
    else if(t>3&&t<10){float wave=LittleWorld.hold(t,3,10);dot(c,w*.43f+h*.025f*(float)Math.sin(t*5),h*(.72f-.15f*wave),h*.036f*wave);}break;}
   case LittleWorld.COLLECTION:if(f>0){y=h*(1.12f-.40f*f);token(c,x,y,r,s.item);dot(c,x-r*1.25f,y+r*.3f,r*.3f);dot(c,x+r*1.2f,y+r*.3f+r*.12f*(float)Math.sin(t*2),r*.28f);}break;
   case LittleWorld.FOLLOW:case LittleWorld.DODGE:if(s.touching){color(0x559ddedf);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(h*.003f);c.drawCircle(s.pointerX*w,s.pointerY*h,h*.045f,p);p.setStyle(Paint.Style.FILL);}break;
   case LittleWorld.GLASS:{float reach=LittleWorld.hold(t,.4f,7),hx=w*.32f,hy=h*(.65f+.35f*(1-reach));dot(c,hx,hy,h*.040f*reach);dot(c,w*.68f,hy+h*.01f*(float)Math.sin(t*3),h*.039f*reach);if(t>6){float fade=LittleWorld.hold(t,6,11);for(int side=0;side<2;side++){float px=w*(side==0?.32f:.68f);color(((int)(fade*35)<<24)|0x92d2d4);c.drawOval(px-h*.04f,h*.62f,px+h*.04f,h*.68f,p);for(int i=0;i<4;i++)c.drawCircle(px+h*(-.034f+i*.023f),h*(.60f-Math.abs(i-1.5f)*.006f),h*.011f,p);}}break;}
   case LittleWorld.REFLECTION:{float xx=w*(.5f+.28f*(float)Math.sin(t*1.1f)),yy=h*(.43f-.19f*(float)Math.cos(t*.9f));color(((int)(f*48)<<24)|0xb0eeef);c.drawOval(xx-h*.07f,yy-h*.018f,xx+h*.07f,yy+h*.018f,p);float reach=LittleWorld.hold(t,2,10);dot(c,xx+w*.05f*(float)Math.sin(t*1.3f),yy+h*.20f*(1-reach),h*.027f*f);break;}
   case LittleWorld.CONDUCT:{float tempo=s.preview?t*10:(float)((now-s.beat.last)*Math.PI*2/Math.max(300,s.beat.period));for(int side=0;side<2;side++){float xx=w*(side==0?.34f:.66f)+h*.025f*(float)Math.sin(tempo+side),yy=h*.69f+h*.055f*(float)Math.cos(tempo+side*.8f);dot(c,xx,yy,h*.03f*f);if(side==1)line(c,xx,yy,xx+h*.055f,yy-h*.11f,h*.007f,0xffd8dbbf);}break;}
   case LittleWorld.MISHAP:{float drop=LittleWorld.ease((t-4)/1.2f),bounce=(float)Math.abs(Math.sin((t-5.2f)*6))*LittleWorld.hold(t,5.2f,7);x=w*(.5f+.10f*drop);y=h*(.64f+.24f*drop-.035f*bounce);token(c,x,y,h*.045f*f,3);dot(c,w*.43f,h*.70f,h*.028f*LittleWorld.hold(t,1,8));dot(c,w*.60f,h*.70f,h*.028f*LittleWorld.hold(t,1,8));break;}
   case LittleWorld.PRANK:if(t>6&&t<11){float zz=LittleWorld.ease((t-6)/3),rr=h*(.005f+.07f*zz);orb(c,w*(.5f+.17f*(float)Math.sin(t)),h*(.5f+.20f*zz),rr,0xffc09b67);dot(c,w*(.5f+.17f*(float)Math.sin(t))-rr,h*(.5f+.20f*zz),rr*.3f);}break;
  }
  c.restore();
  if(s.inviting(now)){float invite=LittleWorld.hold(t,.2f,2.9f),wave=(float)Math.sin(t*5)*h*.035f*LittleWorld.ease((2-t)/.5f);dot(c,w*.43f+wave,h*(.75f-.18f*invite),h*.042f*invite);dot(c,w*.63f,h*.72f,h*.029f*invite);}
  opacity=1;
  String caption=s.prompt(now);if(caption.length()>0){color(0xddc9e3e5);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(h*.032f);c.drawText(caption,w*.5f,h*.91f,p);p.setTextAlign(Paint.Align.LEFT);}p.setShader(null);p.setStyle(Paint.Style.FILL);p.setAlpha(255);
 }
}
