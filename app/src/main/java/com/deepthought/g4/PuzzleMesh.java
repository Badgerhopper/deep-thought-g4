package com.deepthought.g4;
import android.graphics.Canvas;
final class PuzzleMesh {
 final PropMesh mesh=new PropMesh();static final int[] COLORS={0xffa5beb1,0xffc6ac7a,0xff88b4c3,0xffb095b8};
 float ease(float t){t=Math.max(0,Math.min(1,t));return t*t*(3-2*t);}
 void draw(Canvas c,float size,float q,long sessions){
  mesh.begin();int hole=(int)(Math.max(0,sessions)%4)*4+3,selected=hole-1;
  float move=ease((q-22)/25),reach=ease((q-10)/8)*ease((65-q)/10);
  mesh.box(0xff344c55,0,-.72f,0,2.46f,2.46f,.20f);
  for(int cell=0;cell<16;cell++){if(cell==hole)continue;
   float x=-.87f+cell%4*.58f,y=-1.59f+cell/4*.58f;if(cell==selected)x+=move*.58f;
   mesh.box(COLORS[(cell+(int)(sessions%4))%4],x,y,-.17f,.53f,.53f,.16f);
   int marks=cell%3+1;
   for(int mark=0;mark<marks;mark++){float mx=x-.12f+mark*.12f;mesh.quad(0xffe4eee0,mx-.025f,y-.09f,-.257f,mx+.025f,y-.09f,-.257f,mx+.025f,y+.09f,-.257f,mx-.025f,y+.09f,-.257f);}
  }
  if(reach>0){float x=-.87f+selected%4*.58f+move*.58f,y=-1.59f+selected/4*.58f;mesh.sphere(0xffbee7d7,x-.25f-(1-reach)*.6f,y,-.36f,.15f);}
  mesh.draw(c,size,.22f+.05f*(float)Math.sin(q*.06f),-.10f);
 }
}
