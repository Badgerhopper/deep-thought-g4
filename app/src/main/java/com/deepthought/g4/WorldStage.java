package com.deepthought.g4;
/** Shared perspective and staging for the eyes, hands, floor and carried objects. */
final class WorldStage {
 float worldX=.5f,baseZ=1,z=1,screenX=.5f,headY=.47f,groundY=.88f,propX=.5f,propY=.78f,propZ=1,access,carry,itemAlpha,look;
 static float projectX(float x,float z){return .5f+(x-.5f)*z;}
 static float floor(float z){return .50f+.38f*z;}
 static float mix(float a,float b,float t){return a+(b-a)*LittleWorld.ease(t);}
 void update(LivingStories s,long now){
  float t=s.age(now),end=LivingStories.duration(s.id),take=LittleWorld.ease((t-.5f)/1.1f),bring=LittleWorld.ease((t-1.8f)/2.2f),pack=LittleWorld.ease((t-(end-4))/2),home=LittleWorld.ease((t-(end-1.8f))/1.8f);
  worldX=.5f-.34f*take+.34f*bring-.34f*pack+.34f*home;
  baseZ=1-.54f*take+.36f*bring-.36f*pack+.54f*home;
  z=baseZ*s.distance(now);screenX=projectX(worldX,z);headY=floor(z)-.41f*z;groundY=floor(z);
  access=LittleWorld.hold(t,.8f,2.8f)+LittleWorld.hold(t,end-3.5f,end-1);access=Math.min(1,access);
  carry=LittleWorld.ease((t-1.3f)/.55f)*(1-LittleWorld.ease((t-(end-1.9f))/.65f));
  itemAlpha=carry;propZ=z;propX=projectX(worldX+.035f,z);propY=floor(z)-.10f*z;look=-.12f*LittleWorld.hold(t,0,1.5f);
 }
}
