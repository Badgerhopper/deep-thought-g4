S['new']+=r''' static void voice(){
  Set<String> pool=new HashSet<String>();
  for(String s:ArtificialLife.INVITE_LINES){check(s.length()<=72&&s.indexOf((char)10)<0,"invite line stays short: "+s);check(pool.add(s),"invite lines are distinct");}
  ArtificialLife a=core(.5f,.5f,.5f,.5f);a.known=true;a.social=true;a.owner=true;a.goal=ArtificialLife.COMPANY;a.goalAge=20000;a.play=.85f;a.frustration=0;a.fatigue=.2f;
  boolean invited=false;for(int i=0;i<400&&!invited;i++){String s=a.innerVoice(10000+i*1000L);if(s!=null)for(String x:ArtificialLife.INVITE_LINES)if(x.equals(s))invited=true;}
  check(invited,"a bonded playful mind invites company");
  ArtificialLife b=new ArtificialLife(life(),0);long w=wall(21,10,0);b.clock(w);b.signal(ArtificialLife.CUP,1000);
  String cb=b.callbackVoice(20000);check(cb!=null&&cb.contains("cup")&&cb.length()<=72,"a recent noticed event becomes a later callback: "+cb);
  ArtificialLife quiet=core(.5f,.5f,.5f,.5f), busy=core(.5f,.5f,.5f,.5f);
  for(ArtificialLife e:new ArtificialLife[]{quiet,busy}){e.goalAge=20000;e.known=true;e.nextSetupAt=900000;e.goal=ArtificialLife.COMPANY;e.life.memory.setProperty("alive26.pending","I will get back to nonsense when things settle.");e.life.put("alive26.pendingAt",15000);}
  quiet.focus=.4f;busy.focus=.9f;long now=20000;
  quiet.maybeRemark(now,true,false);busy.maybeRemark(now,true,false);
  long qg=quiet.nextRemark-now,bg=busy.nextRemark-now;
  check(qg>0&&bg>qg+20000,"deep focus lowers chatter ("+qg+" vs "+bg+")");
  check(!quiet.caption(now).isEmpty()&&!busy.caption(now).isEmpty(),"both minds still share a grounded thought");
 }
'''
