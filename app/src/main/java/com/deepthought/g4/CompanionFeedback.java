package com.deepthought.g4;
import android.content.*;import android.media.*;import android.os.*;import android.speech.tts.*;import java.util.*;import java.util.concurrent.*;
/** Short local audio motifs. No microphone capture or network synthesis. */
final class CompanionFeedback {
 final Context context;final ScheduledExecutorService worker=Executors.newSingleThreadScheduledExecutor();
 volatile boolean enabled,haptics,speech,paused=true,closed;volatile float volume=.18f;volatile long suppressUntil;long lastCue=-10000,lastVibrate=-10000,lastSpeech=-180000;
 AudioTrack track;TextToSpeech tts;boolean voiceReady;volatile String speechStatus="Off";volatile int epoch,audioSerial;
 volatile int hapticLevel=100;
 CompanionFeedback(Context context){this.context=context;}
 void settings(boolean sound,boolean vibration,boolean spoken,float volume){enabled=sound;haptics=vibration;this.volume=Math.max(0,Math.min(.5f,volume));speech=spoken;
  if(spoken&&!closed)prepareVoice();else if(!spoken){voiceReady=false;speechStatus="Off";if(tts!=null)tts.stop();}}
 void hapticStrength(int level){hapticLevel=Math.max(0,Math.min(100,level));}
 static int hapticAmplitude(int level){return level<=0?0:Math.max(24,Math.round(255*Math.min(100,level)/100f));}
 static long hapticDuration(long ms,int level){float scale=.45f+.55f*Math.max(0,Math.min(100,level))/100f;return Math.max(8,Math.round(ms*scale));}
 void prepareVoice(){if(tts!=null){selectVoice();return;}speechStatus="Checking offline voice";tts=new TextToSpeech(context,status->{if(status==TextToSpeech.SUCCESS)selectVoice();else speechStatus="Offline voice unavailable";});}
 void selectVoice(){if(tts==null||!speech||closed)return;try{Set<Voice> voices=tts.getVoices();Voice chosen=null;if(voices!=null)for(Voice v:voices)if(!v.isNetworkConnectionRequired()&&(v.getFeatures()==null||!v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED))&&v.getLocale().getLanguage().equals(Locale.getDefault().getLanguage())){chosen=v;break;}voiceReady=chosen!=null;if(voiceReady){voiceReady=tts.setVoice(chosen)==TextToSpeech.SUCCESS;tts.setSpeechRate(.85f);tts.setPitch(.8f);tts.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());}speechStatus=voiceReady?"Offline voice ready":"No installed offline voice";}catch(Exception ex){voiceReady=false;speechStatus="Offline voice unavailable";}}
 void resume(){paused=false;}
 void pause(){paused=true;epoch++;if(tts!=null)tts.stop();worker.execute(()->release());}
 void release(){if(track!=null){try{track.stop();}catch(Exception ignored){}track.release();track=null;}}
 void haptic(int kind){
  long now=SystemClock.uptimeMillis();if(paused||closed||!haptics||hapticLevel<=0)return;
  long gap=kind==1?220:kind==2?5000:kind==3?600:kind==4?260:kind==0?120:400;
  if(now-lastVibrate<gap)return;lastVibrate=now;int level=hapticLevel;
  try{Vibrator v=(Vibrator)context.getSystemService(Context.VIBRATOR_SERVICE);if(v==null||!v.hasVibrator())return;
   if(Build.VERSION.SDK_INT>=26){
    int amp=hapticAmplitude(level);VibrationEffect effect;
    if(kind==0)effect=VibrationEffect.createOneShot(35,amp);
    else if(kind==1)effect=VibrationEffect.createWaveform(new long[]{0,35,65,35},new int[]{0,amp,0,amp},-1);
    else if(kind==2)effect=VibrationEffect.createOneShot(160,amp);
    else if(kind==3)effect=VibrationEffect.createWaveform(new long[]{0,40,55,40,55,55},new int[]{0,amp,0,amp,0,amp},-1);
    else if(kind==4)effect=VibrationEffect.createOneShot(120,amp);
    else effect=VibrationEffect.createOneShot(50,amp);
    v.vibrate(effect);
   }else if(kind==0)v.vibrate(hapticDuration(35,level));
   else if(kind==1)v.vibrate(new long[]{0,hapticDuration(35,level),hapticDuration(65,level),hapticDuration(35,level)},-1);
   else if(kind==2)v.vibrate(hapticDuration(160,level));
   else if(kind==3)v.vibrate(new long[]{0,hapticDuration(40,level),hapticDuration(55,level),hapticDuration(40,level),hapticDuration(55,level),hapticDuration(55,level)},-1);
   else if(kind==4)v.vibrate(hapticDuration(120,level));
   else v.vibrate(hapticDuration(50,level));
  }catch(Exception ignored){}
 }
 void cue(int kind,boolean vibrate){
  long now=SystemClock.uptimeMillis();if(paused||closed)return;
  if(vibrate&&haptics){haptic(kind==5||kind==6?3:kind==2||kind==3?1:0);suppressUntil=Math.max(suppressUntil,now+500);}
  if(!enabled||now-lastCue<(kind==6||kind==5?120:1600))return;lastCue=now;suppressUntil=Math.max(suppressUntil,now+1100);final int token=epoch;final int serial=++audioSerial;
  worker.execute(()->{if(paused||closed||token!=epoch)return;try{release();int rate=SoundMotif.RATE;short[] pcm=SoundMotif.samples(kind);int n=pcm.length;
   track=new AudioTrack(AudioManager.STREAM_MUSIC,rate,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT,n*2,AudioTrack.MODE_STATIC);track.write(pcm,0,n);track.setStereoVolume(volume,volume);track.play();
   worker.schedule(()->{if(token==epoch&&serial==audioSerial)release();},kind==6||kind==5?180:600,TimeUnit.MILLISECONDS);
  }catch(Exception ex){release();}});
 }
 void say(String line){long now=SystemClock.uptimeMillis();if(paused||closed||!speech||!voiceReady||now-lastSpeech<180000)return;lastSpeech=now;suppressUntil=Math.max(suppressUntil,now+6000);try{Bundle params=new Bundle();params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME,volume);tts.speak(line,TextToSpeech.QUEUE_FLUSH,params,"companion");}catch(Exception ignored){}}
 void close(){closed=true;paused=true;epoch++;if(tts!=null){tts.stop();tts.shutdown();}worker.execute(()->release());worker.shutdown();}
}
