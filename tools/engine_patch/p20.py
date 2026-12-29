rep('''  int best=0;double high=-1;
  for(int id=23;id<=27;id+=4){''','''  if(unfinishedId>=23&&unfinishedId<=27&&unfinishedId%4==3){long uold=life.num("alive24.used."+unfinishedId,0);if(!(uold>0&&wall-uold<12*LifeEngine.MIN))return unfinishedId;}
  int best=0;double high=-1;
  for(int id=23;id<=27;id+=4){''')
