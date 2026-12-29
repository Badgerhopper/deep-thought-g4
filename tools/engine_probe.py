from pathlib import Path
base=Path('app/src/main/java/com/deepthought/g4')
rep=Path('tools/rep'); rep.mkdir(parents=True, exist_ok=True)
t=(base/'FreshwaterFish.java').read_text()
(rep/'ff0.txt').write_text(t[:3500])
(rep/'ff1.txt').write_text(t[3500:7000])
(rep/'fflen.txt').write_text(str(len(t)))
