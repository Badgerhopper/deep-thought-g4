rep('''  interest=clamp(interest+dt*(goal==EXPLORE&&!occupied?-.006f:goal==CREATE&&occupied?-.0025f:.0011f*(float)(.7+life.curiosity*.6)));
  boredom=clamp(boredom+dt*(occupied?-.002f:goal==PLAY||goal==EXPLORE?-.004f:goal==REFLECT?-.0006f:.0013f));
  connection=clamp(connection+dt*(social?(goal==COMPANY?-.0016f:.001f):.0007f));
  warmth=approach(warmth,known?.52f+.20f*(float)life.familiarity+.10f*(float)life.play:.45f,dt/240);
  play=clamp(play+dt*(goal==PLAY?0:fatigue>.7f||frustration>.5f?-.0007f:.00085f*(float)(.7+.6*life.play)));
  novelty=clamp(novelty+dt*(goal==EXPLORE?-.006f:.0014f));''','''  interest=clamp(interest+dt*(goal==EXPLORE&&!occupied?-.006f*res(curiosity):goal==CREATE&&occupied?-.0025f:.0011f*tf(curiosity)*(float)(.7+life.curiosity*.6)));
  boredom=clamp(boredom+dt*(occupied?-.002f:goal==PLAY||goal==EXPLORE?-.004f:goal==REFLECT?-.0006f:.0013f*res(playfulness)));
  connection=clamp(connection+dt*(social?(goal==COMPANY?-.0016f:.001f*tf(sociability)):.0007f*tf(sociability)));
  warmth=approach(warmth,known?.52f+.20f*(float)life.familiarity+.10f*(float)life.play+.05f*bond:.45f,dt/240);
  play=clamp(play+dt*(goal==PLAY?0:fatigue>.7f||frustration>.5f?-.0007f:.00085f*tf(playfulness)*(float)(.7+.6*life.play)));
  novelty=clamp(novelty+dt*(goal==EXPLORE?-.006f*res(curiosity):.0014f*tf(curiosity)));''')
rep('''float weather=dailyBias();
temper=approach(temper,clamp(.50f+weather+.30f*(warmth-.5f)+.24f*play-.62f*frustration+.10f*connection-.16f*fatigue),dt/150f);
refreshBit(now);''','''float weather=dailyBias();
float traitTone=.12f*(playfulness-.5f)+.10f*(calm-.5f)+.06f*(sociability-.5f)+.05f*(curiosity-.5f);
temper=approach(temper,clamp(.50f+weather+.30f*(warmth-.5f)+.24f*play-.62f*frustration+.10f*connection-.16f*fatigue+traitTone),dt/150f);
refreshBit(now);ensureTraits(now);learnTraits(now);''')
rep('''  float dt=last<0?0:Math.max(0,Math.min(1000,now-last))/1000f;last=now;tankOn=tankEnabled;
''','''  float dt=last<0?0:Math.max(0,Math.min(1000,now-last))/1000f;last=now;tankOn=tankEnabled;ensureTraits(now);
''')
