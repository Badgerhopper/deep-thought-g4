from lib import edit
P='tests/com/deepthought/g4/V26CompanionRegression.java'
OLD=r''' public static void main(String[] args){
  dialogue();workdayRhythm();repetition();migration();cameraAndEyes();innerVoice();clockContext();rebootAndStage();recall();longDays();quirkAndTemper();realWorld();
  System.out.println("PASS "+checks+" V26 companion checks");'''
NEW=r''' static boolean inPool(String[] pool,String s){for(String x:pool)if(x.equals(s))return true;return false;}
 static void aliveMore(){
  String[][] fresh={ArtificialLife.ARRIVE_LINES,ArtificialLife.LEAVE_LINES,ArtificialLife.KNOCK_LINES,ArtificialLife.RHYTHM_LINES,ArtificialLife.LATE_LINES,ArtificialLife.MONDAY_LINES,ArtificialLife.HABIT_LINES,ArtificialLife.SETUP_LINES,ArtificialLife.PAYOFF_LINES,ArtificialLife.PROJECT_MUTTER_LINES,ArtificialLife.FISH_WHISPER,ArtificialLife.UNFINISHED_LINES};
  Set<String> seen=new HashSet<String>();
  for(String[] arr:fresh){check(arr.length>=4,"V26.6 pool has enough lines");for(String s:arr){check(s.length()<=72&&s.indexOf((char)10)<0,"V26.6 line is short: "+s);check(seen.add(s),"V26.6 lines are distinct: "+s);}}
  check(ArtificialLife.PAYOFF_LINES.length==ArtificialLife.SETUP_LINES.length,"setup and payoff counts match");
  LifeEngine l=life();ArtificialLife a=new ArtificialLife(l,0);a.cameraUp=true;long t=0;
  for(int i=0;i<44;i++){t+=500;a.update(t,true,true,true,false,false,false,true,0f,false,false,70);}
  String leave="";for(int i=0;i<70&&leave.isEmpty();i++){t+=500;a.update(t,true,false,false,false,false,false,true,0f,false,false,70);String c=a.caption(t);if(inPool(ArtificialLife.LEAVE_LINES,c))leave=c;}
  check(!leave.isEmpty(),"departure gets a line: "+leave);
  t+=45000;String arrive="";for(int i=0;i<20&&arrive.isEmpty();i++){t+=500;a.update(t,true,true,true,false,false,false,true,0f,false,0,70);String c=a.caption(t);if(inPool(ArtificialLife.ARRIVE_LINES,c))arrive=c;}
  check(!arrive.isEmpty(),"return gets a line: "+arrive);
  ArtificialLife b=new ArtificialLife(life(),0);Calendar cal=Calendar.getInstance();cal.set(2026,Calendar.JANUARY,5,12,5,0);cal.set(Calendar.MILLISECOND,0);b.clock(cal.getTimeInMillis());b.signal(ArtificialLife.WAVE,1000);b.signal(ArtificialLife.POKE,2000);b.signal(ArtificialLife.NOISE,3000);String cb=b.callbackVoice(4000);check(cb!=null&&cb.length()<=72&&(cb.contains("wav")||cb.contains("Wav")||cb.contains("pok")||cb.contains("Pok")||cb.contains("loud")||cb.contains("noise")),"action callback recalls the day: "+cb);
  ArtificialLife p=new ArtificialLife(life(),0);p.nextSetupAt=0;p.nextRemark=0;long u=0;String setup="",pay="";long setupAt=0,payAt=0;
  for(int i=0;i<120&&setup.isEmpty();i++){u+=500;p.nextRemark=0;p.captionAt=-1;p.update(u,true,true,true,false,false,false,true,0f,false,0,70);String c=p.caption(u);if(inPool(ArtificialLife.SETUP_LINES,c)){setup=c;setupAt=u;}}
  for(int i=0;i<140&&pay.isEmpty();i++){u+=500;p.update(u,true,true,true,false,false,false,true,0f,false,0,70);String c=p.caption(u);if(inPool(ArtificialLife.PAYOFF_LINES,c)){pay=c;payAt=u;}}
  check(!setup.isEmpty()&&!pay.isEmpty(),"two-part saying sets up and pays off");check(payAt>setupAt&&payAt-setupAt>=15000&&payAt-setupAt<=60000,"payoff arrives later ("+(payAt-setupAt)+" ms)");
  ArtificialLife f=new ArtificialLife(life(),0);long v=0;for(int i=0;i<130&&f.fixAt<=0;i++){v+=1000;f.update(v,true,true,true,false,false,false,true,0f,false,0,70);}
  check(f.fixAt>0,"daily fixation fires");EyeAct fe=new EyeAct();f.pose(fe,v,500,true,true);check(Float.isFinite(fe.dx)&&Float.isFinite(fe.dy)&&fe.left>0&&fe.right>0&&f.depth>=.10f&&f.depth<=1.25f,"fixation pose is bounded");
  ArtificialLife k=new ArtificialLife(life(),0);check(k.soundPattern(3,1000),"third knock becomes a pattern");String kl="";for(int i=0;i<20&&kl.isEmpty();i++){long n=1000+i*300;k.update(n,true,true,true,false,false,false,true,0f,false,0,70);String c=k.caption(n);if(inPool(ArtificialLife.KNOCK_LINES,c))kl=c;}check(!kl.isEmpty()&&k.knockAt>0,"knocks get a reply: "+kl);
  ArtificialLife r=new ArtificialLife(life(),0);r.temper=.85f;r.frustration=.1f;check(r.soundPattern(2,1000),"clap rhythm is recognized");String rl="";for(int i=0;i<20&&rl.isEmpty();i++){long n=1000+i*200;r.update(n,true,true,true,false,false,false,true,0f,false,0,70);String c=r.caption(n);if(inPool(ArtificialLife.RHYTHM_LINES,c))rl=c;}check(!rl.isEmpty()&&r.rhythmAt>0,"clap rhythm gets a blinking reply: "+rl);
  ArtificialLife c1=new ArtificialLife(life(),0);Calendar late=Calendar.getInstance();late.set(2026,Calendar.JANUARY,5,23,30,0);c1.clock(late.getTimeInMillis());String ctx=null;for(int i=0;i<200&&ctx==null;i++){String s=c1.contextVoice(1000);if(s!=null){check(inPool(ArtificialLife.LATE_LINES,s),"late-night line comes from late pool: "+s);ctx=s;}}check(ctx!=null,"late-night context can speak");
  ArtificialLife c2=new ArtificialLife(life(),0);c2.clock(cal.getTimeInMillis());String mc=null;for(int i=0;i<400&&mc==null;i++){String s=c2.contextVoice(1000);if(s!=null){check(inPool(ArtificialLife.MONDAY_LINES,s),"Monday line comes from Monday pool: "+s);mc=s;}}check(mc!=null,"Monday context can speak");
  ArtificialLife m=new ArtificialLife(life(),0);long wall=cal.getTimeInMillis();m.beginAction(23,0,wall);m.update(12000,true,true,true,false,true,false,true,0f,false,0,70);String pm=m.caption(12000);check(inPool(ArtificialLife.PROJECT_MUTTER_LINES,pm),"project mutter appears while busy: "+pm);
  ArtificialLife fsh=new ArtificialLife(life(),0);fsh.update(0,true,true,true,false,false,false,true,0f,false,0,70);String fw=null;for(int i=0;i<200&&fw==null;i++)fw=fsh.fishVoice(1000);check(fw!=null&&inPool(ArtificialLife.FISH_WHISPER,fw)&&fsh.fishViewAt>0,"fish distract him: "+fw);
  ArtificialLife unf=new ArtificialLife(life(),0);unf.beginAction(23,0,wall);unf.observeAction(2000,false);String uw=null;for(int i=0;i<200&&uw==null;i++)uw=unf.unfinishedVoice(2000+5*60000L);check(uw!=null&&inPool(ArtificialLife.UNFINISHED_LINES,uw),"unfinished project returns to mind: "+uw);
  ArtificialLife md=new ArtificialLife(life(),0);md.temper=.08f;md.frustration=.75f;EyeAct e1=new EyeAct();md.pose(e1,1000,500,true,true);check(Float.isFinite(e1.dx)&&Float.isFinite(e1.dy)&&e1.left>0&&e1.right>0&&md.depth>=.10f&&md.depth<=1.25f,"annoyed body language is bounded");md.temper=.90f;md.frustration=0f;md.warmth=.8f;EyeAct e2=new EyeAct();md.pose(e2,2000,500,true,true);check(Float.isFinite(e2.dx)&&Float.isFinite(e2.dy)&&e2.left>0&&e2.right>0,"warm body language is bounded");
 }
 public static void main(String[] args){
  dialogue();workdayRhythm();repetition();migration();cameraAndEyes();innerVoice();clockContext();rebootAndStage();recall();longDays();quirkAndTemper();realWorld();aliveMore();
  System.out.println("PASS "+checks+" V26 companion checks");'''
def run():
 edit(P,[(OLD,NEW)])
