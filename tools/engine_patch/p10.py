rep(''' static final String[] UNFINISHED_LINES={
  "I still owe that project some attention.",
  "That unfinished project is still in my head.",
  "I should return to that project. Eventually.",
  "That project is not going to finish itself.",
};
''',''' static final String[] UNFINISHED_LINES={
  "I still owe that project some attention.",
  "That unfinished project is still in my head.",
  "I should return to that project. Eventually.",
  "That project is not going to finish itself.",
};
 static final String[] INVITE_LINES={
  "Come look at this. It is worth your time.",
  "Take a small break. I have an idea.",
  "Watch this. It will be brief.",
  "Stay a moment. I have a thought.",
  "Care to join me? Bring no work.",
  "Do you have a minute? I have a plan."};
''')
rep('''syncActionDay(now);String[] c=new String[7];int n=0;''','''syncActionDay(now);String[] c=new String[10];int n=0;''')
rep('''  if(pokesToday>0&&noisesToday>0)c[n++]="Pokes and bangs. Someone is in a mood.";
  if(n==0)return null;''','''  if(pokesToday>0&&noisesToday>0)c[n++]="Pokes and bangs. Someone is in a mood.";
  long cueAge=lastCueAt>0?now-lastCueAt:-1;
  if(cueAge>8000&&cueAge<30*LifeEngine.MIN){
   if(lastCue==CUP)c[n++]="That cup earlier. A fine idea, I thought.";
   else if(lastCue==PHONE)c[n++]="Your phone had your attention. I noticed.";
   else if(lastCue==LIGHT)c[n++]="The light changed earlier. I am still adjusting.";
  }
  if(n==0)return null;''')
