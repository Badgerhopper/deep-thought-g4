package com.deepthought.g4;
import java.util.*;
final class LifeEngine {
 static final long MIN=60000L;
 final Random rng; final Properties memory=new Properties();
 long next, lastMajor, lastSample, absence, lastSeen, activeUntil; boolean present; int active, last=-1; int level=70; long nextHobby; String reason="Settling in";
 final long[] used=new long[28];
 double familiarity, play=.5, curiosity=.6, patience=.5;
 int plant, painting, collection, experiments;
 int lastIdleEmotion=-1;int books, builds; long lastRoutineRemark; boolean observedOwner; long ownerSince;
 LifeEngine(long now,Random random,String saved){rng=random;try{memory.load(new java.io.StringReader(saved));}catch(Exception ignored){}next=now+45000;nextHobby=now+3*MIN;lastMajor=num("major",0);familiarity=clamp(num("familiar",0)/1000.);play=clamp(num("play",500)/1000.);curiosity=clamp(num("curiosity",600)/1000.);patience=clamp(num("patience",500)/1000.);plant=(int)num("plant",0);painting=(int)num("painting",0);collection=(int)num("collection",0);experiments=(int)num("experiments",0);books=(int)num("books",0);builds=(int)num("builds",0);for(int i=0;i<used.length;i++)used[i]=num("used"+i,0);}
 long num(String k,long d){try{return Long.parseLong(memory.getProperty(k));}catch(Exception e){return d;}}
 void put(String k,long v){memory.setProperty(k,Long.toString(v));}
 double clamp(double v){return Math.max(0,Math.min(1,v));}
 String routineRemark(long wall,boolean owner){if(!owner){observedOwner=false;ownerSince=0;return null;}if(!observedOwner){observedOwner=true;ownerSince=wall;}if(wall-ownerSince<15000||wall-lastRoutineRemark<60*MIN)return null;Calendar c=Calendar.getInstance();c.setTimeInMillis(wall);String k="routine."+c.get(Calendar.DAY_OF_WEEK)+"."+(c.get(Calendar.HOUR_OF_DAY)*4+c.get(Calendar.MINUTE)/15);if(num(k+".n",0)<24||num(k+".days",0)<4||expected(wall)>.2)return null;lastRoutineRemark=wall;return "You're here at an unusual time.";}
 void observe(long wall,boolean owner){if(wall-lastSample<MIN)return;lastSample=wall;Calendar c=Calendar.getInstance();c.setTimeInMillis(wall);int day=c.get(Calendar.DAY_OF_WEEK),slot=c.get(Calendar.HOUR_OF_DAY)*4+c.get(Calendar.MINUTE)/15;String key="routine."+day+"."+slot;long date=c.get(Calendar.YEAR)*1000L+c.get(Calendar.DAY_OF_YEAR);if(num(key+".day",-1)!=date){put(key+".day",date);put(key+".days",num(key+".days",0)+1);}long n=num(key+".n",0),yes=num(key+".yes",0);if(n>=120){n/=2;yes/=2;}put(key+".n",n+1);put(key+".yes",yes+(owner?1:0));if(owner){put("ownerMinutes",num("ownerMinutes",0)+1);if(num("ownerDay",-1)!=date){put("ownerDay",date);put("sharedDays",num("sharedDays",0)+1);}familiarity=clamp(familiarity+.00012);lastSeen=wall;}present=owner;reflect(c);}
 void reflect(Calendar c){long day=c.get(Calendar.YEAR)*1000L+c.get(Calendar.DAY_OF_YEAR);if(num("reflectionDay",-1)!=day){if(num("reflectionDay",-1)>=0){put("reflections",num("reflections",0)+1);long gentle=Math.max(0,num("gentle",0)-num("priorGentle",0)),pokes=Math.max(0,num("pokes",0)-num("priorPokes",0));
play=clamp(play+((gentle>pokes?.72:pokes>gentle?.38:.52)-play)*.015);
patience=clamp(patience+((gentle>pokes?.75:pokes>gentle?.35:.55)-patience)*.015);
int variety=Long.bitCount(num("dayHobbies",0));curiosity=clamp(curiosity+((.45+Math.min(9,variety)*.04)-curiosity)*.02);put("dayHobbies",0);
memory.setProperty("reflectionNote",gentle>pokes?"Gentle attention made today feel companionable.":pokes>gentle?"Repeated poking called for more personal space.":"A quiet day of independent projects.");}put("priorGentle",num("gentle",0));put("priorPokes",num("pokes",0));put("priorTouches",num("touches",0));put("reflectionDay",day);}}
 String routineSummary(long wall){Calendar c=Calendar.getInstance();c.setTimeInMillis(wall);int day=c.get(Calendar.DAY_OF_WEEK);int first=-1,last=-1;for(int i=0;i<96;i++){String k="routine."+day+"."+i;long n=num(k+".n",0);if(n>=12&&num(k+".days",0)>=3&&num(k+".yes",0)*2>=n){if(first<0)first=i;last=i;}}return first<0?"Still learning this weekday":String.format(java.util.Locale.US,"Typical observed presence: %02d:%02d–%02d:%02d",first/4,first%4*15,last/4,last%4*15);}
 void touch(boolean gentle){put(gentle?"gentle":"pokes",num(gentle?"gentle":"pokes",0)+1);play=clamp(play+((gentle?.75:.35)-play)*.004);patience=clamp(patience+((gentle?.78:.32)-patience)*.003);put("touches",num("touches",0)+1);}
 double expected(long wall){Calendar c=Calendar.getInstance();c.setTimeInMillis(wall);String k="routine."+c.get(Calendar.DAY_OF_WEEK)+"."+(c.get(Calendar.HOUR_OF_DAY)*4+c.get(Calendar.MINUTE)/15);long n=num(k+".n",0);return n<12||num(k+".days",0)<3?.5:(double)num(k+".yes",0)/n;}
 int choose(long now,long wall,boolean busy,boolean owner){if(busy){next=Math.max(next,now+15000);reason="Occupied or recovering";return 0;}if(now<next)return 0;int activity=Math.max(0,Math.min(100,level));next=now+30000+(100-activity)*450L+rng.nextInt(15001);if(rng.nextDouble()<.12){reason="Quiet contemplation";return 0;}boolean major=wall-lastMajor>=Math.max(15,30-Math.max(0,Math.min(100,level))*15/100)*MIN;boolean hobby=now>=nextHobby&&!major;if(!hobby&&!major){reason="Small personality moment";return -1;}ArrayList<Integer> choices=new ArrayList<>();for(int id:hobby?new int[]{19,20,21,22,23,24,25,26,27}:new int[]{1,2,4,5,7,9,10,11,12,13,14,15,16,17,18})if(id!=last&&wall-used[id]>=(hobby?12:60)*MIN)choices.add(id);if(choices.isEmpty()){reason="Waiting for variety";return -1;}int id=hobby?pickHobby(choices):pickBehavior(choices);if(play>.65&&feedbackScore(4)>=0&&choices.contains(4)&&rng.nextDouble()<.3)id=4;last=id;used[id]=wall;if(hobby){nextHobby=now+(3+rng.nextInt(6))*MIN;reason="Independent "+hobbyName(id)+"; preference "+preference(id)+"/100";}else{lastMajor=wall;reason="Spontaneous scene";}next=now+(hobby?120000:90000);active=id;return id;}
 void complete(int id,long wall){if(id<1||id>=used.length)return;if(id==19){long day=wall/86400000L;if(num("plantDay",-1)!=day){plant++;put("plantDay",day);}}if(id==20)painting++;if(id==21)collection++;if(id==22)experiments++;if(id>=25&&id<=27)put("project"+id,num("project"+id,0)+1);if(id==23){books++;if(books%12==0)put("finishedBooks",num("finishedBooks",0)+1);}if(id==24){builds++;if(builds%6==0)put("finishedBuilds",num("finishedBuilds",0)+1);}if(id==20&&painting%8==0)put("finishedPaintings",num("finishedPaintings",0)+1);if(id>=19){put("dayHobbies",num("dayHobbies",0)|(1L<<(id-19)));put("hobbyCount"+id,num("hobbyCount"+id,0)+1);}put("completed",num("completed",0)+1);}
 String save(){put("major",lastMajor);put("familiar",(long)(familiarity*1000));put("play",(long)(play*1000));put("curiosity",(long)(curiosity*1000));put("patience",(long)(patience*1000));put("books",books);put("builds",builds);put("plant",plant);put("painting",painting);put("collection",collection);put("experiments",experiments);for(int i=0;i<used.length;i++)put("used"+i,used[i]);try{java.io.StringWriter w=new java.io.StringWriter();memory.store(w,null);return w.toString();}catch(Exception e){return "";}}

