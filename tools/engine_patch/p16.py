S['new']+=r''' static void appraisal(){
  ArtificialLife calm=core(.5f,.5f,.5f,.8f), tense=core(.5f,.5f,.5f,.2f);
  calm.signal(ArtificialLife.NOISE,1000);tense.signal(ArtificialLife.NOISE,1000);
  check(calm.frustration<tense.frustration-.03f,"calm judgement softens noise");
  check(calm.noise<=tense.noise,"calm judgement lowers noise pressure");
  ArtificialLife close=core(.5f,.8f,.5f,.5f), shy=core(.5f,.2f,.5f,.5f);
  close.signal(ArtificialLife.WAVE,1000);shy.signal(ArtificialLife.WAVE,1000);
  check(close.connection<shy.connection-.04f,"sociable mind welcomes contact more");
  check(close.bond>shy.bond,"friendly contact builds bond more");
  ArtificialLife nosy=core(.8f,.5f,.5f,.5f), bland=core(.2f,.5f,.5f,.5f);
  nosy.signal(ArtificialLife.CUP,1000);bland.signal(ArtificialLife.CUP,1000);
  check(nosy.interest>bland.interest+.02f,"curiosity notices changes more");
  ArtificialLife cur=core(.8f,.5f,.5f,.5f), incur=core(.2f,.5f,.5f,.5f);
  for(ArtificialLife e:new ArtificialLife[]{cur,incur}){e.interest=.5f;e.novelty=.5f;e.fatigue=.1f;e.boredom=.4f;e.goal=ArtificialLife.COMPANY;e.goalAge=30000;}
  social(cur,20000);social(incur,20000);
  check(cur.utilities[ArtificialLife.EXPLORE]>incur.utilities[ArtificialLife.EXPLORE]+.02f,"curiosity weights investigation");
  ArtificialLife fun=core(.5f,.5f,.8f,.5f), flat=core(.5f,.5f,.2f,.5f);
  for(ArtificialLife e:new ArtificialLife[]{fun,flat}){e.play=.7f;e.boredom=.5f;e.goal=ArtificialLife.COMPANY;e.goalAge=30000;e.playAfter=0;e.frustration=.05f;e.fatigue=.2f;}
  social(fun,20000);social(flat,20000);
  check(fun.utilities[ArtificialLife.PLAY]>flat.utilities[ArtificialLife.PLAY]+.05f,"playfulness weights play");
  ArtificialLife out=core(.5f,.8f,.5f,.5f), alone=core(.5f,.2f,.5f,.5f);
  for(ArtificialLife e:new ArtificialLife[]{out,alone}){e.goal=ArtificialLife.COMPANY;e.goalAge=30000;}
  social(out,20000);social(alone,20000);
  check(out.utilities[ArtificialLife.COMPANY]>alone.utilities[ArtificialLife.COMPANY]+.03f,"sociability weights company");
  ArtificialLife easy=core(.5f,.5f,.5f,.8f), edgy=core(.5f,.5f,.5f,.2f);
  for(ArtificialLife e:new ArtificialLife[]{easy,edgy}){e.frustration=.5f;e.noise=.5f;e.goal=ArtificialLife.COMPANY;e.goalAge=30000;}
  social(easy,20000);social(edgy,20000);
  check(edgy.utilities[ArtificialLife.WITHDRAW]>easy.utilities[ArtificialLife.WITHDRAW]+.03f,"low calm makes space more tempting");
 }
'''
