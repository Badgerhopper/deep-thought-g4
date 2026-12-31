package com.deepthought.g4;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class V26CompanionRegression {
 static int checks;
 static void check(boolean ok,String m){checks++;if(!ok)throw new AssertionError(m);}
 static LifeEngine life(){return new LifeEngine(0,new Random(1),"");}
 static long wall(int year,int month,int day,int hour,int minute){Calendar c=Calendar.getInstance();c.clear();c.set(year,month,day,hour,minute,0);return c.getTimeInMillis();}

 static void dialogue(){
  int n=0;
  int[] minutes={7*60+10,8*60+32,9*60+5,12*60+2,15*60+3,16*60+5,20*60};
  for(int mood=0;mood<=4;mood++)for(int minute:minutes){
   LifeEngine l=life();
   long w=wall(2026,Calendar.DECEMBER,21,minute/60,minute%60);
   DialogueComposer.Line line=DialogueComposer.compose(l,new Random(100+mood*31+minute),w,minute,Calendar.MONDAY,mood==3?3:mood==4?4:2,mood,.6f,.5f);
   if(line!=null){check(line.text.length()<=72,"remark stays readable: "+line.text);check(line.text.indexOf('\n')<0,"single line remark");n++;}
  }
  check(n>=25,"contextual remarks composed across moods and times ("+n+")");
 }

 static void workdayRhythm(){
  int workdays=0,coffeeLines=0,coffeeDays=0,routineDays=0;
  for(int offset=0;offset<60;offset++){
   Calendar c=Calendar.getInstance();c.clear();c.set(2026,Calendar.NOVEMBER,2,8,32,0);c.add(Calendar.DAY_OF_YEAR,offset);
   int dow=c.get(Calendar.DAY_OF_WEEK);if(dow<Calendar.MONDAY||dow>Calendar.FRIDAY)continue;
   workdays++;boolean routine=false,coffeeDay=false;Random rng=new Random(offset*911L+7);
   for(int seed=0;seed<8;seed++){
    DialogueComposer.Line line=DialogueComposer.compose(life(),rng,c.getTimeInMillis(),8*60+32,dow,2,2,.6f,.4f);
    if(line!=null){String low=line.text.toLowerCase();if(low.contains("coffee")||low.contains("eight")){coffeeLines++;coffeeDay=true;}if(line.category==DialogueComposer.ROUTINE)routine=true;}
   }
   if(routine)routineDays++;if(coffeeDay)coffeeDays++;
  }
  check(workdays>=40,"enough workdays sampled");
  check(coffeeDays>0&&coffeeDays<workdays,"coffee window appears on some days, not all ("+coffeeDays+"/"+workdays+", lines "+coffeeLines+")");
  check(routineDays>0&&routineDays<workdays,"routine remarks vary across workdays ("+routineDays+"/"+workdays+")");
  int lunchDays=0;
  for(int offset=0;offset<30;offset++){
   Calendar c=Calendar.getInstance();c.clear();c.set(2026,Calendar.NOVEMBER,2,12,5,0);c.add(Calendar.DAY_OF_YEAR,offset);
   int dow=c.get(Calendar.DAY_OF_WEEK);if(dow<Calendar.MONDAY||dow>Calendar.FRIDAY)continue;
   boolean lunchDay=false;Random rng=new Random(offset*577L+13);
   for(int seed=0;seed<8;seed++){
    DialogueComposer.Line line=DialogueComposer.compose(life(),rng,c.getTimeInMillis(),12*60+5,dow,2,2,.6f,.4f);
    if(line!=null){String low=line.text.toLowerCase();if(low.contains("lunch")||low.contains("noon")||low.contains("midday"))lunchDay=true;}
   }
   if(lunchDay)lunchDays++;
  }
  check(lunchDays>0,"lunch window can be noticed ("+lunchDays+" days)");
 }

 static void repetition(){
  LifeEngine l=life();List<String> recent=new ArrayList<>();String previous=null;int made=0;
  for(int i=0;i<40;i++){
   long w=wall(2026,Calendar.DECEMBER,21,12,5)+i*8*60000L;
   DialogueComposer.Line line=DialogueComposer.compose(l,new Random(7+i),w,12*60+5,Calendar.MONDAY,1,1,.7f,.8f);
   if(line==null)continue;
   check(!line.text.equals(previous),"no immediate repeated remark");
   check(!recent.contains(line.text),"no repeated remark inside recent history");
   recent.add(line.text);if(recent.size()>8)recent.remove(0);
   previous=line.text;made++;
  }
  check(made>=20,"remarks keep coming in the repetition test ("+made+")");
  check(previous!=null,"remarks produced in repetition test");
  LifeEngine saved=new LifeEngine(0,new Random(2),l.save());
  long w=wall(2026,Calendar.DECEMBER,21,12,5)+41*8*60000L;
  DialogueComposer.Line after=DialogueComposer.compose(saved,new Random(99),w,12*60+5,Calendar.MONDAY,1,1,.7f,.8f);
  check(after!=null&&!after.text.equals(previous),"recent wording survives restart");
  check(saved.num("v26.lines",0)>0,"composer uses persistent shared memory");
 }

 static void migration(){
  LifeEngine l=life();
  l.put("alive24.goal",5);l.put("alive25.lastPlayStyle",1);l.put("aquarium.feedCount",7);l.put("owner.signature",12345);
  long w=wall(2026,Calendar.DECEMBER,21,8,32);
  Personality p=new Personality(0,new Random(5));p.refresh(l,0,w,true,true);
  check(l.num("alive24.goal",-1)==5&&l.num("alive25.lastPlayStyle",-1)==1&&l.num("aquarium.feedCount",-1)==7&&l.num("owner.signature",-1)==12345,"existing v25 progress preserved");
  p.nextComment=0;check(p.choose(l,1000,true,true),"daily remark works on migrated state");
  LifeEngine restored=new LifeEngine(0,new Random(6),l.save());
  check(restored.num("person.day",-1)==p.day,"daily temperament day persists");
  check(restored.num("alive24.goal",-1)==5&&restored.num("aquarium.feedCount",-1)==7,"shared progress round trips");
 }

 static void cameraAndEyes(){
  CameraRecovery r=new CameraRecovery();
  check(!r.allowed(42f),"thermal shutdown at 42 C is preserved");
  check(!r.allowed(40f),"thermal pause holds while hot");
  check(!r.allowed(39f),"restart hysteresis holds at 39 C");
  check(r.allowed(38.9f),"camera resumes after cooling hysteresis");
  r=new CameraRecovery();
  check(r.tick(1000,43f,true,false,true,true,500,true,false,0)==CameraRecovery.STOP_HOT,"running camera stops when hot");
  check(r.tick(2000,38f,true,false,true,false,-1,false,false,0)==CameraRecovery.OPEN,"cool camera can reopen");
  r.opening(3000);
  check(r.tick(3500,30f,true,false,true,false,-1,false,false,0)==CameraRecovery.WAIT,"open retry respects backoff");
  r.failed(4000);check(r.failures>=1,"failed open is scheduled for retry");

  ScreenPose pose=new ScreenPose();float w=1080,h=480,dt=16,prevVx=0,prevVy=0;
  for(int i=0;i<400;i++){
   pose.solve(w,h,5000f,-5000f,240f,60f,45f,45f,0,10f,dt,true);
   check(pose.cx>=0&&pose.cx<=w&&pose.cy>=0&&pose.cy<=h,"eye center stays on screen");
   check(pose.scale>0&&pose.scale<=1.001f,"eye scale is bounded");
   check(Math.abs(pose.vx-prevVx)<=w*7f*(dt/1000f)+1e-2f,"eye acceleration is limited");
   check(Math.abs(pose.vy-prevVy)<=h*7f*(dt/1000f)+1e-2f,"vertical eye acceleration is limited");
   prevVx=pose.vx;prevVy=pose.vy;
  }
  ScreenPose normal=new ScreenPose();
  for(int i=0;i<3000;i++)normal.solve(w,h,540f,240f,240f,60f,45f,45f,0,(float)Math.sin(i/40f)*12f,dt,false);
  check(normal.limited==0,"normal eye motion within bounds does not hit limits");

  FaceExpression f=new FaceExpression();f.steadyColors=true;
  for(int i=0;i<=60000;i+=50)f.update(i,0xff76f5c7,CompanionState.CALM,true,false,0,-1,0,false,false,false,true,true,true);
  check(f.ownerLatched,"owner recruited on steady visual");
  f.update(61500,0xff76f5c7,CompanionState.CALM,false,false,0,-1,0,false,false,false,true,true,true);
  check(f.ownerLatched,"brief identity uncertainty keeps owner warmth");
  f.update(70500,0xff76f5c7,CompanionState.CALM,false,false,0,-1,0,false,false,false,true,true,true);
  check(!f.ownerLatched,"long absence clears owner latch");
 }

 static void innerVoice(){
  // A quiet owner-present stretch: the companion should think out loud from its current need,
  // not wait only for sounds or shuffle a playlist.
  LifeEngine l=life();ArtificialLife a=new ArtificialLife(l,0);
  long t=0,lastAt=-1;String last="";Set<String> said=new HashSet<>();int count=0;
  for(int i=0;i<2400;i++){
   t+=500;
   a.update(t,true,true,true,false,false,false,true,0f,false,false,70);
   if(a.captionAt>0&&a.captionAt!=lastAt){
    lastAt=a.captionAt;String c=a.caption(t);
    check(!c.isEmpty(),"caption is readable when set");
    check(c.length()<=72,"quiet thought stays short ("+c.length()+"): "+c);
    check(c.indexOf('\n')<0,"quiet thought is one line");
    check(!c.equals(last),"no immediate repeated quiet thought");
    last=c;said.add(c);count++;
   }
  }
  check(count>=4&&count<=25,"quiet inner voice is present but not chatty ("+count+" in 20 min)");
  check(said.size()>=4,"quiet thoughts vary ("+said.size()+")");
  check(!last.isEmpty()&&l.memory.getProperty("alive25.lastRemark","").equals(last),"last remark persists in shared memory");

  // Restart: the voice resumes and still avoids the last wording.
  LifeEngine restored=new LifeEngine(0,new Random(2),l.save());ArtificialLife b=new ArtificialLife(restored,0);
  long s=0;boolean resumed=false;
  for(int i=0;i<900&&!resumed;i++){
   s+=500;b.update(s,true,true,true,false,false,false,true,0f,false,false,70);
   if(b.captionAt>0){String c=b.caption(s);if(!c.isEmpty()){check(!c.equals(last),"restart does not repeat the last wording");resumed=true;}}
  }
  check(resumed,"quiet voice resumes after a restart");

  // An interrupted project becomes an unfinished thought that returns later.
  LifeEngine l3=life();ArtificialLife c=new ArtificialLife(l3,0);
  long u=0;for(int i=0;i<10;i++){u+=500;c.update(u,true,true,true,false,false,false,true,0f,false,false,70);}
  c.beginAction(20,1000,wall(2026,Calendar.DECEMBER,21,10,0));
  c.observeAction(1500,true);c.observeAction(4000,false);
  String pending=l3.memory.getProperty("alive26.pending","");
  check(pending.length()>0,"interrupted project leaves an unfinished thought");
  check(l3.num("alive26.pendingAt",0)==4000,"unfinished thought is timed");
  boolean spoke=false;
  for(int i=0;i<1200&&!spoke;i++){
   u+=500;c.update(u,true,true,true,false,false,false,true,0f,false,false,70);
   if(c.captionAt>0&&c.caption(u).equals(pending))spoke=true;
  }
  check(spoke,"unfinished thought is shared once things settle");

  // Coming back after a while: he mentions something he actually finished.
  LifeEngine l5=life();ArtificialLife e=new ArtificialLife(l5,0);
  long v=0;for(int i=0;i<10;i++){v+=500;e.update(v,true,true,true,false,false,false,true,0f,false,false,70);}
  e.beginAction(23,1000,wall(2026,Calendar.DECEMBER,21,11,0));
  e.observeAction(1500,true);l5.put("completed",1);e.observeAction(4000,false);
  check("read a few more pages".equals(l5.memory.getProperty("alive26.did","")),"finished action is remembered");
  for(int i=0;i<490;i++){v+=500;e.update(v,true,false,false,false,false,false,true,0f,false,false,70);}
  v+=500;e.update(v,true,true,true,false,false,false,true,0f,false,false,70);
  String back=e.caption(v);
  check(back.isEmpty(),"return is quiet: "+back);
  for(int i=0;i<3;i++){v+=500;e.update(v,true,true,true,false,false,false,true,0f,false,false,70);}
  check(e.helloAt>=v-1000,"return sets a silent eye-wave hello after stable recognition");
  check(l5.num("alive26.didTold",-1)!=l5.num("alive26.didAt",0),"return does not tell the activity");

  // The current need sets the tone, reaches the daily mood while fresh, and fades when stale.
  LifeEngine l4=life();ArtificialLife d=new ArtificialLife(l4,0);
  d.update(1000,true,true,true,false,true,false,true,0f,false,false,70);
  check(l4.num("alive26.tone",-1)>=0,"current need publishes a tone for daily mood");
  d.frustration=.9f;d.update(2000,true,true,true,false,true,false,true,0f,false,false,70);
  check(l4.num("alive26.tone",-1)==Personality.GRUMPY,"irritated need maps to grumpy tone");
  Personality p=new Personality(0,new Random(3));
  long pw=wall(2026,Calendar.DECEMBER,21,14,0);
  p.refresh(l4,2300,pw,true,true);
  check(p.mood==Personality.GRUMPY,"fresh need tone reaches daily mood");
  p.refresh(l4,10000,pw+7700,true,true);
  check(p.mood!=Personality.GRUMPY,"old tone does not stick after rest");

  // While the director is acting or speaking, character pantomime waits its turn.
  d.goal=ArtificialLife.PLAY;d.update(3000,true,true,true,false,true,false,true,0f,false,false,70);
  check(l4.num("alive26.holdUntil",0)>3000,"director claims the stage while performing");
  CharacterBeat cb=new CharacterBeat(0,new Random(4));cb.next=0;cb.observe(true,false,3000,true);
  check(!cb.choose(l4,3000,pw+3000,true,Personality.CALM,true),"character bit waits while director performs");
  d.goal=ArtificialLife.COMPANY;d.update(10000,true,true,true,false,false,false,true,0f,false,false,70);
  cb.observe(true,false,10000,true);
  check(cb.choose(l4,10000,pw+10000,true,Personality.CALM,true),"character bit returns after the director is free");
 }

 static int dayOfWeek(long w){Calendar c=Calendar.getInstance();c.setTimeInMillis(w);return c.get(Calendar.DAY_OF_WEEK);}

 static void clockContext(){
  long coffee=0,lunch=0;int dow=Calendar.MONDAY;
  for(int d=1;d<=31&&coffee==0;d++){
   long w=wall(2026,Calendar.DECEMBER,d,8,32);int k=dayOfWeek(w);
   if(DialogueComposer.workday(k)&&DialogueComposer.ritualDay(w,DialogueComposer.COFFEE)&&DialogueComposer.ritualDay(w,DialogueComposer.LUNCH)){coffee=w;lunch=w+(12*60+5-8*60-32)*60000L;dow=k;}
  }
  check(coffee>0,"ritual workday found for the living clock test");
  LifeEngine l=life();
  DialogueComposer.Line coffeeLine=DialogueComposer.timed(l,new Random(3),coffee,8*60+32,dow,Personality.CALM);
  check(coffeeLine!=null&&coffeeLine.category==DialogueComposer.ROUTINE,"coffee window reaches the living mind");
  String cl=coffeeLine.text.toLowerCase();
  check(cl.contains("coffee")||cl.contains("eight"),"coffee remark names the routine: "+coffeeLine.text);
  check(coffeeLine.text.length()<=72&&coffeeLine.text.indexOf('\n')<0,"coffee remark is short and single line");
  check(DialogueComposer.timed(l,new Random(4),coffee+5*60000,8*60+37,dow,Personality.CALM)==null,"routine cooldown holds inside the window");
  DialogueComposer.Line lunchLine=DialogueComposer.timed(l,new Random(5),lunch,12*60+5,dow,Personality.CALM);
  check(lunchLine!=null&&lunchLine.category==DialogueComposer.ROUTINE,"lunch window reaches the living mind");
  String ln=lunchLine.text.toLowerCase();
  check(ln.contains("lunch")||ln.contains("noon")||ln.contains("midday"),"lunch remark names the break: "+lunchLine.text);
  check(DialogueComposer.timed(l,new Random(6),coffee+2*60000,8*60+34,dow,Personality.CALM)==null,"second routine remark waits for its cooldown");
  DialogueComposer.Line fishLine=DialogueComposer.timed(l,new Random(7),coffee+17*60000,8*60+49,dow,Personality.CALM);
  check(fishLine!=null&&fishLine.category==DialogueComposer.FISH,"fish window reaches the living mind");
  String fl=fishLine.text.toLowerCase();
  check(fl.contains("fish")||fl.contains("tank"),"fish remark names the tank: "+fishLine.text);
  check(fishLine.text.length()<=72&&fishLine.text.indexOf('\n')<0,"fish remark is short and single line");
  check(DialogueComposer.timed(l,new Random(8),coffee+5*60000,8*60+37,dow,Personality.CALM)==null,"fish remark also respects its cooldown");
  LifeEngine fresh=life();boolean quietDay=false,weekend=false;
  for(int d=1;d<=31&&!(quietDay&&weekend);d++){
   long w=wall(2026,Calendar.DECEMBER,d,8,32);int k=dayOfWeek(w);
   if(!quietDay&&DialogueComposer.workday(k)&&!DialogueComposer.ritualDay(w,DialogueComposer.COFFEE)){
    check(DialogueComposer.timed(fresh,new Random(9),w,8*60+32,k,Personality.CALM)==null,"ordinary workday does not force a ritual remark");quietDay=true;
   }
   if(!weekend&&k==Calendar.SATURDAY){check(DialogueComposer.timed(fresh,new Random(10),w,8*60+32,k,Personality.CALM)==null,"weekend has no workday ritual remark");weekend=true;}
  }
  check(quietDay&&weekend,"quiet workday and weekend sampled");
  boolean weekendNote=false,plainSaturday=false;
  for(int d=1;d<=31&&!(weekendNote&&plainSaturday);d++){
   long w=wall(2026,Calendar.DECEMBER,d,11,0);if(dayOfWeek(w)!=Calendar.SATURDAY)continue;
   boolean special=((w/86400000L)%4)==0;
   if(special&&!weekendNote){
    DialogueComposer.Line we=DialogueComposer.timed(life(),new Random(12),w,11*60,Calendar.SATURDAY,Personality.CALM);
    check(we!=null&&we.category==DialogueComposer.ROUTINE,"some weekends earn a quiet weekend remark");
    String wl=we.text.toLowerCase();
    check(wl.contains("weekend")||wl.contains("office")||wl.contains("schedule"),"weekend remark fits the day: "+we.text);
    check(DialogueComposer.timed(life(),new Random(13),w,9*60,Calendar.SATURDAY,Personality.CALM)==null,"weekend remark waits for daytime");
    weekendNote=true;
   }else if(!special&&!plainSaturday){
    check(DialogueComposer.timed(life(),new Random(14),w,11*60,Calendar.SATURDAY,Personality.CALM)==null,"ordinary weekend has no forced remark");
    plainSaturday=true;
   }
  }
  check(weekendNote&&plainSaturday,"special and ordinary weekends sampled");
  check(DialogueComposer.timed(fresh,new Random(11),coffee+(10*60-8*60-32)*60000L,10*60,dow,Personality.CALM)==null,"mid-morning work window has no forced remark");
  // The default living controller now uses the contextual clock in its own quiet voice.
  LifeEngine live=life();ArtificialLife director=new ArtificialLife(live,0);
  long t=0,start=coffee-60000;int lines=0;String heard="";
  for(int i=0;i<700;i++){
   t+=500;director.clock(start+t);
   director.update(t,true,true,true,false,false,false,true,0f,false,false,70);
   if(director.captionAt==t&&!director.caption(t).isEmpty()){String c=director.caption(t);lines++;if(heard.isEmpty())heard=c;}
  }
  String hl=heard.toLowerCase();
  check(hl.contains("coffee")||hl.contains("eight"),"living mind notices the coffee window: "+heard);
  check(heard.length()<=72,"living ritual remark stays short");
  long at=live.num("v26.at.routine",0);
  check(at>=start&&at<=start+150000,"ritual remark is tied to the real clock");
  check(live.num("v26.lines",0)==1,"composer cooldown limits the ritual to one remark in the window");
  check(lines>=2,"living mind keeps thinking after the ritual remark ("+lines+" in 350 s)");
 }

 static void rebootAndStage(){
  LifeEngine saved=life();
  saved.put("alive26.holdUntil",900000000L);saved.put("alive26.beatUntil",900000000L);
  saved.memory.setProperty("alive26.pending","I will get back to nonsense when things settle.");saved.put("alive26.pendingAt",900000000L);
  ArtificialLife rebooted=new ArtificialLife(saved,1000);
  check(saved.num("alive26.holdUntil",0)==0&&saved.num("alive26.beatUntil",0)==0,"stage holds from an earlier boot are cleared");
  check(rebooted.goal==ArtificialLife.COMPANY,"a reboot starts calm");
  rebooted.goalAge=10000;rebooted.innerVoice(1000);
  check(saved.memory.getProperty("alive26.pending","").isEmpty(),"an unfinished thought from an earlier boot is dropped");
  long w=wall(2026,Calendar.DECEMBER,21,10,0);
  LifeEngine stale=life();stale.put("alive26.holdUntil",900000000L);
  CharacterBeat cb=new CharacterBeat(0,new Random(4));cb.next=0;cb.observe(true,false,1000,true);
  check(cb.choose(stale,1000,w,true,Personality.CALM,true),"a stale hold does not block a character moment");
  check(stale.num("alive26.beatUntil",0)>1000,"a character moment claims its stage");
  ArtificialLife d=new ArtificialLife(stale,1000);d.nextRemark=0;d.goalAge=20000;
  d.update(1500,true,true,true,false,false,false,true,0f,false,false,70);
  check(d.captionAt<0&&d.beatActive(1500),"director keeps quiet while a character moment owns the stage");
  d.update(26000,true,true,true,false,false,false,true,0f,false,false,120);
  check(d.captionAt==26000&&d.caption(26000).length()<=72,"director returns once the character moment ends");
  LifeEngine spoken=life();spoken.put("alive26.holdUntil",38500);
  CharacterBeat late=new CharacterBeat(0,new Random(6));late.next=0;late.observe(true,false,26001,true);
  check(!late.choose(spoken,26001,wall(2026,Calendar.DECEMBER,21,10,1),true,Personality.CALM,true),"director speech still blocks a character moment");
  stale.put("alive26.beatUntil",900000000L);
  check(!d.beatActive(26001),"a stale character stage is ignored");
  LifeEngine held=life();held.put("alive26.holdUntil",9000);
  CharacterBeat blocked=new CharacterBeat(0,new Random(5));blocked.next=0;blocked.observe(true,false,1000,true);
  check(!blocked.choose(held,1000,w,true,Personality.CALM,true),"a live director hold still blocks a character moment");
  LifeEngine fl=life();CharacterBeat fb=new CharacterBeat(0,new Random(7));fb.next=0;fb.observe(true,false,1000,true);
  check(fb.choose(fl,1000,w,true,Personality.CALM,true)&&fl.num("alive26.beatUntil",0)>1000,"character moment claims its stage");
  fb.finish(fl,2000,true);
  check(fl.num("alive26.beatUntil",0)==0,"finishing a character moment releases its stage");
  LifeEngine nl=life();ArtificialLife n=new ArtificialLife(nl,0);
  n.update(1000,true,true,true,false,false,false,true,0f,false,false,70);
  n.nightRest();n.nextRemark=0;long wake=10*3600000L;
  n.update(wake,true,true,true,false,false,false,true,0f,false,false,70);
  check(n.returnGap==0&&!n.caption(wake).startsWith("You were away."),"overnight wake does not reuse yesterday as a short absence");
 }

 static void recall(){
  LifeEngine l=life();ArtificialLife a=new ArtificialLife(l,0);
  long t=0;for(int i=0;i<10;i++){t+=500;a.update(t,true,true,true,false,false,false,true,0f,false,false,70);}
  a.beginAction(23,1000,wall(2026,Calendar.DECEMBER,21,11,0));
  a.observeAction(1500,true);l.put("completed",1);a.observeAction(4000,false);
  check("read a few more pages".equals(l.memory.getProperty("alive26.did","")),"completed activity saved for recall");
  a.nextRemark=0;a.goalAge=10000;boolean heard=false;String line="";
  for(int i=0;i<20&&!heard;i++){
   t+=500;a.update(t,true,true,true,false,false,false,true,0f,false,false,70);
   if(a.captionAt==t){String c=a.caption(t);if(c.contains("read a few more pages")){heard=true;line=c;}}
  }
  check(heard,"the living mind recalls its own finished activity: "+line);
  check(line.equals("Earlier I read a few more pages.")||line.equals("I read a few more pages earlier."),"recalled activity sounds natural: "+line);
  check(l.num("alive26.didTold",-1)==l.num("alive26.didAt",0),"recalled activity is marked as told");
  int again=0;
  for(int i=0;i<1200;i++){
   t+=500;a.update(t,true,true,true,false,false,false,true,0f,false,false,70);
   if(a.captionAt==t&&a.caption(t).contains("read a few more pages"))again++;
  }
  check(again==0,"the same finished activity is not recalled twice");
  LifeEngine saved=new LifeEngine(0,new Random(5),l.save());
  ArtificialLife after=new ArtificialLife(saved,0);after.goalAge=10000;after.nextRemark=0;
  boolean repeated=false;int resumed=0;long u=0;
  for(int i=0;i<600;i++){
   u+=500;after.update(u,true,true,true,false,false,false,true,0f,false,false,70);
   if(after.captionAt==u){String c=after.caption(u);if(c.contains("read a few more pages"))repeated=true;if(!c.isEmpty())resumed++;}
  }
  check(!repeated,"a told activity is not recalled again after restart");
  check(resumed>=1,"inner voice resumes after restart with remembered history");
  LifeEngine back=life();ArtificialLife b=new ArtificialLife(back,0);
  long bt=0;for(int i=0;i<10;i++){bt+=500;b.update(bt,true,true,true,false,false,false,true,0f,false,false,70);}
  b.beginAction(23,1000,wall(2026,Calendar.DECEMBER,21,11,0));
  b.observeAction(1500,true);back.put("completed",1);b.observeAction(4000,false);
  b.pause();bt=240000;
  b.update(bt,true,true,true,false,false,false,true,0f,false,false,70);
  check(b.caption(bt).isEmpty(),"returning after a break is quiet: "+b.caption(bt));
  for(int i=0;i<3;i++){bt+=500;b.update(bt,true,true,true,false,false,false,true,0f,false,false,70);}
  check(b.helloAt>=bt-1000,"returning after a break starts a silent eye wave after stable recognition");
  check(back.num("alive26.didTold",-1)!=back.num("alive26.didAt",0),"return does not mark the activity as told");
  check(back.num("alive26.didTold",-1)!=back.num("alive26.didAt",0),"return memory does not mark the activity as told");
  b.pause();bt=540000;
  b.update(bt,true,true,true,false,false,false,true,0f,false,false,70);
  check(b.caption(bt).isEmpty(),"the next return is quiet too: "+b.caption(bt));
  long wallNow=wall(2026,Calendar.DECEMBER,21,15,0);
  LifeEngine wx=life();wx.memory.setProperty("alive26.did","fed the fish");wx.put("alive26.didAt",100000);wx.put("alive26.didWall",wallNow-5*3600000L);
  ArtificialLife x=new ArtificialLife(wx,200000);x.goalAge=10000;x.clock(wallNow);
  String old=x.innerVoice(200000);
  check(old==null||!old.contains("fed the fish"),"work from hours ago is not recalled as recent after a restart");
  wx.memory.setProperty("alive26.did","fed the fish");wx.put("alive26.didAt",100000);wx.put("alive26.didWall",wallNow-10*60000L);wx.put("alive26.didTold",-1);
  ArtificialLife y=new ArtificialLife(wx,200000);y.goalAge=10000;y.clock(wallNow);
  String recent=y.innerVoice(200000);
  check(recent!=null&&recent.contains("fed the fish"),"work from ten minutes ago is still recalled after a restart");
  LifeEngine lp=life();ArtificialLife p=new ArtificialLife(lp,0);p.goalAge=10000;
  lp.memory.setProperty("alive26.pending","I will get back to nonsense when things settle.");lp.put("alive26.pendingAt",1000);
  String expired=p.innerVoice(1000+25*LifeEngine.MIN);
  check(lp.memory.getProperty("alive26.pending","").isEmpty(),"an expired unfinished thought is dropped");
  check(expired==null||!expired.contains("nonsense"),"an expired unfinished thought is not spoken");
  lp.memory.setProperty("alive26.pending","I will get back to nonsense when things settle.");lp.put("alive26.pendingAt",1000);
  String shown=p.innerVoice(900000);
  check(lp.memory.getProperty("alive26.pending","").isEmpty(),"a fresh unfinished thought is shared once");
  check("I will get back to nonsense when things settle.".equals(shown),"fresh unfinished thought returns in its saved wording");
 }

 static void longDays(){
  LifeEngine life=life();ArtificialLife mind=new ArtificialLife(life,0);
  Personality mood=new Personality(0,new Random(13));
  long base=wall(2026,Calendar.DECEMBER,21,8,0),now=0;String lastDir="";
  int fedRecall=0;long maxGap=0,lastRemarkAt=0;Set<Integer> moods=new HashSet<Integer>();
  for(int day=0;day<2;day++){
   if(day>0){mind.nightRest();life.put("completed",life.num("completed",0));}
   boolean fedAm=false,fedPm=false;int remarks=0,feeds=0,scenes=0,action=0;long actionEnds=0;Set<String> texts=new HashSet<String>();
   for(int sec=0;sec<8*3600;sec++){
    now+=1000;long w=base+day*86400000L+sec*1000L;
    boolean away=(sec>=5400&&sec<5700)||(sec>=9000&&sec<9300);
    boolean known=!away&&sec%300!=298&&sec%300!=299;
    mind.clock(w);mood.refresh(life,now,w,known,false);
    if(now>5000)moods.add(mood.mood);


    boolean feedDue=(sec>=3600&&!fedAm)||(sec>=5*3600&&!fedPm);
    boolean occupied=action!=0;
    mind.update(now,!away,known,!away,false,occupied,feedDue,true,day==1&&sec%1800>1740?.6f:0f,false,false,70);
    mind.pose(new EyeAct(),now,1000,!occupied,known);
    if(mind.captionAt==now){
     String c=mind.caption(now);
     if(!c.isEmpty()){
      check(c.length()<=72&&c.indexOf('\n')<0,"long-day remark stays readable");
      check(!c.equals(lastDir),"long-day remark does not repeat back to back");
      remarks++;texts.add(c);lastDir=c;if(c.contains("fed the fish"))fedRecall++;
      if(lastRemarkAt>0)maxGap=Math.max(maxGap,now-lastRemarkAt);lastRemarkAt=now;
     }
    }
    if(action!=0&&now>=actionEnds){
     if(action!=ArtificialLife.FEED&&action!=ArtificialLife.VISIT)life.put("completed",life.num("completed",0)+1);
     mind.observeAction(now,false);action=0;
    }
    if(action==0){
     int req=mind.request(now,w,false,feedDue,true);
     if(req!=0){
      if(req==ArtificialLife.FEED){feeds++;if(sec<10000)fedAm=true;else fedPm=true;}
      mind.beginAction(req,now,w);mind.observeAction(now,true);action=req;actionEnds=now+24000;scenes++;
      if(req==ArtificialLife.FEED){life.put("aquarium.feedCount",life.num("aquarium.feedCount",0)+1);life.put("aquarium.lastFeed",w);}
     }
    }


   }
   check(remarks>=100&&remarks<=300,"day "+day+" keeps a calm, living cadence ("+remarks+" remarks)");
   check(texts.size()>=30,"day "+day+" uses varied wording ("+texts.size()+")");
   check(scenes>=3,"day "+day+" balances company with real scenes ("+scenes+" scenes)");
   check(feeds==2,"day "+day+" completes both fish meals ("+feeds+")");
  }
  check(life.num("aquarium.feedCount",0)>=4,"feeding repeats across the two days");
  check(fedRecall>=2,"finished feeding is recalled later");
  check(maxGap<15*LifeEngine.MIN,"there is no long dead silence while the owner is around");
  check(moods.size()>=3,"need tone colours the daily mood across the day ("+moods+")");
  check(life.memory.getProperty("alive26.did","").length()>0,"real activity is remembered at the end of the run");
  check(life.num("v26.lines",0)>0,"workday rituals appear across the two days");
 }

static void quirkAndTemper(){
LifeEngine l=life();ArtificialLife d=new ArtificialLife(l,0);
long w=wall(2026,Calendar.DECEMBER,21,10,0);d.clock(w);
d.update(1000,true,true,true,false,false,false,true,0f,false,false,70);
int bit=d.bit;long day=SurpriseEngine.day(w);
check(bit>=0&&bit<ArtificialLife.BITS.length,"living mind picks a daily fixation");
check(l.num("alive26.bit",-1)==bit&&l.num("alive26.bitDay",-1)==day,"daily fixation is stored for the day");
LifeEngine l2=life();ArtificialLife d2=new ArtificialLife(l2,0);d2.clock(w+3600000L);
d2.update(1000,true,true,true,false,false,false,true,0f,false,false,70);
check(d2.bit==bit,"same day keeps the same fixation after restart");
ArtificialLife d3=new ArtificialLife(life(),0);boolean changed=false;
for(int k=1;k<=4&&!changed;k++){
long next=w+k*86400000L;d3.clock(next);
d3.update(1000+k*1000L,true,true,true,false,false,false,true,0f,false,false,70);
if(d3.bit!=bit)changed=true;}
check(changed,"a new day brings a new fixation");
Set<String> all=new HashSet<>();
for(int b=0;b<ArtificialLife.BITS.length;b++){
check(ArtificialLife.BIT_NAMES[b].length()>0,"fixation "+b+" has a name");
check(ArtificialLife.BITS[b].length==3,"fixation "+b+" has three thoughts");
for(String s:ArtificialLife.BITS[b]){check(s.length()<=72&&s.indexOf((char)10)<0,"fixation line is short: "+s);check(all.add(s),"fixation lines are distinct: "+s);}}
ArtificialLife q=new ArtificialLife(life(),0);q.goal=ArtificialLife.COMPANY;q.goalAge=20000;
boolean bitHeard=false,snarkHeard=false;
for(int i=0;i<400;i++){
String line=q.innerVoice(10000+i*1000L);if(line==null)continue;
for(String s:ArtificialLife.BITS[q.bit])if(s.equals(line))bitHeard=true;
for(String s:ArtificialLife.SNARK_DRY)if(s.equals(line))snarkHeard=true;
for(String s:ArtificialLife.SNARK_SOUR)if(s.equals(line))snarkHeard=true;
for(String s:ArtificialLife.SNARK_WARM)if(s.equals(line))snarkHeard=true;}
check(bitHeard,"daily fixation shows up in his quiet thoughts");
check(snarkHeard,"dry snark shows up in his quiet thoughts");
ArtificialLife t=new ArtificialLife(life(),0);
t.frustration=.8f;t.noise=.9f;t.temper=.55f;
for(int i=1;i<=300;i++)t.update(i*1000L,true,true,true,false,false,false,true,1f,false,false,70);
float sour=t.temper;
ArtificialLife h=new ArtificialLife(life(),0);
h.bit=0;h.bitDay=0;h.frustration=0;h.noise=0;h.warmth=.9f;h.connection=.9f;h.play=.5f;h.fatigue=.1f;h.temper=.5f;
for(int i=1;i<=600;i++)h.update(i*1000L,true,true,false,false,false,false,true,0f,false,false,70);
float sunny=h.temper;
check(sour<.42f,"noise and irritation sour his temper ("+sour+")");
check(sunny>.58f,"warmth and calm sweeten his temper ("+sunny+")");
check(sour<sunny,"temper moves with how the day treats him");
h.frustration=.34f;h.goal=ArtificialLife.COMPANY;h.temper=.2f;
check(h.tone()==Personality.GRUMPY,"a sour temper turns mild irritation grumpy");
check(h.surfaceMood()==CompanionState.WARY,"a sour temper shows as wary");
h.frustration=.55f;h.temper=.6f;
check(h.surfaceMood()==CompanionState.ANNOYED,"irritation still shows as annoyed");
h.frustration=0;h.goal=ArtificialLife.PLAY;
check(h.tone()==1,"a playful need keeps the playful tone");
}
 static void realWorld(){
  // V26.5: loud sounds, waves and pokes get an immediate, visible reply.
  LifeEngine lw=life();ArtificialLife w=new ArtificialLife(lw,0);
  long t=0;for(int i=0;i<10;i++){t+=500;w.update(t,true,true,true,false,false,false,true,0f,false,false,70);}
  w.signal(ArtificialLife.WAVE,t);
  boolean waveSaid=false;String waveLine="";
  for(int i=0;i<8&&!waveSaid;i++){t+=250;w.update(t,true,true,true,false,false,false,true,0f,false,false,70);String c=w.caption(t);if(!c.isEmpty()){waveSaid=true;waveLine=c;}}
  check(waveSaid&&waveLine.length()<=72&&waveLine.indexOf((char)10)<0,"wave gets an immediate readable reply");
  boolean inWave=false;for(String s:ArtificialLife.WAVE_LINES)if(s.equals(waveLine))inWave=true;
  check(inWave,"wave reply comes from the wave pool: "+waveLine);
  LifeEngine ln=life();ArtificialLife n=new ArtificialLife(ln,0);t=0;
  for(int i=0;i<10;i++){t+=500;n.update(t,true,true,true,false,false,false,true,0f,false,false,70);}
  n.signal(ArtificialLife.NOISE,t);
  boolean noiseSaid=false;String noiseLine="";
  for(int i=0;i<8&&!noiseSaid;i++){t+=250;n.update(t,true,true,true,false,false,false,true,0f,false,false,70);String c=n.caption(t);if(!c.isEmpty()){noiseSaid=true;noiseLine=c;}}
  check(noiseSaid&&noiseLine.length()<=72,"loud sound gets an immediate readable reply");
  boolean inNoise=false;for(String s:ArtificialLife.NOISE_LINES)if(s.equals(noiseLine))inNoise=true;
  check(inNoise,"sound reply comes from the noise pool: "+noiseLine);
  LifeEngine lp=life();ArtificialLife p=new ArtificialLife(lp,0);t=0;
  for(int i=0;i<10;i++){t+=500;p.update(t,true,true,true,false,false,false,true,0f,false,false,70);}
  p.signal(ArtificialLife.POKE,t);
  boolean pokeSaid=false;String pokeLine="";
  for(int i=0;i<8&&!pokeSaid;i++){t+=250;p.update(t,true,true,true,false,false,false,true,0f,false,false,70);String c=p.caption(t);if(!c.isEmpty()){pokeSaid=true;pokeLine=c;}}
  check(pokeSaid&&pokeLine.length()<=72,"poke gets an immediate readable retort");
  boolean inPoke=pokeLine.equals("Personal space. A fascinating concept.");
  for(String s:ArtificialLife.POKE_RETORTS)if(s.equals(pokeLine))inPoke=true;
  check(inPoke,"poke retort comes from the poke pool: "+pokeLine);
  // New flavour pools are short, single-line and distinct.
  Set<String> pool=new HashSet<String>();
  String[][] pools={ArtificialLife.WAVE_LINES,ArtificialLife.NOISE_LINES,ArtificialLife.POKE_RETORTS,ArtificialLife.WEIRD_THOUGHTS,ArtificialLife.SELF_LINES};
  for(String[] arr:pools)for(String s:arr){check(s.length()<=72&&s.indexOf((char)10)<0,"flavour line stays readable: "+s);for(String other:pool)check(!s.equals(other),"flavour lines are distinct: "+s);pool.add(s);}
  // Most quiet thoughts now carry snark, oddity or a daily fixation instead of filler.
  ArtificialLife q=new ArtificialLife(life(),0);q.goal=ArtificialLife.COMPANY;q.goalAge=20000;
  int quirky=0,total=0;
  for(int i=0;i<300;i++){
   String line=q.innerVoice(10000+i*1000L);if(line==null)continue;total++;
   boolean hit=false;
   for(String s:ArtificialLife.BITS[q.bit])if(s.equals(line))hit=true;
   for(String s:ArtificialLife.WEIRD_THOUGHTS)if(s.equals(line))hit=true;
   for(String s:ArtificialLife.SELF_LINES)if(s.equals(line))hit=true;
   for(String s:ArtificialLife.SNARK_DRY)if(s.equals(line))hit=true;
   for(String s:ArtificialLife.SNARK_SOUR)if(s.equals(line))hit=true;
   for(String s:ArtificialLife.SNARK_WARM)if(s.equals(line))hit=true;
   if(hit)quirky++;
  }
  check(total>=250&&quirky*100>=total*55,"most quiet thoughts carry snark, oddity or a fixation ("+quirky+"/"+total+")");
  // Scheduled odd tics appear in the body language and stay bounded.
  LifeEngine lt=life();ArtificialLife d=new ArtificialLife(lt,0);long u=0;
  for(int i=0;i<240;i++){u+=500;d.update(u,true,true,true,false,false,false,true,0f,false,false,70);EyeAct eye=new EyeAct();d.pose(eye,u,500,true,true);check(d.depth>=.13f&&d.depth<=1.2f&&eye.left>0&&eye.right>0&&Float.isFinite(eye.dx)&&Float.isFinite(eye.dy),"odd tics stay bounded");}
  check(d.ticAt>0,"living mind schedules small odd tics");
  // More sensitive sound detector: quick calibration, sharp sounds and repeated knocks.
  SoundPattern sp=new SoundPattern();
  for(long k=0;k<=3000;k+=200)check(sp.sample(.008,k)==0,"shorter calibration stays silent");
  check(sp.sample(.09,3200)==1,"short sharp sound is noticed sooner");
  check(sp.sample(.09,3400)==0,"steady loud sound is not repeated");
  SoundPattern knocks=new SoundPattern();
  for(long k=0;k<=3000;k+=200)knocks.sample(.008,k);
  check(knocks.sample(.03,3200)==0,"first knock is a pulse");
  knocks.sample(.008,3400);
  check(knocks.sample(.03,3600)==0,"second knock is a pulse");
  knocks.sample(.008,3800);
  check(knocks.sample(.03,4000)==2,"three quick knocks are noticed as a pattern");
 }

 static boolean inPool(String[] pool,String s){for(String x:pool)if(x.equals(s))return true;return false;}
 static void aliveMore(){
  String[][] fresh={ArtificialLife.ARRIVE_LINES,ArtificialLife.LEAVE_LINES,ArtificialLife.KNOCK_LINES,ArtificialLife.RHYTHM_LINES,ArtificialLife.LATE_LINES,ArtificialLife.MONDAY_LINES,ArtificialLife.HABIT_LINES,ArtificialLife.SETUP_LINES,ArtificialLife.PAYOFF_LINES,ArtificialLife.PROJECT_MUTTER_LINES,ArtificialLife.FISH_WHISPER,ArtificialLife.UNFINISHED_LINES};
  Set<String> seen=new HashSet<String>();
  for(String[] arr:fresh){check(arr.length>=4,"V26.6 pool has enough lines");for(String s:arr){check(s.length()<=72&&s.indexOf((char)10)<0,"V26.6 line is short: "+s);check(seen.add(s),"V26.6 lines are distinct: "+s);}}
  check(ArtificialLife.PAYOFF_LINES.length==ArtificialLife.SETUP_LINES.length,"setup and payoff counts match");
  LifeEngine l=life();ArtificialLife a=new ArtificialLife(l,0);a.cameraUp=true;long t=0;t=500;a.update(t,true,true,true,false,false,false,true,0f,false,false,70);t=1000;a.update(t,true,false,false,false,false,false,true,0f,false,false,70);t=1500;a.update(t,true,true,true,false,false,false,true,0f,false,false,70);check(a.returnGap==0&&a.event!=ArtificialLife.RETURN,"brief miss is not a return");
  for(int i=0;i<44;i++){t+=500;a.update(t,true,true,true,false,false,false,true,0f,false,false,70);}
  String leave="";for(int i=0;i<300&&leave.isEmpty();i++){t+=500;a.update(t,true,false,false,false,false,false,true,0f,false,false,70);String c=a.caption(t);if(inPool(ArtificialLife.LEAVE_LINES,c))leave=c;}
  check(leave.isEmpty()&&a.missAt>0,"departure is remembered quietly: "+leave);
  t+=185000;String arrive="";long helloSeen=-1;for(int i=0;i<20;i++){t+=500;a.update(t,true,true,true,false,false,false,true,0f,false,false,70);String c=a.caption(t);if(inPool(ArtificialLife.ARRIVE_LINES,c))arrive=c;if(a.helloAt>0)helloSeen=a.helloAt;}
  check(arrive.isEmpty()&&helloSeen>200000,"return is quiet and starts an eye-wave hello: "+arrive);
  ArtificialLife b=new ArtificialLife(life(),0);Calendar cal=Calendar.getInstance();cal.set(2026,Calendar.JANUARY,5,12,5,0);cal.set(Calendar.MILLISECOND,0);b.clock(cal.getTimeInMillis());b.signal(ArtificialLife.WAVE,1000);b.signal(ArtificialLife.POKE,2000);b.signal(ArtificialLife.NOISE,3000);String cb=b.callbackVoice(4000);check(cb!=null&&cb.length()<=72&&(cb.contains("wav")||cb.contains("Wav")||cb.contains("pok")||cb.contains("Pok")||cb.contains("loud")||cb.contains("noise")),"action callback recalls the day: "+cb);
  ArtificialLife p=new ArtificialLife(life(),0);p.nextSetupAt=0;p.nextRemark=0;long u=0;String setup="",pay="";long setupAt=0,payAt=0;
  for(int i=0;i<120&&setup.isEmpty();i++){u+=500;p.nextRemark=0;p.captionAt=-1;p.update(u,true,true,true,false,false,false,true,0f,false,false,70);String c=p.caption(u);if(inPool(ArtificialLife.SETUP_LINES,c)){setup=c;setupAt=u;}}
  for(int i=0;i<140&&pay.isEmpty();i++){u+=500;p.update(u,true,true,true,false,false,false,true,0f,false,false,70);String c=p.caption(u);if(inPool(ArtificialLife.PAYOFF_LINES,c)){pay=c;payAt=u;}}
  check(!setup.isEmpty()&&!pay.isEmpty(),"two-part saying sets up and pays off");check(payAt>setupAt&&payAt-setupAt>=15000&&payAt-setupAt<=60000,"payoff arrives later ("+(payAt-setupAt)+" ms)");
  ArtificialLife f=new ArtificialLife(life(),0);long v=0;for(int i=0;i<130&&f.fixAt<=0;i++){v+=1000;f.update(v,true,true,true,false,false,false,true,0f,false,false,70);}
  check(f.fixAt>0,"daily fixation fires");EyeAct fe=new EyeAct();f.pose(fe,v,500,true,true);check(Float.isFinite(fe.dx)&&Float.isFinite(fe.dy)&&fe.left>0&&fe.right>0&&f.depth>=.10f&&f.depth<=1.25f,"fixation pose is bounded");
  ArtificialLife k=new ArtificialLife(life(),0);check(k.soundPattern(3,1000),"third knock becomes a pattern");String kl="";for(int i=0;i<20&&kl.isEmpty();i++){long n=1000+i*300;k.update(n,true,true,true,false,false,false,true,0f,false,false,70);String c=k.caption(n);if(inPool(ArtificialLife.KNOCK_LINES,c))kl=c;}check(!kl.isEmpty()&&k.knockAt>0,"knocks get a reply: "+kl);
  ArtificialLife r=new ArtificialLife(life(),0);r.temper=.85f;r.frustration=.1f;check(r.soundPattern(2,1000),"clap rhythm is recognized");String rl="";for(int i=0;i<20&&rl.isEmpty();i++){long n=1000+i*200;r.update(n,true,true,true,false,false,false,true,0f,false,false,70);String c=r.caption(n);if(inPool(ArtificialLife.RHYTHM_LINES,c))rl=c;}check(!rl.isEmpty()&&r.rhythmAt>0,"clap rhythm gets a blinking reply: "+rl);
  ArtificialLife c1=new ArtificialLife(life(),0);Calendar late=Calendar.getInstance();late.set(2026,Calendar.JANUARY,5,23,30,0);c1.clock(late.getTimeInMillis());String ctx=null;for(int i=0;i<200&&ctx==null;i++){String s=c1.contextVoice(1000);if(s!=null){check(inPool(ArtificialLife.LATE_LINES,s),"late-night line comes from late pool: "+s);ctx=s;}}check(ctx!=null,"late-night context can speak");
  ArtificialLife c2=new ArtificialLife(life(),0);c2.clock(cal.getTimeInMillis());String mc=null;for(int i=0;i<400&&mc==null;i++){String s=c2.contextVoice(1000);if(s!=null){check(inPool(ArtificialLife.MONDAY_LINES,s),"Monday line comes from Monday pool: "+s);mc=s;}}check(mc!=null,"Monday context can speak");
  ArtificialLife m=new ArtificialLife(life(),0);long wall=cal.getTimeInMillis();m.beginAction(23,0,wall);m.update(12000,true,true,true,false,true,false,true,0f,false,false,70);String pm=m.caption(12000);check(inPool(ArtificialLife.PROJECT_MUTTER_LINES,pm),"project mutter appears while busy: "+pm);
  ArtificialLife fsh=new ArtificialLife(life(),0);fsh.update(1000,true,true,true,false,false,false,true,0f,false,false,70);String fw=null;for(int i=0;i<200&&fw==null;i++)fw=fsh.fishVoice(1000);check(fw!=null&&inPool(ArtificialLife.FISH_WHISPER,fw)&&fsh.fishViewAt>0,"fish distract him: "+fw);
  ArtificialLife unf=new ArtificialLife(life(),0);unf.beginAction(23,0,wall);unf.observeAction(2000,false);String uw=null;for(int i=0;i<200&&uw==null;i++)uw=unf.unfinishedVoice(2000+5*60000L);check(uw!=null&&inPool(ArtificialLife.UNFINISHED_LINES,uw),"unfinished project returns to mind: "+uw);
  ArtificialLife md=new ArtificialLife(life(),0);md.temper=.08f;md.frustration=.75f;EyeAct e1=new EyeAct();md.pose(e1,1000,500,true,true);check(Float.isFinite(e1.dx)&&Float.isFinite(e1.dy)&&e1.left>0&&e1.right>0&&md.depth>=.10f&&md.depth<=1.25f,"annoyed body language is bounded");md.temper=.90f;md.frustration=0f;md.warmth=.8f;EyeAct e2=new EyeAct();md.pose(e2,2000,500,true,true);check(Float.isFinite(e2.dx)&&Float.isFinite(e2.dy)&&e2.left>0&&e2.right>0,"warm body language is bounded");
 }
 static void enduringPersonality(){
  LifeEngine l=life();ArtificialLife a=new ArtificialLife(l,0);long base=wall(2026,Calendar.DECEMBER,21,7,0),t=0;while(ArtificialLife.morningForDay(l.localDay(base))!=ArtificialLife.WEARY)base+=86400000L;
  for(int i=0;i<180;i++){t+=1000;a.clock(base+t);a.update(t,true,true,true,false,false,false,true,0,true,false,70);}
  check(a.affect==ArtificialLife.WEARY&&a.surfaceMood()!=CompanionState.ANNOYED&&a.yawnAt>=0,"morning mood is tired, not angry, and lasts minutes with owner present");
  a.save();ArtificialLife restored=new ArtificialLife(new LifeEngine(0,new Random(9),l.save()),0);
  check(restored.affect==a.affect&&Math.abs(restored.morningResidue-a.morningResidue)<.002,"mood and morning inertia survive reinstall-compatible state");
  Set<Integer> affects=new HashSet<Integer>();int changes=0,visits=0,feeds=0,props=0,play=0,previous=a.affect;boolean am=false,pm=false;long actionEnd=0;int action=0;
  for(int i=180;i<9*3600;i++){t+=1000;long wall=base+t;a.clock(wall);boolean owner=i%420<405;
   boolean feeding=t>=2*3600000L&&!am||t>=6*3600000L&&!pm;
   float pressure=i%2700>=2520?.65f:0;
   if(action!=0&&t>=actionEnd){a.observeAction(t,false);action=0;}
   a.update(t,true,owner,owner,false,action!=0,feeding,true,pressure,i<3600,false,70);
   a.pose(new EyeAct(),t,1000,action==0,owner);
   if(a.affect!=previous){changes++;previous=a.affect;}affects.add(a.affect);
   if(a.laughAt==t)play++;
   if(action==0){int request=a.request(t,wall,false,feeding,true);if(request!=0){
    if(request==ArtificialLife.FEED){feeds++;if(t<6*3600000L)am=true;else pm=true;}else if(request==ArtificialLife.VISIT)visits++;else props++;
    a.beginAction(request,t,wall);a.observeAction(t,true);action=request;actionEnd=t+21000;
   }}
  }
  check(affects.size()>=4&&changes>4&&changes<350,"multiple persistent affective states, not a rapid playlist: "+affects+", "+changes);
  check(feeds==2&&visits>=1&&visits<=9&&props==0&&play>=4,"care, no default props, meaningful eye-only play: "+feeds+"/"+visits+"/"+props+"/"+play);
  l.put("aquarium.family.timeline",AquariumFamily.TIMELINE);l.put("aquarium.family.days",33);a.goal=ArtificialLife.COMPANY;a.tankOn=true;
  check(a.familyThought().contains("Two little angelfish")&&a.familyThought()==null,"real family milestones mentioned once");
  for(int i=0;i<36;i++)a.rememberSaid("line "+i);
  check(a.saidRecently("line 0")&&a.saidRecently("line 35"),"longer persistent anti-repetition memory");
  System.out.println("PASS 9-hour companion simulation: "+affects.size()+" moods, "+changes+" affect transitions, "+a.count+" intentions, "+visits+" casual visits, "+feeds+" meals, "+play+" eye-play moments, "+props+" props");
 }
 static void refinement(){
  LifeEngine l=life();ArtificialLife a=new ArtificialLife(l,0);
  long w=wall(2026,Calendar.DECEMBER,21,7,0);while(ArtificialLife.morningForDay(l.localDay(w))!=ArtificialLife.WEARY)w+=86400000L;a.clock(w);
  a.update(1000,true,true,true,false,false,false,true,0,true,false,70);
  check(a.ownerLiftAt<0,"owner eye lift requires stable detection");float before=a.morningResidue;
  a.signal(ArtificialLife.WAVE,2000);float after=a.morningResidue;
  check(after<before&&after>.55f,"one wave softens but does not erase morning mood");
  a.signal(ArtificialLife.WAVE,2500);check(after==a.morningResidue,"rapid repeat does not reset mood");
  a.signal(ArtificialLife.TOUCH,48000);check(a.morningResidue<after&&a.morningResidue>0,"later contact gradually softens mood");
  a.update(2000,true,true,true,false,false,false,true,0,true,false,70);check(a.ownerLiftAt==2000,"stable owner acknowledged once");
  long first=a.ownerLiftAt;
  for(long t=2250;t<65000;t+=250){boolean known=t%3000<2500;a.update(t,true,known,known,false,false,false,true,0,true,false,70);}
  check(a.ownerLiftAt==first,"tracking flicker does not replay owner greeting");
  for(long t=65000;t<=97000;t+=250)a.update(t,true,false,false,false,false,false,true,0,true,false,70);
  for(long t=97250;t<=98500;t+=250)a.update(t,true,true,true,false,false,false,true,0,true,false,70);
  check(a.ownerLiftAt>97000,"a genuine return can be acknowledged");
  a.save();ArtificialLife restored=new ArtificialLife(new LifeEngine(0,new Random(9),l.save()),0);check(Math.abs(restored.morningResidue-a.morningResidue)<.002f,"gentle mood progress persisted");
  System.out.println("PASS gradual morning mood and stable owner return without tracking-flicker replay");
 }
 public static void main(String[] args){
  dialogue();workdayRhythm();repetition();migration();cameraAndEyes();innerVoice();clockContext();rebootAndStage();recall();longDays();quirkAndTemper();realWorld();aliveMore();enduringPersonality();refinement();
  System.out.println("PASS "+checks+" V26 companion checks");
 }
}
