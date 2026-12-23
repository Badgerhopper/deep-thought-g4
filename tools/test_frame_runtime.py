#!/usr/bin/env python3
"""Actual Face frame-loop methods against deterministic display/focus fixtures; camera scratch ownership."""
from pathlib import Path
import subprocess,tempfile
root=Path(__file__).resolve().parents[1]
main=(root/'app/src/main/java/com/deepthought/g4/MainActivity.java').read_text()
methods=main.split(' final FramePacer framePacer=')[1].split(' final EyeShadow eyeShadow=')[0]
methods=' final FramePacer framePacer='+methods
fixtures={
'android/view/Choreographer.java':r'''package android.view;public class Choreographer {public interface FrameCallback{void doFrame(long n);}static final Choreographer instance=new Choreographer();public FrameCallback queued;public int max;public static Choreographer getInstance(){return instance;}public void postFrameCallback(FrameCallback c){if(queued!=null)throw new AssertionError("duplicate frame callback");queued=c;max=1;}public void postFrameCallbackDelayed(FrameCallback c,long ms){postFrameCallback(c);}public void removeFrameCallback(FrameCallback c){if(queued==c)queued=null;}public void pulse(long n){FrameCallback c=queued;queued=null;if(c!=null)c.doFrame(n);}}''',
'android/graphics/PointF.java':'package android.graphics;public class PointF {public float x,y;}',
'android/graphics/Bitmap.java':r'''package android.graphics;public class Bitmap {public enum Config{RGB_565}public static int created;public int[] data;public boolean recycled;public static Bitmap createBitmap(int w,int h,Config c){Bitmap b=new Bitmap();b.data=new int[w*h];created++;return b;}public void setPixels(int[] a,int offset,int stride,int x,int y,int w,int h){if(recycled)throw new AssertionError("recycled camera bitmap");System.arraycopy(a,0,data,0,w*h);}public Bitmap copy(Config c,boolean mutable){Bitmap b=new Bitmap();b.data=data.clone();created++;return b;}public void recycle(){recycled=true;}}''',
'android/media/FaceDetector.java':r'''package android.media;import android.graphics.*;public class FaceDetector {public static int created;public static class Face {}public FaceDetector(int w,int h,int n){created++;}public int findFaces(Bitmap b,Face[] found){found[0]=null;return 0;}}''',
}
harness=r'''package com.deepthought.g4;
import android.view.Choreographer;import android.graphics.*;
public class FrameRuntimeRegression {
 static class View {boolean focused;int draws;public boolean hasWindowFocus(){return focused;}public void invalidate(){draws++;}public void onWindowFocusChanged(boolean f){focused=f;}}
 static class Face extends View {boolean active=true,menuOpen,nightSleeping;float temp=25;long frameSample;__METHODS__}
 static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
 public static void main(String[] args){Face face=new Face();Choreographer display=Choreographer.getInstance();face.onWindowFocusChanged(true);face.startFrames();for(int i=0;i<600;i++)display.pulse(Math.round(i*1e9/60));check(face.draws==300,"actual frame loop renders 30fps");face.menuOpen=true;int prior=face.draws;for(int i=600;i<660;i++)display.pulse(Math.round(i*1e9/60));check(face.draws==prior,"menu stops recurring drawing");face.menuOpen=false;face.frameSample=1234;face.onWindowFocusChanged(false);check(face.frameSample==0,"hidden time excluded from frame interval samples");check(display.queued==null,"focus loss cancels queued callback");face.temp=40;face.onWindowFocusChanged(true);prior=face.draws;for(int i=0;i<600;i++)display.pulse(20000000000L+Math.round(i*1e9/60));check(face.draws-prior==150,"focus restoration uses warm budget");face.active=false;face.stopFrames();check(display.queued==null,"pause cancels callback");face.frameCallback.doFrame(40000000000L);check(display.queued==null,"late callback after pause cannot restart loop");
  CameraScratch camera=new CameraScratch();camera.ensure(320,240);int[] pixels=camera.pixels;Bitmap working=camera.bitmap;Object detector=camera.detector;for(int i=0;i<1000;i++){camera.ensure(320,240);camera.pixels[0]=i;camera.detect();check(camera.pixels==pixels&&camera.bitmap==working&&camera.detector==detector,"camera scratch was reallocated");}check(Bitmap.created==1&&android.media.FaceDetector.created==1,"one bitmap and detector for 1000 scans");Bitmap snapshot=camera.preview();int held=snapshot.data[0];camera.pixels[0]=12345;camera.detect();check(snapshot!=working&&snapshot.data[0]==held,"UI preview cannot observe mutable working bitmap");camera.ensure(320,426);check(working.recycled&&!snapshot.recycled&&camera.rebuilds==2,"dimension change replaces scratch, preserves UI snapshot");camera.close();check(camera.bitmap==null&&camera.pixels==null,"camera scratch cleanup");System.out.println("PASS actual frame callback lifecycle, normal/warm rates, preview independence and 1000-scan buffer reuse (not native detector validation)");
 }
}'''.replace('__METHODS__',methods)
assert 'postInvalidateDelayed(66)' not in main and 'postInvalidateDelayed(25)' not in main
assert 'Bitmap bmp=cameraScratch.bitmap' in main and 'preview=cameraScratch.preview()' in main
assert 'face.stopFrames();face.stopWorld()' in main and 'face.startFrames();ui.postDelayed' in main
assert 'eyeShadow.draw(c,cx,cy,rx,ry)' in main and 'eyeShadow.eyelid' in main
assert main.count('"DeepThought-camera"')==1 and main.count('"DeepThought-recognition"')==1
with tempfile.TemporaryDirectory() as directory:
 work=Path(directory);files=[]
 for name,body in fixtures.items():
  p=work/name;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(body);files.append(str(p))
 p=work/'FrameRuntimeRegression.java';p.write_text(harness)
 sources=root/'app/src/main/java/com/deepthought/g4'
 subprocess.run(['javac','--release','8','-d',str(work),*files,str(p),str(sources/'FramePacer.java'),str(sources/'CameraScratch.java'),str(sources/'RestRoutine.java'),str(sources/'EmotionalLife.java'),str(sources/'Personality.java'),str(sources/'Core.java'),str(sources/'EyeAct.java'),str(sources/'LittleWorld.java'),str(sources/'LifeEngine.java'),str(sources/'BeatAwareness.java'),str(sources/'EmotionStories.java')],check=True)
 subprocess.run(['java','-cp',str(work),'com.deepthought.g4.FrameRuntimeRegression'],check=True)
