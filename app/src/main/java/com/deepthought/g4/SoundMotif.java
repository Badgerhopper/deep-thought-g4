package com.deepthought.g4;
/** Small mono PCM motifs, synthesized away from the UI thread at 16 kHz. */
final class SoundMotif {
 static final int RATE=16000;
 static short[] samples(int kind){
  int n=kind==5?1280:kind==6?1600:kind==4?5600:kind==1?4800:3200;short[] pcm=new short[n];double phase=0;
  for(int i=0;i<n;i++){double t=i/(double)RATE,u=i/(double)n;
   double base=kind==1?420+140*Math.sin(u*Math.PI*3):kind==2?350+320*u:kind==3?680-370*u:kind==4?230-60*u:kind==5?140:480;
   phase+=2*Math.PI*base/RATE;double env=Math.sin(Math.PI*u);env*=env;
   if(kind==5)env=Math.exp(-u*7)*(1-Math.exp(-u*60))*Math.sin(Math.PI*u);
   double pulse=kind==1?.55+.45*Math.sin(t*55):1;pcm[i]=(short)(Math.sin(phase)*env*pulse*9500);
  }return pcm;
 }
}
