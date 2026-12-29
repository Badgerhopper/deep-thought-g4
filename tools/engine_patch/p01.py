rep(''' float temper;int bit=-1;long bitDay=-1;java.util.Random quirk=new java.util.Random(1);
''',''' float temper;int bit=-1;long bitDay=-1;java.util.Random quirk=new java.util.Random(1);
 // V28 personality core: lasting traits, slow bond, unfinished work.
 float curiosity=-1,sociability=-1,playfulness=-1,calm=-1,bond;
 long traitDay=-1,createDoneAt=-1,lastCueAt=-1;int unfinishedId=-1,lastCue;int tGentle,tRough,tCare,tWork,tPlay;boolean traitsReady;
''')
rep('''lastPokeWall=life.num("alive26.pokeWall",0);lastNoiseWall=life.num("alive26.noiseWall",0);
 }''','''lastPokeWall=life.num("alive26.pokeWall",0);lastNoiseWall=life.num("alive26.noiseWall",0);
  curiosity=load27("curiosity",-1);sociability=load27("sociability",-1);playfulness=load27("playfulness",-1);calm=load27("calm",-1);bond=load27("bond",(float)life.familiarity);traitDay=life.num("alive27.traitDay",-1);unfinishedId=(int)life.num("alive26.unfinishedId",-1);createDoneAt=life.num("alive27.createDoneAt",-1);
  traitsReady=curiosity>=0&&sociability>=0&&playfulness>=0&&calm>=0;
 }''')
