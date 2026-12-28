package com.deepthought.g4;
import android.graphics.*;
import java.util.*;
/** Cloud-shaped speech bubble with a clear tail and word-cloud emphasis for companion sayings. */
final class DialogueBubble {
 static final Set<String> STOP=new HashSet<String>(Arrays.asList("the","and","you","that","with","this","your","have","just","will","from","they","were","what","when","been","into","more","very","some","only","than","then","them","are","was","not","but","for","its","his","her","our","out","all","can","did","had","has","how","one","who","why","too","now","about","there","here","would","could","should","because","still","like"));
 final Paint paint=new Paint(3),accent=new Paint(3),fill=new Paint(),line=new Paint(3),glow=new Paint(3),sheen=new Paint(3);
 String cached="";float cachedW,cachedH,cachedScale;
 static final class W{final String t;final boolean k;final float w,s;W(String t,boolean k,float w,float s){this.t=t;this.k=k;this.w=w;this.s=s;}}
 static final class R{final W[] w;final float width,height;R(W[] w,float width,float height){this.w=w;this.width=width;this.height=height;}}
 R[] rows=new R[0];float size,padX,padY,left,right,top,bottom,rowGap;
 final Path shape=new Path(),scratch=new Path();
 DialogueBubble(){paint.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));accent.setTypeface(Typeface.create("sans-serif-black",Typeface.NORMAL));paint.setTextAlign(Paint.Align.LEFT);accent.setTextAlign(Paint.Align.LEFT);fill.setStyle(Paint.Style.FILL);line.setStyle(Paint.Style.STROKE);line.setStrokeJoin(Paint.Join.ROUND);glow.setStyle(Paint.Style.STROKE);glow.setStrokeJoin(Paint.Join.ROUND);sheen.setStyle(Paint.Style.FILL);}
 boolean key(String w){String c=w.replaceAll("[^A-Za-z0-9]","").toLowerCase(Locale.US);return c.length()>=6&&!STOP.contains(c)||c.length()>=5&&Character.isUpperCase(w.charAt(0));}
 void oval(float cx,float cy,float rx,float ry){scratch.reset();scratch.addOval(new RectF(cx-rx,cy-ry,cx+rx,cy+ry),Path.Direction.CW);shape.op(scratch,Path.Op.UNION);}
 void build(String text,float w,float h,float scale){
  rows=new R[0];float maxRow=w*.74f,s=Math.min(h*scale,w*.056f);size=s;
  for(int a=0;a<28;a++){
   float big=s*1.24f;ArrayList<R> out=new ArrayList<>();ArrayList<W> cur=new ArrayList<>();float lw=0,lh=0;
   for(String token:text.trim().split("\\s+")){boolean k=key(token);float ws=k?big:(token.length()<=3?s*.93f:s);Paint p=k?accent:paint;p.setTextSize(ws);float tw=p.measureText(token),gap=cur.isEmpty()?0:s*.34f;
    if(!cur.isEmpty()&&lw+gap+tw>maxRow){out.add(new R(cur.toArray(new W[0]),lw,lh));cur=new ArrayList<>();lw=0;lh=0;gap=0;}
    cur.add(new W(token,k,tw,ws));lw+=gap+tw;lh=Math.max(lh,ws*1.10f);
   }
   if(!cur.isEmpty())out.add(new R(cur.toArray(new W[0]),lw,lh));
   if(out.size()<=3){rows=out.toArray(new R[0]);size=s;break;}
   s*=.92f;
  }
  float tw=0,th=0;for(R r:rows){tw=Math.max(tw,r.width);th+=r.height;}
  rowGap=size*.16f;th+=rowGap*Math.max(0,rows.length-1);
  padX=Math.max(size*.72f,w*.032f);padY=Math.max(size*.60f,h*.011f);
  float bodyW=Math.min(w*.86f,tw+padX*2),bodyH=th+padY*2,cx=w*.5f;
  bottom=h*.925f;top=bottom-bodyH;left=cx-bodyW*.5f;right=cx+bodyW*.5f;
  float bump=Math.max(h*.014f,size*.52f),margin=w*.02f;
  if(left-bump*.7f<margin){float fix=margin-(left-bump*.7f);left+=fix;right+=fix;}
  if(right+bump*.7f>w-margin){float fix=(right+bump*.7f)-(w-margin);left-=fix;right-=fix;}
  cx=(left+right)*.5f;
  shape.reset();float corner=Math.min((bottom-top)*.28f,size*.75f);
  shape.addRoundRect(new RectF(left,top,right,bottom),corner,corner,Path.Direction.CW);
  int topN=Math.max(3,Math.round(bodyW/(bump*1.25f)));
  for(int i=0;i<topN;i++){float t=(i+.5f)/topN,r=bump*(.86f+.16f*(i%2));oval(left+bodyW*t,top+r*.10f,r*1.12f,r*.82f);}
  int botN=Math.max(3,Math.round(bodyW/(bump*1.35f)));
  for(int i=0;i<botN;i++){float t=(i+.5f)/botN,r=bump*(.82f+.15f*(i%2));oval(left+bodyW*t,bottom-r*.12f,r*1.10f,r*.78f);}
  int sideN=Math.max(2,Math.round(bodyH/(bump*1.5f)));
  for(int i=0;i<sideN;i++){float t=(i+.5f)/sideN,by=top+bodyH*t,r=bump*(.80f+.14f*(i%2));oval(left+r*.10f,by,r*.78f,r*1.06f);oval(right-r*.10f,by,r*.78f,r*1.06f);}
  float tailH=Math.max(size*1.35f,h*.032f),tailW=tailH*1.15f,tipY=Math.max(h*.025f,top-tailH);
  scratch.reset();scratch.moveTo(cx-tailW*.50f,top+bump*.15f);scratch.quadTo(cx-tailW*.42f,top-tailH*.55f,cx,tipY);scratch.quadTo(cx+tailW*.34f,top-tailH*.50f,cx+tailW*.50f,top+bump*.15f);scratch.close();shape.op(scratch,Path.Op.UNION);
  fill.setShader(new LinearGradient(0,top-tailH,0,bottom,new int[]{0xff1b4257,0xff0f2a3a,0xff081722},new float[]{0f,.55f,1f},Shader.TileMode.CLAMP));
  line.setColor(0xff8ff7d0);line.setStrokeWidth(Math.max(2.5f,size*.055f));glow.setColor(0xff6ff0c5);glow.setStrokeWidth(Math.max(6f,size*.14f));sheen.setColor(0xffffffff);
 }
 void draw(Canvas c,float w,float h,String text,float alpha,float scale){
  if(text==null||text.isEmpty()||alpha<=0||w<=0||h<=0)return;
  if(!text.equals(cached)||w!=cachedW||h!=cachedH||scale!=cachedScale){cached=text;cachedW=w;cachedH=h;cachedScale=scale;build(text,w,h,scale);}
  if(rows.length==0)return;
  glow.setAlpha((int)(55*alpha));c.drawPath(shape,glow);
  fill.setAlpha((int)(248*alpha));c.drawPath(shape,fill);
  line.setAlpha((int)(210*alpha));c.drawPath(shape,line);
  float rw=(right-left)*.34f,rh=Math.max(size*.30f,(bottom-top)*.14f);sheen.setAlpha((int)(40*alpha));
  c.drawOval(new RectF(left+padX*.55f,top+padY*.30f,left+padX*.55f+rw,top+padY*.30f+rh),sheen);
  float y=top+padY;
  for(R row:rows){
   paint.setTextSize(size);accent.setTextSize(size*1.24f);Paint.FontMetrics nf=paint.getFontMetrics(),af=accent.getFontMetrics();
   float cy=y+row.height*.5f,nb=cy-(nf.ascent+nf.descent)*.5f,ab=cy-(af.ascent+af.descent)*.5f,x=(left+right)*.5f-row.width*.5f;
   for(int i=0;i<row.w.length;i++){W wo=row.w[i];if(i>0)x+=size*.34f;Paint tp=wo.k?accent:paint;tp.setTextSize(wo.s);tp.setColor(wo.k?0xff9af7d4:0xfffff6e8);tp.setAlpha((int)(255*alpha));c.drawText(wo.t,x,wo.k?ab:nb,tp);x+=wo.w;}
   y+=row.height+rowGap;
  }
  paint.setAlpha(255);accent.setAlpha(255);fill.setAlpha(255);line.setAlpha(255);glow.setAlpha(255);sheen.setAlpha(255);
 }
}
