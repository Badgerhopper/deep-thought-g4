package com.deepthought.g4;
import android.graphics.*;
import android.media.FaceDetector;
/** Confined to the serial camera worker. UI previews are independent immutable copies. */
final class CameraScratch {
 int width,height;int[] pixels;Bitmap bitmap;FaceDetector detector;final FaceDetector.Face[] found=new FaceDetector.Face[3];final PointF mid=new PointF();volatile int rebuilds;
 void ensure(int w,int h){if(bitmap!=null&&width==w&&height==h)return;close();width=w;height=h;pixels=new int[w*h];bitmap=Bitmap.createBitmap(w,h,Bitmap.Config.RGB_565);detector=new FaceDetector(w,h,3);rebuilds++;}
 int detect(){bitmap.setPixels(pixels,0,width,0,0,width,height);java.util.Arrays.fill(found,null);return detector.findFaces(bitmap,found);}
 Bitmap preview(){return bitmap.copy(Bitmap.Config.RGB_565,false);}
 void close(){if(bitmap!=null)bitmap.recycle();bitmap=null;pixels=null;detector=null;}
}
