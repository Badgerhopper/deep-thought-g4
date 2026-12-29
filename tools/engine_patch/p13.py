rep('''  nextRemark=now+(grounded?(frustration>.40f?120000:190000):120000+life.rng.nextInt(90000));''','''  long gap=grounded?(frustration>.40f?120000:190000):120000+life.rng.nextInt(90000);
  if(focus>.80f)gap=gap*5/4;else if(goal==WITHDRAW)gap=gap*6/5;
  nextRemark=now+gap;''')
