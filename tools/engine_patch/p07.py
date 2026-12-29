rep('''  utilities[COMPANY]=social?.20f+.50f*connection+.18f*warmth-.33f*frustration:.14f+.18f*connection;
  utilities[REST]=.09f+.95f*fatigue+(morning?.04f:0)-.22f*noise;
  utilities[EXPLORE]=(.11f+.58f*interest+.25f*novelty+.16f*boredom-.30f*fatigue)*activity;
  utilities[CREATE]=optionalHobbies?(.09f+.60f*projectUrge+.16f*interest+.12f*focus-.28f*fatigue-.34f*frustration)*activity:-2;
  utilities[PLAY]=now>=playAfter?((social||inviteAt>=0&&now-inviteAt<10000)?.06f+.64f*play+.26f*boredom+.10f*connection-.32f*fatigue-.42f*frustration+.34f*(playWaiting/30000f):.03f+.56f*play+.26f*boredom+.08f*connection-.40f*fatigue-.50f*frustration)*activity:-1;
  utilities[CARE]=feedingDue?2.0f:tankEnabled&&now>=careAfter&&tankUrge>.65f?.08f+.80f*tankUrge+.09f*interest:-2;
  utilities[WITHDRAW]=.03f+1.12f*frustration+.18f*noise;
  utilities[REFLECT]=.30f+.16f*focus+.19f*(1-boredom)-.18f*frustration;''','''  utilities[COMPANY]=social?tf(sociability)*(.20f+.50f*connection+.18f*warmth)-.33f*frustration:.14f+.18f*connection*tf(sociability);
  utilities[REST]=.09f+.95f*fatigue+(morning?.04f:0)-.22f*noise;
  utilities[EXPLORE]=(.11f+tf(curiosity)*(.58f*interest+.25f*novelty+.16f*boredom)-.30f*fatigue)*activity;
  utilities[CREATE]=optionalHobbies?(tf(curiosity)*(.09f+.60f*projectUrge+.16f*interest)+.12f*focus*tf(calm)-.28f*fatigue-.34f*frustration)*activity:-2;
  utilities[PLAY]=now>=playAfter?((social||inviteAt>=0&&now-inviteAt<10000)?tf(playfulness)*(.06f+.64f*play+.26f*boredom+.10f*connection)+.08f*bond-.32f*fatigue-.42f*frustration+.34f*(playWaiting/30000f):(.03f+.56f*play+.26f*boredom+.08f*connection)*tf(playfulness)-.40f*fatigue-.50f*frustration)*activity:-1;
  utilities[CARE]=feedingDue?2.0f:tankEnabled&&now>=careAfter&&tankUrge>.65f?.08f+.80f*tankUrge+.09f*interest+.06f*bond:-2;
  utilities[WITHDRAW]=(.03f+1.12f*frustration+.18f*noise)*res(calm);
  utilities[REFLECT]=(.30f+.16f*focus+.19f*(1-boredom))*tf(calm)-.18f*frustration;''')
