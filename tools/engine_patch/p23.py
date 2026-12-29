rep('''frustration=clamp(frustration+.12f*tf(calm));noise=clamp(noise+.14f*res(calm));''','''frustration=clamp(frustration+.12f*res(calm));noise=clamp(noise+.14f*res(calm));''')
rep('''frustration=clamp(frustration+(.15f+.14f*(float)(1-life.patience))*tf(calm));warmth''','''frustration=clamp(frustration+(.15f+.14f*(float)(1-life.patience))*res(calm));warmth''')
