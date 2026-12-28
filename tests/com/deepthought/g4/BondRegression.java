package com.deepthought.g4;
public final class BondRegression {
 static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 static void fill(byte[] frame,int w,int h,int y,int u,int v){
  for(int i=0;i<w*h;i++)frame[i]=(byte)y;
  for(int i=w*h;i<frame.length;i+=2){frame[i]=(byte)u;frame[i+1]=(byte)v;}
 }
 public static void main(String[] args){
  TouchPlay touch=new TouchPlay();touch.down(.2f,.3f,0);check(touch.up(560,false)==TouchPlay.HOLD,"hold gesture");
  touch.down(.2f,.3f,0);check(touch.up(1000,false)==TouchPlay.MENU,"menu hold preserved");
  touch.down(.2f,.3f,0);check(touch.up(100,false)==TouchPlay.TAP,"tap preserved");
  touch.down(.2f,.3f,0);touch.move(.5f,.3f,1,200);touch.move(.2f,.3f,1,400);touch.move(.5f,.3f,1,600);touch.move(.2f,.3f,1,800);check(touch.up(900,false)==TouchPlay.TICKLE,"tickle preserved");
  int w=64,h=48;byte[] frame=new byte[w*h*3/2];ShowAndTell show=new ShowAndTell();
  fill(frame,w,h,130,128,128);check(show.sample(frame,w,h,1000)==ShowAndTell.NONE,"bright frame");
  fill(frame,w,h,6,128,128);check(show.sample(frame,w,h,2000)==ShowAndTell.NONE,"dark starts");
  check(show.sample(frame,w,h,3000)==ShowAndTell.NONE,"dark holds");check(show.sample(frame,w,h,3700)==ShowAndTell.NONE,"dark stays ready");
  fill(frame,w,h,130,128,128);check(show.sample(frame,w,h,4600)==ShowAndTell.PEEKABOO,"peekaboo detected");
  ShowAndTell colors=new ShowAndTell();fill(frame,w,h,120,200,80);
  check(colors.sample(frame,w,h,10000)==ShowAndTell.NONE,"first color frame");
  check(colors.sample(frame,w,h,11500)==ShowAndTell.BLUE,"blue shown");
  LifeEngine life=new LifeEngine(0,new java.util.Random(1),"");BondAwareness bond=new BondAwareness();long wall=1800000000000L;
  check(bond.preferredPlay(life)<0,"no preference at first");
  bond.touch(life,BondAwareness.PET,wall);bond.touch(life,BondAwareness.PET,wall);
  check(bond.preferredPlay(life)==1,"petting favors gentle play");
  LifeEngine saved=new LifeEngine(0,new java.util.Random(2),life.save());check(bond.preferredPlay(saved)==1,"preference persists");
  check(bond.presence(life,1000,wall,true,true)==BondAwareness.NONE,"first presence is silent");
  check(bond.presence(life,3000,wall+60000L,false,true)==BondAwareness.NONE,"brief gap is not leaving");
  check(bond.presence(life,6000,wall+180000L,false,true)==BondAwareness.LEFT,"away after two minutes");
  check(bond.presence(life,70000,wall+240000L,true,true)==BondAwareness.RETURNED,"return noticed");
  check(bond.caption(70000).contains("back")||bond.caption(70000).contains("spot")||bond.caption(70000).contains("gone")||bond.caption(70000).contains("approve"),"return caption");
  BondAwareness morning=new BondAwareness();long morningWall=wall-3*3600000L;check(morning.environment(life,1000,morningWall,true,true,100,false)==1,"morning rhythm remark");
  check(morning.environment(life,2000,morningWall+10000,true,true,100,false)==0,"same window does not repeat");
  System.out.println("PASS bond touch memory, hold gesture, show-and-tell peekaboo/color, presence return, day rhythm");
 }
}
