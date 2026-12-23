package com.deepthought.g4;
import java.util.Calendar;
/** Local work schedule; elapsed time governs absence/overrides, not wall-clock jumps. */
final class RestRoutine {
 final Calendar clock=Calendar.getInstance();
 long minuteKey=Long.MIN_VALUE,lastPresence=-1,manualUntil=-1;
 int minute,weekday;
 boolean sleeping;
 void touch(long now){manualUntil=now+20*60000L;lastPresence=now;}
 boolean update(long now,long wall,boolean enabled,boolean present,boolean protectedActivity){
  if(lastPresence<0||present)lastPresence=now;
  if(wall/60000!=minuteKey){minuteKey=wall/60000;clock.setTimeInMillis(wall);minute=clock.get(Calendar.HOUR_OF_DAY)*60+clock.get(Calendar.MINUTE);weekday=clock.get(Calendar.DAY_OF_WEEK);}
  boolean workday=weekday>=Calendar.MONDAY&&weekday<=Calendar.FRIDAY;
  boolean work=workday&&minute>=405&&minute<960;
  boolean night=minute<405||minute>=1140;
  sleeping=enabled&&!work&&!protectedActivity&&now>=manualUntil&&(night||now-lastPresence>=20*60000L);
  return sleeping;
 }
}
