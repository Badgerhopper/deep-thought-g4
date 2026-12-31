package com.deepthought.g4;
/** Display cues only. Never writes identity, enrollment or long-term personality state. */
final class FaceExpression {
 static final int BASE=0,OWNER=1,ANNOYED=2,CURIOUS=3,PROUD=4,AFFECTION=5,BASHFUL=6,DISAPPOINTED=7,STARTLED=8,JOY=9,WARY=10;
 static final int NONE=0,SMILE=1,GRIN=2,ROUND=3,FLAT=4,SMIRK=5,SIGH=6,YAWN=7;
 static final int[] PALETTE={0,0xff83ed99,0xffff776b,0xff79bdff,0xffffce78,0xffffa6c1,0xffc09aff,0xff789bbd,0xffffb367,0xff9af2c5,0xffd6b68b};
 static final String[] NAMES={"Base color","Owner / mint green","Annoyed / soft red","Curious / sky blue","Proud / gold","Affectionate / rose","Bashful / lavender","Disappointed / muted blue","Startled / amber","Happy / light mint","Unfamiliar / muted amber"};
 static final int[] DEMO={OWNER,ANNOYED,CURIOUS,PROUD,AFFECTION,BASHFUL,JOY,STARTLED};
 int state=BASE,shape=NONE,color=0xff76f5c7;float mouth,r,g,b;boolean initialized,ownerLatched,previewRequested,previewFinished;boolean steadyColors,companionPalette;int restShape=NONE,lastRestAffect=-1;long restCueAt=-1;float restAmount;int yawnKind;long yawnAt=-1,yawnUntil=-1;long nextAccent;int accent=BASE;
 long last=-1,ownerSince=-1,lastOwner=-1,greetingAt=-30000,stateAt,visibleSince=-1,previewStart=-1;
 static float ease(float x){x=Math.max(0,Math.min(1,x));return x*x*(3-2*x);}
 static float pulse(long age,int length){return ease(age/220f)*ease((length-age)/650f);}
 boolean previewing(){return previewRequested||previewStart>=0;}
 void preview(long now){previewRequested=true;previewStart=visibleSince=-1;last=now;previewFinished=false;}
 void cancelPreview(){previewRequested=false;previewStart=visibleSince=-1;}
 static int emotionState(int id,float age){
  if(age<0||age>=6)return BASE;
  switch(id){case 90:return PROUD;case 91:return BASHFUL;case 92:return AFFECTION;case 93:return JOY;case 94:case 81:case 85:case 87:case 11:return CURIOUS;case 95:case 82:return JOY;case 96:return BASHFUL;case 97:return age<3?DISAPPOINTED:CURIOUS;case 83:return ANNOYED;case 84:return WARY;case 86:case 3:return STARTLED;case 62:return age<1.4f?STARTLED:BASE;default:return BASE;}
 }
 static int mouthFor(int state){switch(state){case OWNER:case PROUD:case AFFECTION:return SMILE;case ANNOYED:case DISAPPOINTED:return FLAT;case CURIOUS:case STARTLED:return ROUND;case BASHFUL:return SMIRK;case JOY:return GRIN;default:return NONE;}}
 void observeOwner(boolean owner,boolean stranger,long now){
  if(owner){if(ownerSince<0)ownerSince=now;lastOwner=now;if(!ownerLatched&&now-ownerSince>=900){ownerLatched=true;if(now-greetingAt>=(companionPalette?30000:15000))greetingAt=now;}}
  else {ownerSince=-1;if(stranger||lastOwner<0||now-lastOwner>(companionPalette?30000:steadyColors?8000:2500))ownerLatched=false;}
 }
 void moodRest(int affect,long now){
  restShape=NONE;restAmount=0;
  if(affect<0)return;
  if(affect!=lastRestAffect){lastRestAffect=affect;restCueAt=now;}
  long age=now-restCueAt;if(age<0||age>=2900)return;
  float envelope=pulse(age,2900);
  // Let eye posture carry a lasting mood; the mouth is a fleeting expression.
  switch(affect){case 1:restShape=SMIRK;restAmount=.45f;break;case 2:restShape=SMILE;restAmount=.40f;break;case 3:restShape=ROUND;restAmount=.32f;break;case 4:restShape=SMIRK;restAmount=.47f;break;case 5:restShape=FLAT;restAmount=.45f;break;case 6:restShape=SIGH;restAmount=.32f;break;}
  restAmount*=envelope;
 }
 void yawn(long at){yawn(at,0);}
 void yawn(long at,int kind){
  if(at<0){yawnAt=yawnUntil=-1;return;}
  if(at!=yawnAt){yawnKind=Math.max(0,Math.min(2,kind));long dur=yawnKind==2?3400L:yawnKind==1?3000L:2200L;yawnAt=at;yawnUntil=at+dur;}
 }
 void update(long now,int base,int mood,boolean owner,boolean stranger,float irritation,int emotion,float emotionAge,boolean laughing,boolean resting,boolean suppressed,boolean mouthOn,boolean colorsOn,boolean visible){
  previewFinished=false;long delta=last<0?25:Math.max(0,now-last);last=now;float dt=Math.min(100,delta);
  if(!initialized){r=(base>>>16)&255;g=(base>>>8)&255;b=base&255;stateAt=now;initialized=true;color=base|0xff000000;}
  if(!visible){if(previewRequested)visibleSince=-1;if(previewStart>=0)previewStart+=delta;stateAt+=delta;greetingAt+=delta;ownerSince=-1;return;}
  if(previewStart>=0&&delta>200){previewStart+=delta-200;stateAt+=delta-200;}
  observeOwner(owner,stranger,now);
  if(previewRequested){if(visibleSince<0)visibleSince=now;if(now-visibleSince>=450){previewRequested=false;previewStart=now;state=-1;mouth=0;shape=NONE;}}
  boolean demo=previewStart>=0;
  if(demo&&now-previewStart>=DEMO.length*2500){cancelPreview();previewFinished=true;demo=false;mouth=0;shape=NONE;}
  int wanted=BASE,desired=NONE;
  if(demo)wanted=DEMO[Math.min(DEMO.length-1,(int)((now-previewStart)/2500))];
  else if(!suppressed){
   int explicit=emotionState(emotion,emotionAge);
   if(laughing)wanted=JOY;
   else if(irritation>=.34f||state==ANNOYED&&irritation>.18f||explicit==ANNOYED)wanted=ANNOYED;
   else if(explicit!=BASE)wanted=explicit;
   else if(stranger)wanted=WARY;
   else if(companionPalette){
    // Familiarity is not happiness. The companion can acknowledge you without smiling.
    if(mood==CompanionState.ANNOYED)wanted=ANNOYED;
    else if(mood==CompanionState.WARY)wanted=WARY;
    else if(mood==CompanionState.CURIOUS)wanted=CURIOUS;
    else if(mood==CompanionState.CONTENT)wanted=JOY;
   }else if(!steadyColors&&mood==CompanionState.CURIOUS)wanted=CURIOUS;
   else if(ownerLatched)wanted=OWNER;
   else if(!steadyColors&&mood==CompanionState.CONTENT)wanted=JOY;
  }
  if(wanted!=state){state=wanted;stateAt=now;}
  int tintState=state;
  if(steadyColors&&!demo){
   int ambient=stranger?WARY:ownerLatched&&(!companionPalette||now-greetingAt<2800)?OWNER:BASE;
   if(suppressed||resting){accent=BASE;tintState=suppressed?BASE:ambient;}
   else if(state==ANNOYED||state==STARTLED){accent=state;nextAccent=now+45000;}
   else if(state==ambient||state==BASE||state==OWNER||state==WARY){accent=BASE;tintState=ambient;}
   else {if(accent!=state){if(now>=nextAccent){accent=state;nextAccent=now+45000;}else accent=BASE;}tintState=accent==state?state:ambient;}
  }
  int target=(!colorsOn&&!demo)||tintState==BASE?base:PALETTE[tintState];
  float a=1-(float)Math.exp(-dt/620f);r+=(((target>>>16)&255)-r)*a;g+=(((target>>>8)&255)-g)*a;b+=((target&255)-b)*a;
  color=0xff000000|(Math.round(r)<<16)|(Math.round(g)<<8)|Math.round(b);
  float amount=0;
  if((mouthOn||demo)&&(!suppressed||demo)&&(!resting||demo)){
   desired=mouthFor(state);long age=now-stateAt;
   if(state==OWNER&&!demo){age=now-greetingAt;amount=pulse(age,2800);}
   else amount=pulse(age,laughing?4300:3500);
   if(emotion==93&&!demo)desired=SIGH;if(emotion==87&&!demo)desired=FLAT;
   if(state==CURIOUS&&!demo&&emotionAge>3&&emotionAge<5)desired=SMILE;
   if(state==JOY&&!laughing&&!demo)desired=SMILE;
   if(amount<=.001f)desired=NONE;
  }
  if(desired==NONE&&!demo&&!suppressed&&!resting&&mouthOn&&(state==BASE||state==JOY||state==CURIOUS)&&restShape!=NONE&&restAmount>.001f){desired=restShape;amount=restAmount;}
  long yLeft=yawnUntil-now;long yDur=yawnUntil-yawnAt;
  if(yawnUntil>0&&yLeft>0&&!demo&&!suppressed&&mouthOn){desired=YAWN;amount=ease((yDur-yLeft)/(yDur*.38f))*ease(yLeft/(yDur*.45f));}
  if(desired==NONE)amount=0;
  if(!mouthOn&&!demo||suppressed&&!demo){shape=NONE;mouth=0;}
  else if(desired!=shape){mouth+=(0-mouth)*(1-(float)Math.exp(-dt/85f));if(mouth<.035f){mouth=0;shape=desired;}}
  else mouth+=(amount-mouth)*(1-(float)Math.exp(-dt/125f));
  mouth=Math.max(0,Math.min(1,mouth));
 }
 void applyPreview(EyeAct act,long now){
  if(previewStart<0)return;float t=((now-previewStart)%2500)/1000f;act.update(-1,0,1);float f=pulse((long)(t*1000),2500);
  switch(state){case OWNER:case AFFECTION:act.left=act.right=1-.30f*f;act.dy=-.025f*f;break;case ANNOYED:act.left=1-.30f*f;act.right=1-.22f*f;break;case CURIOUS:act.left=1-.20f*f;act.right=1+.20f*f;act.asym=.014f*f;break;case PROUD:act.dy=-.04f*f;act.left=act.right=1-.25f*f;break;case BASHFUL:act.dx=.08f*f;act.right=1-.48f*f;break;case JOY:act.laugh(t,.2f,2.3f);break;case STARTLED:act.left=act.right=1+.30f*f;act.scale=1+.04f*f;}
 }
 String caption(){return previewStart>=0?NAMES[state]:"";}
}
