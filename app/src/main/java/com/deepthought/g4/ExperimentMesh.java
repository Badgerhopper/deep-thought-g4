package com.deepthought.g4;
import android.graphics.Canvas;
final class ExperimentMesh {
 final PropMesh mesh=new PropMesh();static final float[] Y={-2.1f,-1.3f,-.1f,.1f},R={.22f,.22f,.90f,.68f};
 static final int[] LIQUID={0xbb83c9ac,0xbbb995d1,0xbbd7b16e};
 float ease(float t){t=Math.max(0,Math.min(1,t));return t*t*(3-2*t);}
 void ring(int color,float y0,float r0,float y1,float r1,int steps){
  for(int i=0;i<steps;i++){double a=i*Math.PI*2/steps,b=(i+1)*Math.PI*2/steps;mesh.quad(color,r0*(float)Math.cos(a),y0,r0*(float)Math.sin(a),r0*(float)Math.cos(b),y0,r0*(float)Math.sin(b),r1*(float)Math.cos(b),y1,r1*(float)Math.sin(b),r1*(float)Math.cos(a),y1,r1*(float)Math.sin(a));}
 }
 void draw(Canvas c,float size,float q,int experiments){
  mesh.begin();int outcome=Math.max(0,experiments)%3;float fizz=ease((q-24)/10)*ease((64-q)/10);
  for(int band=0;band<3;band++)ring(band==1?0x3386becb:0x2286becb,Y[band],R[band],Y[band+1],R[band+1],16);
  ring(0x99d5efea,-2.12f,.25f,-2.06f,.25f,16);
  float level=-.50f-fizz*.13f,radius=.68f-fizz*.07f;
  ring(LIQUID[outcome],.06f,.66f,level,radius,16);
  for(int i=0;i<16;i++){double a=i*Math.PI/8,b=(i+1)*Math.PI/8;
   mesh.quad(LIQUID[outcome],0,level,0,radius*(float)Math.cos(a),level,radius*(float)Math.sin(a),radius*(float)Math.cos(b),level,radius*(float)Math.sin(b),0,level,0);
  }
  for(int i=0;i<2;i++){float fall=(q*.055f+i*.47f)%1,angle=q*.1f+i*2;mesh.sphere(0x99dffff1,(float)Math.sin(angle)*.25f,-.05f-fall*(.35f+fizz*.55f),(float)Math.cos(angle)*.20f,.035f+.025f*fizz);}
  float approach=ease((q-4)/6)*ease((33-q)/8);
  if(approach>0){
   float offset=(1-approach)*1.4f;
   // Reusable ring geometry is translated as a unit for the dropper.
   int start=mesh.count;ring(0xffa8bbb7,-3.0f-offset,.09f,-2.45f-offset,.045f,12);
   for(int i=start;i<mesh.count;i++)for(int v=0;v<12;v+=3)mesh.faces[i].v[v]+=.04f;
   mesh.sphere(0xffb9e7d5,.18f+HandMotion.gap(approach)*.5f,-2.85f-offset+HandMotion.adjust(q,0),-.05f,.16f);
   float drop=ease((q-15)/9);if(q>=15&&q<24)mesh.sphere(0xffd7e3a5,.04f,-2.40f+drop*1.55f,0,.05f);
  }
  if(q>39&&q<62){
   float puff=ease((q-39)/6)*ease((62-q)/8);
   for(int i=0;i<2;i++)mesh.sphere(outcome==1?0x99d8b1df:0x99b6dec7,(i==0?-.13f:.13f),-2.15f-(q-39)*.025f-i*.12f,.05f,.16f*puff);
  }
  mesh.draw(c,size,-.20f+.12f*(float)Math.sin(q*.065f),.18f);
 }
}
