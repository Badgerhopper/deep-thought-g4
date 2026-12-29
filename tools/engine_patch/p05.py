rep(''' void signal(int kind,long now){
  if(kind==NOISE){startleAt=now;frustration=clamp(frustration+.12f);noise=clamp(noise+.14f);lastSound=now;focus=clamp(focus-.12f);lastLoudAt=now;}
  else if(kind==WAVE||kind==TOUCH){if(kind==WAVE)lastWave=now;lastContact=now;lastNotice=now;connection=clamp(connection-.22f);warmth=clamp(warmth+.09f);frustration=clamp(frustration-.08f);play=clamp(play+.10f);}
  else if(kind==POKE){startleAt=now;frustration=clamp(frustration+.15f+.14f*(float)(1-life.patience));warmth=clamp(warmth-.04f);lastContact=now;lastNotice=now;}
  else if(kind==TYPING){boredom=clamp(boredom+.045f);interest=clamp(interest+.025f);}
  else if(kind==CUP||kind==PHONE||kind==LIGHT){interest=clamp(interest+.12f);novelty=clamp(novelty+.1f);lastNotice=now;lastSeenAt=now;}
  else if(kind==RETURN){lastNotice=now;connection=clamp(connection+.16f);warmth=clamp(warmth+.05f);helloAt=now;}''',''' void signal(int kind,long now){
  ensureTraits(now);
  if(kind==NOISE){startleAt=now;frustration=clamp(frustration+.12f*tf(calm));noise=clamp(noise+.14f*res(calm));lastSound=now;focus=clamp(focus-.12f*res(calm));lastLoudAt=now;tRough++;lastCue=kind;lastCueAt=now;}
  else if(kind==WAVE||kind==TOUCH){if(kind==WAVE)lastWave=now;lastContact=now;lastNotice=now;connection=clamp(connection-.22f*tf(sociability));warmth=clamp(warmth+.09f*tf(sociability));frustration=clamp(frustration-.08f*tf(calm));play=clamp(play+.10f*tf(playfulness));bond=clamp(bond+.0015f*tf(sociability));tGentle++;lastCue=kind;lastCueAt=now;}
  else if(kind==POKE){startleAt=now;frustration=clamp(frustration+(.15f+.14f*(float)(1-life.patience))*tf(calm));warmth=clamp(warmth-.04f);lastContact=now;lastNotice=now;tRough++;lastCue=kind;lastCueAt=now;}
  else if(kind==TYPING){boredom=clamp(boredom+.045f*res(playfulness));interest=clamp(interest+.025f*tf(curiosity));}
  else if(kind==CUP||kind==PHONE||kind==LIGHT){interest=clamp(interest+.12f*tf(curiosity));novelty=clamp(novelty+.10f*tf(curiosity));lastNotice=now;lastSeenAt=now;lastCue=kind;lastCueAt=now;}
  else if(kind==RETURN){lastNotice=now;connection=clamp(connection+.16f*tf(sociability));warmth=clamp(warmth+.05f*tf(sociability));helloAt=now;bond=clamp(bond+.003f);tGentle++;lastCue=kind;lastCueAt=now;}''')
