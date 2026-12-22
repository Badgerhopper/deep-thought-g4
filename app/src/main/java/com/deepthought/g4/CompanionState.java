package com.deepthought.g4;
final class CompanionState {
 static final int CALM=0,CONTENT=1,WARY=2,ANNOYED=3,CURIOUS=4;
 int pendingEmotion=-1;long emotionReady,emotionExpires,nextEmotion;String pendingReason;int mood=CALM,stage;long moodUntil,lastTouch,nextBid,pendingSince,ownerSince=-1;boolean ownerBefore;boolean autonomousBids=true;String reason="Settling in";
 CompanionState(long now){lastTouch=now;nextBid=now+90000;}
 void touch(long now,boolean gentle){lastTouch=now;stage=0;nextBid=now+180000;mood=gentle?CONTENT:ANNOYED;moodUntil=now+(gentle?60000:35000);reason=gentle?"Enjoying gentle attention":"Needs a little personal space";if(gentle)request(92,reason,now);else pendingEmotion=-1;}
 void success(long now){if(mood!=ANNOYED){mood=CONTENT;moodUntil=now+30000;reason="Pleased with completed project";request(90,reason,now);}}
 int tick(long now,boolean owner,boolean stranger,boolean busy){
  if(moodUntil>0&&now>=moodUntil){mood=CALM;moodUntil=0;reason="Settled back into companionship";}
  if(owner){if(ownerSince<0)ownerSince=now;}else ownerSince=-1;
  if(stranger&&mood!=ANNOYED&&mood!=WARY){mood=WARY;moodUntil=now+20000;reason="Watching an unfamiliar visitor";}
  if(busy){if(stage!=0){stage=0;nextBid=Math.max(nextBid,now+90000);}ownerBefore=owner;return -1;}
  if(pendingEmotion>=0&&now>emotionExpires)pendingEmotion=-1;
  if(pendingEmotion>=0&&now>=emotionReady){int result=pendingEmotion;pendingEmotion=-1;nextEmotion=now+20000;reason=pendingReason;return result;}
  if(stage==1&&now-pendingSince>=11000){
   stage=0;nextBid=now+240000;
   mood=CURIOUS;moodUntil=now+25000;reason="No touch response; returning to own thoughts";return 97;
  }
  if(autonomousBids&&owner&&ownerSince>=0&&now-ownerSince>=3000&&now>=nextBid&&now-lastTouch>=90000){
   stage=1;pendingSince=now;nextBid=now+240000;mood=CURIOUS;moodUntil=now+30000;reason="Seeking a little attention";return 85;
  }
  ownerBefore=owner;return -1;
 }
 void apply(EyeAct eye,long now){
  float strength=moodUntil<=now?0:Math.min(1,(moodUntil-now)/3000f);
  if(mood==CONTENT){eye.left*=1-.12f*strength;eye.right*=1-.12f*strength;eye.slantLeft*=1-.7f*strength;eye.slantRight*=1-.7f*strength;}
  else if(mood==ANNOYED){eye.left*=1-.22f*strength;eye.right*=1-.14f*strength;eye.slantLeft+=.16f*strength;eye.slantRight-=.16f*strength;}
  else if(mood==WARY){eye.left*=1-.18f*strength;eye.right*=1-.08f*strength;eye.slantLeft-=.06f*strength;eye.slantRight+=.04f*strength;}
  else if(mood==CURIOUS){eye.slantRight+=.16f*strength;eye.right*=1-.08f*strength;}
 }

 void request(int expression,String why,long now){if(now<nextEmotion)return;pendingEmotion=expression;pendingReason=why;emotionReady=now+1000;emotionExpires=now+18000;}
}
