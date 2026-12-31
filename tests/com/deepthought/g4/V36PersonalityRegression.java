package com.deepthought.g4;
import java.util.*;
public class V36PersonalityRegression {
 static int checks; static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
 static ArtificialLife fresh(){return new ArtificialLife(new LifeEngine(0,new Random(11),""),0);}
 static long wall(){Calendar c=Calendar.getInstance();c.clear();c.set(2026,Calendar.DECEMBER,21,7,0);return c.getTimeInMillis();}
 static boolean inDesk(String line){if(ArtificialLife.composedLine(line))return true;for(String[] p:ArtificialLife.DESK_VOICE)for(String l:p)if(l.equals(line))return true;for(String l:ArtificialLife.SOLO_NEUTRAL)if(l.equals(line))return true;return false;}
 static void run(int profile){
  ArtificialLife a=fresh();a.cameraUp=true;long lastCaption=-1,lastIdle=-1,lastHello=-1,lastYawn=-1;int lines=0,fresh=0,idles=0,hellos=0,yawns=0;long previous=0,maxGap=0,actionEnds=0;Set<String> unique=new HashSet<>();Set<Integer> styles=new HashSet<>();
  for(long now=250;now<=7200000;now+=250){
   boolean known=profile==0||profile==1&&now%60000<10000;boolean present=profile!=2;boolean stranger=profile==3;boolean busy=actionEnds>now;
   if(actionEnds!=0&&!busy){a.observeAction(now,false);actionEnds=0;}
   a.clock(wall()+now);a.update(now,true,known,present,stranger,busy,false,true,0,now<3600000,false,70);
   a.pose(new EyeAct(),now,250,!busy&&!stranger,known);
   if(a.captionAt>=0&&a.captionAt!=lastCaption&&!a.caption(now).isEmpty()){
    String line=a.caption(now);lastCaption=a.captionAt;lines++;unique.add(line);if(inDesk(line))fresh++;maxGap=Math.max(maxGap,now-previous);previous=now;
    check(line.length()<=72,"short readable caption: "+line);
    if(profile==2)check(inDesk(line),"unconfirmed solo thoughts must not assert owner identity or external events: "+line);
   }
   if(a.idleAt>=0&&a.idleAt!=lastIdle){lastIdle=a.idleAt;styles.add(a.idleKind);idles++;check(a.idleDuration(a.idleKind)>=2500,"gesture remains visible long enough");}
   if(a.softHelloAt>=0&&a.softHelloAt!=lastHello){lastHello=a.softHelloAt;hellos++;}
   if(a.yawnAt>=0&&a.yawnAt!=lastYawn){lastYawn=a.yawnAt;yawns++;}
   if(!busy){int request=a.request(now,wall()+now,false,false,true);if(request!=0){a.beginAction(request,now,wall()+now);a.observeAction(now,true);actionEnds=now+20000;}}
  }
  maxGap=Math.max(maxGap,7200000-previous);
  if(profile==3){check(lines==0&&hellos==0&&idles==0,"unfamiliar visitor not treated as owner");return;}
  check(lines>=25&&unique.size()>=24&&fresh>=10,"observable personality across two hours: "+lines+"/"+unique.size()+"/"+fresh);
  check(maxGap<=360000,"no prolonged silence during visible eligible desk time: "+maxGap);
  check(idles>=70&&styles.size()>=4,"varied autonomous visual expressions: "+idles+"/"+styles.size());
  check(hellos==(profile==2?0:1),"continuous presence does not replay greetings: "+hellos);
  check(yawns<45,"yawns are not the dominant expression: "+yawns);
  System.out.println("V36 desk profile "+profile+": "+lines+" thoughts, "+unique.size()+" distinct, "+fresh+" new voice, "+idles+" expressions, "+hellos+" greetings, "+yawns+" yawns, max gap "+maxGap/1000+"s");
 }
 public static void main(String[] args){
  for(int p=0;p<4;p++)run(p);
  Set<Integer> mornings=new HashSet<>();for(int d=0;d<28;d++)mornings.add(ArtificialLife.morningForDay(2026350+d));
  check(mornings.size()==4,"mornings vary by day");
  ArtificialLife a=fresh();a.noteVisibleGesture(1,10);a.noteVisibleGesture(1,10);a.noteVisibleGesture(1,30);check(a.shownCount[1]==2,"visible gesture telemetry deduplicates frames");
  FaceExpression f=new FaceExpression();f.yawn(1000,2);f.yawn(-1,0);check(f.yawnAt==-1&&f.yawnUntil==-1,"suppressed yawn cancels mouth");
  System.out.println("PASS V36 personality "+checks+" checks");
 }
}
