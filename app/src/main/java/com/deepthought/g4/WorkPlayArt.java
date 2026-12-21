package com.deepthought.g4;
import android.graphics.*;
/** Reuses the existing native-pixel hand shading. Replies remain visible with character speech off. */
final class WorkPlayArt {
 final Paint p=new Paint(3);
 void draw(Canvas c,float w,float h,WorkPlay play,LittleWorldArt hands,long now){if(!play.active())return;float t=play.age(now),f=LittleWorld.hold(t,.1f,play.duration()-.2f);
  if(play.hands){
   if(play.kind==WorkPlay.WAVE){float x=w*(play.side<0?.20f:.80f)+h*.045f*(float)Math.sin(t*(play.variant==0?6:4))*f,y=h*(.95f-.40f*f);hands.dot(c,x,y,h*.041f*f);}
   else if(play.kind==WorkPlay.CLICKS){for(int i=0;i<2;i++)hands.dot(c,w*(i==0?.44f:.56f)+h*.012f*(float)Math.sin(t*5+i),h*(.76f+.018f*(float)Math.sin(t*12+i*2)),h*.028f*f);}
   else if(play.variant==2){hands.dot(c,w*.34f,h*(.88f-.22f*f),h*.030f*f);hands.dot(c,w*.66f,h*(.88f-.22f*f),h*.030f*f);}
   else {float depth=play.distance(now);hands.dot(c,w*(.5f+.14f*depth)+h*.02f*depth*(float)Math.sin(t*4),h*(.95f-(.48f-.23f*depth)*f),h*.030f*f*depth); }
   hands.p.setAlpha(255);
  }
  if(play.line.length()>0){float size=Math.min(h*.032f,w*.025f),pad=w*.022f,half=Math.min(w*.45f,play.line.length()*size*.27f+pad);p.setStyle(Paint.Style.FILL);p.setColor(((int)(f*210)<<24)|0x152a31);c.drawRoundRect(w*.5f-half,h*.825f,w*.5f+half,h*.925f,h*.025f,h*.025f,p);p.setColor(((int)(f*245)<<24)|0xd9eded);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(size);c.drawText(play.line,w*.5f,h*.89f,p);p.setTextAlign(Paint.Align.LEFT);p.setAlpha(255);}
 }
}
