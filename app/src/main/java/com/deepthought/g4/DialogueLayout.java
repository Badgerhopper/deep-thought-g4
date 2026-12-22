package com.deepthought.g4;
import java.util.ArrayList;
/** Layout runs only when the message, viewport or font size changes. */
final class DialogueLayout {
 interface Measure { float width(String line,float size); }
 final String[] lines;final float size,width;
 DialogueLayout(String[] lines,float size,float width){this.lines=lines;this.size=size;this.width=width;}
 static DialogueLayout fit(String text,float preferred,float maxWidth,int maxLines,Measure measure){
  float size=preferred;
  for(int attempt=0;attempt<32;attempt++){
   ArrayList<String> lines=new ArrayList<>();String current="";
   for(String word:text.trim().split("\\s+")){
    String joined=current.isEmpty()?word:current+" "+word;
    if(!current.isEmpty()&&measure.width(joined,size)>maxWidth){lines.add(current);current=word;}else current=joined;
   }
   if(!current.isEmpty())lines.add(current);
   float width=0;for(String line:lines)width=Math.max(width,measure.width(line,size));
   if(lines.size()<=maxLines&&width<=maxWidth)return new DialogueLayout(lines.toArray(new String[0]),size,width);
   size*=.92f;
  }
  float fallback=size*Math.min(1,maxWidth/Math.max(.001f,measure.width(text,size)));return new DialogueLayout(new String[]{text},fallback,measure.width(text,fallback));
 }
}
