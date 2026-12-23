package com.deepthought.g4;
import java.util.Random;
public class CompanionFoundationRegression {
 static int checks;
 static void check(boolean b,String why){checks++;if(!b)throw new AssertionError(why);}
 static void camera(){
  CameraRecovery c=new CameraRecovery();
  check(c.tick(1000,40,true,false,true,false,0,false,false,0)==CameraRecovery.OPEN,"warm camera can recover if not heat latched");
  c.opening(1000);
  check(c.tick(3000,40,true,false,true,true,0,false,false,0)==CameraRecovery.WAIT,"startup grace");
  check(c.tick(8000,40,true,false,true,true,0,false,true,1000)==CameraRecovery.RESTART,"stalled preview even if analysis was busy");
  c.failed(8000);
  check(c.tick(9000,40,true,false,true,false,0,false,false,0)==CameraRecovery.WAIT,"retry backoff");
  check(c.tick(13000,40,true,false,true,false,0,false,false,0)==CameraRecovery.OPEN,"recovery retry");
  check(c.tick(14000,42,true,false,true,true,13900,true,false,0)==CameraRecovery.STOP_HOT,"thermal shutdown");
  check(c.tick(25000,40,true,false,true,false,0,false,false,0)==CameraRecovery.WAIT,"thermal hysteresis not bypassed");
  check(c.tick(30000,38.9f,true,false,true,false,0,false,false,0)==CameraRecovery.OPEN,"resume after cooling");
  check(c.tick(32000,40,true,false,true,true,31950,true,true,1000)==CameraRecovery.WAIT,"live preview not restarted for a stuck worker");
  check(c.tick(33000,38,true,true,true,false,0,false,false,0)==CameraRecovery.WAIT,"night sleep preserved");
  check(c.tick(34000,38,true,false,false,false,0,false,false,0)==CameraRecovery.WAIT,"permission preserved");
 }
 static void bounds(){
  Random r=new Random(41);ScreenPose p=new ScreenPose();
  for(int i=0;i<20000;i++){
   float w=i%2==0?1920:960,h=i%2==0?1080:540;
   float rx=w*(.06f+r.nextFloat()*.18f),ry=h*(.03f+r.nextFloat()*.34f),rr=ry*(.2f+r.nextFloat());
   float spacing=w*(.02f+r.nextFloat()*.25f),asym=h*(r.nextFloat()-.5f)*.1f;
   p.solve(w,h,w*(r.nextFloat()*2-0.5f),h*(r.nextFloat()*2-.5f),spacing,rx,ry,rr,asym,(r.nextFloat()-.5f)*36,33,false);
   double a=Math.toRadians(p.angle),cos=Math.cos(a),sin=Math.sin(a);
   for(int eye=0;eye<2;eye++){
    float offset=(eye==0?-1:1)*spacing*p.scale,oy=(eye==0?1:-1)*asym*p.scale;
    double cx=p.cx+offset*cos-oy*sin,cy=p.cy+offset*sin+oy*cos;
    double ex=Math.abs(cos)*rx*p.scale+Math.abs(sin)*(eye==0?ry:rr)*p.scale;
    double ey=Math.abs(sin)*rx*p.scale+Math.abs(cos)*(eye==0?ry:rr)*p.scale;
    check(cx-ex>=7&&cx+ex<=w-7&&cy-ey>=7&&cy+ey<=h-7,"both rotated eyes stay in visible bounds");
   }
  }
  p.reset();p.solve(960,540,480,270,144,96,86,86,0,0,33,false);
  float x=p.cx;p.solve(960,540,100,0,144,96,86,86,0,0,33,false);
  check(Math.abs(p.cx-x)<6,"acceleration bounded after abrupt detector jump");
 }
 static void day(){
  LifeEngine memory=new LifeEngine(0,new Random(6),"");ArtificialLife a=new ArtificialLife(memory,0);
  long lastPlay=-1000000,lastVisit=-10000000,wall=1766400000000L,end=0;
  int plays=0,visits=0,feeds=0,active=0,lastGoal=-1,lastStyle=-1;boolean fed1=false,fed2=false;
  int changes=0;
  for(long now=1000;now<9*3600000L;now+=1000){
   boolean owner=now%600000<450000,known=owner&&now%18000<14000;
   if(active!=0&&now>=end){if(active==ArtificialLife.FEED){memory.put("aquarium.feedCount",++feeds);memory.put("aquarium.lastFeed",wall+now);if(now<4*3600000)fed1=true;else fed2=true;}else memory.put("completed",memory.num("completed",0)+1);a.observeAction(now,false);active=0;}
   boolean due=now>=2*3600000&&!fed1||now>=6*3600000&&!fed2;
   a.update(now,true,known,owner,false,active!=0,due,true,now%2400000>2200000?.85f:0,false,false,70);
   if(a.goal!=lastGoal){changes++;if(a.goal==ArtificialLife.PLAY){check(now-lastPlay>=180000,"play impulses spaced by memory");check(lastStyle!=a.playStyle,"do not repeat prior play style");lastStyle=a.playStyle;lastPlay=now;plays++;}lastGoal=a.goal;}
   if(active==0){int id=a.request(now,wall+now,false,due,true);if(id!=0){check(id==ArtificialLife.VISIT||id==ArtificialLife.FEED||id==101||id==103,"no autonomous crafts or props");if(id==ArtificialLife.VISIT){check(now-lastVisit>=20*LifeEngine.MIN,"casual aquarium cooldown");lastVisit=now;visits++;}active=id;a.beginAction(id,now,wall+now);a.observeAction(now,true);end=now+22000;}}
   for(int k=0;k<10;k++)a.pose(new EyeAct(),now+k*100,100,active==0,known);
  }
  check(plays>=3&&plays<90,"play present and not incessant");check(visits>=2&&visits<24,"occasional aquarium");check(feeds==2,"both meal obligations complete");check(changes<1000,"bounded intent transitions");
  System.out.println("9-hour companion day: "+plays+" playful moments, "+visits+" visits, "+feeds+" meals, "+changes+" intent changes");
 }
 public static void main(String[] args){camera();bounds();day();System.out.println("PASS V25 companion foundations "+checks+" checks");}
}
