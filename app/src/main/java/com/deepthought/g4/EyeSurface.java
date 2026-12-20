package com.deepthought.g4;
import android.graphics.*;
final class EyeSurface {
 final Paint paint=new Paint(3);final Path clip=new Path();final RectF bounds=new RectF();final Matrix matrix=new Matrix();
 boolean dynamicTint;int filteredColor;PorterDuffColorFilter tint;
 Bitmap texture;BitmapShader shader;int cachedColor;float warmth,energy=.5f;float distance=1;
 int blend(int a,int b,float t){t=Math.max(0,Math.min(1,t));return Color.rgb((int)(Color.red(a)*(1-t)+Color.red(b)*t),(int)(Color.green(a)*(1-t)+Color.green(b)*t),(int)(Color.blue(a)*(1-t)+Color.blue(b)*t));}
 void prepare(int color){
  if(texture!=null&&color==cachedColor)return;cachedColor=color;
  paint.setShader(null);paint.setColorFilter(null);paint.setStyle(Paint.Style.FILL);paint.setAlpha(255);
  Bitmap next=Bitmap.createBitmap(192,192,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(next);
  paint.setShader(new LinearGradient(0,0,0,192,new int[]{blend(color,Color.WHITE,.64f),color,blend(color,Color.BLACK,.5f)},new float[]{0,.5f,1},Shader.TileMode.CLAMP));c.drawRect(0,0,192,192,paint);
  paint.setShader(new RadialGradient(70,55,150,new int[]{0x88ffffff,0x00ffffff},null,Shader.TileMode.CLAMP));c.drawRect(0,0,192,192,paint);paint.setShader(null);
  for(int y=3;y<192;y+=5){paint.setColor(0x0affffff);c.drawRect(0,y,192,y+1,paint);}
  for(int n=0;n<80;n++){paint.setColor(n%3==0?0x12ffffff:0x08000000);float x=n*73%191,y=n*47%191;c.drawCircle(x,y,.6f+n%3*.3f,paint);}
  // Old texture is left for GC: a recorded hardware Canvas may still reference it.
  texture=next;shader=new BitmapShader(texture,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);
 }
 void mood(int mood,float dt){
  float targetWarm=mood==CompanionState.CONTENT?.35f:mood==CompanionState.ANNOYED?-.25f:0;
  float targetEnergy=mood==CompanionState.CURIOUS?.85f:mood==CompanionState.WARY?.3f:mood==CompanionState.ANNOYED?.4f:.55f;
  float a=1-(float)Math.exp(-Math.min(100,dt)/650f);warmth+=(targetWarm-warmth)*a;energy+=(targetEnergy-energy)*a;
 }
 void draw(Canvas c,float cx,float cy,float rx,float ry,float radius,int color,long now,int index){
  if(rx<1||ry<1)return;prepare(dynamicTint?Color.WHITE:color);
  bounds.set(cx-rx,cy-ry,cx+rx,cy+ry);clip.reset();clip.addRoundRect(bounds,radius,radius,Path.Direction.CW);
  c.save();c.clipPath(clip);matrix.reset();matrix.setScale(rx*2/192,ry*2/192);matrix.postTranslate(cx-rx,cy-ry);shader.setLocalMatrix(matrix);paint.setShader(shader);paint.setAlpha(255);if(dynamicTint){if(tint==null||filteredColor!=color){filteredColor=color;tint=new PorterDuffColorFilter(color,PorterDuff.Mode.MULTIPLY);}paint.setColorFilter(tint);}else paint.setColorFilter(null);c.drawRect(bounds,paint);paint.setShader(null);paint.setColorFilter(null);
  float breath=.5f+.5f*(float)Math.sin(now*.0012+index*.12);
  paint.setColor(Color.argb((int)(12+energy*15+breath*6),240,255,248));c.drawOval(cx-rx*.85f,cy-ry*.85f,cx+rx*.85f,cy+ry*.5f,paint);
  if(Math.abs(warmth)>.01f){paint.setColor(warmth>0?Color.argb((int)(warmth*100),255,204,130):Color.argb((int)(-warmth*100),126,177,205));c.drawRect(bounds,paint);}
  // A broad moving reflection remains a surface highlight, never a pupil.
  float sweep=(float)Math.sin(now*.00035+index*.1)*rx*.5f;
  paint.setColor(Color.argb((int)(18+energy*22),255,255,255));c.drawRoundRect(cx-rx*.72f+sweep,cy-ry*.78f,cx+rx*.2f+sweep,cy-ry*.6f,ry*.08f,ry*.08f,paint);
  paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(Math.max(1,rx*.012f));paint.setColor(dynamicTint?(0x66000000|(blend(color,Color.WHITE,.60f)&0xffffff)):0x66eafff4);c.drawRoundRect(bounds,radius,radius,paint);paint.setStyle(Paint.Style.FILL);float far=Math.max(0,Math.min(1,(1-distance)/.9f));if(far>0){paint.setColor(Color.argb((int)(far*230),8,13,16));c.drawRect(bounds,paint);}c.restore();paint.setShader(null);
 }
}
