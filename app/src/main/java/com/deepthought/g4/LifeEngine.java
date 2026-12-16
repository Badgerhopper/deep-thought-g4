package com.deepthought.g4;
import java.util.*;
final class LifeEngine {
 static final long MIN=60000L;
 final Random rng; final Properties memory=new Properties();
 long next, lastMajor, lastSample, absence, lastSeen, activeUntil; boolean present; int active, last=-1; int level=70; long nextHobby; String reason="Settling in";
 final long[] used=new long[24];
 double familiarity, play=.5, curiosity=.6, patience=.5;
 int plant, painting, collection, experiments;
 LifeEngine(long now,Random random,String saved){rng=random;try{memory.load(new java.io.StringReader(saved));}catch(Exception ignored){}next=now+45000;nextHobby=now+3*MIN;lastMajor=num("major",0);familiarity=num("familiar",0)/1000.;play=num("play",500)/1000.;curiosity=num("curiosity",600)/1000.;patience=num("patience",500)/1000.;plant=(int)num("plant",0);painting=(int)num("painting",0);collection=(int)num("collection",0);experiments=(int)num("experiments",0);for(int i=0;i<used.length;i++)used[i]=num("used"+i,0);}
 long num(String k,long d){try{return Long.parseLong(memory.getProperty(k));}catch(Exception e){return d;}}
 void put(String k,long v){memory.setProperty(k,Long.toString(v));}
 double clamp(double v){return Math.max(0,Math.min(1,v));}
 void observe(long wall,boolean owner){if(wall-lastSample<MIN)return;lastSample=wall;Calendar c=Calendar.getInstance();c.setTimeInMillis(wall);int day=c.get(Calendar.DAY_OF_WEEK),slot=c.get(Calendar.HOUR_OF_DAY)*4+c.get(Calendar.MINUTE)/15;String key="routine."+day+"."+slot;long n=num(key+".n",0),yes=num(key+".yes",0);if(n>=120){n/=2;yes/=2;}put(key+".n",n+1);put(key+".yes",yes+(owner?1:0));if(owner){familiarity=clamp(familiarity+.00012);lastSeen=wall;}present=owner;}
 void touch(boolean gentle){play=clamp(play+(gentle?.003:-.001));patience=clamp(patience+(gentle?.001:-.002));put("touches",num("touches",0)+1);}
 double expected(long wall){Calendar c=Calendar.getInstance();c.setTimeInMillis(wall);String k="routine."+c.get(Calendar.DAY_OF_WEEK)+"."+(c.get(Calendar.HOUR_OF_DAY)*4+c.get(Calendar.MINUTE)/15);long n=num(k+".n",0);return n<12?.5:(double)num(k+".yes",0)/n;}
 int choose(long now,long wall,boolean busy,boolean owner){if(busy){next=Math.max(next,now+15000);reason="Occupied or recovering";return 0;}if(now<next)return 0;next=now+Math.max(30000,150000-level*1200)+rng.nextInt(45000);if(rng.nextDouble()<.12){reason="Quiet contemplation";return 0;}boolean hobby=now>=nextHobby;boolean major=wall-lastMajor>=Math.max(15,45-level/2)*MIN;if(!hobby&&!major){reason="Small personality moment";return -1;}ArrayList<Integer> choices=new ArrayList<>();for(int id:hobby?new int[]{19,20,21,22}:new int[]{1,2,4,5,7,9,10,11,12,13,14,15,16,17,18})if(id!=last&&wall-used[id]>=(hobby?12:60)*MIN)choices.add(id);if(choices.isEmpty()){reason="Waiting for variety";return -1;}int id=choices.get(rng.nextInt(choices.size()));if(hobby&&curiosity>.65&&choices.contains(22)&&rng.nextDouble()<.3)id=22;if(hobby&&patience>.65&&choices.contains(19)&&rng.nextDouble()<.3)id=19;if(play>.65&&choices.contains(4)&&rng.nextDouble()<.3)id=4;last=id;used[id]=wall;if(hobby){nextHobby=now+(4+rng.nextInt(5))*MIN;reason="Independent hobby";}else{lastMajor=wall;reason="Spontaneous scene";}next=now+(hobby?120000:90000);active=id;return id;}
 void complete(int id,long wall){if(id==19){long day=wall/86400000L;if(num("plantDay",-1)!=day){plant++;put("plantDay",day);}}if(id==20)painting++;if(id==21)collection++;if(id==22)experiments++;curiosity=clamp(curiosity+.0005);put("completed",num("completed",0)+1);}
 String save(){put("major",lastMajor);put("familiar",(long)(familiarity*1000));put("play",(long)(play*1000));put("curiosity",(long)(curiosity*1000));put("patience",(long)(patience*1000));put("plant",plant);put("painting",painting);put("collection",collection);put("experiments",experiments);for(int i=0;i<used.length;i++)put("used"+i,used[i]);try{java.io.StringWriter w=new java.io.StringWriter();memory.store(w,null);return w.toString();}catch(Exception e){return "";}}
}
