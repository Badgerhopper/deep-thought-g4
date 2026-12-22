package com.deepthought.g4;
public class FramePacerRegression {
 static int checks;static void check(boolean b,String why){checks++;if(!b)throw new AssertionError(why);}
 public static void main(String[] args){
  for(int refresh:new int[]{60,90,120})for(float temp:new float[]{25,38.9f,39,42}){FramePacer p=new FramePacer();int count=0;for(int i=0;i<=refresh*10;i++){long stamp=Math.round(i*1e9/refresh);if(p.due(stamp,temp))count++;check(!p.due(stamp,temp),"duplicate callback cannot render twice");}int fps=temp>=39?15:30;check(Math.abs(count-fps*10-1)<=1,"display-aligned rate "+refresh+"Hz at "+temp+": "+count);check(p.target==fps,"correct thermal target");}
  FramePacer p=new FramePacer();int count=0;for(int i=0;i<600;i++){long stamp=Math.round(i*1e9/60)+(i%2==0?100000:-100000);if(p.due(stamp,40))count++;}check(count>=149&&count<=151,"tiny timestamp jitter cannot turn 15fps into 10fps");
  p=new FramePacer();long lastDraw=-1;for(int i=0;i<600;i++){long stamp=Math.round(i*1e9/60);float temp=i<180?25:40;if(p.due(stamp,temp)){if(i>180)check(stamp-lastDraw>=65000000,"warming does not add an early extra frame");lastDraw=stamp;}}
  long before=p.delivered;check(p.due(30000000000L,40),"resume after stall schedules one frame");check(!p.due(30000000000L,40)&&p.delivered==before+1,"no catch-up burst");check(p.late>0,"lateness recorded");p.reset();check(p.due(500,25),"new lifecycle can restart deadlines");
  LifeEngine life=new LifeEngine(0,new java.util.Random(1),"");for(int i=0;i<1000;i++)check(life.num("missing"+i,42)==42,"missing saved values return defaults");life.memory.setProperty("malformed","not a long");check(life.num("malformed",9)==9,"malformed values keep fallback");life.put("signed",Long.MIN_VALUE);check(life.num("signed",0)==Long.MIN_VALUE,"signed values preserved");
  java.util.Calendar date=java.util.Calendar.getInstance();date.set(2026,11,22,23,59,59);date.set(java.util.Calendar.MILLISECOND,999);long wall=date.getTimeInMillis();check(life.localDay(wall)==SurpriseEngine.day(wall),"cached local day matches existing semantics");check(life.localDay(wall+1)==SurpriseEngine.day(wall+1),"midnight invalidates minute cache");
  check(life.localDay(-1)==SurpriseEngine.day(-1)&&life.localDay(1)==SurpriseEngine.day(1),"cache separates negative and positive epoch minutes");
  long routine=1800000000000L;life.routineRemark(routine,true);life.routineRemark(routine+15000,true);long checked=life.lastRoutineCheck;life.routineRemark(routine+16000,true);check(checked==routine+15000&&life.lastRoutineCheck==checked,"routine lookup throttles unsuccessful checks");life.routineRemark(routine+17000,false);check(life.lastRoutineCheck==-1,"absence clears routine check gate");
  System.out.println("PASS "+checks+" pacing checks: 30/15fps targets, display rates, jitter, warming, stalls, defaults and local day boundaries");
 }
}
