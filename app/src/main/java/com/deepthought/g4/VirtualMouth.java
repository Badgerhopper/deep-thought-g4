package com.deepthought.g4;
import android.graphics.*;
/** Small native-pixel curves below the paired eyes; no teeth, bitmap buffers or large path scaling. */
final class VirtualMouth {
 final Paint p=new Paint(3);final Path path=new Path();
 static float offset(float h,float depth,float scale,float eyeHeight,float open,float left,float right){float s=depth*scale;return h*s*Math.max(.22f,eyeHeight*Math.max(.85f,open)*Math.max(1,Math.max(left,right))+.035f);}
 void draw(Canvas c,FaceExpression face,float cx,float cy,float w,float h,float depth,float scale,long now,float water){
  float s=depth*scale;if(face.shape==FaceExpression.NONE||face.mouth<.025f||s<.16f)return;
  float rx=w*.028f*s,ry=h*.014f*s;if(rx<2||ry<.5f)return;
  float far=Math.max(0,Math.min(1,depth*depth)),opacity=face.mouth*far*(1-.30f*water);cy+=h*.0015f*s*water*(float)Math.sin(now*.003);
  float stroke=Math.max(.65f,h*.0028f*s);int rgb=face.color&0xffffff;
  path.reset();boolean yawn=face.shape==FaceExpression.YAWN;boolean round=face.shape==FaceExpression.ROUND||face.shape==FaceExpression.SIGH;
  if(face.shape==FaceExpression.SMILE){path.moveTo(cx-rx,cy-ry*.25f);path.cubicTo(cx-rx*.5f,cy+ry,cx+rx*.5f,cy+ry,cx+rx,cy-ry*.25f);}
  else if(face.shape==FaceExpression.SMIRK){path.moveTo(cx-rx*.8f,cy);path.cubicTo(cx-rx*.3f,cy+ry*.4f,cx+rx*.5f,cy+ry*.2f,cx+rx*.85f,cy-ry*.6f);}
  else if(face.shape==FaceExpression.FLAT){path.moveTo(cx-rx*.65f,cy);path.cubicTo(cx-rx*.2f,cy+ry*.12f,cx+rx*.2f,cy+ry*.12f,cx+rx*.65f,cy);}
  else if(face.shape==FaceExpression.GRIN){float bounce=.82f+.12f*(float)Math.sin(now*.016);ry*=bounce;path.moveTo(cx-rx,cy-ry*.35f);path.cubicTo(cx-rx*.4f,cy-ry*.1f,cx+rx*.4f,cy-ry*.1f,cx+rx,cy-ry*.35f);path.cubicTo(cx+rx*.6f,cy+ry*1.3f,cx-rx*.6f,cy+ry*1.3f,cx-rx,cy-ry*.35f);path.close();}
  if(yawn){
   float k=face.yawnKind==2?1.5f:face.yawnKind==1?1.25f:1f;
   float open=Math.max(0f,Math.min(1f,face.mouth));
   float ya=Math.min(1f,opacity*1.9f);
   float ox=ry*1.55f*k*(.36f+.64f*open),oy=ry*2.85f*k*(.16f+.84f*open),my=cy+oy*.30f;
   p.setStyle(Paint.Style.FILL);
   p.setColor(((int)(ya*215)<<24)|0x211016);
   c.drawOval(cx-ox,my-oy,cx+ox,my+oy,p);
   p.setColor(((int)(ya*125)<<24)|0x9d4b5a);
   c.drawOval(cx-ox*.54f,my+oy*.34f,cx+ox*.54f,my+oy*.86f,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(stroke*2.6f*(.55f+.45f*open));
   p.setColor(((int)(ya*210)<<24)|rgb);
   c.drawOval(cx-ox,my-oy,cx+ox,my+oy,p);
   p.setStyle(Paint.Style.FILL);p.setAlpha(255);p.setShader(null);
   return;
  }
  p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(stroke*3);p.setColor(((int)(opacity*24)<<24)|rgb);
  if(round){float ox=ry*.8f,oy=ry;c.drawOval(cx-ox,cy-oy,cx+ox,cy+oy,p);}else c.drawPath(path,p);
  p.setStrokeWidth(stroke*1.3f);p.setColor(((int)(opacity*235)<<24)|rgb);
  if(round){float ox=ry*.8f,oy=ry;c.drawOval(cx-ox,cy-oy,cx+ox,cy+oy,p);}else c.drawPath(path,p);
  p.setStyle(Paint.Style.FILL);p.setAlpha(255);p.setShader(null);
 }
}
