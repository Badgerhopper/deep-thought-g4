package com.deepthought.g4;
import android.graphics.*;
/** Curved, faceted props at native resolution; one cached painter, no per-frame meshes or buffers. */
final class LivingStoryArt {
 final WorldStage stage=new WorldStage();float flyX,flyY,flyZ,flyAngle;final Paint p=new Paint(3);final Path path=new Path();
 void color(int tint,float alpha){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor((tint&0xffffff)|((int)((tint>>>24)*Math.max(0,Math.min(1,alpha)))<<24));}
 void poly(Canvas c,int tint,float alpha,float x,float y,float r,float a0,float b0,float a1,float b1,float a2,float b2){color(tint,alpha);path.reset();path.moveTo(x+r*a0,y+r*b0);path.lineTo(x+r*a1,y+r*b1);path.lineTo(x+r*a2,y+r*b2);path.close();c.drawPath(path,p);}
 void poly(Canvas c,int tint,float alpha,float x,float y,float r,float a0,float b0,float a1,float b1,float a2,float b2,float a3,float b3){color(tint,alpha);path.reset();path.moveTo(x+r*a0,y+r*b0);path.lineTo(x+r*a1,y+r*b1);path.lineTo(x+r*a2,y+r*b2);path.lineTo(x+r*a3,y+r*b3);path.close();c.drawPath(path,p);}
 void poly(Canvas c,int tint,float alpha,float x,float y,float r,float a0,float b0,float a1,float b1,float a2,float b2,float a3,float b3,float a4,float b4){color(tint,alpha);path.reset();path.moveTo(x+r*a0,y+r*b0);path.lineTo(x+r*a1,y+r*b1);path.lineTo(x+r*a2,y+r*b2);path.lineTo(x+r*a3,y+r*b3);path.lineTo(x+r*a4,y+r*b4);path.close();c.drawPath(path,p);}
 void poly(Canvas c,int tint,float alpha,float x,float y,float r,float a0,float b0,float a1,float b1,float a2,float b2,float a3,float b3,float a4,float b4,float a5,float b5){color(tint,alpha);path.reset();path.moveTo(x+r*a0,y+r*b0);path.lineTo(x+r*a1,y+r*b1);path.lineTo(x+r*a2,y+r*b2);path.lineTo(x+r*a3,y+r*b3);path.lineTo(x+r*a4,y+r*b4);path.lineTo(x+r*a5,y+r*b5);path.close();c.drawPath(path,p);}
 void poly(Canvas c,int tint,float alpha,float x,float y,float r,float a0,float b0,float a1,float b1,float a2,float b2,float a3,float b3,float a4,float b4,float a5,float b5,float a6,float b6){color(tint,alpha);path.reset();path.moveTo(x+r*a0,y+r*b0);path.lineTo(x+r*a1,y+r*b1);path.lineTo(x+r*a2,y+r*b2);path.lineTo(x+r*a3,y+r*b3);path.lineTo(x+r*a4,y+r*b4);path.lineTo(x+r*a5,y+r*b5);path.lineTo(x+r*a6,y+r*b6);path.close();c.drawPath(path,p);}
 void plane(Canvas c,float x,float y,float r,float angle,int style,float alpha){
  c.save();c.translate(x,y);c.rotate(angle); // Folded triangular wings, a dark keel and a visible opposite wing.
  poly(c,0xff8fa8b8,alpha,0,0,r,-1.3f,.55f,1.6f,0,-.2f,-.48f);
  poly(c,0xffe8e9cd,alpha,0,0,r,-1.3f,-.68f,1.6f,0,-.32f,.12f);
  poly(c,0xffc6d5c8,alpha,0,0,r,-.32f,.12f,1.6f,0,-.85f,.70f);
  poly(c,0xff526b78,alpha,0,0,r,-.32f,.12f,1.6f,0,-.55f,.32f);
  color(style==0?0xffd19b6a:style==1?0xff74ada8:0xff8e9ec9,alpha);p.setStrokeWidth(Math.max(1,r*.055f));c.drawLine(-r*.8f,-r*.43f,r*.50f,-r*.12f,p);c.restore();
 }
 void block(Canvas c,float x,float y,float r,int level,float tilt,float alpha){
  c.save();c.translate(x,y);c.rotate(tilt);
  for(int i=0;i<=Math.min(5,level);i++){float xx=(i%2==0?-.16f:.20f)*r,yy=-i*r*.38f;
   poly(c,i%2==0?0xff648d9d:0xff91a49b,alpha,xx,yy,r,-.62f,0,.42f,0,.42f,-.32f,-.62f,-.32f);
   poly(c,0xffc8d3bd,alpha,xx,yy,r,-.62f,-.32f,-.30f,-.50f,.72f,-.50f,.42f,-.32f);
   poly(c,0xff365464,alpha,xx,yy,r,.42f,0,.72f,-.18f,.72f,-.50f,.42f,-.32f);
  }c.restore();
 }
 void book(Canvas c,float x,float y,float r,float angle,float alpha){
  c.save();c.translate(x,y);c.rotate(angle);
  poly(c,0xff536379,alpha,0,0,r,-1,-.55f,-.16f,-.25f,-.16f,.90f,-1,.55f);
  poly(c,0xff8d6557,alpha,0,0,r,-.16f,-.25f,.94f,-.65f,.94f,.55f,-.16f,.9f);
  poly(c,0xffe2d7b9,alpha,0,0,r,-1,-.55f,-.85f,-.68f,-.16f,-.41f,.82f,-.78f,.94f,-.65f,-.16f,-.25f);
  poly(c,0xff352f38,alpha,0,0,r,-.24f,-.28f,-.10f,-.24f,-.10f,.87f,-.24f,.86f);
  color(0xffc5a16b,alpha);p.setStrokeWidth(Math.max(1,r*.025f));c.drawLine(r*.12f,-r*.09f,r*.70f,-r*.30f,p);c.drawLine(r*.12f,r*.02f,r*.70f,-r*.19f,p);c.restore();
 }
 void flight(LivingStories s,long now){
  float t=s.sceneTime(now);float wx,wz,lift;
  if(s.outcome==1){float drop=LittleWorld.ease((t-7)/2),get=LittleWorld.ease((t-14)/3);wx=.53f+.16f*drop-.16f*get;wz=.82f;lift=.10f*(1-drop)+.10f*get;flyAngle=15+62*drop-80*get;}
  else {float a,b,c,d,e,f,q;if(t<10){a=.53f;b=.82f;c=.10f;d=.90f;e=.16f;f=.40f;q=(t-7)/3;}else if(t<12.5f){a=.90f;b=.16f;c=.40f;d=.10f;e=.22f;f=.55f;q=(t-10)/2.5f;}else if(t<14.5f){a=.10f;b=.22f;c=.55f;d=.65f;e=1.03f;f=.38f;q=(t-12.5f)/2;}else{a=.65f;b=1.03f;c=.38f;d=.53f;e=.82f;f=.10f;q=(t-14.5f)/2.5f;}
   wx=WorldStage.mix(a,d,q);wz=WorldStage.mix(b,e,q);lift=WorldStage.mix(c,f,q);flyAngle=-15+25*(float)Math.sin(t*.9f);
  }flyZ=wz;flyX=WorldStage.projectX(wx,wz);flyY=WorldStage.floor(wz)-lift*wz;
 }
 void drawFlight(Canvas c,float w,float h,LivingStories s,long now){flight(s,now);plane(c,w*flyX,h*flyY,h*.10f*flyZ,flyAngle,s.variant,1);}
 void background(Canvas c,float w,float h,LivingStories s,LifeEngine l,long now,LittleWorldArt art,boolean ambient){
  // Saved objects remain in memory, behind the habitat door; there are no permanent footer props.
  if(!s.active())return;stage.update(s,now);float t=s.sceneTime(now);
  if(s.motif()==LivingStories.PAPER&&t>=7&&t<17){flight(s,now);if(flyZ<stage.z)drawFlight(c,w,h,s,now);}
  p.setAlpha(255);
 }
 void front(Canvas c,float w,float h,LivingStories s,long now,LittleWorldArt art){
  if(!s.active())return;stage.update(s,now);float t=s.sceneTime(now),age=s.age(now),end=LivingStories.duration(s.id),x=w*stage.propX,y=h*stage.propY,r=h*.10f*stage.propZ,f=stage.itemAlpha;
  int kind=s.motif();float old=art.opacity;art.opacity=f;boolean carrying=age<4||age>end-4;
  if(kind==LivingStories.PAPER){
   if(carrying||t<7||t>=17){float fold=LittleWorld.hold(t,1,6);plane(c,x,y,r,-12+5*(float)Math.sin(t*.8f)*fold,s.variant,f);art.dot(c,x-r*(1.4f-.3f*fold),y-r*.12f+r*.10f*(float)Math.sin(t*3),r*.26f);art.dot(c,x+r*(1.5f-.3f*fold),y+r*.08f*(float)Math.sin(t*3+2),r*.27f);}
   else {flight(s,now);if(flyZ>=stage.z)drawFlight(c,w,h,s,now);float release=1-LittleWorld.ease((t-7)/1.2f),catching=LittleWorld.ease((t-15)/2);float hands=Math.max(release,catching);art.dot(c,x-r*(1.3f+.7f*(1-hands)),y+r*.25f*(1-hands),r*.26f*hands);art.dot(c,x+r*(1.3f+.5f*(1-hands)),y+r*.10f*(float)Math.sin(t*3),r*.27f*hands);}
  }else if(kind==LivingStories.TOWER||kind==LivingStories.CAUGHT){
   int level=kind==LivingStories.CAUGHT?3:t>=12?(s.outcome==1?Math.max(1,s.stage-1):Math.min(6,s.stage+1)):s.stage;
   float conceal=kind==LivingStories.CAUGHT?(s.variant==0?LittleWorld.hold(t,5,10):s.notice(now)):0;float xx=x+r*1.7f*conceal,yy=y+r*1.5f*conceal;
   float wobble=kind==LivingStories.TOWER&&s.outcome!=0?LittleWorld.hold(t,8,12)*(float)Math.sin(t*12)*.08f:0;
   art.project(c,xx+r*wobble,yy,r*.9f,level,t>12?t*1.4f:0);
   float reach=LittleWorld.hold(t,2,12);art.dot(c,xx-r*(1.7f-.4f*reach),yy-r*(.3f+.20f*(float)Math.sin(t*2)),r*.27f);art.dot(c,xx+r*(1.7f-.4f*LittleWorld.hold(t,7,14)),yy+r*.08f*(float)Math.sin(t*3+1),r*.27f);
   if(!carrying&&kind==LivingStories.TOWER&&t<10)art.token(c,xx-r*(1.4f-.4f*reach),yy-r*.45f,r*.24f,3);
   if(!carrying&&s.outcome==1&&t>10&&t<17){float drop=LittleWorld.ease((t-10)/2),get=LittleWorld.ease((t-14)/3);art.token(c,xx+r*(.5f+1.2f*drop-1.2f*get),yy+r*(.8f*drop-.8f*get),r*.30f,3);}
  }else if(kind==LivingStories.DISCOVERY){
   if(t>=9){art.token(c,x,y,r*.72f,s.item);float slip=s.outcome==1?LittleWorld.hold(t,15,18):0;art.dot(c,x-r*(1.1f+.5f*slip),y+r*(.15f-.3f*slip),r*.26f);art.dot(c,x+r*(1.1f+.4f*slip),y+r*.1f*(float)Math.sin(t*3),r*.26f);}
  }else if(kind==LivingStories.DISTRACTED){
   book(c,x,y,r,3*(float)Math.sin(t*.7f),f);float lost=LittleWorld.hold(t,5,9);art.dot(c,x-r*(1.35f+.5f*lost),y+r*.10f,r*.26f);art.dot(c,x+r*(1.35f+.2f*lost),y+r*.12f-r*.55f*lost,r*.26f);
   if(!carrying&&s.variant==0&&t>4&&t<12){float fall=LittleWorld.hold(t,4,10);poly(c,0xffb2766d,f,x+r*1.25f,y+r*.8f*fall,r,0,0,.18f,0,.18f,.65f,.09f,.52f,0,.65f);}
  }else{art.token(c,x,y,r*.7f,s.item%8);art.dot(c,x-r,y,r*.26f);art.dot(c,x+r,y,r*.26f);}
  art.opacity=old;art.p.setAlpha(255);p.setAlpha(255);
  String text=s.caption(now);if(text.length()>0){color(0xffcde7e5,1);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(Math.min(h*.030f,w*.023f));c.drawText(text,w*.5f,h*.94f,p);p.setTextAlign(Paint.Align.LEFT);}p.setAlpha(255);
 }
}
