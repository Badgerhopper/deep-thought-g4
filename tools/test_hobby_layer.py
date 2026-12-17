"""Concurrency checks for HobbyLayer using no-op Android drawing fixtures, not pixel tests."""
from pathlib import Path
import tempfile
import subprocess
root=Path(__file__).resolve().parents[1]
fixtures={
"android/graphics/Canvas.java": """package android.graphics; public class Canvas {public int draws;public void drawPicture(Picture p){draws++;}}""",
"android/graphics/Picture.java": """package android.graphics; public class Picture {public Canvas beginRecording(int w,int h){return new Canvas();}public void endRecording(){}}""",
"android/os/SystemClock.java": """package android.os; public class SystemClock {public static long uptimeMillis(){return 1000;}}""",
"android/os/Process.java": """package android.os; public class Process {public static final int THREAD_PRIORITY_BACKGROUND=10;public static void setThreadPriority(int p){}}""",
"com/deepthought/g4/LifeEngine.java": """package com.deepthought.g4; final class LifeEngine {}""",
"com/deepthought/g4/HobbyRenderer.java": """package com.deepthought.g4;
import java.util.concurrent.*;import java.util.concurrent.atomic.*;
final class HobbyRenderer {
 static class Stage {Stage(LifeEngine b){}}
 static volatile CountDownLatch entered=new CountDownLatch(1),release=new CountDownLatch(1);
 static AtomicInteger calls=new AtomicInteger();static volatile String thread;
 void draw(android.graphics.Canvas c,float w,float h,float q,int id,Stage stage){
  calls.incrementAndGet();thread=Thread.currentThread().getName();entered.countDown();
  try{if(!release.await(3,TimeUnit.SECONDS))throw new AssertionError("fixture timed out");}catch(InterruptedException e){throw new AssertionError(e);}
 }
}""",
"com/deepthought/g4/HobbyLayerRegression.java": """package com.deepthought.g4;
import java.util.concurrent.*;import android.graphics.Canvas;
public class HobbyLayerRegression {
 static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
 static void idle(HobbyLayer layer)throws Exception{long end=System.nanoTime()+3000000000L;while(layer.busy.get()&&System.nanoTime()<end)Thread.sleep(1);check(!layer.busy.get(),"worker completed");}
 public static void main(String[] args)throws Exception{
  HobbyLayer layer=new HobbyLayer();Canvas c=new Canvas();LifeEngine brain=new LifeEngine();
  try{
   layer.draw(c,640,360,0,19,1,brain);check(HobbyRenderer.entered.await(2,TimeUnit.SECONDS),"background task started");
   layer.draw(c,640,360,1,19,1,brain);layer.draw(c,640,360,2,19,1,brain);
   check(HobbyRenderer.calls.get()==1,"one preparation at a time");
   check(HobbyRenderer.thread.equals("DeepThought-hobby"),"preparation runs off calling thread");
   layer.cancel();HobbyRenderer.release.countDown();idle(layer);check(layer.ready==null,"cancelled frame rejected");
   HobbyRenderer.entered=new CountDownLatch(1);HobbyRenderer.release=new CountDownLatch(1);
   layer.draw(c,640,360,0,23,2,brain);check(HobbyRenderer.entered.await(2,TimeUnit.SECONDS),"new scene starts");
   HobbyRenderer.release.countDown();idle(layer);check(layer.ready!=null,"completed frame published");
   layer.draw(c,640,360,0,23,2,brain);check(c.draws==1,"completed frame reused");
   layer.close();check(layer.ready==null,"shutdown clears frame");layer.draw(c,640,360,1,23,2,brain);
   check(HobbyRenderer.calls.get()==2,"shutdown rejects work");
   System.out.println("PASS hobby single-flight, background execution, stale-frame rejection and shutdown");
  }finally{HobbyRenderer.release.countDown();layer.close();}
 }
}"""
}
with tempfile.TemporaryDirectory() as directory:
    work=Path(directory)
    files=[]
    for name,content in fixtures.items():
        path=work/name
        path.parent.mkdir(parents=True,exist_ok=True)
        path.write_text(content)
        files.append(str(path))
    production=root/"app/src/main/java/com/deepthought/g4/HobbyLayer.java"
    subprocess.run(["javac","--release","8","-d",str(work),*files,str(production)],check=True)
    subprocess.run(["java","-cp",str(work),"com.deepthought.g4.HobbyLayerRegression"],check=True)
