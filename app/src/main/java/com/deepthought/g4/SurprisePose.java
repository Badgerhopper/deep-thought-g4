package com.deepthought.g4;
/** Internal scene recipes. The public journal deliberately does not enumerate surprises. */
final class SurprisePose {
 float distance=1;
 static float duration(int id){switch(id){case 101:return 16;case 102:return 12;case 103:return 16;case 104:return 12;case 105:return 14;default:return 0;}}
 float e(float t){t=Math.max(0,Math.min(1,t));return t*t*(3-2*t);}
 float hold(float t,float a,float b){return e((t-a)/.45f)*e((b-t)/.55f);}
 void apply(EyeAct eye,int id,float t,int variant){
  eye.update(-1,0,1);distance=1;if(t<0||t>=duration(id))return;
  if(id==101){
   float drowsy=e(t/2.8f),wake=e((t-9)/.55f),recover=e((t-14.8f)/1.2f);
   eye.left=eye.right=1-.965f*drowsy;eye.dy=.055f*drowsy;eye.light=1-.25f*drowsy;
   float peek=hold(t,5.8f,variant==0?7.5f:8.4f);
   if(variant==0)eye.right+=.23f*peek;else eye.left+=.23f*peek;
   eye.left+=(1.18f-eye.left)*wake;eye.right+=(1.18f-eye.right)*wake;
   eye.dy*=1-wake;eye.light+=(1-eye.light)*wake;
   eye.dx=.04f*hold(t,9.8f,11.2f);eye.laugh(t,11.1f,15.3f);
   eye.left+=(1-eye.left)*recover;eye.right+=(1-eye.right)*recover;eye.dy*=1-recover;
  }else if(id==102){
   float leave=e(t/2),returning=e((t-8)/3.8f);
   eye.dx=(.95f*leave-1.75f*e((t-4.2f)/.8f))*(1-returning);
   distance=1-.25f*hold(t,1,8);eye.left=1-.35f*hold(t,5,7.5f);eye.right=1-.7f*hold(t,5,7.5f);eye.laugh(t,9,11.8f);
  }else if(id==103){
   distance=1-.90f*e(t/4)+.90f*e((t-10.5f)/4.5f);
   eye.dx=.035f*(float)Math.sin(t*.8f)*hold(t,3,10);eye.light=1-.25f*hold(t,4,9);
   eye.left=eye.right=1-.55f*hold(t,6.1f,7.0f);eye.laugh(t,14,15.8f);
  }else if(id==104){
   float f=hold(t,.5f,9);distance=1+.18f*hold(t,2,5)-.45f*hold(t,5.5f,8);
   eye.dx=.18f*(float)Math.sin(t*1.0f)*f;eye.dy=-.04f*(float)Math.sin(t*2)*f;
   eye.right=1-.65f*hold(t,8,9.4f);eye.laugh(t,9.2f,11.8f);
  }else if(id==105){
   eye.dx=.12f*hold(t,1.5f,8);eye.dy=-.08f*hold(t,4,8);distance=1-.12f*hold(t,3,8);
   eye.left=eye.right=1+.18f*hold(t,8.2f,9.5f);eye.laugh(t,10,13.7f);
  }
 }
}
