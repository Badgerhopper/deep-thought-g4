package com.deepthought.g4;
import java.util.*;
final class SurpriseEngine {
 static final int[] IDS={101,102,103,104,105};
 final Random random;long next,ownerSince=-1;int last=-1;
 SurpriseEngine(long now,Random random){this.random=random;next=now+(8+random.nextInt(9))*LifeEngine.MIN;}
 static long day(long wall){Calendar c=Calendar.getInstance();c.setTimeInMillis(wall);return c.get(Calendar.YEAR)*1000L+c.get(Calendar.DAY_OF_YEAR);}
 boolean unlocked(LifeEngine life,int id){
  long minutes=life.num("ownerMinutes",0),days=life.num("sharedDays",0),completed=life.num("completed",0);
  if(id==101)return completed>=2;
  if(id==102)return completed>=8&&life.play>.40;
  if(id==103)return days>=2||minutes>=90;
  if(id==104)return (days>=3||minutes>=240)&&life.play>.45;
  if(id==105)return days>=5||minutes>=480;
  return false;
 }
 int choose(LifeEngine life,long now,long wall,boolean busy,boolean owner){
  if(!owner){ownerSince=-1;return 0;}if(ownerSince<0)ownerSince=now;
  if(busy||now<next||now-ownerSince<3000)return 0;
  next=now+LifeEngine.MIN;
  long date=day(wall);if(life.num("surprise.day",-1)!=date){life.put("surprise.day",date);life.put("surprise.today",0);}
  if(life.num("surprise.today",0)>=3)return 0;
  long lastAny=life.num("surprise.last",0);if(lastAny>0&&wall>=lastAny&&wall-lastAny<20*LifeEngine.MIN)return 0;
  if(life.lastMajor>0&&wall>=life.lastMajor&&wall-life.lastMajor<3*LifeEngine.MIN)return 0;
  double total=0;for(int id:IDS)if(eligible(life,id,wall))total+=life.behaviorWeight(id);
  if(total==0)return 0;
  double roll=random.nextDouble()*total;int selected=0;
  for(int id:IDS)if(eligible(life,id,wall)){roll-=life.behaviorWeight(id);if(roll<0){selected=id;break;}}
  if(selected==0)return 0;
  last=selected;life.put("surprise.used."+selected,wall);life.put("surprise.last",wall);life.put("surprise.today",life.num("surprise.today",0)+1);life.lastMajor=wall;
  next=now+(20+random.nextInt(26))*LifeEngine.MIN;life.reason="An occasional shared-play moment";
  return selected;
 }
 boolean eligible(LifeEngine life,int id,long wall){
  long used=life.num("surprise.used."+id,0);
  return unlocked(life,id)&&id!=last&&(used==0||wall<used||wall-used>=6*60*LifeEngine.MIN);
 }
 void completed(LifeEngine life,int id,long wall){life.put("surprise.completed",life.num("surprise.completed",0)+1);life.put("completed",life.num("completed",0)+1);life.remember("A little shared play",wall);}
}