 int preference(int id){return (int)Math.max(0,Math.min(100,num("preference"+id,50)));}
 String hobbyName(int id){String[] names={"gardening","painting","collecting","experiments","reading","building","puzzles","insect watching","stargazing"};return id>=19&&id<=27?names[id-19]:"scene";}
 double hobbyWeight(int id){double affinity=id==22?curiosity:id==26?play:id==19||id==23?patience:.5;return (1+preference(id)/50.0+affinity)*behaviorWeight(id);}
 int pickHobby(java.util.List<Integer> choices){double total=0;for(int id:choices)total+=hobbyWeight(id);double roll=rng.nextDouble()*total;for(int id:choices){roll-=hobbyWeight(id);if(roll<0)return id;}return choices.get(choices.size()-1);}
 String hobbySummary(){int favorite=19;for(int id=20;id<=27;id++)if(preference(id)>preference(favorite))favorite=id;return "Current favorite: "+hobbyName(favorite)+" ("+preference(favorite)+"/100)\n"+memory.getProperty("reflectionNote","Still collecting daily experiences.");}

 int feedbackScore(int id){return (int)Math.max(-8,Math.min(8,num("like."+id,0)));}
 double behaviorWeight(int id){double recent=1;for(int i=0;i<6;i++)if(num("sceneRecent"+i,-1)==id){recent=.22+i*.12;break;}return Math.max(.25,(1+feedbackScore(id)*.12)*recent);}
 int pickBehavior(java.util.List<Integer> choices){double total=0;for(int id:choices)total+=behaviorWeight(id);double roll=rng.nextDouble()*total;for(int id:choices){roll-=behaviorWeight(id);if(roll<0)return id;}return choices.get(choices.size()-1);}
 int idleEmotion(boolean stranger,float irritation){
  if(irritation>.3f)return 83;if(stranger)return 84;
  int[] ids={81,82,85,86,87,94,95,96};double total=0;
  for(int id:ids)if(id!=lastIdleEmotion)total+=emotionWeight(id);
  double roll=rng.nextDouble()*total;for(int id:ids)if(id!=lastIdleEmotion){roll-=emotionWeight(id);if(roll<0){lastIdleEmotion=id;return id;}}return 81;
 }
 double emotionWeight(int id){double affinity=id==94?curiosity:id==95||id==96?play:id==82||id==87?patience:.5;return behaviorWeight(id)*(.5+affinity);}
 void beginBehavior(int id,long wall){if(!validBehavior(id))return;if((id<=27||id>=101)&&num("sceneRecent0",-1)!=id){for(int i=5;i>0;i--)put("sceneRecent"+i,num("sceneRecent"+(i-1),-1));put("sceneRecent0",id);}put("activitySerial",num("activitySerial",0)+1);put("recentBehavior",id);put("recentBehaviorAt",wall);}
 boolean validBehavior(int id){return id>=1&&id<=27||id>=80&&id<=127;}
 boolean feedback(boolean positive,long wall){
  int id=(int)num("recentBehavior",-1);long age=wall-num("recentBehaviorAt",0),serial=num("activitySerial",0);
  if(!validBehavior(id)||age<0||age>10*MIN||serial<=num("feedbackSerial",-1))return false;
  put("feedbackSerial",serial);put("like."+id,Math.max(-8,Math.min(8,feedbackScore(id)+(positive?1:-1))));
  put(positive?"encouraged":"discouraged",num(positive?"encouraged":"discouraged",0)+1);
  if(positive&&(id==10||id>=95))play=clamp(play+(.8-play)*.01);
  remember(positive?"Encouraged a recent activity":"Asked for less of a recent activity",wall);return true;
 }
 void remember(String note,long wall){long n=num("experienceCount",0);memory.setProperty("experience."+(n%12),wall+": "+note);put("experienceCount",n+1);}
 String developmentSummary(){return "Shared observed days: "+num("sharedDays",0)+"; owner minutes: "+num("ownerMinutes",0)+"\nExplicit feedback: "+num("encouraged",0)+" encouraged, "+num("discouraged",0)+" discouraged\nShared-play moments: "+num("surprise.completed",0)+"\nRecent memory: "+memory.getProperty("experience."+Math.max(0,(num("experienceCount",0)-1)%12),"Still collecting experiences");}
}
