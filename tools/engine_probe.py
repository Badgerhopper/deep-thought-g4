import subprocess
from pathlib import Path
base=Path('app/src/main/java/com/deepthought/g4')
main=base/'MainActivity.java'
m=main.read_text()
if 'void tankFrame(' not in m:
    old='if(aquarium.started>=0)worldArt.glass(c,w,h,aquarium.fade(now));if(aquarium.started>=0)worldArt.front(c,w,h,now,aquarium,getPreferences(0).getBoolean("motionPlay",true)?motion.tiltX:0,getPreferences(0).getBoolean("motionPlay",true)?motion.tiltY:0);else if(rhythm!=null)'
    assert m.count(old)==1, ('old',m.count(old))
    m=m.replace(old,'if(aquarium.started>=0)tankFrame(c,w,h,now);else if(rhythm!=null)')
    anchor='Face(){super(MainActivity.this);'
    assert m.count(anchor)==1, ('anchor',m.count(anchor))
    code=' Bitmap tankBack;Canvas tankBackCanvas;final Paint tankPaint=new Paint(3);final Rect tankDst=new Rect();int tankW,tankH,tankStage=-1;\n void tankFrame(Canvas c,float w,float h,long now){\n  float fade=aquarium.fade(now);boolean motion=getPreferences(0).getBoolean("motionPlay",true);float tx=motion?motion.tiltX:0,ty=motion?motion.tiltY:0;\n  if(fade<.999f){worldArt.glass(c,w,h,fade);worldArt.front(c,w,h,now,aquarium,tx,ty);return;}\n  int cw=Math.max(1,(int)(w*.5f)),ch=Math.max(1,(int)(h*.5f));\n  if(tankBack==null||tankW!=cw||tankH!=ch||tankStage!=aquarium.familyStage){tankW=cw;tankH=ch;tankStage=aquarium.familyStage;tankBack=Bitmap.createBitmap(cw,ch,Bitmap.Config.ARGB_8888);tankBackCanvas=new Canvas(tankBack);tankBackCanvas.scale(cw/w,ch/h);worldArt.back(tankBackCanvas,w,h,1f,0f,0f,0f);}\n  tankDst.set(0,0,Math.round(w),Math.round(h));c.drawBitmap(tankBack,null,tankDst,tankPaint);worldArt.glass(c,w,h,1f);worldArt.front(c,w,h,now,aquarium,tx,ty);\n }\n '
    m=m.replace(anchor,code+anchor)
    main.write_text(m)
subprocess.run(['git','add','app'],check=True)
