from pathlib import Path
root=Path(__file__).resolve().parents[1]
main=(root/'app/src/main/java/com/deepthought/g4/MainActivity.java').read_text()
wave=main.split('void answerWave(')[1].split('if(face.personality.sleeping')[0]
assert 'observeWaveLikeMotion(now,side)' in wave
assert 'director.signal(ArtificialLife.WAVE' not in wave and 'bond.touch' not in wave and 'feedback.say' not in wave
assert '!identity.equals("Owner")' in wave
assert 'director.noteCaptionRendered(caption,captionSource,captionAlpha)' in main
assert 'captionSource="mind"' in main and '"mind".equals(captionSource)&&captionAlpha>.18f' in main
assert 'feedback.say(director.caption(now))' not in main
print("PASS V37 live caption source, visual-only motion and owner gate integration")
