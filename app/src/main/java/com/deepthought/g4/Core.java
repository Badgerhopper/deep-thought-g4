package com.deepthought.g4;

import java.util.*;

/** Platform-independent state machines; monotonic milliseconds supplied by caller. */
public final class Core {
    private Core() {}
    public static float clamp(float x,float lo,float hi){return Math.max(lo,Math.min(hi,x));}
    public static float ease(float x){x=clamp(x,0,1);return x*x*(3-2*x);}
    public static int sourceIndex(int x,int y,int outWidth,int outHeight,int width,int height,int rotation){int uprightWidth=rotation%180==0?width:height,uprightHeight=rotation%180==0?height:width;int a=x*uprightWidth/outWidth,b=y*uprightHeight/outHeight,sx=a,sy=b;switch(rotation){case 0:break;case 90:sx=b;sy=height-1-a;break;case 180:sx=width-1-a;sy=height-1-b;break;case 270:sx=width-1-b;sy=a;break;default:throw new IllegalArgumentException("Unsupported rotation");}return sy*width+sx;}
    public static float cosine(float[] a,float[] b){
        if(a==null||b==null||a.length!=b.length||a.length==0)return -1;
        double d=0,aa=0,bb=0;for(int i=0;i<a.length;i++){if(Float.isNaN(a[i])||Float.isInfinite(a[i])||Float.isNaN(b[i])||Float.isInfinite(b[i]))return -1;double av=a[i],bv=b[i];d+=av*bv;aa+=av*av;bb+=bv*bv;}
        return aa>0&&bb>0?(float)(d/Math.sqrt(aa*bb)):-1;
    }
    public static final class Identity {
        public String state="Not enrolled"; public float score; public long confirmedAt=-1;
        private int positive,negative; private long evidenceAt=-1;
        public void clear(boolean enrolled){state=enrolled?"Uncertain":"Not enrolled";positive=negative=0;confirmedAt=evidenceAt=-1;score=0;}
        public void observe(float s,long now,boolean continuous,boolean singleFace){
            score=s;
            if(!continuous||!singleFace||evidenceAt<0||now-evidenceAt>4500){positive=negative=0;confirmedAt=-1;state="Uncertain";}
            evidenceAt=now;
            if(!singleFace){state="Multiple people";return;}
            if(s>=.48f){positive++;negative=0;if(positive>=3){state="Owner";confirmedAt=now;}}
            else if(s<.28f){negative++;positive=0;if(negative>=2){state="Unfamiliar";confirmedAt=-1;}}
            else {positive=0;negative=0;if(confirmedAt<0||now-confirmedAt>2500)state="Uncertain";}
        }
        public void observe(float s,long now,boolean continuous,boolean singleFace,boolean frontal){
            if(continuous && singleFace && state.equals("Owner") && !frontal){score=s;evidenceAt=now;return;}
            if(continuous && singleFace && state.equals("Owner") && s>=.28f){score=s;evidenceAt=now;negative=0;if(s>=.48f)confirmedAt=now;return;}
            observe(s,now,continuous,singleFace);
        }
        public void expire(long now,boolean continuous){
            if(continuous && state.equals("Owner") && confirmedAt>=0 && now-confirmedAt<15000)return;
            expire(now);
        }
        public void expire(long now){if(evidenceAt>=0&&now-evidenceAt>2500){state="Uncertain";positive=negative=0;confirmedAt=-1;}}
    }
    public static final class Gaze {
        public float x,y,vx,vy; public long last=-1,seen=-1; public int interruptions,reacquisitions; private boolean missing;
        public void observe(float nx,float ny,long now){
            if(seen>=0&&now-seen<500){float dt=Math.max(.016f,(now-seen)/1000f);vx=clamp((nx-x)/dt,-2,2);vy=clamp((ny-y)/dt,-2,2);}else vx=vy=0;
            if(missing){reacquisitions++;missing=false;}x=nx;y=ny;seen=now;
        }
        public float predictX(long now){return seen>=0&&now-seen<700?clamp(x+vx*Math.min(.12f,(now-seen)/1000f),-1,1):0;}
        public float predictY(long now){return seen>=0&&now-seen<700?clamp(y+vy*Math.min(.12f,(now-seen)/1000f),-1,1):0;}
        public void tick(long now){if(seen>=0&&now-seen>700&&!missing){missing=true;interruptions++;}}
        public void reset(){seen=-1;vx=vy=0;x=y=0;missing=false;}
    }
    public static final class Personality {
        public final float[] value={.8f,.6f,.1f,.2f,.6f,0,.5f,.5f,.4f,.3f};
        public static final String[] NAMES={"Energy","Curiosity","Boredom","Familiarity","Playfulness","Irritation","Confidence","Sociability","Mischievousness","Affection"};
        public int pets,pokes,games;public long lastTouch,lastBehavior;private int previous=-1; private final Random random=new Random();
        public void touch(boolean gentle,long now){lastTouch=now;if(gentle){pets++;value[9]+=.035f;value[5]-=.1f;}else{pokes++;value[5]+=.09f;}value[2]-=.2f;normalize();}
        public void tick(float seconds,boolean owner,boolean dark,boolean night){float k=seconds/1800;value[0]+=k*(dark||night?-.5f:.12f);value[2]+=k*.8f;value[3]+=k*(owner?.25f:-.03f);value[5]-=k;normalize();}
        private void normalize(){for(int i=0;i<value.length;i++)value[i]=clamp(value[i],0,1);}
        public int choose(long now,boolean present,boolean stranger,boolean dark){
            if(now-lastBehavior<20000)return -1;
            int n;if(dark&&value[0]<.6f)n=6;else if(stranger)n=9;else if(value[5]>.6)n=10;else if(value[2]>.6)n=random.nextBoolean()?3:12;else n=random.nextInt(16);
            if(n==previous)n=(n+1)%16;previous=n;lastBehavior=now;return n;
        }
    }
    public static int winner(int[] b){int[][] lines={{0,1,2},{3,4,5},{6,7,8},{0,3,6},{1,4,7},{2,5,8},{0,4,8},{2,4,6}};for(int[] l:lines)if(b[l[0]]!=0&&b[l[0]]==b[l[1]]&&b[l[1]]==b[l[2]])return b[l[0]];for(int v:b)if(v==0)return 0;return 3;}
    private static int minimax(int[] b,int turn){int win=winner(b);if(win!=0)return win==2?10:win==1?-10:0;int best=turn==2?-100:100;for(int i=0;i<9;i++)if(b[i]==0){b[i]=turn;int z=minimax(b,3-turn);b[i]=0;best=turn==2?Math.max(best,z):Math.min(best,z);}return best;}
    public static int ticMove(int[] b,int difficulty,Random r){ArrayList<Integer> empty=new ArrayList<>();for(int i=0;i<9;i++)if(b[i]==0)empty.add(i);if(empty.isEmpty()||winner(b)!=0)return -1;if(difficulty==0)return empty.get(r.nextInt(empty.size()));if(difficulty==1){for(int side:new int[]{2,1})for(int i:empty){b[i]=side;boolean wins=winner(b)==side;b[i]=0;if(wins)return i;}for(int i:new int[]{4,0,2,6,8,1,3,5,7})if(b[i]==0)return i;}int pick=-1,best=-100;for(int i:new int[]{4,0,2,6,8,1,3,5,7})if(b[i]==0){b[i]=2;int v=minimax(b,1);b[i]=0;if(v>best){best=v;pick=i;}}return pick;}
    public static boolean slide(int[] b,int direction){int[] old=b.clone();for(int line=0;line<4;line++){int[] v=new int[4],out=new int[4];int count=0;for(int k=0;k<4;k++){int i=index(line,k,direction);if(b[i]!=0)v[count++]=b[i];}int n=0;for(int k=0;k<count;k++){int z=v[k];if(k+1<count&&z==v[k+1]){z*=2;k++;}out[n++]=z;}for(int k=0;k<4;k++)b[index(line,k,direction)]=out[k];}return !Arrays.equals(old,b);}
    private static int index(int line,int k,int d){return d==0?line*4+k:d==1?line*4+3-k:d==2?k*4+line:(3-k)*4+line;}
    public static boolean canSlide(int[] b){for(int i=0;i<16;i++)if(b[i]==0||(i%4<3&&b[i]==b[i+1])||(i<12&&b[i]==b[i+4]))return true;return false;}
    public static double calculate(double a,double b,String op){if(Double.isNaN(a)||Double.isInfinite(a)||Double.isNaN(b)||Double.isInfinite(b))throw new IllegalArgumentException("Use finite numbers");double out;switch(op){case "+":out=a+b;break;case "-":out=a-b;break;case "*":out=a*b;break;case "/":if(b==0)throw new IllegalArgumentException("Cannot divide by zero");out=a/b;break;default:throw new IllegalArgumentException("Unknown operation");}if(Double.isNaN(out)||Double.isInfinite(out))throw new IllegalArgumentException("Result too large");return out;}
    public static long timerDeadline(long now,int minutes){if(minutes<1||minutes>1440)throw new IllegalArgumentException("Choose 1 to 1440 minutes");return now+minutes*60000L;}
}


