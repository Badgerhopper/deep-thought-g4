package com.deepthought.g4;
import java.util.*;
public class LivingStoriesRegression {
 static int checks;static final long WALL=1800000000000L;static void check(boolean x,String why){checks++;if(!x)throw new AssertionError(why);}
 static LifeEngine life(){return new LifeEngine(0,new Random(7),"");}
 static void advance(LivingStories s,LifeEngine l,long from,long to){for(long now=from;now<=to;now+=100)s.tick(l,now,WALL+now,true,false);}
 static void progress(){
  for(int kind:LivingStories.POOL){LifeEngine l=life();LivingStories s=new LivingStories(0,new Random(1));l.save();Properties before=new Properties();before.putAll(l.memory);s.start(l,kind,0,WALL,true);advance(s,l,0,30000);check(!s.active(),"preview finishes "+kind);l.save();check(before.equals(l.memory),"preview has no saved effects "+kind);check(!s.dirty,"preview does not request a save");}
  LifeEngine l=life();LivingStories s=new LivingStories(0,new Random(3));s.start(l,LivingStories.TOWER,0,WALL,false);s.outcome=0;advance(s,l,0,11000);s.cancel("Menu");check(l.num("story.tower",0)==0,"no invisible building progress before checkpoint");
  s.start(l,LivingStories.TOWER,12000,WALL+12000,false);s.outcome=0;advance(s,l,12000,24500);check(l.num("story.tower",0)==1,"visible construction checkpoint");s.cancel("Left for work");check(l.num("story.completed",0)==0,"canceled story does not count complete");l=new LifeEngine(0,new Random(7),l.save());s=new LivingStories(0,new Random(7));s.start(l,LivingStories.TOWER,0,WALL,false);check(s.stage==1,"unfinished project restored");s.outcome=0;advance(s,l,0,23000);check(l.num("story.tower",0)==2,"continued work advances one stage");check(l.num("story.completed",0)==1,"completion exactly once");advance(s,l,24000,40000);check(l.num("story.tower",0)==2&&l.num("story.completed",0)==1,"checkpoint and finish idempotent");
  s.start(l,LivingStories.TOWER,50000,WALL+50000,false);s.outcome=1;advance(s,l,50000,73000);check(l.num("story.tower",0)==1,"collapse leaves lower unfinished state");
  l.put("story.tower",5);s.start(l,LivingStories.TOWER,80000,WALL+80000,false);s.outcome=2;advance(s,l,80000,103000);check(l.num("story.finished",0)==1&&l.num("story.tower",0)==0,"rescued final piece finishes construction");
  s.start(l,LivingStories.PAPER,110000,WALL+110000,false);advance(s,l,110000,134000);check(l.num("story.paperAttempts",0)==1,"paper experiments retained");
  s.start(l,LivingStories.DISCOVERY,140000,WALL+140000,false);advance(s,l,140000,165000);check(l.num("story.finds",0)==1,"brought discovery remains");
 }
 static void timing(){
  LifeEngine l=life();LivingStories s=new LivingStories(0,new Random(1));s.start(l,LivingStories.PAPER,0,WALL,false);s.tick(l,30000,WALL+30000,true,false);check(s.age(30000)<1,"stalled frame does not finish an unseen scene");s.tick(l,60000,WALL+60000,false,false);check(s.age(60000)<1,"hidden scene clock pauses");s.tick(l,60100,WALL+60100,true,true);check(!s.active()&&l.num("story.paperAttempts",0)==0,"blocked story cancels without future progress");
  for(int kind:LivingStories.POOL){check(LivingStories.duration(kind)>0&&LivingStories.duration(kind)<30,"short story limit");for(int variant=0;variant<3;variant++){s=new LivingStories(0,new Random(2));s.start(l,kind,0,WALL,true);s.variant=s.outcome=variant;s.item=variant==0?LivingStories.PAPER:2;EyeAct e=new EyeAct();for(long n=0;n<LivingStories.duration(kind)*1000;n+=90){s.pose(e,n);check(Float.isFinite(e.dx)&&Float.isFinite(e.dy)&&e.left>0&&e.right>0,"finite eye pose");check(s.distance(n)>=.05f&&s.distance(n)<=1.2f,"bounded depth");}}}
 }
 static void contact(){
  LifeEngine l=life();LivingStories s=new LivingStories(0,new Random(2));s.observe(true,0,0,true);s.start(l,LivingStories.CAUGHT,1000,WALL,false);s.observe(true,0,5000,true);check(s.noticeAge<0,"constant face presence is not evidence of new attention");s.observe(false,0,6000,true);s.observe(true,0,10000,true);check(s.noticeAge>=0,"owner return changes the current story");check(l.num("story.bonds",0)==0,"presence alone is not a shared joke");
  check(s.respond(l,11000,WALL+11000),"actual wave or tap learns joke");check(!s.respond(l,25000,WALL+25000),"same active story not rewarded twice");check(l.num("story.favorite",0)==LivingStories.CAUGHT,"favorite joke tracks response");advance(s,l,11000,31000);check(!s.active(),"contact story completes");s=new LivingStories(0,new Random(1));check(!s.respond(l,32000,WALL+32000),"completed story cannot earn a second response after restart");
  s=new LivingStories(0,new Random(1));check(!s.respond(l,40000,WALL+90000),"late response does not reward unrelated story");
  s.start(l,LivingStories.JOKE,50000,WALL+50000,true);check(!s.respond(l,54000,WALL+54000),"preview cannot train preference");
  s.cancel("Done");s.observe(true,0,60000,true);s.start(l,LivingStories.DISTRACTED,61000,WALL+61000,false);s.observe(true,0,65000,false);s.tick(l,65100,WALL,true,true);check(!s.active(),"menu or enrollment interrupt");
 }
 static void scheduling(){
  for(boolean shared:new boolean[]{false,true}){LifeEngine l=life();if(shared)l.put("story.bonds",1);LivingStories s=new LivingStories(0,new Random(42));Set<Integer> kinds=new HashSet<Integer>();int count=0,prior=0;long now=0;
   for(now=0;now<8*60*LifeEngine.MIN;now+=1000){s.observe(true,0,now,true);if(s.active())s.tick(l,now,WALL+now,true,false);else{int k=s.choose(l,now,WALL+now,false,true);if(k!=0){check(k!=prior,"no adjacent story family repeats");prior=k;kinds.add(k);count++;s.start(l,k,now,WALL+now,false);}}}
   check(kinds.size()==(shared?6:5),"all available families appear across the workday");check(count>30&&count<=80,"bounded stories keep appearing all day: "+count);check(l.num("story.completed",0)>30,"not exhausted by daily cap");
   l=new LifeEngine(0,new Random(2),l.save());LivingStories restored=new LivingStories(0,new Random(1));restored.observe(true,0,0,true);restored.next=0;restored.observe(true,0,4000,true);int k=restored.choose(l,4000,WALL+now+20*LifeEngine.MIN,false,true);check(k!=prior,"restart remembers last story family");
  }
  LifeEngine l=life();LivingStories s=new LivingStories(0,new Random(3));s.next=0;check(s.choose(l,10000,WALL,false,true)==0,"requires actual owner observation");s.observe(true,0,0,true);s.observe(true,0,4000,true);check(s.choose(l,4000,WALL,true,true)==0,"other activities have priority");s.next=0;l.level=0;check(s.choose(l,5000,WALL,false,true)==0,"activity off honored");l.level=70;l.put("story.hour",LittleWorld.hour(WALL));l.put("story.hourCount",10);check(s.choose(l,5000,WALL,false,true)==0,"hourly story cap honored");
  l.put("story.hourCount",0);s.next=0;s.observe(false,0,700000,true);check(s.choose(l,700000,WALL+700000,false,false)==0,"long absence does not accumulate projects");
  for(int kind:LivingStories.POOL){check(l.validBehavior(kind),"new stories accept existing feedback");l.beginBehavior(kind,WALL);check(l.feedback(true,WALL+1),"explicit encouragement retained");}check(l.sceneHistory().contains("Shared joke"),"recent scene ledger includes story");
 }
 public static void main(String[] args){progress();timing();contact();scheduling();System.out.println("PASS "+checks+" continuing-story checks: visible checkpoints, saved work, outcomes, attention proxy, response learning, previews, interruptions and full-day rotation");}
}
