package com.deepthought.g4;

/** V26.8: small offline show-and-tell checks on preview frames. No capture, no upload, no allocation per frame. */
final class ShowAndTell {
 static final int NONE=0,PEEKABOO=1,RED=2,YELLOW=3,GREEN=4,BLUE=5,PURPLE=6;
 static final String[] COLOR_NAMES={"red","yellow","green","blue","purple"};
 static final int W=24,H=18;
 final int[] votes=new int[5];
 long lastSample=-10000,darkSince=-1,lastPeek=-30000,lastColorAt=-30000;
 long firstReveal=-1;boolean firstShort;
 boolean darkReady;int candidate=NONE,streak;
 static boolean isColor(int kind){return kind>=RED&&kind<=PURPLE;}
 static String colorName(int kind){return isColor(kind)?COLOR_NAMES[kind-RED]:"";}
 static int clamp(int v){return v<0?0:v>255?255:v;}
 void reset(){lastSample=-10000;darkSince=-1;darkReady=false;lastPeek=-30000;lastColorAt=-30000;candidate=NONE;streak=0;firstReveal=-1;firstShort=false;}
 void interrupt(){lastSample=-10000;darkSince=-1;darkReady=false;firstReveal=-1;firstShort=false;clearColor();}
 void clearColor(){candidate=NONE;streak=0;}
 int sample(byte[] nv21,int w,int h,long now){
  if(nv21==null||w<8||h<8||nv21.length<w*h*3/2)return NONE;
  long gap=now-lastSample;
  if(gap>=0&&gap<350)return NONE;
  if(gap<0||gap>8000){darkSince=-1;darkReady=false;firstReveal=-1;firstShort=false;clearColor();}
  lastSample=now;
  long sum=0;int count=0;
  for(int gy=0;gy<H;gy++)for(int gx=0;gx<W;gx++){int x=gx*w/W,y=gy*h/H;sum+=nv21[y*w+x]&255;count++;}
  float mean=sum/(float)count;
  // Hysteresis: a dim transitional frame is neither a new cover nor a reveal.
  if(mean<22f){
   if(darkSince<0){
    darkSince=now;
    if(firstShort&&(now-firstReveal<350||now-firstReveal>10000)){firstShort=false;firstReveal=-1;}
   }
   if(now-darkSince>=1500)darkReady=true;clearColor();return NONE;
  }
  if(mean<38f){clearColor();return NONE;}
  if(darkSince>=0){
   long held=now-darkSince;boolean longCover=darkReady&&held>=1500&&held<=9000;
   boolean shortCover=!darkReady&&held>=400&&held<1500;
   darkReady=false;darkSince=-1;
   boolean pair=shortCover&&firstShort&&now-firstReveal<=10000;
   if(longCover||pair){
    firstShort=false;firstReveal=-1;clearColor();
    if(now-lastPeek>12000){lastPeek=now;return PEEKABOO;}
   }else if(shortCover){firstShort=true;firstReveal=now;}
   else {firstShort=false;firstReveal=-1;}
  }
  for(int i=0;i<votes.length;i++)votes[i]=0;int valid=0;
  for(int gy=0;gy<9;gy++)for(int gx=0;gx<12;gx++){
   int x=(gx*w/12)&~1;if(x>=w-1)x=w-2;int y=(gy*h/9)&~1;if(y>=h)y=h-2;
   int l=nv21[y*w+x]&255;if(l<35)continue;int uv=w*h+(y>>1)*w+x;if(uv+1>=nv21.length)continue;
   int v=(nv21[uv]&255)-128,u=(nv21[uv+1]&255)-128; // NV21 is V then U, not NV12.
   int r=clamp((int)(l+1.402f*v)),g=clamp((int)(l-.344136f*u-.714136f*v)),b=clamp((int)(l+1.772f*u));
   int max=Math.max(r,Math.max(g,b)),min=Math.min(r,Math.min(g,b));if(max-min<48||max<75)continue;valid++;
   int c=-1;
   if(r>130&&g<r*.62f&&b<r*.78f)c=RED;
   else if(b>r*1.20f&&b>g*1.06f)c=BLUE;
   else if(g>r*1.18f&&g>b*1.20f)c=GREEN;
   else if(r>g*1.18f&&b>g*1.18f)c=PURPLE;
   else if(r>g*.90f&&g>b*1.50f&&r>b*1.60f&&g>70)c=YELLOW;
   if(c>=RED&&c<=PURPLE)votes[c-RED]++;
  }
  int best=0,bestVotes=0;
  if(valid>=10){for(int i=0;i<votes.length;i++)if(votes[i]>bestVotes){bestVotes=votes[i];best=i;}
   if(bestVotes>=Math.max(6,valid/3)){
    int kind=best+RED;if(kind==candidate)streak++;else{candidate=kind;streak=1;}
    if(streak>=2&&now-lastColorAt>15000&&now-lastPeek>2500){lastColorAt=now;clearColor();return kind;}
    return NONE;
   }
  }
  clearColor();return NONE;
 }
}
