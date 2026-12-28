package com.deepthought.g4;
import android.media.AudioRecord;
import android.media.AudioFormat;
import android.media.MediaRecorder;
final class SoundAwareness {
 interface Listener {void sound(int kind);}
 interface Gate {boolean allowed();}
 static final double DISPLAY_GAIN=12.0;
 volatile String tapsStatus="Off";volatile long sampledAt=-1;volatile boolean running;volatile String status="Off";volatile double level,baseline=.008;
 private long nextAttempt;private AudioRecord recorder;private Thread thread;
 void start(Listener listener){start(listener,()->true);}
 synchronized void start(Listener listener,Gate gate){
  if(thread!=null||android.os.SystemClock.uptimeMillis()<nextAttempt)return;nextAttempt=android.os.SystemClock.uptimeMillis()+30000;
  running=true;status="Calibrating";
  thread=new Thread(()->{
   AudioRecord mic=null;
   try{
    int min=AudioRecord.getMinBufferSize(8000,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT);
    if(min<=0)throw new IllegalStateException();
    mic=new AudioRecord(MediaRecorder.AudioSource.MIC,8000,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(min,4096));
    synchronized(this){if(!running)return;recorder=mic;}
    if(mic.getState()!=AudioRecord.STATE_INITIALIZED)throw new IllegalStateException();
    mic.startRecording();short[] samples=new short[1600];SoundPattern detector=new SoundPattern();DeskTaps desk=new DeskTaps();
    while(running){
     int count=mic.read(samples,0,samples.length);if(count<=0)break;
     double power=0;for(int i=0;i<count;i++){double x=samples[i]/32768.;power+=x*x;}
     double raw=Math.sqrt(power/count);
     // V26.7: show the loudest 50 ms slice with gain so claps jump well above the quiet baseline.
     double peak=0;for(int from=0;from+400<=count;from+=400){double slice=0;for(int i=from;i<from+400;i++){double x=samples[i]/32768.;slice+=x*x;}peak=Math.max(peak,Math.sqrt(slice/400));}
     if(peak<=0)peak=raw;
     long now=android.os.SystemClock.uptimeMillis();sampledAt=now;
     boolean allowed=gate.allowed();int event=allowed?detector.sample(peak,now):0;double rawBaseline=detector.baseline;
     boolean taps=desk.samples(samples,count,now,rawBaseline,allowed&&detector.began>=0&&now-detector.began>=3000);tapsStatus=desk.status;
     level=Math.min(1.0,peak*DISPLAY_GAIN);
     baseline=Math.min(1.0,rawBaseline*DISPLAY_GAIN);
     if(taps&&running)listener.sound(3);else if(event!=0&&running)listener.sound(event);
     status=!allowed?"Ignoring own sound":detector.began>=0&&now-detector.began>=3000?"Listening (local levels only)":"Calibrating";
    }
   }catch(Exception ignored){status="Microphone unavailable";}
   finally{
    if(mic!=null){try{mic.stop();}catch(Exception ignored){}mic.release();}
    synchronized(this){recorder=null;thread=null;running=false;tapsStatus="Off";if(!status.equals("Microphone unavailable"))status="Off";}
   }
  },"DeepThought-sound");thread.start();
 }
 synchronized void stop(){running=false;tapsStatus="Off";if(recorder!=null)try{recorder.stop();}catch(Exception ignored){}}
}
