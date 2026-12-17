"""Headless geometry checks. Drawing stubs do not validate pixels or Android performance."""
from pathlib import Path
import subprocess
import tempfile
root = Path(__file__).resolve().parents[1]
stubs = {
"Canvas": "public class Canvas { public void drawPath(Path p,Paint q){} public void drawCircle(float x,float y,float r,Paint p){} }",
"Path": "public class Path {public void reset(){} public void moveTo(float x,float y){} public void lineTo(float x,float y){} public void close(){} }",
"Paint": "public class Paint {public Paint(int flags){} public void setColor(int c){} }",
"Color": "public class Color {public static int alpha(int c){return c>>>24;}public static int red(int c){return c>>16&255;}public static int green(int c){return c>>8&255;}public static int blue(int c){return c&255;}public static int argb(int a,int r,int g,int b){return a<<24|r<<16|g<<8|b;} }"
}
harness = r'''
package com.deepthought.g4;
import android.graphics.Canvas;
public class PropGeometryRegression {
 interface Scene {void draw(Canvas c,float size,float q,int sessions);}
 public static void main(String[] args){
  MugMesh mug=new MugMesh();CollectionMesh collection=new CollectionMesh();PlantMesh plant=new PlantMesh();
  ExperimentMesh experiment=new ExperimentMesh();ConstructionMesh building=new ConstructionMesh();
  PuzzleMesh puzzle=new PuzzleMesh();TelescopeMesh telescope=new TelescopeMesh();
  Scene[] scenes={(c,s,q,n)->mug.draw(c,s,q*10/75),(c,s,q,n)->collection.draw(c,s,q,n),
   (c,s,q,n)->plant.draw(c,s,q,n),(c,s,q,n)->experiment.draw(c,s,q,n),
   (c,s,q,n)->building.draw(c,s,q,n),(c,s,q,n)->puzzle.draw(c,s,q,n),(c,s,q,n)->telescope.draw(c,s,q,n)};
  PropMesh[] meshes={mug.mesh,collection.mesh,plant.mesh,experiment.mesh,building.mesh,puzzle.mesh,telescope.mesh};
  Canvas canvas=new Canvas();int checks=0,maxFaces=0;
  for(int stage:new int[]{0,1,4,5,7,40,365})for(int tick=0;tick<=150;tick+=2)for(int scene=0;scene<scenes.length;scene++){
   scenes[scene].draw(canvas,100,tick/2f,stage);PropMesh mesh=meshes[scene];
   if(mesh.count<=0||mesh.count>mesh.faces.length)throw new AssertionError("mesh capacity "+scene);
   maxFaces=Math.max(maxFaces,mesh.count);
   boolean[] ids=new boolean[mesh.faces.length];
   for(int face=0;face<mesh.count;face++){
    PropMesh.Face f=mesh.faces[face];if(ids[f.id])throw new AssertionError("duplicate face identity");ids[f.id]=true;
    for(float coordinate:f.v)if(Float.isNaN(coordinate)||Float.isInfinite(coordinate)||Math.abs(coordinate)>20)throw new AssertionError("invalid vertex scene="+scene);
    if(Float.isNaN(f.depth)||Float.isInfinite(f.depth))throw new AssertionError("invalid face depth");
   }checks++;
  }
  System.out.println("PASS "+checks+" prop geometry frames; maximum faces="+maxFaces);
 }
}
'''
with tempfile.TemporaryDirectory() as directory:
    work = Path(directory)
    graphics = work / "android/graphics"
    graphics.mkdir(parents=True)
    files = []
    for name, body in stubs.items():
        path = graphics / (name + ".java")
        path.write_text("package android.graphics;\n" + body)
        files.append(str(path))
    test = work / "PropGeometryRegression.java"
    test.write_text(harness)
    sources = root / "app/src/main/java/com/deepthought/g4"
    names = ["HandMotion","PropMesh","MugMesh","CollectionMesh","PlantMesh","ExperimentMesh","ConstructionMesh","PuzzleMesh","TelescopeMesh"]
    subprocess.run(["javac","--release","8","-d",str(work),*files,str(test),*[str(sources/(name+".java")) for name in names]],check=True)
    subprocess.run(["java","-cp",str(work),"com.deepthought.g4.PropGeometryRegression"],check=True)
