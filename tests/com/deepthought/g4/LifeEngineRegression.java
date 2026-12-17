package com.deepthought.g4;
import java.util.Random;
public final class LifeEngineRegression {
 static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 public static void main(String[] args){
  EyeAct eyes=new EyeAct();
  for(int id=19;id<=27;id++){
   for(int frame=0;frame<=3000;frame++){
    eyes.hobby(id,frame/40f);
    check(!Float.isNaN(eyes.dx)&&!Float.isInfinite(eyes.dy),"finite choreography");
    check(eyes.left>.1f&&eyes.right>.1f&&eyes.scale>.5f,"eye geometry");
   }
   eyes.hobby(id,75);
   check(Math.abs(eyes.dx)<.0001&&Math.abs(eyes.dy)<.0001&&Math.abs(eyes.left-1)<.0001,"recovery");
  }
  System.out.println("PASS nine hobby choreographies at 40 fps");
  long wall=1800000000000L;
  LifeEngine corrupt=new LifeEngine(0,new Random(1),"play=9000\npatience=-100\ncuriosity=2000\nfamiliar=-20\n");
  check(corrupt.play==1&&corrupt.patience==0&&corrupt.curiosity==1&&corrupt.familiarity==0,"trait bounds");
  for(int level:new int[]{0,70,100}){
   LifeEngine e=new LifeEngine(0,new Random(123+level),"");
   e.level=level;
   int hobbies=0,major=0;long lastMajor=-1;
   for(long now=0;now<365L*24*60*60000;now+=15000){
    int id=e.choose(now,wall+now,false,true);
    if(id>0){
     if(id<19){if(lastMajor>=0)check(now-lastMajor>=15*60000L,"major cooldown");lastMajor=now;major++;}
     else hobbies++;
     e.complete(id,wall+now);
    }
    if(now%(8*60*60000L)==0){
     String saved=e.save();
     LifeEngine restored=new LifeEngine(now,new Random(42),saved);
     check(restored.books==e.books&&restored.builds==e.builds&&restored.painting==e.painting,"project persistence");
     check(restored.memory.getProperty("completed", "0").equals(e.memory.getProperty("completed","0")),"memory persistence");
    }
   }
   check(hobbies>100&&major>100,"scheduler starvation");
   check(e.curiosity>=0&&e.curiosity<=1,"year trait bounds");
   e.next=0;check(e.choose(99999999999L,wall,true,true)==0,"busy interruption");
   System.out.println("PASS level="+level+" year hobbies="+hobbies+" major="+major);
  }
 }
}
