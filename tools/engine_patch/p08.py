rep('''  if(goal==CREATE&&!optionalHobbies)utilities[CREATE]=-2;
  // No rotation bag, random mood, or independent per-animation timer. Persistence''','''  if(goal==CREATE&&!optionalHobbies)utilities[CREATE]=-2;
  // V28: hold a chosen aim, finish unfinished work, and rest after real completion.
  String unfinished=life.memory.getProperty("alive26.unfinished","");long unfinishedAt=life.num("alive26.unfinishedAt",0);
  boolean unfinishedFresh=!unfinished.isEmpty()&&unfinishedAt>0&&now>=unfinishedAt&&now-unfinishedAt<45*LifeEngine.MIN;
  if(unfinishedFresh&&optionalHobbies)utilities[CREATE]+=.10f*tf(curiosity);
  if(goalAge>=12000&&utilities[goal]>-.5f&&!(goal==PLAY&&phase>=3)&&!(goal==REST&&goalAge>52000)&&!(goal==EXPLORE&&goalAge>26000))utilities[goal]+=.04f+.04f*calm;
  if(createDoneAt>=0&&now>=createDoneAt&&now-createDoneAt<8*LifeEngine.MIN)utilities[CREATE]-=.45f*(1-(now-createDoneAt)/(8f*LifeEngine.MIN));
  // No rotation bag, random mood, or independent per-animation timer. Persistence''')
