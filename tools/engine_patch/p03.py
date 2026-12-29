rep('''static float res(float t){return .70f+.60f*(1-t);}
''','''static float res(float t){return .70f+.60f*(1-t);}
 void learnTraits(long now){
  if(wallClock<=0||!traitsReady)return;long day=SurpriseEngine.day(wallClock);
  if(traitDay<0){traitDay=day;return;}if(day<=traitDay)return;
  float g=tGentle,r=tRough,c=tCare,w=tWork,p=tPlay;
  curiosity=clampTrait(curiosity+.004f*(w+c>0?1:-.25f)+.002f*(c>0?1:0));
  sociability=clampTrait(sociability+.005f*(g>r?1:r>g?-1:0)+.002f*(c>0?1:0));
  playfulness=clampTrait(playfulness+.004f*(p>0?1:-.15f)-.0015f*(r>g?1:0));
  calm=clampTrait(calm+.006f*(r==0?1:g>r?0:-1));
  if(g+c>r)bond=clamp(bond+.003f);else if(r>g+c+1)bond=clamp(bond-.001f);
  tGentle=tRough=tCare=tWork=tPlay=0;traitDay=day;
 }
''')
