from pathlib import Path
base=Path('app/src/main/java/com/deepthought/g4')
rep=Path('tools/rep'); rep.mkdir(parents=True, exist_ok=True)
tw=Path('tools/test_interactive_world.py').read_text()
(rep/'tiw1.txt').write_text(tw[3500:7000])
(rep/'tiw2.txt').write_text(tw[7000:])
