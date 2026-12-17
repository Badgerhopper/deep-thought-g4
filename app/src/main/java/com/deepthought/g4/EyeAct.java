package com.deepthought.g4;
final class EyeAct {
 float light=1;float dx,dy,asym,slantLeft,slantRight,scale=1,left=1,right=1;
 float e(float v){v=Math.max(0,Math.min(1,v));return v*v*(3-2*v);}
 float pulse(float t,float a,float b){return e((t-a)/.65f)*e((b-t)/.8f);}
 void update(int id,float t,int side){light=1;dx=dy=asym=slantLeft=slantRight=0;scale=left=right=1;if(id<0||t<0||t>9)return;if(id>=90)t*=1.5f;float p=pulse(t,0,9),a=pulse(t,.2f,2.4f),b=pulse(t,2.5f,5.7f),c=pulse(t,5.8f,8.8f);if(id>=90){switch(id){
 case 90:dy=-.065f*b+.014f*(float)Math.sin(t*2.5f)*b;left=right=1-.42f*b;dx=side*.09f*c;right-=.25f*c;break;
 case 91:dx=-side*.16f*a+side*.10f*b;dy=.08f*b;left=1-.55f*b;right=1-.35f*b;asym=.025f*c;break;
 case 92:dx=side*.07f*p;left=right=1-.68f*a-.42f*b-.72f*c;dy=-.03f*b;break;
 case 93:dy=-.075f*a+.055f*b;left=right=1+.48f*a-.65f*b;break;
 case 94:dx=side*.12f*a-side*.08f*b;dy=-.065f*b+.025f*c;left=1-.45f*a+.42f*b;right=1+.12f*a+.42f*b;asym=.022f*a;break;
 case 95:left=1-.48f*a-.24f*b;right=1-.25f*a-.48f*b;dx=side*.07f*a;asym=.014f*b;laugh(t,5.5f,8.8f);break;
 case 96:dx=-side*.15f*a+side*.14f*b;left=1-.25f*b;right=1-.88f*c;asym=.02f*b;break;
 case 97:dy=.11f*a-.05f*c;left=right=1-.62f*a+.25f*c;dx=side*.075f*b;break;
 }return;}if(id>=80){float focus=pulse(t,.7f,6.5f),settle=pulse(t,6.7f,8.5f);switch(id){
 case 80:dx=side*.10f*focus;left=1-.50f*focus;right=1-.15f*focus;slantLeft=-.25f*focus;slantRight=.12f*focus;break;
 case 81:dx=side*.08f*a-side*.04f*b;dy=-.06f*focus;left=1+.2f*focus;right=1-.18f*b;slantRight=.18f*b;break;
 case 82:dy=-.035f*focus+.015f*(float)Math.sin(t*3)*focus;left=right=1-.45f*focus;slantLeft=slantRight=0;break;
 case 83:dx=side*.07f*a-side*.07f*b;left=right=1-.35f*focus;slantLeft=-.22f*focus;slantRight=.22f*focus;dy=.025f*settle;break;
 case 84:dx=-side*.11f*focus;dy=.055f*focus;left=right=1-.3f*focus;slantLeft=.24f*focus;slantRight=-.24f*focus;break;
 case 85:dx=side*.06f*focus;left=1-.85f*b;right=1+.12f*b;dy=-.025f*c;break;
 case 86:dy=-.09f*a+.035f*b;left=right=1+.35f*a-.25f*b;slantLeft=.12f*b;slantRight=-.12f*b;break;
 case 87:dx=side*.14f*a-side*.10f*b;left=right=1-.65f*focus;dy=.025f*focus;break;
 }return;}if(id>=62){float f=pulse(t,0,3),r=pulse(t,3,7);switch(id){case 62: dx=-side*.14f*f;left=side<0?1-.95f*f:1+.3f*f;right=side>0?1-.95f*f:1+.3f*f;left-=.55f*r;right-=.55f*r;break;case 63:dx=side*.25f*f;left=right=1-.5f*r;break;case 64:dx=side*.22f*(float)Math.sin(t*5)*f;dy=.12f*(float)Math.cos(t*5)*f;asym=.08f*f;left=right=1-.6f*r;break;case 65:dy=.08f*(float)Math.sin(t*9)*f;left=right=1-.8f*f;break;}return;}switch(id%20){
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
 }if(id>=20&&id<40){dx=-dx;float z=left;left=right;right=z;scale*=1-.18f*b;dy+=.11f*a-.08f*c;}else if(id>=40){dx*=.65f;dy-=.16f*b;scale*=1+.22f*a;left*=1-.35f*c;right*=1-.35f*c;}}

