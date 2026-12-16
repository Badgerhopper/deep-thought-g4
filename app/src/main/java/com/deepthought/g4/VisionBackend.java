package com.deepthought.g4;
import android.graphics.Bitmap;
interface VisionBackend {
    class Detection { float x,y,w,h,confidence,yaw;float[] embedding; }
    Detection[] detect(Bitmap upright,boolean embeddings) throws Exception;
    boolean identityAvailable();String description();void close();default long embeddingMs(){return 0;}
}
