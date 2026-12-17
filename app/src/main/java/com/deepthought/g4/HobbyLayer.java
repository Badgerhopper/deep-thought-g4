package com.deepthought.g4;
import android.graphics.Canvas;import android.graphics.Picture;import android.os.SystemClock;
import java.util.concurrent.*;import java.util.concurrent.atomic.AtomicBoolean;
final class HobbyLayer {
 final ExecutorService worker=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"DeepThought-hobby");t.setPriority(Thread.MIN_PRIORITY);return t;});
 final AtomicBoolean busy=new AtomicBoolean();final HobbyRenderer renderer=new HobbyRenderer();
 static final class Frame {final Picture picture;final long epoch;Frame(Picture p,long e){picture=p;epoch=e;}}
 volatile Frame ready;volatile String lastCompleted="None";volatile long epoch;volatile String status="Idle";
 long session=Long.MIN_VALUE,next;int scene=-1,width,height;HobbyRenderer.Stage stage;boolean closed;
 void draw(Canvas output,int w,int h,float q,int id,long token,LifeEngine brain){
  if(closed)return;
  if(session!=token||scene!=id||width!=w||height!=h){epoch++;ready=null;session=token;scene=id;width=w;height=h;stage=new HobbyRenderer.Stage(brain);next=0;}
  Frame frame=ready;if(frame!=null&&frame.epoch==epoch)output.drawPicture(frame.picture);
  long now=SystemClock.uptimeMillis();if(now<next||!busy.compareAndSet(false,true))return;next=now+32;
  final long version=epoch;final HobbyRenderer.Stage snapshot=stage;
  worker.execute(()->{android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);long began=System.nanoTime();
   try{Picture result=new Picture();Canvas canvas=result.beginRecording(w,h);try{renderer.draw(canvas,w,h,q,id,snapshot);}finally{result.endRecording();}
    if(version==epoch){ready=new Frame(result,version);lastCompleted=String.format(java.util.Locale.US,"scene %d, %.1f ms preparation",id,(System.nanoTime()-began)/1000000.);status=lastCompleted;}
   }catch(RuntimeException ex){if(version==epoch)status="Render error: "+ex.toString();}
   finally{busy.set(false);}
  });
 }
 void cancel(){if(scene!=-1){epoch++;ready=null;scene=-1;session=Long.MIN_VALUE;status="Idle; last "+lastCompleted;}}
 void close(){cancel();closed=true;worker.shutdown();}
}
