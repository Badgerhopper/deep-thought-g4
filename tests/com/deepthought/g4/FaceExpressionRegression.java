package com.deepthought.g4;
public class FaceExpressionRegression {
 static int checks;static final int BASE=0xff77cfff;
 static void check(boolean b,String why){checks++;if(!b)throw new AssertionError(why);}
 static void frame(FaceExpression f,long now,boolean owner,boolean stranger,float irritation,int emotion,float age,boolean laugh,boolean rest,boolean suppressed,boolean mouth,boolean colors,boolean visible){f.update(now,BASE,CompanionState.CALM,owner,stranger,irritation,emotion,age,laugh,rest,suppressed,mouth,colors,visible);}
 static int distance(int a,int b){return Math.abs((a>>>16&255)-(b>>>16&255))+Math.abs((a>>>8&255)-(b>>>8&255))+Math.abs((a&255)-(b&255));}
 static void stable(FaceExpression f,long from,long end,boolean owner,float irritation,int emotion,float age,boolean laugh){for(long t=from;t<=end;t+=25)frame(f,t,owner,false,irritation,emotion,age,laugh,false,false,true,true,true);}
 public static void main(String[] args){
  FaceExpression f=new FaceExpression();stable(f,0,800,true,0,-1,0,false);check(!f.ownerLatched&&f.state==FaceExpression.BASE,"recognition waits for stability");stable(f,825,2000,true,0,-1,0,false);check(f.ownerLatched&&f.state==FaceExpression.OWNER&&f.mouth>.25f,"owner gets short smile");stable(f,2025,7000,true,0,-1,0,false);check(f.mouth<.03f&&distance(f.color,FaceExpression.PALETTE[FaceExpression.OWNER])<5,"owner color stays while mouth disappears");
  long greeting=f.greetingAt;frame(f,7100,false,false,0,-1,0,false,false,false,true,true,true);frame(f,7200,true,false,0,-1,0,false,false,false,true,true,true);check(f.ownerLatched&&f.greetingAt==greeting,"tracking flicker does not restart smile");frame(f,11000,false,false,0,-1,0,false,false,false,true,true,true);check(!f.ownerLatched,"absence clears visual owner latch");
  f=new FaceExpression();stable(f,0,2000,true,.24f,62,0.3f,false);check(f.state==FaceExpression.STARTLED,"one poke is a brief amber surprise, not persistent red");stable(f,2025,4000,true,.5f,62,.4f,false);check(f.state==FaceExpression.ANNOYED&&distance(f.color,FaceExpression.PALETTE[2])<25,"repeated pokes get soft red");stable(f,4025,4500,true,.25f,-1,0,false);check(f.state==2,"annoyance hysteresis");stable(f,4525,6500,true,.15f,-1,0,false);check(f.state==1,"annoyance can recover to owner");
  for(int emotion=90;emotion<=97;emotion++){f=new FaceExpression();stable(f,0,1800,false,0,emotion,2,false);check(f.state==FaceExpression.emotionState(emotion,2),"emotion palette "+emotion);check(f.mouth>.1f,"brief expression mouth "+emotion);check((f.color>>>24)==255,"opaque eye color");}
  f=new FaceExpression();stable(f,0,2200,false,0,94,2,false);check(f.shape==FaceExpression.ROUND,"curious O mouth");stable(f,2225,2800,false,0,94,4,false);check(f.shape==FaceExpression.SMILE,"aha changes to smile");
  f=new FaceExpression();stable(f,0,2000,true,0,-1,0,true);check(f.shape==FaceExpression.GRIN&&f.state==FaceExpression.JOY,"laughing mouth and color connected");for(long t=2025;t<8000;t+=25)frame(f,t,true,false,0,-1,0,false,true,false,true,true,true);check(f.mouth<.03f,"sleep/rest hides mouth");
  frame(f,8100,true,false,0,90,2,true,false,false,false,true,true);check(f.mouth==0&&f.shape==0,"mouth off immediate");for(long t=8125;t<12000;t+=25)frame(f,t,false,false,0,-1,0,false,false,true,true,false,true);check(distance(f.color,BASE)<5&&f.mouth==0,"suppression and colors off restore base");
  f=new FaceExpression();int visible=0;for(long t=0;t<60000;t+=25){frame(f,t,true,false,0,-1,0,false,false,false,true,true,true);if(f.mouth>.05f)visible++;}check(visible<160,"mouth is intermittent during a minute of owner presence");
  f=new FaceExpression();f.preview(0);for(long t=0;t<19000;t+=90)frame(f,t,false,false,0,-1,0,false,false,false,false,false,false);check(f.previewRequested&&f.previewStart<0,"preview waits for display");for(long t=19000;t<21000;t+=90)frame(f,t,false,false,0,-1,0,false,false,false,false,false,true);check(f.previewStart>=0&&f.previewing(),"preview can demonstrate disabled features without changing settings");frame(f,80000,false,false,0,-1,0,false,false,false,false,false,true);check(f.previewing(),"render stall cannot skip preview");
  boolean[] seen=new boolean[11];for(long t=80090;t<104000;t+=90){frame(f,t,false,false,0,-1,0,false,false,false,false,false,true);if(f.previewStart>=0)seen[f.state]=true;}check(!f.previewing(),"preview completes");for(int id:FaceExpression.DEMO)check(seen[id],"preview includes mood "+id);
  f.preview(110000);f.cancelPreview();check(!f.previewing(),"preview cancellation");
  f=new FaceExpression();int previous=BASE;for(long t=0;t<6000;t+=25){frame(f,t,t<3000,false,t>3000?.6f:0,-1,0,false,false,false,true,true,true);check(distance(previous,f.color)<90,"no instantaneous color flash");check(f.mouth>=0&&f.mouth<=1,"mouth bounded");previous=f.color;}
  check(FaceExpression.emotionState(90,6)==0&&FaceExpression.emotionState(90,-1)==0,"expired expressions do not linger");
  f=new FaceExpression();f.companionPalette=true;f.steadyColors=true;
  for(long t=0;t<10000;t+=25)frame(f,t,true,false,0,-1,0,false,false,false,true,true,true);
  check(f.ownerLatched&&f.state==FaceExpression.BASE&&f.mouth<.03f,"owner does not force happiness in living companion");
  f.update(10025,BASE,CompanionState.ANNOYED,true,false,0,-1,0,false,false,false,true,true,true);
  check(f.state==FaceExpression.ANNOYED,"enduring mood takes priority over owner");
  f=new FaceExpression();f.companionPalette=true;f.steadyColors=true;
  for(long t=0;t<=1000;t+=25){f.moodRest(1,t);frame(f,t,false,false,0,-1,0,false,false,false,true,true,true);}
  check(f.mouth>.1f&&f.shape==FaceExpression.SMIRK,"dry mood has brief smirk");
  for(long t=1025;t<=10000;t+=25){f.moodRest(1,t);frame(f,t,false,false,0,-1,0,false,false,false,true,true,true);}
  check(f.mouth<.03f,"resting mood does not hold a permanent mouth");
  f.moodRest(-1,10100);f.moodRest(1,10200);check(f.restAmount==0,"return from scene does not replay same mood expression");
  f.moodRest(2,10300);f.moodRest(2,11300);check(f.restAmount>.1f,"new mood can express itself");
  System.out.println("PASS "+checks+" expressive-face checks: stable owner color, flicker, emotion priorities, short mouth envelopes, settings, smooth transitions, rest and preview timing");
 }
}
