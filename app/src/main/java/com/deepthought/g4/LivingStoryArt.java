package com.deepthought.g4;
import android.graphics.*;
/** Curved, faceted props at native resolution; one cached painter, no per-frame meshes or buffers. */
final class LivingStoryArt {
 final Paint p=new Paint(3);final Path path=new Path();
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
 void background(Canvas c,float w,float h,LivingStories s,LifeEngine l,long now,LittleWorldArt art,boolean ambient){
  if(ambient){float alpha=.56f; // Small unfinished objects remain in the distance between performances.
   if(l.num("story.towerTouched",0)>0){color(0xff20343c,alpha);c.drawOval(w*.12f,h*.86f,w*.26f,h*.89f,p);block(c,w*.19f,h*.86f,h*.025f,(int)l.num("story.tower",0),0,alpha);}
   if(l.num("story.finished",0)>0){float prior=art.opacity;art.opacity=.55f;art.project(c,w*.25f,h*.85f,h*.018f,6,now*.0005f);art.opacity=prior;}
   if(l.num("story.paperAttempts",0)>0)plane(c,w*.82f,h*.84f,h*.025f,-12,(int)l.num("story.paperStyle",0),alpha);
   if(l.num("story.finds",0)>0){float prior=art.opacity;art.opacity=.5f;art.token(c,w*.76f,h*.86f,h*.014f,(int)l.num("story.keepsake",2));art.opacity=prior;}
  }
  if(s.id==LivingStories.DISCOVERY){float t=s.age(now),f=LivingStories.hold(t,2,15);color(0xff557380,f*.5f);c.drawOval(w*.49f,h*.50f,w*.51f,h*.53f,p);for(int i=0;i<5;i++){float z=.02f+i*.04f; color(0xff6593a4,f*(.15f+i*.08f));c.drawCircle(w*(.5f+z*(i%2==0?1:-1)),h*(.52f+z*.12f),h*(.001f+.001f*i),p);}}
  if(s.motif()==LivingStories.PAPER&&s.sceneTime(now)>=7&&s.sceneTime(now)<11&&s.outcome!=1){float t=s.sceneTime(now)-7,f=LivingStories.ease(t/4),r=h*(.075f-.068f*f);plane(c,w*(.50f+.34f*(float)Math.sin(t*.8f)),h*(.70f-.23f*f),r,-25-t*12,s.variant,1);}
  p.setAlpha(255);
 }
 void front(Canvas c,float w,float h,LivingStories s,long now,LittleWorldArt art){
  if(!s.active())return;float t=s.sceneTime(now),end=LivingStories.duration(s.id),f=LivingStories.hold(s.age(now),.1f,end-.1f),x=w*.5f,y=h*.76f,r=h*.080f;
  int kind=s.motif();float opacity=art.opacity;art.opacity=f;c.save();
  if(kind==LivingStories.PAPER){
   float tt=t;
   if(tt<7){float approach=LivingStories.hold(tt,.5f,6.8f);plane(c,x,y,r*.85f,-8+5*(float)Math.sin(tt),s.variant,f);art.dot(c,x-r*(1.7f-.45f*approach),y-r*.20f+r*.12f*(float)Math.sin(tt*3),r*.28f);art.dot(c,x+r*(1.6f-.40f*approach),y+r*.10f*(float)Math.sin(tt*3+2),r*.28f);}
   else if(s.outcome==1){float drop=LivingStories.ease((tt-7)/2);plane(c,w*(.5f+.19f*drop),h*(.72f+.18f*drop),r*(1-.30f*drop),15+60*drop,s.variant,f);if(tt>11&&tt<17){float retrieve=LivingStories.hold(tt,11,17);art.dot(c,w*(.58f+.1f*retrieve),h*(.76f+.10f*retrieve),r*.29f);}}
   else if(tt>=11){float a=(tt-11)/5,near=LivingStories.hold(tt,11,16),px=w*(.5f+.36f*(float)Math.sin(a*5)),py=h*(.47f+.28f*near),rr=h*(.008f+.11f*near);plane(c,px,py,rr,-15+(float)Math.cos(a*5)*25,s.variant,f);if(s.outcome==2&&tt>15&&tt<18){art.dot(c,w*.63f,h*.70f,r*.30f);art.dot(c,w*.37f,h*.73f,r*.30f);}}
   if(tt>=18){plane(c,w*.64f,h*.81f,r*.6f,-9,s.variant,f);art.dot(c,w*.58f,h*(.85f-.12f*LivingStories.hold(tt,18,20)),r*.27f);}
  }else if(kind==LivingStories.TOWER){
   int level=t>=12?(s.outcome==1?Math.max(1,s.stage-1):Math.min(6,s.stage+1)):s.stage;
   float wobble=s.outcome==0?0:LivingStories.hold(t,8,11)*(float)Math.sin(t*14)*(s.outcome==1?12:6);
   block(c,x,y,r,level,wobble,f);float approach=LivingStories.hold(t,1,12);float hx=x-r*(1.8f-.55f*approach),hy=y-r*(.2f+s.stage*.30f)+r*.08f*(float)Math.sin(t*4);
   art.dot(c,hx,hy,r*.29f);art.dot(c,x+r*(1.9f-.65f*LivingStories.hold(t,7,13)),y-r*.20f+r*.12f*(float)Math.sin(t*3+1),r*.29f);
   if(t<10)block(c,hx+r*.25f,hy-r*.10f,r*.40f,0,0,f);
   if(s.outcome==1&&t>10){float fall=LivingStories.ease((t-10)/2);block(c,x+r*(.5f+1.4f*fall),y+r*.8f*fall,r*.5f,0,40*fall,f);}
  }else if(kind==LivingStories.DISCOVERY){
   if(t>9){float approach=LivingStories.ease((t-10)/7),drop=s.outcome==1?LivingStories.hold(t,15,18):0;float xx=w*(.5f+.08f*approach+.08f*drop),yy=h*(.52f+.23f*approach+.12f*drop),rr=h*(.004f+.065f*approach);
    art.token(c,xx,yy,rr,s.item);art.dot(c,xx-rr*(1.3f+.6f*drop),yy+rr*.3f-rr*drop,rr*.29f);art.dot(c,xx+rr*(1.3f+.3f*drop),yy+rr*.3f+rr*.12f*(float)Math.sin(t*4),rr*.29f);
    if(s.outcome==2&&t>18){art.token(c,w*.65f,h*.76f,h*.023f*f,(s.item+1)%8);}
   }
  }else if(kind==LivingStories.CAUGHT){
   float conceal=s.variant==0?LivingStories.hold(t,5,10):s.notice(now);float xx=x+w*.15f*conceal,yy=y+h*.19f*conceal;
   block(c,xx,yy,r*.8f,2,0,f);art.dot(c,xx-r*1.2f,yy+r*.10f,r*.29f);art.dot(c,xx+r*1.3f,yy+r*.10f+r*.12f*(float)Math.sin(t*3),r*.29f);
   if(t>10&&s.variant!=0){art.token(c,w*.35f,h*(.95f-.22f*LivingStories.hold(t,10,15)),r*.55f,s.variant==1?2:1);}
  }else if(kind==LivingStories.DISTRACTED){
   float lose=LivingStories.hold(t,5,9);book(c,x,y,r,3*(float)Math.sin(t*.7f),f);
   art.dot(c,x-r*(1.45f+.5f*lose),y+r*.1f,r*.28f);art.dot(c,x+r*(1.4f+.3f*lose),y+r*.15f-r*.55f*lose,r*.28f);
   // A visible bookmark drops, is chased, then goes back into the book.
   if(s.variant==0&&t>4&&t<12){float fall=LivingStories.hold(t,4,10);poly(c,0xffb2766d,f,x+r*1.25f,y+r*.8f*fall,r,.0f,0,.18f,0,.18f,.65f,.09f,.52f,0,.65f);}
   if(s.variant==1&&t>4&&t<10){float k=(t-4)/6;art.orb(c,w*(.60f+.15f*k),h*(.65f-.25f*k),h*.008f,0xff96c8aa);}
  }else if(s.id==LivingStories.JOKE){
   float depth=s.distance(now),n=LivingStories.hold(t,5,14);if(t>5&&t<15){float xx=w*(.5f+.06f*(float)Math.sin(t))*depth+w*.5f*(1-depth),yy=h*(.50f+.22f*depth);art.token(c,xx,yy,r*depth*.75f,s.item%8);art.dot(c,xx-r*depth,yy+r*.2f*depth,r*.28f*depth);art.dot(c,xx+r*depth,yy+r*.18f*depth,r*.28f*depth);}if(t<5){art.dot(c,w*.76f+h*.03f*(float)Math.sin(t*5),h*(.85f-.30f*n),r*.38f*f);}
  }
  c.restore();art.opacity=opacity;art.p.setAlpha(255);p.setAlpha(255);
  String text=s.caption(now);if(text.length()>0){color(0xffcde7e5,f);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(Math.min(h*.032f,w*.024f));c.drawText(text,w*.5f,h*.94f,p);p.setTextAlign(Paint.Align.LEFT);}p.setAlpha(255);
 }
}
