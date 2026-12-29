package com.deepthought.g4;
/** A Studio preview starts only after its menu is gone and the companion is visible. */
final class AquariumPreview {
 static final int FEED=4;
 int requested,active,last;long requestedAt,visibleSince=-1,started=-1,finished=-1,lastFrame=-1,heldMillis;String result="None";int actionFrames;
 static int studioKind(int row){return row==38?FEED:row>=40&&row<=42?row-39:0;}
 static String name(int id){return id==1?"Curious fish":id==2?"Tap back":id==3?"Glass wipe":id==4?"Feeding":"Aquarium";}
 static float duration(int id){return id==FEED?14:AquariumPlay.duration(id);}
 boolean pending(){return requested!=0;}boolean running(){return active!=0;}
 void recordAction(){if(running())actionFrames++;}
 void reset(){actionFrames=0;requested=active=last=0;visibleSince=started=finished=lastFrame=-1;heldMillis=0;result="None";}
 void request(int id,long now){if(id<1||id>4)throw new IllegalArgumentException("Unknown aquarium preview");actionFrames=0;requested=last=id;active=0;requestedAt=now;visibleSince=started=finished=lastFrame=-1;heldMillis=0;result="Waiting for Studio to close";}
 int tick(long now,boolean visible){
  heldMillis=0;if(running()){if(lastFrame>=0){long elapsed=Math.max(0,now-lastFrame);heldMillis=visible?Math.max(0,elapsed-200):elapsed;started+=heldMillis;}lastFrame=now;return 0;}
  if(!pending())return 0;if(!visible){visibleSince=-1;return 0;}
  if(visibleSince<0){visibleSince=now;return 0;}if(now-visibleSince<450)return 0;
  active=requested;requested=0;started=lastFrame=now;result="Running";return active;
 }
 void complete(long now){if(active!=0){last=active;active=0;finished=now;result="Complete";}}
 void cancel(long now,String reason){if(pending()||running()){last=pending()?requested:active;requested=active=0;finished=now;result="Interrupted: "+reason;}}
 float age(long now){return started<0?0:(now-started)/1000f;}
 String phase(long now){
  if(pending())return "Starting when Studio closes";
  if(!running())return result;
  float t=age(now);
  if(active==FEED)return t<2?"Reaching for food":t<9?"Sprinkling food":"Watching the fish eat";
  if(active==3)return t<1.5f?"Reaching for the cloth":t<7.5f?"Wiping the glass":"Putting the cloth away";
  if(active==2)return t<1.6f?"Reaching toward the glass":t<6?"Tapping back":"Returning his hand";
  return t<2?"A fish approaches":t<6?"Following the fish":"A little chuckle";
 }
 String summary(long now){return last==0?"None":name(last)+": "+phase(now)+"; action frames "+actionFrames;}
 boolean caption(long now){return pending()||running()||finished>=0&&now-finished<2500;}
}
