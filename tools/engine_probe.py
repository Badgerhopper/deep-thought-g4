from pathlib import Path
base=Path('app/src/main/java/com/deepthought/g4')
rep=Path('tools/rep'); rep.mkdir(parents=True, exist_ok=True)
main=(base/'MainActivity.java').read_text().splitlines()
(rep/'main_258_267.txt').write_text('\n'.join(f'{i+1}: {main[i][:350]}' for i in range(257,267)))
wa=(base/'WorldArt.java').read_text()
s=wa.find(' void back(');e=wa.find(' void front(')
(rep/'wa_back.txt').write_text(wa[s:min(e,s+3500)])
(rep/'wa_backlen.txt').write_text(str(e-s))
