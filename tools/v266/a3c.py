from lib import edit
P='app/src/main/java/com/deepthought/g4/ArtificialLife.java'
def run():
 edit(P,[
 (r''' z*=BIT_ZOOM[bit];px+=BIT_X[bit];py+=BIT_Y[bit];
 if(bitLook>=0&&now-bitLook<2200){''',
  r''' z*=BIT_ZOOM[bit];px+=BIT_X[bit];py+=BIT_Y[bit];
 if(fixAt>=0&&now-fixAt<1800){float ft=(now-fixAt)/1800f;float g=Core.ease(ft*4)*Core.ease((1-ft)*4);switch(bit){
  case 0:px+=.05f*g;py-=.03f*g;r*=1-.20f*g;z*=1+.05f*g;break;
  case 1:r*=1-.25f*g;l*=1+.05f*g;px-=.04f*g;asym+=.012f*g;break;
  case 2:px-=.06f*g;py-=.012f*g;z*=1+.04f*g;break;
  case 3:px+=.035f*g;py+=.03f*g;l*=1-.15f*g;r*=1-.15f*g;break;
  case 4:px+=.055f*g;py-=.01f*g;asym+=.015f*g;z*=.97f;break;
  case 5:py-=.035f*g;r*=1-.18f*g;l*=1+.06f*g;break;
  case 6:{float b=Math.abs((float)Math.sin(ft*Math.PI*3));l*=1-.30f*g*b;r*=1-.30f*g*b;break;}
  case 7:px+=.05f*g*(float)Math.sin(ft*Math.PI*4);z*=1+.03f*g;break;
  case 8:l*=1-.20f*g;r*=1-.20f*g;px-=.025f*g;break;
  case 9:px+=(ft<.5f?-.045f:.045f)*g;py+=.02f*g;break;
  case 10:py-=.03f*g;px+=.05f*g;z*=1+.06f*g;break;
  default:py+=.025f*g;r*=1-.22f*g;l*=1+.04f*g;break;}}
 if(bitLook>=0&&now-bitLook<2200){'''),
 (r'''if(lastSeenAt>=0&&now-lastSeenAt<2000){float g=Core.ease((now-lastSeenAt)/300f)*Core.ease((2000-(now-lastSeenAt))/700f);px+=.04f*g*(bit%2==0?1:-1);z*=1+.03f*g;}
if(strangerNow){z*=.92f;py-=.02f;}''',
  r'''if(lastSeenAt>=0&&now-lastSeenAt<2000){float g=Core.ease((now-lastSeenAt)/300f)*Core.ease((2000-(now-lastSeenAt))/700f);px+=.04f*g*(bit%2==0?1:-1);z*=1+.03f*g;}
if(soundLook>=0&&now-soundLook<1500){float g=Core.ease((now-soundLook)/160f)*Core.ease((1500-(now-soundLook))/450f);px+=(bit%2==0?1:-1)*.055f*g;py-=.012f*g;z*=1+.05f*g;l*=1+.10f*g;r*=1+.10f*g;}
if(knockAt>=0&&now-knockAt<1500){float kt=(now-knockAt)/1500f,kg=Core.ease(kt*4)*Core.ease((1-kt)*4),kb=Math.abs((float)Math.sin(kt*Math.PI*3));py-=.020f*kg*kb;l*=1-.18f*kg*kb;r*=1-.18f*kg*kb;}
if(rhythmAt>=0&&now-rhythmAt<2600){float rt=(now-rhythmAt)/2600f,rg=Core.ease(rt*4)*Core.ease((1-rt)*4),rb=Math.abs((float)Math.sin(rt*Math.PI*4));l*=1-.28f*rg*rb;r*=1-.28f*rg*rb;py-=.010f*rg*rb;}
if(fishViewAt>=0&&now-fishViewAt<2000){float fg=Core.ease((now-fishViewAt)/300f)*Core.ease((2000-(now-fishViewAt))/600f);px+=.055f*fg;py+=.025f*fg;z*=1+.035f*fg;}
if(strangerNow){z*=.92f;py-=.02f;}'''),
 (r'''   if(laughing(now)){float t=(now-laughAt)/1000f;float f=Core.ease(t/.25f)*Core.ease((1.9f-t)/.45f);l*=1-.44f*f;r*=1-.44f*f;py-=.022f*f*(float)Math.sin(t*15);}
  }
  depth=approach''',
  r'''   if(laughing(now)){float t=(now-laughAt)/1000f;float f=Core.ease(t/.25f)*Core.ease((1.9f-t)/.45f);l*=1-.44f*f;r*=1-.44f*f;py-=.022f*f*(float)Math.sin(t*15);}
   float sourMood=clamp((.36f-temper)*2.5f+frustration*.25f),warmMood=clamp((temper-.64f)*2.5f)*(1-frustration);
   l*=1-.07f*sourMood+.05f*warmMood;r*=1-.14f*sourMood+.07f*warmMood;py+=.012f*sourMood-.006f*warmMood;px+=.006f*(float)Math.sin(now*.0011)*(warmMood-sourMood*.5f);
  }
  depth=approach'''),
 ])
