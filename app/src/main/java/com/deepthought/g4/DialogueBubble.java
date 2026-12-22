package com.deepthought.g4;
import android.graphics.*;
/** One high-contrast caption, in untransformed screen coordinates, for all companion sayings. */
final class DialogueBubble {
 final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
 String cached="";float cachedW,cachedH,cachedScale;
 DialogueLayout layout;float bottom,top,half,lineHeight,first;
 DialogueBubble(){paint.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));paint.setTextAlign(Paint.Align.CENTER);}
 void draw(Canvas c,float w,float h,String text,float alpha,float scale){
  if(text==null||text.isEmpty()||alpha<=0||w<=0||h<=0)return;
  if(!text.equals(cached)||w!=cachedW||h!=cachedH||scale!=cachedScale){
   cached=text;cachedW=w;cachedH=h;cachedScale=scale;
   float pad=h*.025f;
   layout=DialogueLayout.fit(text,Math.min(h*scale,w*.055f),w*.90f-2*pad,3,(line,size)->{paint.setTextSize(size);return paint.measureText(line);});
   paint.setTextSize(layout.size);Paint.FontMetrics fm=paint.getFontMetrics();
   lineHeight=Math.max(layout.size*1.16f,fm.descent-fm.ascent);bottom=h*.96f;top=bottom-2*pad-(layout.lines.length-1)*lineHeight-(fm.descent-fm.ascent);
   half=Math.min(w*.45f,layout.width*.5f+pad);first=top+pad-fm.ascent;
  }
  paint.setTextSize(layout.size);paint.setColor(0xff091218);paint.setAlpha((int)(240*alpha));c.drawRoundRect(w*.5f-half,top,w*.5f+half,bottom,h*.022f,h*.022f,paint);
  paint.setColor(0xfff1ffff);paint.setAlpha((int)(255*alpha));for(int i=0;i<layout.lines.length;i++)c.drawText(layout.lines[i],w*.5f,first+i*lineHeight,paint);
  paint.setAlpha(255);
 }
}
