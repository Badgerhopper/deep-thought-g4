P='app/src/main/java/com/deepthought/g4/DialogueBubble.java'
NEW=r'''package com.deepthought.g4;
import android.graphics.*;
import java.util.*;
/** Speech bubble with a small tail and word-cloud emphasis for companion sayings. */
final class DialogueBubble {
 static final Set<String> STOP=new HashSet<String>(Arrays.asList("the","and","you","that","with","this","your","have","just","will","from","they","were","what","when","been","into","more","very","some","only","than","then","them","are","was","not","but","for","its","his","her","our","out","all","can","did","had","has","how","one","who","why","too","now","about","there","here","would","could","should","because","still","like"));
 final Paint paint=new Paint(3),accent=new Paint(3),fill=new Paint(),line=new Paint(3);
 String cached="";float cachedW,cachedH,cachedScale;
 static final class W{final String t;final boolean k;final float w,s;W(String t,boolean k,float w,float s){this.t=t;this.k=k;this.w=w;this.s=s;}}
 static final class R{final W[] w;final float width,height;R(W[] w,float width,float height){this.w=w;this.width=width;this.height=height;}}
 R[] rows=new R[0];float size,pad,half,top,bottom,rowGap,tail;
 DialogueBubble(){paint.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));accent.setTypeface(Typeface.create("sans-serif-black",Typeface.NORMAL));paint.setTextAlign(Paint.Align.LEFT);accent.setTextAlign(Paint.Align.LEFT);fill.setColor(0xff091218);line.setStyle(Paint.Style.STROKE);line.setStrokeWidth(2f);}
 boolean key(String w){String c=w.replaceAll("[^A-Za-z0-9]","").toLowerCase(Locale.US);return c.length()>=6&&!STOP.contains(c)||c.length()>=5&&Character.isUpperCase(w.charAt(0));}
 void build(String text,float w,float h,float scale){
  rows=new R[0];float max=w*.82f,s=Math.min(h*scale,w*.052f);size=s;
  for(int a=0;a<28;a++){
   float big=s*1.14f;ArrayList<R> out=new ArrayList<>();ArrayList<W> cur=new ArrayList<>();float lw=0,lh=0;
   for(String token:text.trim().split("\\s+")){boolean k=key(token);Paint p=k?accent:paint;float ws=k?big:s;p.setTextSize(ws);float tw=p.measureText(token),gap=cur.isEmpty()?0:s*.30f;
    if(!cur.isEmpty()&&lw+gap+tw>max){out.add(new R(cur.toArray(new W[0]),lw,lh));cur=new ArrayList<>();lw=0;lh=0;gap=0;}
    cur.add(new W(token,k,tw,ws));lw+=gap+tw;lh=Math.max(lh,ws*1.10f);
   }
   if(!cur.isEmpty())out.add(new R(cur.toArray(new W[0]),lw,lh));
   if(out.size()<=3){rows=out.toArray(new R[0]);size=s;break;}
   s*=.92f;
  }
  float bw=0,bh=0;for(R r:rows){bw=Math.max(bw,r.width);bh+=r.height;}rowGap=size*.10f;bh+=rowGap*Math.max(0,rows.length-1);
  pad=Math.max(h*.016f,size*.48f);tail=h*.016f;bottom=h*.945f;half=Math.min(w*.45f,bw*.5f+pad+size*.12f);top=bottom-2*pad-bh-tail*.5f;
 }
 void draw(Canvas c,float w,float h,String text,float alpha,float scale){
  if(text==null||text.isEmpty()||alpha<=0||w<=0||h<=0)return;
  if(!text.equals(cached)||w!=cachedW||h!=cachedH||scale!=cachedScale){cached=text;cachedW=w;cachedH=h;cachedScale=scale;build(text,w,h,scale);}
  if(rows.length==0)return;
  float cx=w*.5f,left=cx-half,right=cx+half,r=h*.022f;
  Path shape=new Path();shape.addRoundRect(new RectF(left,top,right,bottom),r,r,Path.Direction.CW);
  Path tip=new Path();tip.moveTo(cx-tail*1.2f,top+2);tip.lineTo(cx,top-tail);tip.lineTo(cx+tail*1.2f,top+2);tip.close();shape.op(tip,Path.Op.UNION);
  fill.setAlpha((int)(238*alpha));c.drawPath(shape,fill);
  line.setColor(0xff76f5c7);line.setAlpha((int)(70*alpha));c.drawPath(shape,line);
  float y=top+tail*.5f+pad;
  for(R row:rows){
   paint.setTextSize(size);accent.setTextSize(size*1.14f);Paint.FontMetrics nf=paint.getFontMetrics(),af=accent.getFontMetrics();float cy=y+row.height*.5f,nb=cy-(nf.ascent+nf.descent)*.5f,ab=cy-(af.ascent+af.descent)*.5f,x=cx-row.width*.5f;
   for(int i=0;i<row.w.length;i++){W wo=row.w[i];if(i>0)x+=size*.30f;Paint tp=wo.k?accent:paint;tp.setTextSize(wo.s);tp.setColor(wo.k?0xff9af7d4:0xfff1ffff);tp.setAlpha((int)(255*alpha));c.drawText(wo.t,x,wo.k?ab:nb,tp);x+=wo.w;}
   y+=row.height+rowGap;
  }
  paint.setAlpha(255);accent.setAlpha(255);fill.setAlpha(255);line.setAlpha(255);
 }
}
'''
open(P,'w',encoding='utf-8').write(NEW)
