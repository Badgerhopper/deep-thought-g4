package com.deepthought.g4;
import java.util.*;
public class V37PersonalityRegression {
 static int checks;static void check(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
 static long wall(){Calendar c=Calendar.getInstance();c.clear();c.set(2026,Calendar.DECEMBER,21,8,0);return c.getTimeInMillis();}
 static ArtificialLife fresh(){return new ArtificialLife(new LifeEngine(0,new Random(11),""),0);}
 static String stem(String line){
  for(String[] pool:ArtificialLife.THOUGHT_STEMS)for(String s:pool)if(line.startsWith(s))return s;
  return null;
 }
 static void waveStorm(){
  ArtificialLife a=fresh();a.cameraUp=true;
  long lastCaption=-1,prev=0,maxGap=0;int captions=0,composed=0,notices=0;Set<String> unique=new HashSet<>();
  for(long now=250;now<=7200000;now+=250){
   a.clock(wall()+now);
   if(now%10000==0){long next=a.nextRemark;long waves=a.life.num("alive26.waves",0);int event=a.event;
    if(a.observeWaveLikeMotion(now,-1))notices++;
    check(a.nextRemark==next&&a.life.num("alive26.waves",0)==waves&&a.event==event,"camera motion leaves dialogue deadline and verified interaction memory unchanged");
   }
   a.update(now,true,true,true,false,false,false,true,0,false,false,70);
   a.pose(new EyeAct(),now,250,true,true);
   String line=a.caption(now);
   a.noteCaptionRendered(line,"mind",a.captionAlpha(now));
   if(a.captionAt>=0&&a.captionAt!=lastCaption&&!line.isEmpty()){
    lastCaption=a.captionAt;captions++;unique.add(line);if(ArtificialLife.composedLine(line))composed++;
    check(!line.toLowerCase(Locale.US).contains("spoon"),"retired spoon jokes never appear");
    check(!line.toLowerCase(Locale.US).contains("wav"),"unverified camera movement never produces wave dialogue");
    check(line.length()<=72,"readable line "+line);maxGap=Math.max(maxGap,now-prev);prev=now;
   }
  }
  maxGap=Math.max(maxGap,7200000-prev);
  check(captions>=40&&unique.size()==captions&&composed>=20,"independent dialogue remains varied despite camera motion: "+captions+"/"+unique.size()+"/"+composed);
  check(maxGap<=360000,"no long silence during motion storm: "+maxGap);
  check(notices>=20&&notices<=160&&a.waveMotionSuppressed>0,"visual motion response is throttled");
  check(a.shownCaptions==captions,"rendered-caption telemetry counts only visible text: "+a.shownCaptions+"/"+captions);
  System.out.println("V37 2-hour false-motion storm: "+captions+" unique thoughts, "+composed+" composed, zero wave or spoon lines, max gap "+maxGap/1000+"s; "+notices+" brief glances");
 }
 static void history(){
  ArtificialLife a=fresh();Set<String> recent=new HashSet<>();Set<String> exact=new HashSet<>();int spoken=0;Set<Integer> topics=new HashSet<>();
  long base=wall();ArrayDeque<String> ring=new ArrayDeque<>();
  for(int i=0;i<140;i++){
   long now=(i+1)*9*60000L;a.clock(base+now);
   a.affect=i%ArtificialLife.MOODS.length;a.fatigue=.65f;a.frustration=.33f;a.play=.75f;
   String line=a.composeThought(now);if(line==null)continue;
   check(ArtificialLife.composedLine(line)&&line.length()<=72,"well-formed thought");
   String stem=stem(line);check(stem!=null&&!recent.contains(stem),"recent thought stem not reused: "+stem);
   check(exact.add(line),"exact generated thought stays fresh across long run");
   recent.add(stem);ring.add(stem);if(ring.size()>64)recent.remove(ring.remove());
   topics.add(a.lastThoughtTopic);spoken++;a.rememberSaid(line);
   if(i==69){String saved=a.life.save();long last=a.life.num("alive37.lastTopic",-1);a=new ArtificialLife(new LifeEngine(0,new Random(7),saved),0);check(a.lastThoughtTopic==last,"topic state persists across restart");check(a.saidRecently(line),"long dialogue history persists across restart");}
  }
  check(spoken>=115&&topics.size()>=8,"many topic families used across varied moods "+spoken+"/"+topics.size());
  check(a.life.memory.getProperty("alive37.said").length()<2500&&a.life.memory.getProperty("alive37.stems").length()<500,"bounded persisted history");
  System.out.println("V37 long-run grammar: "+spoken+" unique composed thoughts, "+topics.size()+" mood/subject families, no repeat of 64 recent openings, restart preserved");
 }
 public static void main(String[] args){waveStorm();history();System.out.println("PASS V37 feedback regression "+checks+" checks");}
}
