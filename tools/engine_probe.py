from pathlib import Path
base=Path('app/src/main/java/com/deepthought/g4')
rep=Path('tools/rep'); rep.mkdir(parents=True, exist_ok=True)
t=(base/'FreshwaterFish.java').read_text()
(rep/'ff2.txt').write_text(t[7000:])
tw=Path('tools/test_interactive_world.py').read_text()
(rep/'tiw0.txt').write_text(tw[:3500])
(rep/'tiwlen.txt').write_text(str(len(tw)))
