S['new']+=r'''package com.deepthought.g4;
import java.util.*;
public class PersonalityCoreRegression {
 static int checks;
 static void check(boolean ok,String m){checks++;if(!ok)throw new AssertionError(m);}
 static LifeEngine life(){return new LifeEngine(0,new Random(11),"");}
 static long wall(int day,int hour,int min){Calendar c=Calendar.getInstance();c.clear();c.set(2026,Calendar.DECEMBER,day,hour,min,0);return c.getTimeInMillis();}
 static ArtificialLife core(float c,float s,float p,float k){ArtificialLife a=new ArtificialLife(life(),0);a.curiosity=c;a.sociability=s;a.playfulness=p;a.calm=k;a.traitsReady=true;return a;}
 static void tick(ArtificialLife a,long t,boolean owner,boolean busy){a.update(t,true,owner,owner,false,busy,false,true,0f,false,false,70);}
 static void social(ArtificialLife a,long t){a.update(t,true,true,true,false,false,false,true,0f,false,false,70);}
 static void seeded(){
  LifeEngine l=life();ArtificialLife a=new ArtificialLife(l,0);long w=wall(21,10,0);a.clock(w);tick(a,1000,true,false);
  check(a.traitsReady&&a.curiosity>=.40f&&a.curiosity<=.60f&&a.sociability>=.40f&&a.sociability<=.60f&&a.playfulness>=.40f&&a.playfulness<=.60f&&a.calm>=.40f&&a.calm<=.60f,"seeded traits are personal but moderate");
  float c=a.curiosity,s=a.sociability;a.save();
  check(l.num("alive27.traitDay",-1)==SurpriseEngine.day(w),"trait day stored");
  ArtificialLife b=new ArtificialLife(new LifeEngine(0,new Random(4),l.save()),0);
  check(b.traitsReady&&Math.abs(b.curiosity-c)<.002f&&Math.abs(b.sociability-s)<.002f,"traits survive restart");
  ArtificialLife d=new ArtificialLife(life(),0);d.clock(wall(22,10,0));tick(d,1000,true,false);
  check(d.curiosity!=a.curiosity||d.sociability!=a.sociability||d.playfulness!=a.playfulness||d.calm!=a.calm,"a fresh install on another day gets its own character");
 }
'''
