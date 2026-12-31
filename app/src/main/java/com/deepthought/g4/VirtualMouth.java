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
   // A wide, gently squared, stylized jaw opening (not a puckered oval).
   // All geometry is in native eye color; no tongue, lips, or pink interior.
   float k=face.yawnKind==2?1.18f:face.yawnKind==1?1.08f:1f;
   float open=Math.max(0f,Math.min(1f,face.mouth));
   float ya=Math.min(1f,opacity*1.65f);
   float ox=rx*k*(.82f+.18f*open),oy=Math.min(ox*.57f,ry*1.75f*k)*open;
   float my=cy+oy*.14f;
   if(oy<.35f)return;
   path.moveTo(cx-ox,my-oy*.62f);
   path.cubicTo(cx-ox*.55f,my-oy*.98f,cx+ox*.55f,my-oy*.98f,cx+ox,my-oy*.62f);
   path.cubicTo(cx+ox*.94f,my+oy*.48f,cx+ox*.52f,my+oy,cx,my+oy);
   path.cubicTo(cx-ox*.52f,my+oy,cx-ox*.94f,my+oy*.48f,cx-ox,my-oy*.62f);
   path.close();
   p.setStyle(Paint.Style.FILL);p.setColor(((int)(ya*52)<<24)|rgb);c.drawPath(path,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(stroke*1.45f);
   p.setColor(((int)(ya*228)<<24)|rgb);c.drawPath(path,p);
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
