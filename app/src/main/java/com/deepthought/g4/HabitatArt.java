package com.deepthought.g4;
import android.graphics.*;
/** An understated place, revealed by movement. Stored objects stay behind a closed door. */
final class HabitatArt {
 final Paint p=new Paint(3);final Path path=new Path();
 void color(int rgb,float alpha){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(((int)(Math.max(0,Math.min(1,alpha))*255)<<24)|(rgb&0xffffff));}
 void back(Canvas c,float w,float h,float x,float z,float access,boolean atHome,long now,LittleWorldArt painter){
  if(!atHome)return;float reveal=Math.min(1,.12f+(1-Math.min(1,z))*.75f+access*.25f);
  // Curves converge toward the same horizon as the actor and carried items.
  for(int i=0;i<4;i++){float edge=i/3f;color(0x4e6973,reveal*.11f);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,h*.001f));path.reset();path.moveTo(w*(.49f+edge*.02f),h*.501f);path.cubicTo(w*(.43f+edge*.14f),h*.54f,w*(-.15f+edge*1.3f),h*.72f,w*(-.3f+edge*1.6f),h*1.02f);c.drawPath(path,p);}
  p.setStyle(Paint.Style.FILL);
  float cx=WorldStage.projectX(.16f,.46f)*w,ground=WorldStage.floor(.46f)*h,rx=h*.12f,top=ground-h*.24f;
  color(0x0c1920,reveal*.9f);c.drawRoundRect(cx-rx,top,cx+rx,ground,h*.06f,h*.06f,p);
  color(0x476571,reveal*.23f);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(h*.002f);c.drawRoundRect(cx-rx,top,cx+rx,ground,h*.06f,h*.06f,p);p.setStyle(Paint.Style.FILL);
  color(0x02080c,reveal*.9f);c.drawRoundRect(cx-rx*.87f,top+h*.012f,cx+rx*.87f,ground-h*.01f,h*.05f,h*.05f,p);
  // One curved door slides aside only when he reaches the nook.
  float slide=LittleWorld.ease(access)*rx*1.6f;color(0x172b34,reveal*.94f);c.drawRoundRect(cx-rx*.84f-slide,top+h*.016f,cx+rx*.84f-slide,ground-h*.012f,h*.045f,h*.045f,p);
  color(0x80afb1,reveal*.40f);c.drawOval(cx+rx*.48f-slide,top+h*.10f,cx+rx*.57f-slide,top+h*.13f,p);
  float ax=WorldStage.projectX(x,z)*w,ay=WorldStage.floor(z)*h;
  for(int i=3;i>0;i--){color(0x000305,.09f);c.drawOval(ax-w*.08f*z*(1+i*.24f),ay-h*.009f*z*i,ax+w*.08f*z*(1+i*.24f),ay+h*.009f*z*i,p);}
  color(0x6c9e9e,reveal*.06f);c.drawOval(ax-w*.09f*z,ay-h*.009f*z,ax+w*.09f*z,ay+h*.009f*z,p);p.setAlpha(255);
 }
 void hands(Canvas c,float w,float h,BuddyWorld buddy,long now,LittleWorldArt art){
  if(!buddy.active())return;float t=buddy.age(now),f=LittleWorld.hold(t,3,BuddyWorld.duration(buddy.mode)-3),cx=WorldStage.projectX(buddy.x,buddy.z)*w,ground=WorldStage.floor(buddy.z)*h;
  if(buddy.mode==BuddyWorld.GLASS){for(int i=0;i<2;i++){float delay=i*.5f,reach=LittleWorld.hold(t,3+delay,10+delay),xx=cx+(i==0?-1:1)*w*.14f*buddy.z,yy=ground-h*(.08f+.13f*reach)*buddy.z;art.dot(c,xx+h*.008f*(float)Math.sin(t*2+i),yy,h*.033f*buddy.z*reach);}}
  if(buddy.mode==BuddyWorld.TEND){float reach=LittleWorld.hold(t,5,12);art.dot(c,cx-h*.07f*buddy.z,ground-h*.12f*buddy.z,h*.028f*buddy.z*reach);art.dot(c,cx+h*.08f*buddy.z,ground-h*(.10f+.02f*(float)Math.sin(t*3))*buddy.z,h*.028f*buddy.z*reach);}
  art.p.setAlpha(255);
 }
}