 static float duration(int id){switch(id){case 19:return 16;case 20:return 20;case 21:return 12;case 22:return 16;case 23:return 20;case 24:return 20;case 25:return 18;case 26:return 12;case 27:return 16;default:return 10;}}
 void hobby(int id,float t){t=t*75/duration(id);
  dx=dy=asym=slantLeft=slantRight=0;scale=left=right=1;
  float enter=e(t/2)*e((75-t)/3), work=pulse(t,3,66), finish=pulse(t,67,73);
  float cycle=t%12, focus=pulse(cycle,1,9);
  dx=0;dy=-.04f*work;left=right=1-.15f*focus;
  if(id==19){dy+=.035f*(float)Math.sin(t*.6)*work;dx+=.025f*(float)Math.sin(t*.4)*work;}
  else if(id==20){dx+=.045f*(float)Math.sin(t*1.1)*work;dy+=.025f*(float)Math.cos(t*1.7)*work;asym=.012f*focus;}
  else if(id==21){dx+=.035f*(float)Math.sin(t*.45)*work;left+=.15f*focus;}
  else if(id==22){float surprise=pulse(t%18,11,15)*work;dy-=.12f*surprise;left+=.3f*surprise;right+=.3f*surprise;scale+=.04f*surprise;}
  else if(id==23){dx+=.055f*(1-2*(t%5)/5)*work;dy+=.02f*((int)(t/5)%5)*work;left=right=1-.22f*focus;}
  else if(id==24||id==25){float effort=pulse(t%10,4,7)*work;dy+=.025f*effort;left-=.23f*effort;right-=.1f*effort;asym=.018f*effort;}
  else if(id==26){dx+=.10f*(float)Math.sin(t*.6)*work;dy-=.06f*(float)Math.cos(t*.9)*work;left=right=1+.12f*focus;}
  else if(id==27){dy=-.12f*work;dx+=.06f*(float)Math.cos(t*.16)*work;left=right=1-.12f*focus;}
  dy-=.055f*finish;left+=.18f*finish;right+=.18f*finish;
  dx*=enter;dy*=enter;asym*=enter;left=1+(left-1)*enter;right=1+(right-1)*enter;scale=1+(scale-1)*enter;
 }

 void scene(int id,float t){
  if(id==2){float focus=pulse(t,.6f,7.5f),hit=tap(t,2.2f)+tap(t,3.1f)+tap(t,4);dx=.09f*focus;dy=.035f*focus;left=right=1-.18f*focus-.18f*hit;}
  else if(id==9){dx=.06f*pulse(t,2,6);right=1-.35f*pulse(t,4,6);float pop=tap(t,6);left=1+.2f*pop;right+=.2f*pop;}
  else if(id==10){float suppress=pulse(t,5.4f,7.2f);dx+=.025f*suppress;left*=1-.16f*suppress;right*=1-.29f*suppress;}
  else if(id==11){float duck=pulse(t,2.1f,5),peek=pulse(t,4.8f,6.2f),flash=tap(t,6.3f);dx=-.18f*duck-.25f*peek;dy=.65f*duck+.18f*peek;scale=1-.2f*duck;left=1-.75f*peek-.15f*flash;right=1-.2f*peek-.65f*flash;}
  else if(id==12){float sag=pulse(t,1,6.5f),revive=pulse(t,6.6f,8.8f);dy=.12f*sag-.045f*revive;left=right=1-.80f*sag+.12f*revive;light=1-.67f*sag;asym=.012f*(float)Math.sin(t*2)*sag;}
 }
 float tap(float t,float at){return e((t-at)/.06f)*e((at+.28f-t)/.16f);}

 void laugh(float t,float start,float end){
  float envelope=e((t-start)/.4f)*e((end-t)/.5f);
  if(envelope<=0)return;
  float chuckle=.5f-.5f*(float)Math.cos((t-start)*Math.PI*4.4);
  left*=1-envelope*(.28f+.06f*chuckle);right*=1-envelope*(.28f+.06f*chuckle);
  dy-=envelope*chuckle*.010f;
  slantLeft*=1-envelope;slantRight*=1-envelope;
 }
}
