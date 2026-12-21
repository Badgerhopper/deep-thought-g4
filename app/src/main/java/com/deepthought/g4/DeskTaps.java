package com.deepthought.g4;
/** Short, irregular acoustic impulses. A keyboard-like cadence, never proof of typing or work. */
final class DeskTaps {
 final long[] taps=new long[10];int count;long highAt=-1,lastTap=-1000,lastEvent=-90000,lastWindow=-1;float peak;double quietFloor=-1;long detectedAt=-1;int detections;volatile String status="Calibrating";
 void clear(String why){count=0;highAt=-1;peak=0;lastWindow=-1;quietFloor=-1;status=why;}
 boolean window(double rms,double maximum,long now,double noise,boolean allowed){
  if(!allowed){clear("Own audio or calibration excluded");return false;}
  if(Double.isNaN(rms)||Double.isInfinite(rms)||rms<0||maximum<0)return false;
  if(lastWindow>=0&&(now<=lastWindow||now-lastWindow>100)){count=0;highAt=-1;}lastWindow=now;
  // Estimate the floor from short windows: the broad sound baseline includes the keys themselves.
  if(quietFloor<0)quietFloor=Math.max(.0005,Math.min(noise,rms));
  double floor=Math.max(.0005,quietFloor);
  boolean above=rms>Math.max(.0025,floor*2.2)&&maximum>Math.max(.012,floor*4);
  quietFloor+=(Math.max(.0005,rms)-quietFloor)*(rms<quietFloor?.2:.002);
  if(above){if(highAt<0){highAt=now;peak=0;}peak=Math.max(peak,(float)maximum);return false;}
  if(highAt<0)return false;long duration=now-highAt;highAt=-1;
  if(duration<5||duration>45||peak>.65f||now-lastTap<60)return false;
  if(now-lastTap>650)count=0;lastTap=now;if(count==taps.length){System.arraycopy(taps,1,taps,0,taps.length-1);count--;}taps[count++]=now;
  status="Short tapping impulses: "+count;
  if(count<6||now-taps[0]<600||now-taps[0]>3000||now-lastEvent<90000)return false;
  long min=10000,max=0;for(int i=1;i<count;i++){long gap=taps[i]-taps[i-1];min=Math.min(min,gap);max=Math.max(max,gap);}
  if(max-min<40)return false;lastEvent=detectedAt=now;detections++;count=0;status="Keyboard-like tapping (heuristic)";return true;
 }
 boolean samples(short[] data,int length,long end,double noise,boolean allowed){
  if(!allowed){clear("Own audio or calibration excluded");return false;}if(count==0&&highAt<0)status=detectedAt>=0?"Last keyboard-like pattern "+Math.max(0,(end-detectedAt)/1000)+" s ago; detections "+detections:"Listening for short tapping impulses";boolean event=false;
  for(int from=0;from+40<=length;from+=40){double power=0,max=0;for(int i=from;i<from+40;i++){double x=data[i]/32768.;power+=x*x;max=Math.max(max,Math.abs(x));}
   long stamp=end-(length-from-40)*1000L/8000;event|=window(Math.sqrt(power/40),max,stamp,noise,true);
  }return event;
 }
}
