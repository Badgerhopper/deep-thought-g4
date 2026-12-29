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

 }
 void waveBack(Canvas c,float w,float h,long now,long lastWave,long helloAt,LittleWorldArt hands){
  long at=Math.max(lastWave,helloAt);if(at<0)return;float age=(now-at)/1000f;if(age<.12f||age>2.8f)return;
  float f=LittleWorld.ease((age-.12f)/.30f)*LittleWorld.ease((2.8f-age)/.55f);if(f<=0)return;
  hands.opacity=1;float swing=(float)Math.sin(age*10f);float x=w*.66f+h*.040f*swing*f,y=h*(.66f-.115f*f+.012f*f*(float)Math.cos(age*20f));
  hands.dot(c,x,y,h*.044f*f);hands.p.setAlpha(255);hands.p.setShader(null);hands.p.setStyle(Paint.Style.FILL);
 }
}
