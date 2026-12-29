S['new']+=r''' static void bonding(){
  ArtificialLife b=core(.5f,.5f,.5f,.5f);long w=wall(21,9,0);b.clock(w);float start=b.bond;
  for(int i=0;i<3;i++){b.beginAction(ArtificialLife.FEED,1000+i,w);b.observeAction(1500+i,true);b.life.put("aquarium.feedCount",b.life.num("aquarium.feedCount",0)+1);b.life.put("aquarium.lastFeed",w);b.observeAction(2600+i,false);}
  check(b.bond>start+.02f&&b.bond-start<.10f,"feeding builds a slow bond ("+start+" -> "+b.bond+")");
  ArtificialLife warm=core(.5f,.5f,.5f,.5f), cold=core(.5f,.5f,.5f,.5f);
  warm.bond=.8f;cold.bond=0f;for(ArtificialLife e:new ArtificialLife[]{warm,cold}){e.play=.6f;e.boredom=.5f;e.goal=ArtificialLife.COMPANY;e.goalAge=30000;e.playAfter=0;e.fatigue=.2f;e.frustration=.05f;}
  social(warm,20000);social(cold,20000);
  check(warm.utilities[ArtificialLife.PLAY]>cold.utilities[ArtificialLife.PLAY]+.05f,"bond raises the wish to play together");
  ArtificialLife d=core(.5f,.5f,.5f,.5f);d.clock(w);tick(d,1000,true,false);
  float c0=d.curiosity,s0=d.sociability,p0=d.playfulness,k0=d.calm,b0=d.bond;
  d.tGentle=4;d.tCare=1;d.tRough=0;d.tWork=1;d.tPlay=0;
  d.clock(w+86400000L);tick(d,86401000,true,false);
  check(d.curiosity>c0&&d.curiosity-c0<=.02f,"one good day shifts curiosity a little");
  check(d.sociability>s0&&d.sociability-s0<=.02f,"one good day shifts sociability a little");
  check(d.calm>k0&&d.calm-k0<=.02f,"one calm day shifts calm a little");
  check(d.playfulness<=p0+.001f,"a day without play does not inflate playfulness");
  check(d.bond>b0&&d.bond-b0<=.02f,"bonding stays slow");
  check(d.tGentle==0,"daily experience resets");
  for(int day=1;day<=120;day++){d.tRough=99;d.tGentle=0;d.tCare=0;d.tWork=0;d.tPlay=0;d.clock(w+86400000L*(day+1));tick(d,86401000L*(day+1),true,false);}
  check(d.calm>=.2f&&d.calm<=.8f&&d.sociability>=.2f&&d.sociability<=.8f&&d.curiosity>=.2f&&d.curiosity<=.8f&&d.playfulness>=.2f&&d.playfulness<=.8f,"traits stay inside steady bounds");
  check(d.calm<k0-.05f,"rough days slowly teach a calmer mind to withdraw");
  d.save();ArtificialLife r=new ArtificialLife(new LifeEngine(0,new Random(6),d.life.save()),0);
  check(Math.abs(r.calm-d.calm)<.002f&&Math.abs(r.bond-d.bond)<.002f,"trait and bond drift survive restart");
 }
 public static void main(String[] args){seeded();appraisal();commitment();voice();bonding();System.out.println("PASS personality core "+checks+" checks");}
}
'''
