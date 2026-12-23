package com.deepthought.g4;
/** Slow temperament and intentionally eased, prop-free idle movement; no audio is stored. */
final class EmotionalLife {
 static final String[] NAMES={"Settled","Inquisitive","Reflective","Weary","Irritated","Mischievous","Fond"};
 static final int SETTLED=0,CURIOUS=1,REFLECTIVE=2,WEARY=3,IRRITATED=4,MISCHIEF=5,FOND=6;
 float pressure,blendX,blendY,blendL=1,blendR=1,blendAsym;
 int mood=SETTLED; long last=-1,sample=-1,nextShift=-1,nextComplaint,heldUntil; boolean annoyed;
 final java.util.Random rng; float goalX,goalY; long nextLook;
 EmotionalLife(java.util.Random r){rng=r;}
 void update(long now,long stamp,double level,double baseline,boolean listen,int daily,boolean owner,boolean present){
  observeNoise(now,stamp,level,baseline,listen);
  if(annoyed){mood=IRRITATED;}
  else if(now>=nextShift||mood==IRRITATED){
   nextShift=now+60000+rng.nextInt(180001);
   int draw=rng.nextInt(100);
   if(daily==Personality.SLEEPY||daily==Personality.GRUMPY)mood=draw<50?WEARY:draw<80?REFLECTIVE:SETTLED;
   else if(draw<25)mood=REFLECTIVE;else if(draw<47)mood=CURIOUS;else if(draw<66)mood=SETTLED;else if(draw<82)mood=MISCHIEF;else if(draw<92)mood=WEARY;else mood=owner?FOND:REFLECTIVE;
  }
  if(now>=nextLook){nextLook=now+4500+rng.nextInt(8500);goalX=present?0:(rng.nextFloat()-.5f)*.18f;goalY=present?0:(rng.nextFloat()-.5f)*.085f;}
 }
 void observeNoise(long now,long stamp,double level,double baseline,boolean listen){
  float dt=last<0?0:Math.min(1000,Math.max(0,now-last));last=now;
  pressure=Math.max(0,pressure-dt/155000f);
  if(listen&&stamp>sample&&stamp<=now&&now-stamp<1200){
   sample=stamp;
   if(level>Math.max(.035,baseline*2.5))pressure=Math.min(1,pressure+(level>Math.max(.065,baseline*3.5)?.050f:.026f));
  }
  if(!annoyed&&pressure>=.36f){annoyed=true;heldUntil=now+30000;}
  if(annoyed&&pressure<.12f&&now>=heldUntil)annoyed=false;
 }
 void impact(){pressure=Math.min(1,pressure+.18f);}
 boolean complaintDue(long now){return annoyed&&pressure>=.27f&&now>=nextComplaint;}
 void complained(long now){nextComplaint=now+210000;}
 int personality(int daily){switch(mood){case IRRITATED:return Personality.GRUMPY;case REFLECTIVE:return Personality.DRY;case WEARY:return Personality.SLEEPY;case MISCHIEF:return Personality.PLAYFUL;default:return daily;}}
 void pose(EyeAct e,float dt,boolean free,boolean present){
  float a=1-(float)Math.exp(-Math.max(1,dt)/1100f);
  float l=1,r=1,asym=0,y=0;
  switch(mood){case CURIOUS:l=1.10f;r=.94f;asym=.013f;y=-.016f;break;case REFLECTIVE:l=.83f;r=.94f;asym=.014f;y=.018f;break;case WEARY:l=.76f;r=.80f;y=.037f;break;case IRRITATED:l=.62f;r=.75f;asym=.018f;y=.027f;break;case MISCHIEF:l=.91f;r=1.07f;asym=-.013f;break;case FOND:l=.95f;r=.95f;y=-.008f;break;}
  blendL+=((free?l:1)-blendL)*a;blendR+=((free?r:1)-blendR)*a;
  blendAsym+=((free?asym:0)-blendAsym)*a;blendX+=((free&&!present?goalX:0)-blendX)*a;blendY+=((free?y+(present?0:goalY):0)-blendY)*a;
  if(free){e.left*=blendL;e.right*=blendR;e.dx+=blendX;e.dy+=blendY;e.asym+=blendAsym;}
 }
 void rest(){pressure=0;annoyed=false;mood=WEARY;nextShift=-1;last=-1;sample=-1;}
 String summary(){return NAMES[mood]+"; noise pressure "+Math.round(pressure*100)+"%";}
}
