package com.deepthought.g4;
import android.media.AudioRecord;
import android.media.AudioFormat;
import android.media.MediaRecorder;
final class SoundAwareness {
 interface Listener {void sound(int kind);}
 volatile long sampledAt=-1;volatile boolean running;volatile String status="Off";volatile double level,baseline=.008;
 private long nextAttempt;private AudioRecord recorder;private Thread thread;
 synchronized void start(Listener listener){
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
    mic.startRecording();short[] samples=new short[1600];SoundPattern detector=new SoundPattern();
    while(running){
     int count=mic.read(samples,0,samples.length);if(count<=0)break;
     double power=0;for(int i=0;i<count;i++){double x=samples[i]/32768.;power+=x*x;}
     level=Math.sqrt(power/count);long now=android.os.SystemClock.uptimeMillis();sampledAt=now;
     int event=detector.sample(level,now);baseline=detector.baseline;
     if(event!=0&&running)listener.sound(event);
     status=now-detector.began>=5000?"Listening (local levels only)":"Calibrating";
    }
   }catch(Exception ignored){status="Microphone unavailable";}
   finally{
    if(mic!=null){try{mic.stop();}catch(Exception ignored){}mic.release();}
    synchronized(this){recorder=null;thread=null;running=false;if(!status.equals("Microphone unavailable"))status="Off";}
   }
  },"DeepThought-sound");thread.start();
 }
 synchronized void stop(){running=false;if(recorder!=null)try{recorder.stop();}catch(Exception ignored){}}
}
