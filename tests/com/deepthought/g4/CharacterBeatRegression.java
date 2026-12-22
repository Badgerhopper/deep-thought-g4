package com.deepthought.g4;
import java.util.*;
public class CharacterBeatRegression {
 static long WALL=1800000000000L;static int checks;
 static void check(boolean b,String why){checks++;if(!b)throw new AssertionError(why);}
 static LifeEngine life(){return new LifeEngine(0,new Random(4),"");}
 static void poses(){
  LifeEngine l=life();CharacterBeat c=new CharacterBeat(0,new Random(3));
  for(int k=1;k<=CharacterBeat.PHONE;k++)for(int v=0;v<2;v++){
   c.start(l,k,0,WALL,true,true);c.captionOn=v==0;c.side=v==0?1:-1;c.variant=v==0?2:1;EyeAct e=new EyeAct();float prior=1,min=2,max=0,change=0;int frames=0;
   for(long t=0;t<c.length()*1000;t+=25){c.pose(e,t);check(Float.isFinite(e.dx)&&Float.isFinite(e.dy)&&Float.isFinite(e.left)&&Float.isFinite(e.right),"finite pose");check(e.left>=.04f&&e.right>=.04f&&Math.abs(e.dx)<=.47f&&Math.abs(e.dy)<=.20f,"bounded eye expression");check(c.distance>=.06f&&c.distance<=1.37f,"safe perspective");check(Math.abs(c.distance-prior)<.06f,"smooth depth trajectory");prior=c.distance;min=Math.min(min,prior);max=Math.max(max,prior);change=Math.max(change,Math.abs(e.dx)+Math.abs(e.dy)+Math.abs(1-e.left)+Math.abs(1-e.right));frames++;}
   check(change>.19f,"clearly visible character motion "+k);check(Math.abs(c.distance-1)<.03f&&Math.abs(e.dx)+Math.abs(e.dy)<.03f&&Math.abs(e.left-1)<.04f&&Math.abs(e.right-1)<.04f,"neutral recovery "+k);
   if(k==CharacterBeat.RUSH)check(min<.10f&&max>1.30f,"genuine far retreat and rush");if(k==CharacterBeat.TINY)check(min<.16f,"far background");
   check(c.caption(0).isEmpty(),"no caption before punchline");if(v==0){check(!c.caption((long)(c.reveal()*1000+500)).isEmpty(),"caption shows");check(c.length()-c.reveal()>10,"readable duration");}
   c.cancel();
  }
  check(l.num("character.starts",0)==0&&l.num("character.completed",0)==0,"preview never trains memory");
 }
 static void scheduling(){
  for(boolean owner:new boolean[]{true,false}){
   LifeEngine l=life();CharacterBeat c=new CharacterBeat(0,new Random(42));Set<Integer> seen=new HashSet<>();int count=0,first15=0,prior=0;long lastEnd=-100000;
   for(long t=0;t<3600000L;t+=200){
    c.observe(owner,false,t,true);
    if(c.active()){if(c.tick(l,t,true,false))lastEnd=t;}
    else if(c.choose(l,t,WALL+t,true,Personality.DRY,owner)){count++;if(t<900000)first15++;check(c.kind!=prior,"no consecutive repeat");check(t-lastEnd>=35000,"quiet recovery between intentions");prior=c.kind;seen.add(c.kind);}
   }
   check(first15>=9&&first15<=15,"noticeable variety per 15 min, actual "+first15);check(seen.size()==12,"all families available even with owner recognition absent");check(count>=35&&count<=70,"bounded workday cadence "+count);check(l.num("character.lines",0)>15,"plenty of punchlines without recognition dependence");
   LifeEngine saved=new LifeEngine(0,new Random(1),l.save());CharacterBeat resumed=new CharacterBeat(0,new Random(3));resumed.next=0;check(!resumed.choose(saved,100,saved.num("character.lastAt",0)+1000,true,Personality.CALM,owner),"restart cooldown");
  }
  LifeEngine l=life();CharacterBeat c=new CharacterBeat(0,new Random(2));c.next=0;check(!c.choose(l,0,WALL,false,0,true),"higher priority activity blocks");
  l.level=0;check(!c.choose(l,100,WALL,true,0,true),"activity off");l.level=70;
  c.observe(true,false,0,true);c.observe(false,false,1000,true);c.observe(true,false,40000,true);check(c.returnAt==40000,"genuine return detected");c.observe(true,false,41400,true);check(c.choose(l,41400,WALL+41400,true,0,true)&&c.kind==CharacterBeat.RETURN,"welcome follows stable return");
  check(!c.noise(l,42000,WALL+42000,true),"sound won't stack a performance");
  c.finish(l,43000,false);check(l.num("character.completed",0)==0,"interruption does not count");
  check(c.noise(l,44000,WALL+44000,true)&&c.kind==CharacterBeat.NOISE,"loud sound gets exasperated response");
  c.cancel();check(!c.noise(l,45000,WALL+45000,true),"loud sound cooldown");check(c.noise(l,225000,WALL+225000,true),"sound can eventually be acknowledged again");
  c.tick(l,500000,false,false);check(c.active()&&c.age(500000)<1,"hidden time does not skip the performance");c.tick(l,500100,true,true);check(!c.active(),"quiet/menu cancel");
  check(!c.object(l,510000,WALL+510000,"chair",true),"unsupported object cannot invent a comment");check(c.object(l,510000,WALL+510000,"cup",true)&&c.kind==CharacterBeat.CUP,"confirmed cup gets contextual character");c.cancel();check(c.object(l,511000,WALL+511000,"cell phone",true)&&c.kind==CharacterBeat.PHONE,"actual classifier label recognized");c.cancel();
  c.observe(true,false,510000,true);c.observe(false,true,511000,true);check(!c.recentOwner(511000),"recognized stranger clears audience");
 }
 static void competingWorld(){
  for(int seed=0;seed<8;seed++){
   LifeEngine l=life();CharacterBeat c=new CharacterBeat(0,new Random(seed));BuddyWorld b=new BuddyWorld(0,new Random(seed+1));LivingStories stories=new LivingStories(0,new Random(seed+2));int count=0,storage=0;
   for(long t=0;t<900000;t+=200){
    c.observe(true,false,t,true);b.observe(l,t,true,true,c.active()||stories.active());stories.observe(true,0,t,true);
    if(c.active())c.tick(l,t,true,false);if(b.active())b.tick(l,t,WALL+t,true,false);if(stories.active())stories.tick(l,t,WALL+t,true,false);
    if(!c.active()&&!b.active()&&!stories.active()){
     if(c.choose(l,t,WALL+t,true,Personality.CALM,true))count++;
     else {int k=stories.choose(l,t,WALL+t,false,true);if(k!=0){storage++;stories.start(l,k,t,WALL+t,false);}else {k=b.choose(l,t,WALL+t,false,true);if(k!=0)b.start(l,k,t,WALL+t,false);}}
    }
    check((c.active()?1:0)+(b.active()?1:0)+(stories.active()?1:0)<=1,"no overlapping world activity");
   }
   check(count>=7&&count<=15,"noticeable character variety even with hobbies "+count);check(storage<=1,"does not bring back frequent closet trips");
  }
 }
 static void quotes(){
  LifeEngine l=life();CharacterBeat c=new CharacterBeat(0,new Random(7));
  java.awt.font.FontRenderContext frc=new java.awt.font.FontRenderContext(null,true,true);java.awt.Font font=new java.awt.Font("SansSerif",java.awt.Font.BOLD,12);
  DialogueLayout.Measure measure=(line,size)->(float)font.deriveFont(size).getStringBounds(line,frc).getWidth();
  for(int k=1;k<=CharacterBeat.PHONE;k++){
   Set<String> seen=new HashSet<>();String last="";for(int i=0;i<CharacterBeat.QUOTES[k].length;i++){last=c.pick(l,k);check(seen.add(last),"no repeated phrase until bag exhausted");}
   check(!c.pick(l,k).equals(last),"no adjacent quote repeat");
   for(String text:CharacterBeat.QUOTES[k])for(int h:new int[]{480,720,1080,1440}){
    DialogueLayout dl=DialogueLayout.fit(text,h*.061f,h*1.55f*.90f-h*.05f,3,measure);
    check(dl.lines.length<=3&&dl.size>=h*.049f&&String.join(" ",dl.lines).equals(text),"large readable punchline fits");
   }
  }
  double base=c.weight(l,CharacterBeat.SKEPTIC,Personality.CALM);l.put("like."+Personality.DRY_BANTER,5);check(c.weight(l,CharacterBeat.SKEPTIC,Personality.CALM)>base,"feedback favors style");
 }
 public static void main(String[] args){poses();scheduling();competingWorld();quotes();System.out.println("PASS "+checks+" character performance checks: pacing, expression/depth choreography, intent captions, return, noise, persistence and feedback");}
}
