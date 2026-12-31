package com.deepthought.g4;
/** Experimental lateral-motion heuristic beside one stable recognized face. Not hand or gesture classification. */
final class WaveMotion {
 static final int W=64,H=48;
 final int[] mass=new int[2];final float[] sum=new float[2];
 final short[] previous=new short[W*H];final float[] lastX=new float[2],low=new float[2],high=new float[2];final int[] direction=new int[2],turns=new int[2],samples=new int[2];final long[] began={-1,-1};
 long last=-1,lastEvent=-60000,stableSince=-1;int generation=-1,rotation=-1,side;boolean ready;float faceX,faceY,faceW;volatile String status="Waiting for owner";
 void clearMotion(){for(int i=0;i<2;i++){began[i]=-1;direction[i]=turns[i]=samples[i]=0;}}
 void reset(String why){ready=false;last=stableSince=-1;clearMotion();status=why;}
 boolean sample(int[] pixels,int width,int height,float left,float top,float right,float bottom,long now,boolean owner,int gen,int angle){
  if(!owner||pixels==null||width<8||height<8||pixels.length<width*height){reset("Needs one recognized owner face");return false;}
  float fw=right-left,fh=bottom-top,cx=(left+right)*.5f,cy=(top+bottom)*.5f;
  if(fw<.08f||fw>.60f||fh<.08f){reset("Face size outside wave area");return false;}
  if(gen!=generation||angle!=rotation){reset("Camera orientation changed");generation=gen;rotation=angle;}
  boolean gap=last>=0&&(now<=last||now-last>500),moved=ready&&(Math.abs(cx-faceX)>.018f||Math.abs(cy-faceY)>.025f||Math.abs(fw-faceW)>faceW*.15f);
  boolean compare=ready&&!gap&&!moved;mass[0]=mass[1]=0;sum[0]=sum[1]=0;int outside=0,outsideCells=0,signed=0;
  float y0=Math.max(.02f,top-fh*.50f),y1=Math.min(.94f,bottom+fh*.50f);
  for(int y=0;y<H;y++)for(int x=0;x<W;x++){
   int at=y*W+x,value=pixels[(y*height/H)*width+x*width/W]&255,delta=value-previous[at];previous[at]=(short)value;
   if(!compare)continue;float xx=(x+.5f)/W,yy=(y+.5f)/H;signed+=delta;
   boolean face=xx>left-fw*.08f&&xx<right+fw*.08f&&yy>top-fh*.10f&&yy<bottom+fh*.12f;
   int region=yy>=y0&&yy<=y1?(xx>=Math.max(.02f,left-fw*1.75f)&&xx<left-fw*.06f?0:xx>right+fw*.06f&&xx<=Math.min(.98f,right+fw*1.75f)?1:-1):-1;
   if(region>=0){if(Math.abs(delta)>16){mass[region]++;sum[region]+=xx;}}
   else if(!face){outsideCells++;if(Math.abs(delta)>22)outside++;}
  }
  ready=true;last=now;faceX=cx;faceY=cy;faceW=fw;
  if(!compare){clearMotion();stableSince=now;status=moved?"Hold head still while waving":gap?"Camera frames too far apart":"Watching beside your face";return false;}
  if(Math.abs(signed/(float)(W*H))>10||outside>Math.max(30,outsideCells*.16f)){clearMotion();stableSince=now;status="Ignoring room or lighting motion";return false;}
  if(now-stableSince<550||now-lastEvent<45000)return false;
  for(int k=0;k<2;k++){
   int count=mass[k];if(count<5||count>W*H*.16f){if(began[k]>=0&&now-began[k]>2400){began[k]=-1;samples[k]=turns[k]=direction[k]=0;}continue;}
   float x=sum[k]/count;if(began[k]<0||now-began[k]>2400){began[k]=now;lastX[k]=low[k]=high[k]=x;turns[k]=direction[k]=samples[k]=0;}
   samples[k]++;low[k]=Math.min(low[k],x);high[k]=Math.max(high[k],x);float dx=x-lastX[k];
   float excursion=Math.max(.025f,fw*.28f);
   if(direction[k]==0){if(Math.abs(dx)>=excursion){direction[k]=dx>0?1:-1;lastX[k]=x;}}
   else if(direction[k]>0){if(x>lastX[k])lastX[k]=x;else if(lastX[k]-x>=excursion){turns[k]++;direction[k]=-1;lastX[k]=x;}}
   else {if(x<lastX[k])lastX[k]=x;else if(x-lastX[k]>=excursion){turns[k]++;direction[k]=1;lastX[k]=x;}}
   if(samples[k]>=5&&turns[k]>=2&&high[k]-low[k]>=Math.max(.045f,fw*.28f)&&now-began[k]>=450){lastEvent=now;side=k==0?-1:1;clearMotion();status="Wave-like motion beside owner";return true;}
  }status="Watching beside your face";return false;
 }
}
