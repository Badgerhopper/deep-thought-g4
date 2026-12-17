package com.deepthought.g4;
import android.content.Context;import android.graphics.Bitmap;import android.os.SystemClock;
import org.tensorflow.lite.task.vision.detector.ObjectDetector;
import org.tensorflow.lite.support.image.TensorImage;
import org.tensorflow.lite.task.core.BaseOptions;
final class ObjectAwareness {
 final ObjectEncounter encounter=new ObjectEncounter();ObjectDetector detector;long next,lastReaction;String candidate="";int hits;boolean latched;long absentSince;
 volatile String status="Off";volatile long inferenceMs;volatile String last="None";
 String scan(Context context,Bitmap image)throws Exception{
  long now=SystemClock.uptimeMillis();if(now<next)return null;next=now+5000;
  if(detector==null)detector=ObjectDetector.createFromFileAndOptions(context,"objects.tflite",ObjectDetector.ObjectDetectorOptions.builder().setBaseOptions(BaseOptions.builder().setNumThreads(1).build()).setScoreThreshold(.65f).setMaxResults(5).build());
  long start=SystemClock.uptimeMillis();String found="";
  for(org.tensorflow.lite.task.vision.detector.Detection d:detector.detect(TensorImage.fromBitmap(image)))for(org.tensorflow.lite.support.label.Category c:d.getCategories())if(c.getLabel().equals("cup")||c.getLabel().equals("cell phone"))found=c.getLabel();
  inferenceMs=SystemClock.uptimeMillis()-start;next=now+Math.max(5000,inferenceMs*8);status="Scanning: "+inferenceMs+" ms";
  String result=encounter.observe(found,now);if(result!=null)last=result;return result;
 }
 void close(){if(detector!=null){detector.close();detector=null;}}
}
