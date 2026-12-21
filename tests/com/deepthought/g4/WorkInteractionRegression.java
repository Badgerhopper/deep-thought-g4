package com.deepthought.g4;
import java.util.*;
public class WorkInteractionRegression {
 static int checks;static void check(boolean b,String why){checks++;if(!b)throw new AssertionError(why);}
 static final long WALL=1800000000000L;
 static int[] frame(float handX,float handY,int gray){int[] p=new int[320*240];Arrays.fill(p,0xff000000|gray*0x010101);if(handX>=0)for(int y=0;y<240;y++)for(int x=0;x<320;x++)if(Math.abs(x/320f-handX)<.030f&&Math.abs(y/240f-handY)<.10f)p[y*320+x]=0xffd8d8d8;return p;}
 static boolean sample(WaveMotion w,int[] p,long now,boolean owner,float shift,int gen){return w.sample(p,320,240,.42f+shift,.25f,.60f+shift,.60f,now,owner,gen,0);}
 static void waves(){
  for(int step:new int[]{75,150}){WaveMotion w=new WaveMotion();int hits=0;for(int t=0;t<6000;t+=step)if(sample(w,frame(.275f+.075f*(float)Math.sin(t*Math.PI*2/1000),.38f,32),t,true,0,1))hits++;check(hits==1,"lateral wave at camera budget "+step);check(w.side==-1,"wave side retained");}
  for(int phase:new int[]{0,70,140,210})for(int period:new int[]{450,600,750})for(int step:new int[]{75,150}){WaveMotion fast=new WaveMotion();int found=0;for(int t=0;t<4000;t+=step)if(sample(fast,frame(.275f+.075f*(float)Math.sin((t+phase)*Math.PI*2/period),.38f,32),t,true,0,1))found++;check(found==1,"natural wave period "+period+" camera "+step);}
  WaveMotion rightWave=new WaveMotion();int rightHits=0;for(int t=0;t<6000;t+=150)if(sample(rightWave,frame(.725f+.075f*(float)Math.sin(t*Math.PI*2/1000),.38f,32),t,true,0,1))rightHits++;check(rightHits==1&&rightWave.side==1,"right-side wave");
  WaveMotion w=new WaveMotion();int hits=0;for(int t=0;t<4000;t+=75)if(sample(w,frame(.275f,.38f,32),t,true,0,1))hits++;check(hits==0,"stationary raised hand not a wave");
  w=new WaveMotion();for(int t=0;t<4000;t+=75)check(!sample(w,frame(.275f+.075f*(float)Math.sin(t*.006),.38f,32),t,false,0,1),"unrecognized face cannot trigger wave");
  w=new WaveMotion();for(int t=0;t<4000;t+=75)check(!sample(w,frame(.20f+.00004f*Math.min(t,3000),.38f,32),t,true,0,1),"one passing sweep not a wave");
  w=new WaveMotion();for(int t=0;t<4000;t+=75)check(!sample(w,frame(.275f+.075f*(float)Math.sin(t*.006),.86f,32),t,true,0,1),"desk-level motion not a wave");
  w=new WaveMotion();for(int t=0;t<4000;t+=75)check(!sample(w,frame(-1,.4f,t%150==0?32:80),t,true,0,1),"lighting changes excluded");
  w=new WaveMotion();for(int t=0;t<4000;t+=75)check(!sample(w,frame(.275f+.075f*(float)Math.sin(t*.006),.38f,32),t,true,.06f*(float)Math.sin(t*.006),1),"head motion excluded");
  w=new WaveMotion();for(int t=0;t<6000;t+=600)check(!sample(w,frame(.275f+.075f*(float)Math.sin(t*.006),.38f,32),t,true,0,1),"sparse camera frames cannot establish a wave");
  w=new WaveMotion();for(int t=0;t<4000;t+=75)check(!sample(w,frame(.275f+.075f*(float)Math.sin(t*.006),.38f,32),t,true,0,t/225),"camera generation resets motion");
  w=new WaveMotion();for(int t=0;t<4000;t+=75){int[] p=frame(-1,.4f,32);for(int y=0;y<240;y++)for(int x=0;x<320;x++)p[y*320+x]=0xff000000|(((x+t/10)/12+y/12)%2==0?0xdddddd:0x222222);check(!sample(w,p,t,true,0,1),"room-wide motion excluded");}
 }
 static final int[] KEYS={1000,1130,1345,1510,1770,1995,2230,2440};
 static void sounds(){
  DeskTaps d=new DeskTaps();int events=0;for(int t=0;t<4000;t+=5){boolean high=false;for(int key:KEYS)high|=t>=key&&t<key+10;if(d.window(high?.02:.003,high?.08:.008,t,.003,true))events++;}check(events==1,"short irregular tapping cadence");
  d=new DeskTaps();events=0;for(int t=0;t<4000;t+=5){boolean high=false;for(int key:KEYS)high|=t>=key&&t<key+10;if(d.window(high?.004:.0008,high?.018:.002,t,.008,true))events++;}check(events==1,"quiet keys survive broad baseline inflation");check(d.detections==1&&d.detectedAt>=0,"detected sound retained for diagnostics");
  d=new DeskTaps();for(int t=0;t<4000;t+=5)check(!d.window(.03,.08,t,.003,true),"steady sound not typing");
  d=new DeskTaps();for(int t=0;t<4000;t+=5)check(!d.window(t%250<10?.02:.003,t%250<10?.08:.008,t,.003,true),"regular musical pulses not typing");
  d=new DeskTaps();for(int t=0;t<4000;t+=5)check(!d.window(t%300<100?.05:.003,t%300<100?.15:.008,t,.003,true),"long syllables not short taps");
  d=new DeskTaps();for(int t=0;t<4000;t+=5){boolean high=false;for(int key:KEYS)high|=t>=key&&t<key+10;check(!d.window(high?.02:.003,high?.08:.008,t,.003,false),"own playback excluded");}
  d=new DeskTaps();events=0;for(int block=0;block<20;block++){short[] pcm=new short[1600];for(int i=0;i<pcm.length;i++){double time=block*200+i/8.;for(int key:KEYS)if(time>=key&&time<key+10)pcm[i]=(short)(i%2==0?2900:-2900);}if(d.samples(pcm,pcm.length,(block+1)*200,.003,true))events++;}check(events==1,"actual PCM blocks reach tapping detector");
 }
 static LifeEngine life(){return new LifeEngine(0,new Random(1),"");}
 static void replies(){
  LifeEngine l=life();WorkPlay w=new WorkPlay(0,new Random(2));check(w.wave(l,1000,WALL,-1,false,false)&&!w.hands,"busy hobby gets eyes-only acknowledgement");check(l.num("work.waves",0)==1,"wave recorded");check(!w.wave(l,2000,WALL,1,true,false),"wave debounce");w.tick(l,9000,WALL,true,false);check(w.active(),"drawing stall preserves reply");for(long t=9090;t<16000;t+=90)w.tick(l,t,WALL,true,false);check(!w.active()&&l.num("work.completed",0)==1,"wave completes once");
  w.wave(l,20000,WALL,1,true,true);w.tick(l,20100,WALL,true,true);check(!w.active()&&l.num("work.waves",0)==1,"canceled preview changes no progress");
  w=new WorkPlay(0,new Random(3));w.choose(l,0,WALL,false,true);w.hearClicks(100);check(!w.choose(l,1000,WALL,false,true),"typing reply waits for idle");check(w.choose(l,2100,WALL,true,true)&&w.kind==WorkPlay.CLICKS,"owner tapping becomes reply");String first=w.line;check(first.length()>10,"text reply exists without speech");w.cancel();w.hearClicks(3000);check(!w.choose(l,3100,WALL,true,true),"comments have a cooldown");
  w=new WorkPlay(0,new Random(3));w.choose(l,0,WALL,false,true);w.hearClicks(10);check(!w.choose(l,35000,WALL,true,true),"stale tapping not replayed");
  w=new WorkPlay(0,new Random(3));w.choose(l,0,WALL,false,true);w.hearClicks(10);w.choose(l,100,WALL,true,false);check(w.pendingClicks<0,"owner absence clears pending comment");
  Set<String> lines=new HashSet<>();w=new WorkPlay(0,new Random(5));l=life();for(int i=0;i<WorkPlay.LINES.length;i++)check(lines.add(w.pickLine(l)),"comments do not repeat within a bag");String last=WorkPlay.LINES[(int)l.num("work.lastLine",-1)];LifeEngine saved=new LifeEngine(0,new Random(1),l.save());check(!w.pickLine(saved).equals(last),"bag survives restart without immediate repeat");
  lines.clear();for(int i=0;i<WorkPlay.BIDS.length;i++)check(lines.add(w.pickBid(l)),"bid lines also avoid repetition");
  l=life();w=new WorkPlay(0,new Random(4));w.choose(l,0,WALL,false,true);w.nextBid=0;check(w.choose(l,3000,WALL,true,true)&&w.kind==WorkPlay.BID,"short playful bid available immediately, no day unlock");w.tick(l,3100,WALL,true,true);check(!w.active(),"quiet/menu/game cancellation");
  l.put("work.bidHour",WorkPlay.hour(WALL));l.put("work.bidCount",12);w.nextBid=0;check(!w.choose(l,5000,WALL,true,true),"hourly bid cap");
 }
 static void variety(){
  LifeEngine l=life();double initial=l.behaviorWeight(23);l.beginBehavior(23,WALL);check(l.behaviorWeight(23)<initial,"recent hobby is downweighted");l.beginBehavior(92,WALL);check(l.num("sceneRecent0",-1)==23,"small emotions do not erase recency");for(int id:new int[]{24,19,111,125,27,119})l.beginBehavior(id,WALL);check(l.behaviorWeight(23)==initial,"recency penalty expires after variety");
  LifeEngine restored=new LifeEngine(0,new Random(1),l.save());check(restored.num("sceneRecent0",-1)==119,"variety survives restart");l.beginBehavior(126,WALL);check(l.feedback(true,WALL+1000),"new replies accept feedback");
  LittleWorld world=new LittleWorld(0,new Random(1));l=life();l.put("world.countDay",LittleWorld.date(WALL));l.put("world.today",999);world.observeOwner(true,0);world.observeOwner(true,4000);world.next=0;check(world.choose(l,4000,WALL,false,true)!=0,"old daily budget no longer blocks the whole day");l.put("world.hour",LittleWorld.hour(WALL));l.put("world.hourCount",6);world.next=0;check(world.choose(l,5000,WALL,false,true)==0,"hourly world cap");world.next=0;check(world.choose(l,6000,WALL+3600000,false,true)!=0,"new hour restores activity availability");
 }
 public static void main(String[] args){waves();sounds();replies();variety();System.out.println("PASS "+checks+" work-interaction checks: wave motion at normal/warm cadence, non-wave exclusions, raw PCM tapping, reply gating, persistence and all-day variety");}
}
