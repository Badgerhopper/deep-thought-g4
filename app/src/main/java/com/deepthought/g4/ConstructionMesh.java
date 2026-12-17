package com.deepthought.g4;
import android.graphics.Canvas;
final class ConstructionMesh {
 final PropMesh mesh=new PropMesh();
 float ease(float t){t=Math.max(0,Math.min(1,t));return t*t*(3-2*t);}
 float drop(int stage,int part,float work){return stage==part?(1-ease(work))*.65f:0;}
 void draw(Canvas c,float size,float q,int sessions){
  mesh.begin();int stage=Math.max(0,sessions)%6;float work=(q-8)/40;
  mesh.box(0xff778c85,0,.15f,0,2.7f,.18f,1.8f);
  mesh.box(0xffc7ad78,0,-.04f-drop(stage,0,work),0,2.12f,.18f,1.35f);
  if(stage>=1){
   float d=drop(stage,1,work);
   for(int i=0;i<4;i++)mesh.box(0xffb88d55,i%2==0?-.94f:.94f,-.73f-d,i<2?-.55f:.55f,.10f,1.35f,.10f);
   mesh.box(0xffb88d55,0,-1.4f-d,-.55f,2,.10f,.10f);mesh.box(0xffb88d55,0,-1.4f-d,.55f,2,.10f,.10f);
  }
  if(stage>=2){float d=drop(stage,2,work);mesh.box(0xffd9c598,0,-.72f-d,0,1.96f,1.30f,1.20f);}
  if(stage>=3){float d=drop(stage,3,work);
   mesh.quad(0xffa56b50,-1.18f,-1.36f-d,-.78f,0,-2.05f-d,-.78f,0,-2.05f-d,.78f,-1.18f,-1.36f-d,.78f);
   mesh.quad(0xff80513f,0,-2.05f-d,-.78f,1.18f,-1.36f-d,-.78f,1.18f,-1.36f-d,.78f,0,-2.05f-d,.78f);
   mesh.quad(0xffcfb181,-.98f,-1.36f-d,-.61f,.98f,-1.36f-d,-.61f,0,-1.96f-d,-.61f,-.98f,-1.36f-d,-.61f);
   mesh.quad(0xffcfb181,.98f,-1.36f-d,.61f,-.98f,-1.36f-d,.61f,0,-1.96f-d,.61f,.98f,-1.36f-d,.61f);
  }
  if(stage>=4){float d=drop(stage,4,work);
   mesh.box(0xff5e4a37,0,-.51f-d,-.63f,.40f,.88f,.06f);
   mesh.box(0xff99c8c5,-.62f,-.92f-d,-.64f,.38f,.46f,.08f);
   mesh.box(0xff99c8c5,.62f,-.92f-d,-.64f,.38f,.46f,.08f);
   mesh.sphere(0xffd9bf72,.11f,-.48f-d,-.69f,.035f);
  }
  if(stage>=5){mesh.sphere(0xff6b9761,-1.08f,-.15f,-.65f,.20f);mesh.sphere(0xff6b9761,1.08f,-.15f,-.65f,.20f);}
  float use=ease((q-8)/7)*ease((60-q)/8);
  if(use>0){float tx=1.25f,ty=-2.3f+.12f*(float)Math.sin(q*1.5f)-(1-use);
   mesh.box(0xffba955f,tx,ty+.4f,-.20f,.09f,.7f,.09f);mesh.box(0xffb5c6c2,tx,ty,-.20f,.56f,.18f,.22f);mesh.sphere(0xffc1ecda,tx+HandMotion.gap(use)*.4f,ty+.52f+HandMotion.adjust(q,2),-.30f,.15f);
  }
  mesh.draw(c,size,-.38f+.16f*ease((q-55)/12),.13f);
 }
}
