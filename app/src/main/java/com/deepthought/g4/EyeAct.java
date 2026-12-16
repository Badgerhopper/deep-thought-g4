package com.deepthought.g4;
final class EyeAct {
 float dx,dy,asym,scale=1,left=1,right=1;
 float e(float v){v=Math.max(0,Math.min(1,v));return v*v*(3-2*v);}
 float pulse(float t,float a,float b){return e((t-a)/.65f)*e((b-t)/.8f);}
 void update(int id,float t,int side){dx=dy=asym=0;scale=left=right=1;if(id<0||t<0||t>9)return;float p=pulse(t,0,9),a=pulse(t,.2f,2.4f),b=pulse(t,2.5f,5.7f),c=pulse(t,5.8f,8.8f);switch(id%20){
 case 0: dx=side*(.85f*e(t/1.8f)-.40f*e((t-3)/.9f)+.36f*e((t-5)/.8f)-.81f*e((t-6.6f)/1.7f));scale=1-.28f*p;left=right=1+.3f*b;break;
 case 1: dx=side*.22f*a-side*.20f*b;left=1-.75f*b;right=1-.35f*b;dy=-.06f*c;break;
 case 2: dy=-.18f*a;left=right=1-.8f*b;dy+=.10f*b;left+=.35f*c;right+=.35f*c;break;
 case 3: scale=1+.38f*b;left=1-.5f*a;right=1+.2f*a;dx=side*.10f*p;break;
 case 4: left=1-.92f*b;right=1+.32f*b;asym=.04f*p;break;
 case 5: dy=.72f*e(t/2)-.49f*e((t-3)/1)-.23f*e((t-6)/2);scale=1-.2f*p;break;
 case 6: dx=side*.22f*p;dy=-.12f*a;left=right=1-.68f*b;break;
 case 7: scale=1-.48f*b;dy=-.08f*b;left=right=1+.4f*c;break;
 case 8: dx=side*.14f*a-side*.14f*b+side*.14f*c;asym=.06f*b;break;
 case 9: left=right=1-.85f*p;dy=.08f*p;break;
 case 10: left=1+.5f*a;right=1+.5f*b;scale=1+.18f*c;break;
 case 11: dx=side*.32f*b;left=right=1-.5f*b;dy=.06f*c;break;
 case 12: dy=-.22f*b;scale=1-.2f*b;left=right=1+.2f*a;break;
 case 13: left=right=1-.7f*a;scale=1+.28f*b;dy=-.08f*b;break;
 case 14: dx=side*.16f*p;asym=.09f*p;left=1-.45f*p;break;
 case 15: dy=.18f*b;left=right=1-.45f*b;scale=1+.18f*c;break;
 case 16: dx=side*.12f*a;left=right=1+.4f*b;dx-=side*.20f*c;break;
 case 17: scale=1-.35f*p;dx=side*.28f*b;dy=-.14f*b;break;
 case 18: left=1-.8f*a;right=1-.8f*b;left-=.6f*c;right-=.6f*c;break;
 case 19: dy=-.08f*a+.09f*b;left=right=1-.5f*c;break;
 }}
}