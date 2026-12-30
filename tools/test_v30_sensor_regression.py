#!/usr/bin/env python3
"""Host tests for V30 camera awareness. No claims about camera accuracy or Android frame timing."""
from pathlib import Path
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "app/src/main/java/com/deepthought/g4"
JAVA = r'''
package com.deepthought.g4;
import java.util.Arrays;
public class SensorRegression {
 static int checks;
 static void check(boolean ok,String label){checks++;if(!ok)throw new AssertionError(label);}
 static byte[] frame(int y,int u,int v) {
  byte[] a=new byte[32*24*3/2];Arrays.fill(a,0,32*24,(byte)y);
  for(int i=32*24;i<a.length;i+=2){a[i]=(byte)v;a[i+1]=(byte)u;}return a;
 }
 static int sample(ShowAndTell s,byte[] b,long t){return s.sample(b,32,24,t);}
 static void color(int kind,int y,int u,int v){
  ShowAndTell s=new ShowAndTell();byte[] b=frame(y,u,v);
  check(sample(s,b,10000)==ShowAndTell.NONE,"color needs confirmation");
  check(sample(s,b,10100)==ShowAndTell.NONE,"too soon");
  check(sample(s,b,10400)==kind,"NV21 color "+kind);
  check(sample(s,b,10800)==ShowAndTell.NONE,"cooldown");
  check(sample(s,b,11200)==ShowAndTell.NONE,"no repeated cue");
 }
 public static void main(String[] args) {
  color(ShowAndTell.RED,85,95,225);
  color(ShowAndTell.BLUE,101,204,105);
  color(ShowAndTell.GREEN,142,72,55);
  color(ShowAndTell.YELLOW,180,32,155);
  color(ShowAndTell.PURPLE,102,190,201);
  byte[] dark=frame(10,128,128),light=frame(110,128,128);
  ShowAndTell s=new ShowAndTell();
  check(sample(s,dark,10000)==0,"dark entry");
  check(sample(s,light,10400)==0,"first short cover");
  check(sample(s,dark,11600)==0,"new cover");
  check(sample(s,light,12000)==ShowAndTell.PEEKABOO,"two short covers play peekaboo");
  check(sample(s,light,12400)==0,"peekaboo once");
  s.reset();
  check(sample(s,dark,13000)==0,"long cover begins");
  check(sample(s,dark,14550)==0,"long cover held");
  check(sample(s,light,14950)==ShowAndTell.PEEKABOO,"continuous darkness then light");
  check(sample(s,light,15500)==0,"peek once");
  s.reset();sample(s,dark,20000);sample(s,dark,21600);s.interrupt();
  check(sample(s,light,22000)==0,"suspension invalidates cover");
  s.reset();sample(s,dark,30000);sample(s,dark,31600);
  check(sample(s,light,42000)==0,"stale cover expires");
  s.reset();sample(s,dark,50000);sample(s,light,50400);sample(s,dark,62000);
  check(sample(s,light,62400)==0,"unrelated covers more than ten seconds apart");
  s.reset();sample(s,dark,70000);sample(s,light,70350);
  sample(s,dark,71000);check(sample(s,light,71350)==0,"too-short fluctuations cannot make peekaboo");
  s.reset();sample(s,dark,80000);sample(s,dark,81600);sample(s,dark,90000);
  check(sample(s,light,90400)==0,"sustained dark room is not a game");
  check(!CameraBudget.recentOwner(1000,0),"startup isn't owner");
  check(CameraBudget.recentOwner(7000,1001),"recent owner");
  check(!CameraBudget.recentOwner(7000,1000),"expired owner");
  check(!CameraBudget.recentOwner(7000,7001),"future timestamp");
  check(CameraBudget.colorPreview(38.9f,0,false,false,true),"show-and-tell without objects");
  check(CameraBudget.colorPreview(38.9f,0,false,true,false),"object model color input");
  check(!CameraBudget.colorPreview(39,0,false,true,true),"warm battery");
  check(!CameraBudget.colorPreview(38,1,false,true,true),"adaptive health budget");
  check(!CameraBudget.colorPreview(38,0,true,true,true),"enrollment priority");
  check(!CameraBudget.colorPreview(38,0,false,false,false),"no color workload when unnecessary");
  System.out.println("PASS: "+checks+" sensor and camera budget assertions");
 }
}
'''
with tempfile.TemporaryDirectory() as directory:
    work = Path(directory)
    test = work / "SensorRegression.java"
    test.write_text(JAVA)
    subprocess.run(["javac", "--release", "8", "-d", str(work), str(test),
                    str(SRC/"CameraBudget.java"), str(SRC/"ShowAndTell.java")], check=True)
    subprocess.run(["java", "-cp", str(work), "com.deepthought.g4.SensorRegression"], check=True)

# These source-level checks guard integration, not hardware performance.
main = (SRC / "MainActivity.java").read_text()
assert "CameraBudget.colorPreview(" in main
assert main.index("publishNeural(ds,t,gen,angle)") < main.index("objects.scan(this,objectImage)")
assert "lastFusedNeuralSeen=neuralStamp" in main and "neuralStamp>lastFusedNeuralSeen" in main
assert "fillPatch(pixels,dw,dh,trackCandidate,trackPatchScratch)" in main
assert "stranger=present&&(identity.equals(\"Unfamiliar\")||identity.equals(\"Multiple people\"))" in main
assert "director.update(now,personalityVisible,known,present,stranger,busy," in main
print("PASS: 6 integration source checks")
