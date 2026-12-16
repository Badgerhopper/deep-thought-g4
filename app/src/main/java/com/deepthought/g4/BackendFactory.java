package com.deepthought.g4;
import android.content.Context;
import android.graphics.Bitmap;
import java.io.*;
import org.opencv.android.*;
import org.opencv.core.*;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.*;

final class BackendFactory {
 static VisionBackend create(Context c) throws Exception {if(!OpenCVLoader.initLocal())throw new IOException("OpenCV native library unavailable");return new Neural(c);}
 static final class Neural implements VisionBackend {
  long embeddingTime;public long embeddingMs(){return embeddingTime;}final FaceDetectorYN detector; final FaceRecognizerSF recognizer;
  final Mat rgba=new Mat(),bgr=new Mat(),small=new Mat(),faces=new Mat(),aligned=new Mat(),feature=new Mat();
  Neural(Context c)throws Exception {org.opencv.core.Core.setNumThreads(2);detector=FaceDetectorYN.create(asset(c,"yunet.onnx"),"",new Size(320,320),.70f,.3f,1000);recognizer=FaceRecognizerSF.create(asset(c,"sface.onnx"),"");}
  static String asset(Context c,String name)throws IOException {File out=new File(c.getFilesDir(),name);if(!out.exists()){File temp=new File(c.getFilesDir(),name+".tmp");try(InputStream in=c.getAssets().open("models/"+name);OutputStream stream=new FileOutputStream(temp)){byte[] buf=new byte[65536];int n;while((n=in.read(buf))!=-1)stream.write(buf,0,n);}if(!temp.renameTo(out))throw new IOException("Model installation failed");}return out.getAbsolutePath();}
  public Detection[] detect(Bitmap input,boolean embeddings){embeddingTime=0;Utils.bitmapToMat(input,rgba);Imgproc.cvtColor(rgba,bgr,Imgproc.COLOR_RGBA2BGR);double scale=Math.min(1,480.0/bgr.cols());Imgproc.resize(bgr,small,new Size(Math.round(bgr.cols()*scale),Math.round(bgr.rows()*scale)));detector.setInputSize(small.size());detector.detect(small,faces);Detection[] result=new Detection[faces.rows()];for(int i=0;i<result.length;i++){float[] v=new float[15];faces.get(i,0,v);Detection f=new Detection();f.x=v[0]/small.cols();f.y=v[1]/small.rows();f.w=v[2]/small.cols();f.h=v[3]/small.rows();f.confidence=v[14];f.yaw=(v[8]-(v[4]+v[6])/2)/Math.max(1,Math.abs(v[4]-v[6]));if(embeddings&&result.length==1){long embeddingStart=android.os.SystemClock.elapsedRealtime();for(int j=0;j<14;j++)v[j]/=scale;Mat row=new Mat(1,15,CvType.CV_32F);try{row.put(0,0,v);recognizer.alignCrop(bgr,row,aligned);recognizer.feature(aligned,feature);f.embedding=new float[128];feature.get(0,0,f.embedding);}finally{row.release();embeddingTime+=android.os.SystemClock.elapsedRealtime()-embeddingStart;}}result[i]=f;}return result;}
  public boolean identityAvailable(){return true;}public String description(){return "YuNet + aligned SFace / OpenCV 4.10 / CPU, 2 threads";}
  public void close(){rgba.release();bgr.release();small.release();faces.release();aligned.release();feature.release();}
 }
}

