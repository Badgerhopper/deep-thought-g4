package com.deepthought.g4;
import android.graphics.*;
final class HobbyRenderer {
 static final class Stage {
  final int plant,painting,collection,books,builds,experiments;final long puzzle,stars;
  Stage(LifeEngine b){plant=b.plant;painting=b.painting;collection=b.collection;books=b.books;builds=b.builds;experiments=b.experiments;puzzle=b.num("project25",0);stars=b.num("project27",0);}
 }
 final Paint p=new Paint(3);final HobbyArt hobbyArt=new HobbyArt();final PlantMesh plantMesh=new PlantMesh();final PaintingMesh paintingMesh=new PaintingMesh();final CollectionMesh collectionMesh=new CollectionMesh();final ConstructionMesh constructionMesh=new ConstructionMesh();final PuzzleMesh puzzleMesh=new PuzzleMesh();final TelescopeMesh telescopeMesh=new TelescopeMesh();final ExperimentMesh experimentMesh=new ExperimentMesh();
 void draw(Canvas c,float w,float h,float q,int id,Stage state){q=q*75/EyeAct.duration(id);float f=Core.ease(q/6)*Core.ease((75-q)/6),s=h*.18f,xx=w*(.5f+.018f*(float)Math.sin(q*.065f)),yy=h*(1.42f-.52f*f-(id==27?.16f*f:0));c.save();c.translate(xx,yy);float propDepth=.72f+.28f*f;c.scale(propDepth,propDepth);p.setShader(new RadialGradient(0,s*.3f,s*2,new int[]{0x70000000,0x00000000},null,Shader.TileMode.CLAMP));c.save();c.scale(1,.28f);c.drawCircle(0,s,s*2,p);c.restore();p.setShader(null);if(id==19){plantMesh.draw(c,s,q,state.plant);}else if(id==20){paintingMesh.draw(c,s,q,state.painting);}else if(id==21){collectionMesh.draw(c,s,q,state.collection);}else if(id==23){hobbyArt.book(c,s,q,state.books);}else if(id==24){constructionMesh.draw(c,s,q,state.builds);}else if(id==25){puzzleMesh.draw(c,s,q,state.puzzle);}else if(id==26){c.save();c.scale(1/propDepth,1/propDepth);c.translate(-xx,-yy);hobbyArt.fly(c,w,h,q*EyeAct.duration(26)/75f);c.restore();}else if(id==27){telescopeMesh.draw(c,s,q,(int)state.stars);}else{experimentMesh.draw(c,s,q,state.experiments);}p.setShader(null);c.restore();}
}
