#!/usr/bin/env python3
from pathlib import Path
s=(Path(__file__).resolve().parents[1]/'app/src/main/java/com/deepthought/g4/MainActivity.java').read_text()
# Verify default runtime path exclusively calls the intention controller. Manual Studio
# and opt-out legacy code remain untouched.
a=s.index('if(living){\n   if(lightRemark')
b=s.index('}else{\n   if(lightRemark',a)
c=s.index('float elapsed=',b)
branch=s[a:b];legacy=s[b:c]
assert 'director.update(' in branch and 'director.request(' in branch and 'director.clock(wallTime)' in branch and 'pursue(requested,now,wallTime)' in branch
for f in ['character.choose(', 'stories.choose(', 'habitat.choose(', 'littleWorld.choose(', 'surprises.choose(', 'brain.choose(', 'workPlay.choose(', 'personality.chooseNap(']:
 assert f not in branch and f in legacy, f
assert 'if(!living&&!busy&&now-smallStart>=15000&&now>nextRetreat)' in s
assert 'if(living)director.pose(' in s and 'intentionFree?director.depth:1' in s
assert 'face.director.observeWaveLikeMotion(now,side)' in s and 'face.director.signal(ArtificialLife.NOISE,now)' in s
assert 'director.nightRest()' in s and 'director.save()' in s
print('PASS V24 runtime integration: one default autonomous selector, procedural body, observation-driven inputs, preserved legacy and studio')

assert 'director.gazeWeight(' not in s
assert 'presence.track(now,dt,seen,tx,ty,stranger,active&&cam!=null)' in s
assert 'if(unobstructed){x=presence.x;y=presence.y;' in s
assert 'presence.pose(act,director,now,dt,intentionFree,safeScene,personalityVisible,stranger)' in s
assert 'quirk!=27' in s and 'face.presence.reset()' in s
assert 'face.presence.summary(' in s and 'health.tracking(temp)' in s
print('PASS V24.1 independent gaze, scene-safe presence and visible diagnostics')
assert 'living?Math.max(irritation,director.frustration):irritation' in s

assert 'screenPose.solve(w,h,headX,headY' in s and 'if(normalBody){cx=headX+' in s
assert 'cameraRecovery.tick(' in s and 'cameraRecovery.allowed(temp)' in s and 'cam.setErrorCallback(' in s
assert 'faceExpression.companionPalette=living' in s
assert 'quietHobbies25",false' in s and 'director.optionalHobbies=' in s
assert 'if((!living||stories.active())' in s
assert 'director.invite(now)' in s
print('PASS V25 final face geometry, recovery and quiet-companion integration')
